package com.arcadehub.common.game.tictactoe;

import com.arcadehub.common.domain.Game;
import com.arcadehub.common.domain.Outcome;
import com.arcadehub.common.domain.PlayerId;

import java.util.ArrayList;
import java.util.List;

/**
 * Tic-Tac-Toe game implementation.
 * Two-player game on a 3x3 grid. X always goes first.
 * Win by getting three marks in a row, column, or diagonal.
 */
public final class TicTacToeGame implements Game<TicTacToeMove, TicTacToeState> {

    private final PlayerId playerX;
    private final PlayerId playerO;

    public TicTacToeGame(PlayerId playerX, PlayerId playerO) {
        this.playerX = playerX;
        this.playerO = playerO;
    }

    @Override
    public String id() {
        return "tictactoe";
    }

    @Override
    public String displayName() {
        return "Tic-Tac-Toe";
    }

    @Override
    public TicTacToeState initialState() {
        return new TicTacToeState(playerX, playerO);
    }

    @Override
    public List<TicTacToeMove> legalMoves(TicTacToeState state, PlayerId player) {
        if (state.isGameOver()) {
            return List.of();
        }
        // Only the current player can move
        if (!state.getCurrentPlayer().map(player::equals).orElse(false)) {
            return List.of();
        }
        List<TicTacToeMove> moves = new ArrayList<>();
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if (state.getCell(r, c) == TicTacToeState.EMPTY) {
                    moves.add(new TicTacToeMove(player, r, c));
                }
            }
        }
        return moves;
    }

    @Override
    public TicTacToeState applyMove(TicTacToeState state, TicTacToeMove move) {
        int row = move.getRow();
        int col = move.getCol();

        // Validate: cell must be empty
        if (state.getCell(row, col) != TicTacToeState.EMPTY) {
            throw new IllegalArgumentException("Cell (%d, %d) is already occupied".formatted(row, col));
        }

        // Validate: must be current player's turn
        PlayerId currentPlayer = state.getCurrentPlayer()
                .orElseThrow(() -> new IllegalStateException("Game is already over"));
        if (!currentPlayer.equals(move.getPlayer())) {
            throw new IllegalArgumentException("Not player %s's turn".formatted(move.getPlayer()));
        }

        // Apply the move and check if the game ends
        TicTacToeState afterMove = state.withMove(row, col, false);
        int mark = state.markFor(move.getPlayer());
        boolean won = afterMove.hasThreeInARow(mark);
        boolean full = afterMove.isBoardFull();

        if (won || full) {
            // Re-create with gameOver = true
            afterMove = state.withMove(row, col, true);
        }

        return afterMove;
    }

    @Override
    public Outcome checkOutcome(TicTacToeState state) {
        // Check X win
        if (state.hasThreeInARow(TicTacToeState.X)) {
            return Outcome.win(state.getPlayerX(), "Three in a row");
        }
        // Check O win
        if (state.hasThreeInARow(TicTacToeState.O)) {
            return Outcome.win(state.getPlayerO(), "Three in a row");
        }
        // Check draw
        if (state.isBoardFull()) {
            return Outcome.draw("Board is full");
        }
        // Game still in progress
        return null;
    }
}
