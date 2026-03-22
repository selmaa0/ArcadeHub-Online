package com.arcadehub.common.domain;

/**
 * Marker interface for move objects.
 * Each game implementation should provide its own Move implementation.
 */
public interface Move {
    
    /**
     * Gets the player who made this move.
     * 
     * @return the player who performed the move
     */
    PlayerId getPlayer();
    
    /**
     * Gets a human-readable description of this move.
     * Used for logging and display purposes.
     * 
     * @return move description
     */
    String getDescription();
}
