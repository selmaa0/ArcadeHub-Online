package com.arcadehub.engine.ai;

import com.arcadehub.common.domain.Game;
import com.arcadehub.common.domain.PlayerId;

/**
 * Strategy pattern interface for AI move selection.
 *
 * @param <M> Move type
 * @param <S> State type
 */
public interface AiStrategy<M, S> {

    /**
     * Selects a move for the given player in the current state.
     *
     * @param game   the game rules
     * @param state  the current game state
     * @param player the AI player
     * @return the selected move
     */
    M selectMove(Game<M, S> game, S state, PlayerId player);

    /**
     * Returns a human-readable name for this strategy.
     */
    String name();
}
