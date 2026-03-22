package com.arcadehub.common.game.connect4;

import com.arcadehub.common.domain.GameState;
import com.arcadehub.common.domain.PlayerId;

import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;

/**
 * Immutable state of a Connect Four game.
 * Standard board: 6 rows x 7 columns. Discs drop to the lowest available row.
 */
public final class Connect4State implements GameState {

    public static final int ROWS = 6;
    public static final int COLS = 7;
    public static final int EMPTY = 0;
    public static final int RED = 1;
    public static final int YELLOW = 2;
    public static final int WIN_LENGTH = 4;

    private final int[][] board; // [row][col], row 0 = top
    private final PlayerId playerRed;
    private final PlayerId playerYellow;
    private final int currentDisc; // RED or YELLOW
    private final int moveCount;
    private final boolean gameOver;

    /**
     * Creates the initial state for a new game. Red goes first.
     */
    public Connect4State(PlayerId playerRed, PlayerId playerYellow) {
        this.board = new int[ROWS][COLS];
        this.playerRed = Objects.requireNonNull(playerRed);
        this.playerYellow = Objects.requireNonNull(playerYellow);
        this.currentDisc = RED;
        this.moveCount = 0;
        this.gameOver = false;
    }

    private Connect4State(int[][] board, PlayerId playerRed, PlayerId playerYellow,
                          int currentDisc, int moveCount, boolean gameOver) {
        this.board = board;
        this.playerRed = playerRed;
        this.playerYellow = playerYellow;
        this.currentDisc = currentDisc;
        this.moveCount = moveCount;
        this.gameOver = gameOver;
    }

    /**
     * Returns new state with a disc dropped in the given column.
     * Does NOT validate — use only after validation.
     */
    public Connect4State withDrop(int col, boolean gameOverAfter) {
        int[][] newBoard = copyBoard();
        int row = lowestEmptyRow(col);
        newBoard[row][col] = currentDisc;
        int nextDisc = (currentDisc == RED) ? YELLOW : RED;
        return new Connect4State(newBoard, playerRed, playerYellow, nextDisc, moveCount + 1, gameOverAfter);
    }

    /**
     * Returns the lowest empty row in a column, or -1 if full.
     */
    public int lowestEmptyRow(int col) {
        for (int r = ROWS - 1; r >= 0; r--) {
            if (board[r][col] == EMPTY) return r;
        }
        return -1;
    }

    /**
     * Checks if a column can accept a disc.
     */
    public boolean isColumnPlayable(int col) {
        return board[0][col] == EMPTY;
    }

    public int getCell(int row, int col) {
        return board[row][col];
    }

    public int getCurrentDisc() {
        return currentDisc;
    }

    public int discFor(PlayerId player) {
        if (player.equals(playerRed)) return RED;
        if (player.equals(playerYellow)) return YELLOW;
        throw new IllegalArgumentException("Unknown player: " + player);
    }

    public PlayerId playerFor(int disc) {
        return switch (disc) {
            case RED -> playerRed;
            case YELLOW -> playerYellow;
            default -> throw new IllegalArgumentException("Invalid disc: " + disc);
        };
    }

    public PlayerId getPlayerRed() { return playerRed; }
    public PlayerId getPlayerYellow() { return playerYellow; }

    public int[][] getBoard() { return copyBoard(); }

    @Override
    public Optional<PlayerId> getCurrentPlayer() {
        if (gameOver) return Optional.empty();
        return Optional.of(currentDisc == RED ? playerRed : playerYellow);
    }

    @Override
    public int getMoveCount() { return moveCount; }

    @Override
    public boolean isGameOver() { return gameOver; }

    /**
     * Checks if the given disc has four in a row (horizontal, vertical, or diagonal).
     */
    public boolean hasFourInARow(int disc) {
        // Horizontal
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c <= COLS - WIN_LENGTH; c++) {
                if (board[r][c] == disc && board[r][c + 1] == disc
                        && board[r][c + 2] == disc && board[r][c + 3] == disc) {
                    return true;
                }
            }
        }
        // Vertical
        for (int r = 0; r <= ROWS - WIN_LENGTH; r++) {
            for (int c = 0; c < COLS; c++) {
                if (board[r][c] == disc && board[r + 1][c] == disc
                        && board[r + 2][c] == disc && board[r + 3][c] == disc) {
                    return true;
                }
            }
        }
        // Diagonal (down-right)
        for (int r = 0; r <= ROWS - WIN_LENGTH; r++) {
            for (int c = 0; c <= COLS - WIN_LENGTH; c++) {
                if (board[r][c] == disc && board[r + 1][c + 1] == disc
                        && board[r + 2][c + 2] == disc && board[r + 3][c + 3] == disc) {
                    return true;
                }
            }
        }
        // Diagonal (down-left)
        for (int r = 0; r <= ROWS - WIN_LENGTH; r++) {
            for (int c = WIN_LENGTH - 1; c < COLS; c++) {
                if (board[r][c] == disc && board[r + 1][c - 1] == disc
                        && board[r + 2][c - 2] == disc && board[r + 3][c - 3] == disc) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Checks if the board is completely full.
     */
    public boolean isBoardFull() {
        for (int c = 0; c < COLS; c++) {
            if (board[0][c] == EMPTY) return false;
        }
        return true;
    }

    /**
     * Returns a text representation of the board.
     */
    public String toDisplayString() {
        StringBuilder sb = new StringBuilder();
        // Column numbers
        for (int c = 0; c < COLS; c++) {
            if (c > 0) sb.append(' ');
            sb.append(c);
        }
        sb.append('\n');
        // Board
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (c > 0) sb.append(' ');
                sb.append(switch (board[r][c]) {
                    case RED -> "R";
                    case YELLOW -> "Y";
                    default -> ".";
                });
            }
            sb.append('\n');
        }
        return sb.toString();
    }

    private int[][] copyBoard() {
        int[][] copy = new int[ROWS][COLS];
        for (int r = 0; r < ROWS; r++) {
            copy[r] = Arrays.copyOf(board[r], COLS);
        }
        return copy;
    }

    @Override
    public String toString() {
        return "Connect4State{moveCount=%d, currentDisc=%s, gameOver=%b}"
                .formatted(moveCount, currentDisc == RED ? "RED" : "YELLOW", gameOver);
    }
}
