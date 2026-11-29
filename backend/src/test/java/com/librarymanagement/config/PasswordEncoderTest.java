package com.librarymanagement.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordEncoderTest {
    @Test
    void configuredEncoderHashesPasswordsWithBcrypt() {
        var encoder = new SecurityConfig().passwordEncoder();
        String hash = encoder.encode("a-long-test-password");

        assertNotEquals("a-long-test-password", hash);
        assertTrue(hash.startsWith("$2a$") || hash.startsWith("$2b$") || hash.startsWith("$2y$"));
        assertTrue(encoder.matches("a-long-test-password", hash));
        assertFalse(encoder.matches("a-different-password", hash));
    }
}

