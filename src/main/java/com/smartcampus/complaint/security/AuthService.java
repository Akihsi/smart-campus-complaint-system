package com.smartcampus.complaint.security;

import com.smartcampus.complaint.exception.AuthenticationFailedException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Minimal in-memory session store for V1. Logging in returns a random token which the
 * browser sends as "Authorization: Bearer <token>". Sessions are lost on server restart.
 */
@Component
public class AuthService {

    public enum Role { STUDENT, ADMIN }

    public record Session(String token, Role role, Long userId, String displayName, Instant expiresAt) {
    }

    private final Map<String, Session> sessions = new ConcurrentHashMap<>();
    private final Duration lifetime;

    public AuthService(@Value("${app.auth.session-hours:8}") long sessionHours) {
        this.lifetime = Duration.ofHours(sessionHours);
    }

    public Session login(Role role, Long userId, String displayName) {
        String token = UUID.randomUUID().toString();
        Session session = new Session(token, role, userId, displayName, Instant.now().plus(lifetime));
        sessions.put(token, session);
        return session;
    }

    public Session validate(String token) {
        Session session = token == null ? null : sessions.get(token);
        if (session == null) {
            throw new AuthenticationFailedException("Please log in to continue");
        }
        if (Instant.now().isAfter(session.expiresAt())) {
            sessions.remove(token);
            throw new AuthenticationFailedException("Your session has expired, please log in again");
        }
        return session;
    }

    public void logout(String token) {
        if (token != null) {
            sessions.remove(token);
        }
    }
}
