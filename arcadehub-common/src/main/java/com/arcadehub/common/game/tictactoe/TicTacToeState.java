package com.arcadehub.common.game.tictactoe;

import com.arcadehub.common.domain.GameState;
import com.arcadehub.common.domain.PlayerId;

import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;

/**
 * Immutable state of a Tic-Tac-Toe game.
 * The board is a 3x3 grid where each cell is null (empty), playerX, or playerO.
 */
public final class TicTacToeState implements GameState {

    /** Cell value constants for internal representation. */
    public static final int EMPTY = 0;
    public static final int X = 1;
    public static final int O = 2;

    private final int[][] board; // [row][col], values: EMPTY, X, O
    private final PlayerId playerX;
    private final PlayerId playerO;
    private final int currentMark; // X or O — who plays next
    private final int moveCount;
    private final boolean gameOver;

    /**
     * Creates the initial state for a new game.
     */
    public TicTacToeState(PlayerId playerX, PlayerId playerO) {
        this.board = new int[3][3]; // all EMPTY
        this.playerX = Objects.requireNonNull(playerX);
        this.playerO = Objects.requireNonNull(playerO);
        this.currentMark = X; // X always goes first
        this.moveCount = 0;
        this.gameOver = false;
    }

    /**
     * Internal constructor for producing new states after a move.
     */
    private TicTacToeState(int[][] board, PlayerId playerX, PlayerId playerO,
                           int currentMark, int moveCount, boolean gameOver) {
        this.board = board;
        this.playerX = playerX;
        this.playerO = playerO;
        this.currentMark = currentMark;
        this.moveCount = moveCount;
        this.gameOver = gameOver;
    }

    /**
     * Returns a new state with the given move applied.
     * Does NOT validate the move — call from Game.applyMove only after validation.
     */
    public TicTacToeState withMove(int row, int col, boolean gameOverAfter) {
        int[][] newBoard = copyBoard();
        newBoard[row][col] = currentMark;
        int nextMark = (currentMark == X) ? O : X;
        return new TicTacToeState(newBoard, playerX, playerO, nextMark, moveCount + 1, gameOverAfter);
    }

    /**
     * Returns cell value at (row, col).
     * @return EMPTY, X, or O
     */
    public int getCell(int row, int col) {
        return board[row][col];
    }

    /**
     * Returns the mark (X or O) for the given player.
     */
    public int markFor(PlayerId player) {
        if (player.equals(playerX)) return X;
        if (player.equals(playerO)) return O;
        throw new IllegalArgumentException("Unknown player: " + player);
    }

    /**
     * Returns the PlayerId for the given mark.
     */
    public PlayerId playerFor(int mark) {
        return switch (mark) {
            case X -> playerX;
            case O -> playerO;
            default -> throw new IllegalArgumentException("Invalid mark: " + mark);
        };
    }

    public PlayerId getPlayerX() {
        return playerX;
    }

    public PlayerId getPlayerO() {
        return playerO;
    }

    public int getCurrentMark() {
        return currentMark;
    }

    /**
     * Returns the 3x3 board as a defensive copy.
     */
    public int[][] getBoard() {
        return copyBoard();
    }

    @Override
    public Optional<PlayerId> getCurrentPlayer() {
        if (gameOver) return Optional.empty();
        return Optional.of(currentMark == X ? playerX : playerO);
    }

    @Override
    public int getMoveCount() {
        return moveCount;
    }

    @Override
    public boolean isGameOver() {
        return gameOver;
    }

    /**
     * Checks if a given mark has three in a row.
     */
    public boolean hasThreeInARow(int mark) {
        // Rows
        for (int r = 0; r < 3; r++) {
            if (board[r][0] == mark && board[r][1] == mark && board[r][2] == mark) return true;
        }
        // Columns
        for (int c = 0; c < 3; c++) {
            if (board[0][c] == mark && board[1][c] == mark && board[2][c] == mark) return true;
        }
        // Diagonals
        if (board[0][0] == mark && board[1][1] == mark && board[2][2] == mark) return true;
        if (board[0][2] == mark && board[1][1] == mark && board[2][0] == mark) return true;
        return false;
    }

    /**
     * Checks if the board is completely full.
     */
    public boolean isBoardFull() {
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if (board[r][c] == EMPTY) return false;
            }
        }
        return true;
    }

    private int[][] copyBoard() {
        int[][] copy = new int[3][3];
        for (int r = 0; r < 3; r++) {
            copy[r] = Arrays.copyOf(board[r], 3);
        }
        return copy;
    }

    /**
     * Returns a text representation of the board.
     */
    public String toDisplayString() {
        StringBuilder sb = new StringBuilder();
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if (c > 0) sb.append(" | ");
                sb.append(switch (board[r][c]) {
                    case X -> "X";
                    case O -> "O";
                    default -> ".";
                });
            }
            sb.append('\n');
            if (r < 2) sb.append("---------\n");
        }
        return sb.toString();
    }

    @Override
    public String toString() {
        return "TicTacToeState{moveCount=%d, currentMark=%s, gameOver=%b}"
                .formatted(moveCount, currentMark == X ? "X" : "O", gameOver);
    }
}
