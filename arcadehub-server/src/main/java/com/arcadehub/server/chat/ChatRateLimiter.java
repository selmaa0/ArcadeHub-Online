package com.arcadehub.server.chat;

import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;

/**
 * Simple anti-spam rate limiter for chat messages.
 * Enforces max message length and rate limit per session.
 */
public class ChatRateLimiter {

    public static final int MAX_MESSAGE_LENGTH = 240;
    private static final int MAX_MESSAGES = 5;
    private static final long WINDOW_MS = 10_000; // 10 seconds

    private final Map<String, Deque<Long>> timestamps = new ConcurrentHashMap<>();

    /**
     * Validates a chat message. Returns null if OK, or an error string if rejected.
     *
     * @param sessionToken the sender's session token
     * @param text         the message text
     * @return null if allowed, error message if rejected
     */
    public String validate(String sessionToken, String text) {
        if (text == null || text.isBlank()) {
            return "Message cannot be empty";
        }
        if (text.length() > MAX_MESSAGE_LENGTH) {
            return "Message exceeds maximum length of " + MAX_MESSAGE_LENGTH + " characters";
        }
        if (isRateLimited(sessionToken)) {
            return "Rate limit exceeded. Max " + MAX_MESSAGES + " messages per " + (WINDOW_MS / 1000) + " seconds";
        }
        recordMessage(sessionToken);
        return null;
    }

    private boolean isRateLimited(String sessionToken) {
        Deque<Long> deque = timestamps.get(sessionToken);
        if (deque == null) return false;
        long cutoff = System.currentTimeMillis() - WINDOW_MS;
        // Remove expired timestamps
        while (!deque.isEmpty() && deque.peekFirst() < cutoff) {
            deque.pollFirst();
        }
        return deque.size() >= MAX_MESSAGES;
    }

    private void recordMessage(String sessionToken) {
        timestamps.computeIfAbsent(sessionToken, k -> new ConcurrentLinkedDeque<>())
                .addLast(System.currentTimeMillis());
    }

    /**
     * Removes tracking data for a disconnected session.
     */
    public void removeSession(String sessionToken) {
        timestamps.remove(sessionToken);
    }
}
