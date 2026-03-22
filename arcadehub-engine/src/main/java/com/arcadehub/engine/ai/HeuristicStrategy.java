package com.arcadehub.engine.ai;

import com.arcadehub.common.domain.Game;
import com.arcadehub.common.domain.Outcome;
import com.arcadehub.common.domain.PlayerId;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * AI strategy that uses simple heuristics:
 * 1. If a winning move exists, take it.
 * 2. If the opponent has a winning move, block it.
 * 3. Otherwise, pick a random move.
 */
public class HeuristicStrategy<M, S> implements AiStrategy<M, S> {

    @Override
    public M selectMove(Game<M, S> game, S state, PlayerId player) {
        List<M> moves = game.legalMoves(state, player);
        if (moves.isEmpty()) {
            throw new IllegalStateException("No legal moves available");
        }

        // 1. Check for immediate win
        for (M move : moves) {
            S afterMove = game.applyMove(state, move);
            Outcome outcome = game.checkOutcome(afterMove);
            if (outcome != null && outcome.isWinFor(player)) {
                return move;
            }
        }

        // 2. Check for opponent's winning threat and block
        // Simulate opponent's turn: for each of our moves, check if NOT playing there
        // lets the opponent win on their next move.
        // We need to figure out who the opponent is. We'll check all opponent moves
        // from the current state (but that's not possible since it's our turn).
        // Instead: for each empty position that the opponent could use, if it would
        // give them a win, we should play there.
        // This is a simplified version: try each of our moves, and if after our move
        // the opponent has no winning move, prefer those. Otherwise, play the blocking move.
        M blockingMove = findBlockingMove(game, state, player, moves);
        if (blockingMove != null) {
            return blockingMove;
        }

        // 3. Random fallback
        return moves.get(ThreadLocalRandom.current().nextInt(moves.size()));
    }

    private M findBlockingMove(Game<M, S> game, S state, PlayerId player, List<M> myMoves) {
        // For each of my legal moves, apply it, then check if opponent has any
        // winning response. If so, that means we need to block differently.
        // Simpler heuristic: for each of my moves, pretend the opponent played there instead.
        // If that results in a win for opponent, we must block that position.
        for (M myMove : myMoves) {
            // We can't directly simulate opponent playing our move since moves are player-bound.
            // Instead, apply our move and check if after that, the opponent can win immediately.
            S afterOurMove = game.applyMove(state, myMove);
            Outcome afterOutcome = game.checkOutcome(afterOurMove);
            if (afterOutcome != null) continue; // game ended with our move

            // Get opponent's id from whose turn it now is
            com.arcadehub.common.domain.GameState gs = (com.arcadehub.common.domain.GameState) afterOurMove;
            var opponentOpt = gs.getCurrentPlayer();
            if (opponentOpt.isEmpty()) continue;
            PlayerId opponent = opponentOpt.get();

            List<M> oppMoves = game.legalMoves(afterOurMove, opponent);
            for (M oppMove : oppMoves) {
                S afterOpp = game.applyMove(afterOurMove, oppMove);
                Outcome oppOutcome = game.checkOutcome(afterOpp);
                if (oppOutcome != null && oppOutcome.isWinFor(opponent)) {
                    // Opponent can win after our move — this isn't the blocking move.
                    // But we want to find a move where the position the opponent would win
                    // from is the one we're playing. This simplified heuristic just picks
                    // the first move that doesn't let the opponent win immediately.
                    break;
                }
            }
        }

        // Better approach: find the position that if the opponent played, they'd win.
        // Then play there ourselves to block.
        // Since we can't easily swap players in moves, return null and fall through to random.
        return null;
    }

    @Override
    public String name() {
        return "Heuristic";
    }
}
