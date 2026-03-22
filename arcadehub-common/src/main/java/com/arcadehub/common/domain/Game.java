package com.arcadehub.common.domain;

import java.util.List;

/**
 * Interface for all games in the ArcadeHub platform.
 * Each game implementation must provide its own Move and State types.
 * 
 * @param <M> Type of moves for this game
 * @param <S> Type of game state for this game
 */
public interface Game<M, S> {
    
    /**
     * Unique identifier for this game type.
     * Used for game selection and protocol messages.
     * 
     * @return game ID (e.g., "tictactoe", "connect4")
     */
    String id();
    
    /**
     * Human-readable display name for this game.
     * 
     * @return display name (e.g., "Tic-Tac-Toe", "Connect Four")
     */
    String displayName();
    
    /**
     * Creates the initial state for a new game.
     * 
     * @return initial game state
     */
    S initialState();
    
    /**
     * Returns all legal moves for the given player in the current state.
     * 
     * @param state current game state
     * @param player the player whose turn it is
     * @return list of legal moves, empty if game is over
     */
    List<M> legalMoves(S state, PlayerId player);
    
    /**
     * Applies a move to the current state and returns the new state.
     * The move should be validated before calling this method.
     * 
     * @param state current game state
     * @param move the move to apply
     * @return new game state after applying the move
     */
    S applyMove(S state, M move);
    
    /**
     * Checks if the game has ended and determines the outcome.
     * 
     * @param state current game state
     * @return game outcome, or null if game is still in progress
     */
    Outcome checkOutcome(S state);
}
