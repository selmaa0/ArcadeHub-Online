package com.arcadehub.common.game.tictactoe;

import com.arcadehub.common.domain.Move;
import com.arcadehub.common.domain.PlayerId;

import java.util.Objects;

/**
 * A move in Tic-Tac-Toe: placing a mark at (row, col).
 * Row and col are 0-indexed, ranging from 0 to 2.
 */
public final class TicTacToeMove implements Move {

    private final PlayerId player;
    private final int row;
    private final int col;

    public TicTacToeMove(PlayerId player, int row, int col) {
        if (row < 0 || row > 2 || col < 0 || col > 2) {
            throw new IllegalArgumentException("Row and col must be 0-2, got (%d, %d)".formatted(row, col));
        }
        this.player = Objects.requireNonNull(player, "player must not be null");
        this.row = row;
        this.col = col;
    }

    @Override
    public PlayerId getPlayer() {
        return player;
    }

    @Override
    public String getDescription() {
        return "Place at (%d, %d)".formatted(row, col);
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TicTacToeMove that = (TicTacToeMove) o;
        return row == that.row && col == that.col && player.equals(that.player);
    }

    @Override
    public int hashCode() {
        return Objects.hash(player, row, col);
    }

    @Override
    public String toString() {
        return "TicTacToeMove{player=%s, row=%d, col=%d}".formatted(player, row, col);
    }
}
