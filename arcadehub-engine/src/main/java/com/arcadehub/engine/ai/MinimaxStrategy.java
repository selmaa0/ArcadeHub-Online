package com.arcadehub.engine.ai;

import com.arcadehub.common.domain.Game;
import com.arcadehub.common.domain.Outcome;
import com.arcadehub.common.domain.PlayerId;

import java.util.List;

/**
 * Minimax AI strategy. Best suited for small game trees like Tic-Tac-Toe.
 * Explores the full game tree with no depth limit.
 */
public class MinimaxStrategy<M, S> implements AiStrategy<M, S> {

    @Override
    public M selectMove(Game<M, S> game, S state, PlayerId player) {
        List<M> moves = game.legalMoves(state, player);
        if (moves.isEmpty()) {
            throw new IllegalStateException("No legal moves available");
        }

        M bestMove = null;
        int bestScore = Integer.MIN_VALUE;

        for (M move : moves) {
            S afterMove = game.applyMove(state, move);
            int score = minimax(game, afterMove, player, false);
            if (score > bestScore) {
                bestScore = score;
                bestMove = move;
            }
        }

        return bestMove;
    }

    private int minimax(Game<M, S> game, S state, PlayerId maximizingPlayer, boolean isMaximizing) {
        Outcome outcome = game.checkOutcome(state);
        if (outcome != null) {
            if (outcome.isWinFor(maximizingPlayer)) return 10;
            if (outcome.isDraw()) return 0;
            return -10; // loss
        }

        com.arcadehub.common.domain.GameState gs = (com.arcadehub.common.domain.GameState) state;
        var currentOpt = gs.getCurrentPlayer();
        if (currentOpt.isEmpty()) return 0;
        PlayerId current = currentOpt.get();

        List<M> moves = game.legalMoves(state, current);
        if (moves.isEmpty()) return 0;

        if (isMaximizing) {
            int best = Integer.MIN_VALUE;
            for (M move : moves) {
                S afterMove = game.applyMove(state, move);
                best = Math.max(best, minimax(game, afterMove, maximizingPlayer, false));
            }
            return best;
        } else {
            int best = Integer.MAX_VALUE;
            for (M move : moves) {
                S afterMove = game.applyMove(state, move);
                best = Math.min(best, minimax(game, afterMove, maximizingPlayer, true));
            }
            return best;
        }
    }

    @Override
    public String name() {
        return "Minimax";
    }
}
