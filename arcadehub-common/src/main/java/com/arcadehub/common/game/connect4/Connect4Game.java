package com.arcadehub.common.game.connect4;

import com.arcadehub.common.domain.Game;
import com.arcadehub.common.domain.Outcome;
import com.arcadehub.common.domain.PlayerId;

import java.util.ArrayList;
import java.util.List;

/**
 * Connect Four game implementation.
 * 6x7 board, two players (Red/Yellow), drop discs into columns.
 * Win by getting 4 in a row horizontally, vertically, or diagonally.
 */
public final class Connect4Game implements Game<Connect4Move, Connect4State> {

    private final PlayerId playerRed;
    private final PlayerId playerYellow;

    public Connect4Game(PlayerId playerRed, PlayerId playerYellow) {
        this.playerRed = playerRed;
        this.playerYellow = playerYellow;
    }

    @Override
    public String id() {
        return "connect4";
    }

    @Override
    public String displayName() {
        return "Connect Four";
    }

    @Override
    public Connect4State initialState() {
        return new Connect4State(playerRed, playerYellow);
    }

    @Override
    public List<Connect4Move> legalMoves(Connect4State state, PlayerId player) {
        if (state.isGameOver()) return List.of();
        if (!state.getCurrentPlayer().map(player::equals).orElse(false)) return List.of();

        List<Connect4Move> moves = new ArrayList<>();
        for (int c = 0; c < Connect4State.COLS; c++) {
            if (state.isColumnPlayable(c)) {
                moves.add(new Connect4Move(player, c));
            }
        }
        return moves;
    }

    @Override
    public Connect4State applyMove(Connect4State state, Connect4Move move) {
        int col = move.getColumn();

        PlayerId currentPlayer = state.getCurrentPlayer()
                .orElseThrow(() -> new IllegalStateException("Game is already over"));
        if (!currentPlayer.equals(move.getPlayer())) {
            throw new IllegalArgumentException("Not player %s's turn".formatted(move.getPlayer()));
        }
        if (!state.isColumnPlayable(col)) {
            throw new IllegalArgumentException("Column %d is full".formatted(col));
        }

        Connect4State afterMove = state.withDrop(col, false);
        int disc = state.discFor(move.getPlayer());
        boolean won = afterMove.hasFourInARow(disc);
        boolean full = afterMove.isBoardFull();

        if (won || full) {
            afterMove = state.withDrop(col, true);
        }
        return afterMove;
    }

    @Override
    public Outcome checkOutcome(Connect4State state) {
        if (state.hasFourInARow(Connect4State.RED)) {
            return Outcome.win(state.getPlayerRed(), "Four in a row");
        }
        if (state.hasFourInARow(Connect4State.YELLOW)) {
            return Outcome.win(state.getPlayerYellow(), "Four in a row");
        }
        if (state.isBoardFull()) {
            return Outcome.draw("Board is full");
        }
        return null;
    }
}
