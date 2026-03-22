package com.arcadehub.engine.ai;

import com.arcadehub.common.domain.Game;
import com.arcadehub.common.domain.PlayerId;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * AI strategy that selects a random legal move.
 */
public class RandomStrategy<M, S> implements AiStrategy<M, S> {

    @Override
    public M selectMove(Game<M, S> game, S state, PlayerId player) {
        List<M> moves = game.legalMoves(state, player);
        if (moves.isEmpty()) {
            throw new IllegalStateException("No legal moves available");
        }
        return moves.get(ThreadLocalRandom.current().nextInt(moves.size()));
    }

    @Override
    public String name() {
        return "Random";
    }
}
