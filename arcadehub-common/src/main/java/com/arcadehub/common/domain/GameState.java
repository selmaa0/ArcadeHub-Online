package com.arcadehub.common.domain;

/**
 * Marker interface for game state objects.
 * Each game implementation should provide its own GameState implementation.
 */
public interface GameState {
    
    /**
     * Gets the player whose turn it is.
     * 
     * @return current player, or empty if game is over
     */
    java.util.Optional<PlayerId> getCurrentPlayer();
    
    /**
     * Gets the number of moves that have been made so far.
     * 
     * @return move count
     */
    int getMoveCount();
    
    /**
     * Checks if the game is over.
     * 
     * @return true if game has ended
     */
    boolean isGameOver();
}
