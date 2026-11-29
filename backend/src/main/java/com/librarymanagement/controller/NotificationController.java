package com.librarymanagement.controller;

import com.librarymanagement.entity.*;
import com.librarymanagement.repository.*;
import com.librarymanagement.service.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController @RequestMapping("/api/notifications")
public class NotificationController {
    private final LibraryNotificationRepository notes;
    private final NotificationPreferenceRepository prefs;
    private final UserRepository users;
    private final LibraryService service;
    private final AuditService audit;
    private final EmailNotificationService email;

    public NotificationController(LibraryNotificationRepository n, NotificationPreferenceRepository p,
                                  UserRepository u, LibraryService s, AuditService a, EmailNotificationService e) {
        notes=n; prefs=p; users=u; service=s; audit=a; email=e;
    }

    @GetMapping public Map<String,Object> list(Authentication a) {
        User u=service.user(a.getName());
        return Map.of("items",notes.findByRecipientIdOrderByCreatedAtDesc(u.getId()).stream().map(service::notificationView).toList(),"unreadCount",notes.countByRecipientIdAndIsReadFalse(u.getId()));
    }
    @PutMapping("/{id}/read") public Map<String,Object> read(@PathVariable Long id,Authentication a) {
        var n=notes.findByIdAndRecipientId(id,service.user(a.getName()).getId()).orElseThrow(()->new NoSuchElementException("Notification not found."));n.setRead(true);return service.notificationView(notes.save(n));
    }
    @PutMapping("/read-all") public Map<String,Object> readAll(Authentication a) {
        User u=service.user(a.getName());notes.findByRecipientIdOrderByCreatedAtDesc(u.getId()).forEach(n->n.setRead(true));notes.flush();return Map.of("success",true);
    }
    @PostMapping @PreAuthorize("hasRole('LIBRARIAN')") public Map<String,Object> announce(@RequestBody Map<String,String> in,Authentication actor,jakarta.servlet.http.HttpServletRequest req) {
        String title=Objects.requireNonNullElse(in.get("title"),"Library announcement").trim();String message=Objects.requireNonNullElse(in.get("message"),"").trim();
        if(title.isBlank()||title.length()>255||message.isBlank()||message.length()>1500)throw new IllegalArgumentException("Provide an announcement title (up to 255 characters) and message (up to 1,500 characters).");
        int recipients=0;
        for(User u:users.findByRole(Role.MEMBER))if(u.getAccountStatus()==AccountStatus.ACTIVE){var pref=prefs.findByMemberId(u.getId()).orElse(null);if(pref==null||pref.isAnnouncementAlerts()){service.createNotification(u,title,message,"ANNOUNCEMENT");recipients++;try{email.send(u,title,message);}catch(RuntimeException ignored){/* Email is optional and cannot block the in-app announcement. */}}}
        audit.record(actor.getName(),"ANNOUNCEMENT_CREATED","ANNOUNCEMENT",null,"Announcement delivered to "+recipients+" members.",req.getRemoteAddr());return Map.of("success",true,"recipients",recipients,"emailConfigured",email.isConfigured());
    }
    @GetMapping("/preferences") public Map<String,Object> preferences(Authentication a) {User u=service.user(a.getName());return prefView(prefs.findByMemberId(u.getId()).orElseGet(()->{NotificationPreference p=new NotificationPreference();p.setMember(u);return prefs.save(p);}));}
    @PutMapping("/preferences") public Map<String,Object> updatePreferences(Authentication a,@RequestBody NotificationPreference input) {
        User u=service.user(a.getName());NotificationPreference p=prefs.findByMemberId(u.getId()).orElseGet(NotificationPreference::new);p.setMember(u);p.setDueDateAlerts(input.isDueDateAlerts());p.setOverdueAlerts(input.isOverdueAlerts());p.setNewBookAlerts(input.isNewBookAlerts());p.setAnnouncementAlerts(input.isAnnouncementAlerts());return prefView(prefs.save(p));
    }
    @PostMapping("/email-test") public Map<String,Object> testEmail(Authentication a) {
        if(!email.isConfigured())return Map.of("success",false,"message","Email delivery is disabled because SMTP settings are incomplete.");
        boolean sent=email.send(service.user(a.getName()),"Library email configuration test","This test confirms that the library email service can deliver messages to your account.");
        return Map.of("success",sent,"message",sent?"Test email sent to your account address.":"Email delivery is unavailable.");
    }
    private Map<String,Object> prefView(NotificationPreference p){return Map.of("dueDateAlerts",p.isDueDateAlerts(),"overdueAlerts",p.isOverdueAlerts(),"newBookAlerts",p.isNewBookAlerts(),"announcementAlerts",p.isAnnouncementAlerts());}
}

