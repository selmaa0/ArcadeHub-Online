package com.arcadehub.engine.event;

/**
 * Observer interface for match events.
 * Implement this to receive notifications about match progress.
 */
@FunctionalInterface
public interface MatchListener {

    /**
     * Called when a match event occurs.
     *
     * @param event the match event
     */
    void onEvent(MatchEvent event);
}
