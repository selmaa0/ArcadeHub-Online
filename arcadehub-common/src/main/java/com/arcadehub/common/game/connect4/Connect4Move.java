package com.arcadehub.common.game.connect4;

import com.arcadehub.common.domain.Move;
import com.arcadehub.common.domain.PlayerId;

import java.util.Objects;

/**
 * A move in Connect Four: dropping a disc into a column (0-6).
 */
public final class Connect4Move implements Move {

    private final PlayerId player;
    private final int column;

    public Connect4Move(PlayerId player, int column) {
        if (column < 0 || column > 6) {
            throw new IllegalArgumentException("Column must be 0-6, got " + column);
        }
        this.player = Objects.requireNonNull(player, "player must not be null");
        this.column = column;
    }

    @Override
    public PlayerId getPlayer() {
        return player;
    }

    @Override
    public String getDescription() {
        return "Drop in column " + column;
    }

    public int getColumn() {
        return column;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Connect4Move that = (Connect4Move) o;
        return column == that.column && player.equals(that.player);
    }

    @Override
    public int hashCode() {
        return Objects.hash(player, column);
    }

    @Override
    public String toString() {
        return "Connect4Move{player=%s, column=%d}".formatted(player, column);
    }
}
