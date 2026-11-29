package com.librarymanagement.security;

import com.librarymanagement.entity.AccountStatus;
import com.librarymanagement.entity.Role;
import com.librarymanagement.entity.User;
import com.librarymanagement.repository.UserRepository;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JwtFilterTest {
    private final String secret = "test-only-secret-with-at-least-32-characters-long";

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void validTokenLoadsCurrentDatabaseRoleForActiveAccount() throws Exception {
        UserRepository users = mock(UserRepository.class);
        User user = new User();
        user.setEmail("librarian@example.edu");
        user.setRole(Role.LIBRARIAN);
        user.setAccountStatus(AccountStatus.ACTIVE);
        when(users.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        var filter = new ExposedJwtFilter(new JwtService(secret, 60_000), users);
        var request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + new JwtService(secret, 60_000).create(user.getEmail(), "MEMBER", user.getTokenVersion()));
        AtomicBoolean continued = new AtomicBoolean();

        filter.invoke(request, new MockHttpServletResponse(), (req, res) -> continued.set(true));

        assertTrue(continued.get());
        assertEquals("librarian@example.edu", SecurityContextHolder.getContext().getAuthentication().getName());
        assertTrue(SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_LIBRARIAN")));
    }

    @Test
    void invalidTokenDoesNotCreateAuthentication() throws Exception {
        UserRepository users = mock(UserRepository.class);
        var filter = new ExposedJwtFilter(new JwtService(secret, 60_000), users);
        var request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer invalid-token");

        filter.invoke(request, new MockHttpServletResponse(), (req, res) -> {});

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verifyNoInteractions(users);
    }

    @Test
    void expiredTokenDoesNotCreateAuthentication() throws Exception {
        UserRepository users = mock(UserRepository.class);
        var jwt = new JwtService(secret, 100);
        String token = jwt.create("reader@example.edu", "MEMBER", 0);
        Thread.sleep(150);
        var filter = new ExposedJwtFilter(jwt, users);
        var request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + token);

        filter.invoke(request, new MockHttpServletResponse(), (req, res) -> {});

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verifyNoInteractions(users);
    }

    @Test
    void inactiveAccountCannotAuthenticateWithPreviouslyIssuedToken() throws Exception {
        UserRepository users = mock(UserRepository.class);
        User user = new User();
        user.setEmail("reader@example.edu");
        user.setAccountStatus(AccountStatus.INACTIVE);
        when(users.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        var jwt = new JwtService(secret, 60_000);
        var filter = new ExposedJwtFilter(jwt, users);
        var request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + jwt.create(user.getEmail(), "MEMBER", user.getTokenVersion()));

        filter.invoke(request, new MockHttpServletResponse(), (req, res) -> {});

        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void revokedTokenCannotAuthenticate() throws Exception {
        UserRepository users = mock(UserRepository.class);
        User user = new User();
        user.setEmail("reader@example.edu");
        user.setAccountStatus(AccountStatus.ACTIVE);
        var jwt = new JwtService(secret, 60_000);
        String token = jwt.create(user.getEmail(), "MEMBER", user.getTokenVersion());
        user.invalidateTokens();
        when(users.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        var filter = new ExposedJwtFilter(jwt, users);
        var request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + token);

        filter.invoke(request, new MockHttpServletResponse(), (req, res) -> {});

        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    private static class ExposedJwtFilter extends JwtFilter {
        ExposedJwtFilter(JwtService jwt, UserRepository users) { super(jwt, users); }
        void invoke(MockHttpServletRequest request, MockHttpServletResponse response, FilterChain chain) throws Exception {
            doFilterInternal(request, response, chain);
        }
    }
}

