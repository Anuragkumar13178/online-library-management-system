package com.librarymanagement.controller;

import com.librarymanagement.dto.ApiDtos.*;
import com.librarymanagement.entity.User;
import com.librarymanagement.repository.UserRepository;
import com.librarymanagement.security.JwtService;
import com.librarymanagement.service.AuditService;
import com.librarymanagement.service.LibraryService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicBoolean;

@RestController @RequestMapping("/api/auth")
public class AuthController {
    private static final int MAX_ATTEMPTS=10;
    private static final int MAX_TRACKED_IPS=10_000;
    private static final Duration WINDOW=Duration.ofMinutes(15);
    private final LibraryService service;
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final AuditService audit;
    private final ConcurrentMap<String,Attempt> attempts=new ConcurrentHashMap<>();
    private record Attempt(int count,Instant since){}

    public AuthController(LibraryService s,UserRepository u,PasswordEncoder e,JwtService j,AuditService a){service=s;users=u;encoder=e;jwt=j;audit=a;}

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody Register in,jakarta.servlet.http.HttpServletRequest req){
        User u=service.register(in);
        audit.record(u.getEmail(),"MEMBER_REGISTERED","MEMBER",u.getId(),"Member account registered.",req.getRemoteAddr());
        return ResponseEntity.status(201).body(Map.of("success",true,"user",service.publicUser(u)));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody Login in,jakarta.servlet.http.HttpServletRequest req){
        String ip=Objects.requireNonNullElse(req.getRemoteAddr(),"unknown");
        Instant now=Instant.now();
        AtomicBoolean limited=new AtomicBoolean();
        attempts.compute(ip,(key,old)->{
            if(old!=null&&old.since().plus(WINDOW).isAfter(now)){
                if(old.count()>=MAX_ATTEMPTS){limited.set(true);return old;}
                return new Attempt(old.count()+1,old.since());
            }
            return new Attempt(1,now);
        });
        if(attempts.size()>MAX_TRACKED_IPS){
            attempts.entrySet().removeIf(e->e.getValue().since().plus(WINDOW).isBefore(now));
            if(attempts.size()>MAX_TRACKED_IPS){
                attempts.entrySet().stream().min(java.util.Comparator.comparing(e->e.getValue().since()))
                        .ifPresent(e->attempts.remove(e.getKey(),e.getValue()));
            }
        }
        if(limited.get())return ResponseEntity.status(429).body(Map.of("success",false,"message","Too many sign-in attempts. Please wait 15 minutes and try again."));

        User user=users.findByEmail(in.email().toLowerCase().trim())
                .filter(u->encoder.matches(in.password(),u.getPasswordHash())&&u.getAccountStatus().name().equals("ACTIVE"))
                .orElse(null);
        if(user==null){
            audit.record(null,"LOGIN_FAILED","AUTHENTICATION",null,"Sign-in rejected.",ip);
            return ResponseEntity.status(401).body(Map.of("success",false,"message","Invalid email or password."));
        }
        attempts.remove(ip);
        audit.record(user.getEmail(),"LOGIN_SUCCEEDED","AUTHENTICATION",user.getId(),"Sign-in succeeded.",ip);
        return ResponseEntity.ok(Map.of("success",true,"token",jwt.create(user.getEmail(),user.getRole().name(),user.getTokenVersion()),"user",service.publicUser(user)));
    }

    @PostMapping("/logout") @PreAuthorize("isAuthenticated()")
    @org.springframework.transaction.annotation.Transactional
    public Map<String,Object> logout(Authentication actor,jakarta.servlet.http.HttpServletRequest req){
        User user=service.user(actor.getName());
        user.invalidateTokens();
        users.save(user);
        audit.record(actor.getName(),"LOGOUT","AUTHENTICATION",null,"Sign-out requested.",req.getRemoteAddr());
        return Map.of("success",true);
    }
}

