package com.arcadehub.server.chat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChatRateLimiterTest {

    private ChatRateLimiter limiter;

    @BeforeEach
    void setUp() {
        limiter = new ChatRateLimiter();
    }

    @Test
    @DisplayName("Allows a normal chat message")
    void allowsNormalMessage() {
        assertNull(limiter.validate("session-1", "Hello!"));
    }

    @Test
    @DisplayName("Rejects empty message")
    void rejectsEmptyMessage() {
        assertNotNull(limiter.validate("session-1", ""));
        assertNotNull(limiter.validate("session-1", "   "));
        assertNotNull(limiter.validate("session-1", null));
    }

    @Test
    @DisplayName("Rejects message exceeding max length (240)")
    void rejectsOverlength() {
        String longMsg = "a".repeat(241);
        String error = limiter.validate("session-1", longMsg);
        assertNotNull(error);
        assertTrue(error.contains("240"));
    }

    @Test
    @DisplayName("Allows message exactly at max length")
    void allowsMaxLength() {
        String exactMsg = "b".repeat(240);
        assertNull(limiter.validate("session-1", exactMsg));
    }

    @Test
    @DisplayName("Rate limits after 5 messages in quick succession")
    void rateLimitsAfterFive() {
        for (int i = 0; i < 5; i++) {
            assertNull(limiter.validate("session-1", "msg " + i),
                    "Message " + i + " should be allowed");
        }
        String error = limiter.validate("session-1", "msg 6");
        assertNotNull(error, "6th message should be rate-limited");
        assertTrue(error.toLowerCase().contains("rate limit"));
    }

    @Test
    @DisplayName("Rate limit is per session — different sessions are independent")
    void rateLimitPerSession() {
        for (int i = 0; i < 5; i++) {
            limiter.validate("session-A", "msg " + i);
        }
        // session-A is now limited
        assertNotNull(limiter.validate("session-A", "blocked"));
        // session-B should still be fine
        assertNull(limiter.validate("session-B", "allowed"));
    }

    @Test
    @DisplayName("removeSession clears rate limit data")
    void removeSessionClearsData() {
        for (int i = 0; i < 5; i++) {
            limiter.validate("session-1", "msg " + i);
        }
        assertNotNull(limiter.validate("session-1", "blocked"));
        limiter.removeSession("session-1");
        // After removal, should be allowed again
        assertNull(limiter.validate("session-1", "fresh start"));
    }
}
