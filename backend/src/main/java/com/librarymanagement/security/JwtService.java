package com.librarymanagement.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class JwtService {
    private final SecretKey key;
    private final long expiration;

    public JwtService(@Value("${app.jwt.secret}") String secret,
                      @Value("${app.jwt.expiration-ms}") long expiration) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        if (expiration <= 0) throw new IllegalArgumentException("JWT expiration must be positive.");
        this.expiration = expiration;
    }

    public String create(String email, String role, int tokenVersion) {
        long now = System.currentTimeMillis();
        return Jwts.builder().subject(email).claim("role", role).claim("tokenVersion", tokenVersion)
                .issuedAt(new Date(now)).expiration(new Date(now + expiration)).signWith(key).compact();
    }

    public String subject(String token) { return claims(token).getSubject(); }

    public int tokenVersion(String token) {
        Integer version = claims(token).get("tokenVersion", Integer.class);
        return version == null ? 0 : version;
    }

    private Claims claims(String token) {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }
}

