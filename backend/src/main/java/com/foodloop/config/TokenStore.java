package com.foodloop.config;

import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Remembers who is logged in. On login we create a random token and keep
 * token -> user in memory. The browser sends the token with every request.
 * Tokens expire after 8 hours and are lost if the server restarts.
 */
@Component
public class TokenStore {

    private static final Duration SESSION_LENGTH = Duration.ofHours(8);

    private record Session(AuthUser user, Instant expiresAt) {
    }

    private final Map<String, Session> sessions = new ConcurrentHashMap<>();

    public String create(AuthUser user) {
        String token = UUID.randomUUID().toString();
        sessions.put(token, new Session(user, Instant.now().plus(SESSION_LENGTH)));
        return token;
    }

    /** Returns the user for this token, or null if the token is unknown or expired. */
    public AuthUser find(String token) {
        Session session = sessions.get(token);
        if (session == null) {
            return null;
        }
        if (session.expiresAt().isBefore(Instant.now())) {
            sessions.remove(token);
            return null;
        }
        return session.user();
    }

    public void remove(String token) {
        sessions.remove(token);
    }
}
