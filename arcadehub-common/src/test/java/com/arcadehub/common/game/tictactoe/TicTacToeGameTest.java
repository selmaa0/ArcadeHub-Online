package com.arcadehub.common.game.tictactoe;

import com.arcadehub.common.domain.Outcome;
import com.arcadehub.common.domain.PlayerId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TicTacToeGameTest {

    private static final PlayerId PLAYER_X = PlayerId.of("player-x");
    private static final PlayerId PLAYER_O = PlayerId.of("player-o");

    private TicTacToeGame game;
    private TicTacToeState state;

    @BeforeEach
    void setUp() {
        game = new TicTacToeGame(PLAYER_X, PLAYER_O);
        state = game.initialState();
    }

    @Nested
    @DisplayName("Initial State")
    class InitialState {

        @Test
        @DisplayName("Board starts empty")
        void boardStartsEmpty() {
            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 3; c++) {
                    assertEquals(TicTacToeState.EMPTY, state.getCell(r, c),
                            "Cell (%d,%d) should be empty".formatted(r, c));
                }
            }
        }

        @Test
        @DisplayName("X goes first")
        void xGoesFirst() {
            assertTrue(state.getCurrentPlayer().isPresent());
            assertEquals(PLAYER_X, state.getCurrentPlayer().get());
        }

        @Test
        @DisplayName("Move count starts at zero")
        void moveCountStartsAtZero() {
            assertEquals(0, state.getMoveCount());
        }

        @Test
        @DisplayName("Game is not over initially")
        void gameNotOverInitially() {
            assertFalse(state.isGameOver());
            assertNull(game.checkOutcome(state));
        }

        @Test
        @DisplayName("X has 9 legal moves on empty board")
        void xHas9LegalMoves() {
            List<TicTacToeMove> moves = game.legalMoves(state, PLAYER_X);
            assertEquals(9, moves.size());
        }

        @Test
        @DisplayName("O has no legal moves when it is X's turn")
        void oHasNoMovesOnXTurn() {
            List<TicTacToeMove> moves = game.legalMoves(state, PLAYER_O);
            assertTrue(moves.isEmpty());
        }
    }

    @Nested
    @DisplayName("Game Metadata")
    class GameMetadata {

        @Test
        @DisplayName("Game id is 'tictactoe'")
        void gameId() {
            assertEquals("tictactoe", game.id());
        }

        @Test
        @DisplayName("Display name is 'Tic-Tac-Toe'")
        void displayName() {
            assertEquals("Tic-Tac-Toe", game.displayName());
        }
    }

    @Nested
    @DisplayName("Move Application")
    class MoveApplication {

        @Test
        @DisplayName("Applying a move places mark and increments count")
        void applyMovePlacesMark() {
            TicTacToeMove move = new TicTacToeMove(PLAYER_X, 0, 0);
            TicTacToeState after = game.applyMove(state, move);

            assertEquals(TicTacToeState.X, after.getCell(0, 0));
            assertEquals(1, after.getMoveCount());
        }

        @Test
        @DisplayName("Turn alternates after each move")
        void turnAlternates() {
            TicTacToeState s1 = game.applyMove(state, new TicTacToeMove(PLAYER_X, 0, 0));
            assertEquals(PLAYER_O, s1.getCurrentPlayer().orElse(null));

            TicTacToeState s2 = game.applyMove(s1, new TicTacToeMove(PLAYER_O, 1, 1));
            assertEquals(PLAYER_X, s2.getCurrentPlayer().orElse(null));
        }

        @Test
        @DisplayName("Cannot place on occupied cell")
        void cannotPlaceOnOccupiedCell() {
            TicTacToeState s1 = game.applyMove(state, new TicTacToeMove(PLAYER_X, 0, 0));
            assertThrows(IllegalArgumentException.class, () ->
                    game.applyMove(s1, new TicTacToeMove(PLAYER_O, 0, 0)));
        }

        @Test
        @DisplayName("Cannot move out of turn")
        void cannotMoveOutOfTurn() {
            assertThrows(IllegalArgumentException.class, () ->
                    game.applyMove(state, new TicTacToeMove(PLAYER_O, 0, 0)));
        }

        @Test
        @DisplayName("Legal moves decrease after each move")
        void legalMovesDecrease() {
            TicTacToeState s1 = game.applyMove(state, new TicTacToeMove(PLAYER_X, 0, 0));
            List<TicTacToeMove> moves = game.legalMoves(s1, PLAYER_O);
            assertEquals(8, moves.size());
        }

        @Test
        @DisplayName("Placed mark is not in legal moves")
        void placedMarkNotInLegalMoves() {
            TicTacToeState s1 = game.applyMove(state, new TicTacToeMove(PLAYER_X, 1, 1));
            List<TicTacToeMove> moves = game.legalMoves(s1, PLAYER_O);
            boolean containsCenter = moves.stream()
                    .anyMatch(m -> m.getRow() == 1 && m.getCol() == 1);
            assertFalse(containsCenter);
        }
    }

    @Nested
    @DisplayName("Win Detection")
    class WinDetection {

        @Test
        @DisplayName("X wins with top row")
        void xWinsTopRow() {
            // X: (0,0), (0,1), (0,2)  O: (1,0), (1,1)
            TicTacToeState s = state;
            s = game.applyMove(s, new TicTacToeMove(PLAYER_X, 0, 0));
            s = game.applyMove(s, new TicTacToeMove(PLAYER_O, 1, 0));
            s = game.applyMove(s, new TicTacToeMove(PLAYER_X, 0, 1));
            s = game.applyMove(s, new TicTacToeMove(PLAYER_O, 1, 1));
            s = game.applyMove(s, new TicTacToeMove(PLAYER_X, 0, 2));

            assertTrue(s.isGameOver());
            Outcome outcome = game.checkOutcome(s);
            assertNotNull(outcome);
            assertTrue(outcome.isWinFor(PLAYER_X));
            assertEquals("Three in a row", outcome.getReason());
        }

        @Test
        @DisplayName("O wins with middle column")
        void oWinsMiddleColumn() {
            // X: (0,0), (2,0), (2,2)  O: (0,1), (1,1), (2,1)
            TicTacToeState s = state;
            s = game.applyMove(s, new TicTacToeMove(PLAYER_X, 0, 0));
            s = game.applyMove(s, new TicTacToeMove(PLAYER_O, 0, 1));
            s = game.applyMove(s, new TicTacToeMove(PLAYER_X, 2, 0));
            s = game.applyMove(s, new TicTacToeMove(PLAYER_O, 1, 1));
            s = game.applyMove(s, new TicTacToeMove(PLAYER_X, 2, 2));
            s = game.applyMove(s, new TicTacToeMove(PLAYER_O, 2, 1));

            assertTrue(s.isGameOver());
            Outcome outcome = game.checkOutcome(s);
            assertNotNull(outcome);
            assertTrue(outcome.isWinFor(PLAYER_O));
        }

        @Test
        @DisplayName("X wins with main diagonal")
        void xWinsMainDiagonal() {
            // X: (0,0), (1,1), (2,2)  O: (0,1), (0,2)
            TicTacToeState s = state;
            s = game.applyMove(s, new TicTacToeMove(PLAYER_X, 0, 0));
            s = game.applyMove(s, new TicTacToeMove(PLAYER_O, 0, 1));
            s = game.applyMove(s, new TicTacToeMove(PLAYER_X, 1, 1));
            s = game.applyMove(s, new TicTacToeMove(PLAYER_O, 0, 2));
            s = game.applyMove(s, new TicTacToeMove(PLAYER_X, 2, 2));

            assertTrue(s.isGameOver());
            Outcome outcome = game.checkOutcome(s);
            assertNotNull(outcome);
            assertTrue(outcome.isWinFor(PLAYER_X));
        }

        @Test
        @DisplayName("O wins with anti-diagonal")
        void oWinsAntiDiagonal() {
            // X: (0,0), (1,0), (2,1)  O: (0,2), (1,1), (2,0)
            TicTacToeState s = state;
            s = game.applyMove(s, new TicTacToeMove(PLAYER_X, 0, 0));
            s = game.applyMove(s, new TicTacToeMove(PLAYER_O, 0, 2));
            s = game.applyMove(s, new TicTacToeMove(PLAYER_X, 1, 0));
            s = game.applyMove(s, new TicTacToeMove(PLAYER_O, 1, 1));
            s = game.applyMove(s, new TicTacToeMove(PLAYER_X, 2, 1));
            s = game.applyMove(s, new TicTacToeMove(PLAYER_O, 2, 0));

            assertTrue(s.isGameOver());
            Outcome outcome = game.checkOutcome(s);
            assertNotNull(outcome);
            assertTrue(outcome.isWinFor(PLAYER_O));
        }

        @Test
        @DisplayName("X wins with bottom row")
        void xWinsBottomRow() {
            TicTacToeState s = state;
            s = game.applyMove(s, new TicTacToeMove(PLAYER_X, 2, 0));
            s = game.applyMove(s, new TicTacToeMove(PLAYER_O, 0, 0));
            s = game.applyMove(s, new TicTacToeMove(PLAYER_X, 2, 1));
            s = game.applyMove(s, new TicTacToeMove(PLAYER_O, 0, 1));
            s = game.applyMove(s, new TicTacToeMove(PLAYER_X, 2, 2));

            assertTrue(s.isGameOver());
            assertTrue(game.checkOutcome(s).isWinFor(PLAYER_X));
        }

        @Test
        @DisplayName("X wins with left column")
        void xWinsLeftColumn() {
            TicTacToeState s = state;
            s = game.applyMove(s, new TicTacToeMove(PLAYER_X, 0, 0));
            s = game.applyMove(s, new TicTacToeMove(PLAYER_O, 0, 1));
            s = game.applyMove(s, new TicTacToeMove(PLAYER_X, 1, 0));
            s = game.applyMove(s, new TicTacToeMove(PLAYER_O, 1, 1));
            s = game.applyMove(s, new TicTacToeMove(PLAYER_X, 2, 0));

            assertTrue(s.isGameOver());
            assertTrue(game.checkOutcome(s).isWinFor(PLAYER_X));
        }

        @Test
        @DisplayName("Loser detected correctly")
        void loserDetectedCorrectly() {
            // X wins
            TicTacToeState s = state;
            s = game.applyMove(s, new TicTacToeMove(PLAYER_X, 0, 0));
            s = game.applyMove(s, new TicTacToeMove(PLAYER_O, 1, 0));
            s = game.applyMove(s, new TicTacToeMove(PLAYER_X, 0, 1));
            s = game.applyMove(s, new TicTacToeMove(PLAYER_O, 1, 1));
            s = game.applyMove(s, new TicTacToeMove(PLAYER_X, 0, 2));

            Outcome outcome = game.checkOutcome(s);
            assertTrue(outcome.isLossFor(PLAYER_O));
            assertFalse(outcome.isLossFor(PLAYER_X));
        }
    }

    @Nested
    @DisplayName("Draw Detection")
    class DrawDetection {

        @Test
        @DisplayName("Full board with no winner is a draw")
        void fullBoardDraw() {
            // Classic draw:
            // X O X
            // X X O
            // O X O
            TicTacToeState s = state;
            s = game.applyMove(s, new TicTacToeMove(PLAYER_X, 0, 0)); // X
            s = game.applyMove(s, new TicTacToeMove(PLAYER_O, 0, 1)); // O
            s = game.applyMove(s, new TicTacToeMove(PLAYER_X, 0, 2)); // X
            s = game.applyMove(s, new TicTacToeMove(PLAYER_O, 1, 2)); // O
            s = game.applyMove(s, new TicTacToeMove(PLAYER_X, 1, 0)); // X
            s = game.applyMove(s, new TicTacToeMove(PLAYER_O, 2, 0)); // O
            s = game.applyMove(s, new TicTacToeMove(PLAYER_X, 1, 1)); // X
            s = game.applyMove(s, new TicTacToeMove(PLAYER_O, 2, 2)); // O
            s = game.applyMove(s, new TicTacToeMove(PLAYER_X, 2, 1)); // X

            assertTrue(s.isGameOver());
            assertEquals(9, s.getMoveCount());
            Outcome outcome = game.checkOutcome(s);
            assertNotNull(outcome);
            assertTrue(outcome.isDraw());
            assertEquals("Board is full", outcome.getReason());
        }

        @Test
        @DisplayName("No legal moves after draw")
        void noLegalMovesAfterDraw() {
            TicTacToeState s = state;
            s = game.applyMove(s, new TicTacToeMove(PLAYER_X, 0, 0));
            s = game.applyMove(s, new TicTacToeMove(PLAYER_O, 0, 1));
            s = game.applyMove(s, new TicTacToeMove(PLAYER_X, 0, 2));
            s = game.applyMove(s, new TicTacToeMove(PLAYER_O, 1, 2));
            s = game.applyMove(s, new TicTacToeMove(PLAYER_X, 1, 0));
            s = game.applyMove(s, new TicTacToeMove(PLAYER_O, 2, 0));
            s = game.applyMove(s, new TicTacToeMove(PLAYER_X, 1, 1));
            s = game.applyMove(s, new TicTacToeMove(PLAYER_O, 2, 2));
            s = game.applyMove(s, new TicTacToeMove(PLAYER_X, 2, 1));

            assertTrue(game.legalMoves(s, PLAYER_X).isEmpty());
            assertTrue(game.legalMoves(s, PLAYER_O).isEmpty());
        }
    }

    @Nested
    @DisplayName("Game Over Behavior")
    class GameOverBehavior {

        @Test
        @DisplayName("No moves after game ends with a win")
        void noMovesAfterWin() {
            TicTacToeState s = state;
            s = game.applyMove(s, new TicTacToeMove(PLAYER_X, 0, 0));
            s = game.applyMove(s, new TicTacToeMove(PLAYER_O, 1, 0));
            s = game.applyMove(s, new TicTacToeMove(PLAYER_X, 0, 1));
            s = game.applyMove(s, new TicTacToeMove(PLAYER_O, 1, 1));
            s = game.applyMove(s, new TicTacToeMove(PLAYER_X, 0, 2)); // X wins

            assertTrue(s.isGameOver());
            assertTrue(game.legalMoves(s, PLAYER_X).isEmpty());
            assertTrue(game.legalMoves(s, PLAYER_O).isEmpty());
        }

        @Test
        @DisplayName("Cannot apply move after game is over")
        void cannotMoveAfterGameOver() {
            TicTacToeState s = state;
            s = game.applyMove(s, new TicTacToeMove(PLAYER_X, 0, 0));
            s = game.applyMove(s, new TicTacToeMove(PLAYER_O, 1, 0));
            s = game.applyMove(s, new TicTacToeMove(PLAYER_X, 0, 1));
            s = game.applyMove(s, new TicTacToeMove(PLAYER_O, 1, 1));
            s = game.applyMove(s, new TicTacToeMove(PLAYER_X, 0, 2)); // X wins

            TicTacToeState finalState = s;
            assertThrows(IllegalStateException.class, () ->
                    game.applyMove(finalState, new TicTacToeMove(PLAYER_O, 2, 0)));
        }

        @Test
        @DisplayName("getCurrentPlayer is empty after game over")
        void noCurrentPlayerAfterGameOver() {
            TicTacToeState s = state;
            s = game.applyMove(s, new TicTacToeMove(PLAYER_X, 0, 0));
            s = game.applyMove(s, new TicTacToeMove(PLAYER_O, 1, 0));
            s = game.applyMove(s, new TicTacToeMove(PLAYER_X, 0, 1));
            s = game.applyMove(s, new TicTacToeMove(PLAYER_O, 1, 1));
            s = game.applyMove(s, new TicTacToeMove(PLAYER_X, 0, 2));

            assertTrue(s.getCurrentPlayer().isEmpty());
        }
    }

    @Nested
    @DisplayName("Move Validation")
    class MoveValidation {

        @Test
        @DisplayName("TicTacToeMove rejects invalid coordinates")
        void rejectsInvalidCoordinates() {
            assertThrows(IllegalArgumentException.class, () -> new TicTacToeMove(PLAYER_X, -1, 0));
            assertThrows(IllegalArgumentException.class, () -> new TicTacToeMove(PLAYER_X, 0, 3));
            assertThrows(IllegalArgumentException.class, () -> new TicTacToeMove(PLAYER_X, 3, 0));
            assertThrows(IllegalArgumentException.class, () -> new TicTacToeMove(PLAYER_X, 0, -1));
        }

        @Test
        @DisplayName("TicTacToeMove rejects null player")
        void rejectsNullPlayer() {
            assertThrows(NullPointerException.class, () -> new TicTacToeMove(null, 0, 0));
        }

        @Test
        @DisplayName("TicTacToeMove equality")
        void moveEquality() {
            TicTacToeMove m1 = new TicTacToeMove(PLAYER_X, 1, 2);
            TicTacToeMove m2 = new TicTacToeMove(PLAYER_X, 1, 2);
            TicTacToeMove m3 = new TicTacToeMove(PLAYER_X, 0, 0);

            assertEquals(m1, m2);
            assertNotEquals(m1, m3);
            assertEquals(m1.hashCode(), m2.hashCode());
        }

        @Test
        @DisplayName("Move description is human-readable")
        void moveDescription() {
            TicTacToeMove m = new TicTacToeMove(PLAYER_X, 1, 2);
            assertEquals("Place at (1, 2)", m.getDescription());
        }
    }

    @Nested
    @DisplayName("State Display")
    class StateDisplay {

        @Test
        @DisplayName("Display string shows marks correctly")
        void displayStringShowsMarks() {
            TicTacToeState s = state;
            s = game.applyMove(s, new TicTacToeMove(PLAYER_X, 0, 0));
            s = game.applyMove(s, new TicTacToeMove(PLAYER_O, 1, 1));

            String display = s.toDisplayString();
            assertTrue(display.contains("X"));
            assertTrue(display.contains("O"));
            assertTrue(display.contains("."));
        }

        @Test
        @DisplayName("Board is immutable — getBoard returns a copy")
        void boardIsImmutable() {
            int[][] board = state.getBoard();
            board[0][0] = TicTacToeState.X;
            assertEquals(TicTacToeState.EMPTY, state.getCell(0, 0));
        }
    }

    @Nested
    @DisplayName("Edge Cases")
    class EdgeCases {

        @Test
        @DisplayName("Win on last move (move 9) counts as win not draw")
        void winOnLastMove() {
            // Final board:
            // X O O
            // O X X
            // X O X  <- X wins main diagonal on move 9 at (2,2)
            TicTacToeState s = state;
            s = game.applyMove(s, new TicTacToeMove(PLAYER_X, 0, 0)); // X
            s = game.applyMove(s, new TicTacToeMove(PLAYER_O, 0, 1)); // O
            s = game.applyMove(s, new TicTacToeMove(PLAYER_X, 1, 1)); // X
            s = game.applyMove(s, new TicTacToeMove(PLAYER_O, 0, 2)); // O
            s = game.applyMove(s, new TicTacToeMove(PLAYER_X, 1, 2)); // X
            s = game.applyMove(s, new TicTacToeMove(PLAYER_O, 1, 0)); // O
            s = game.applyMove(s, new TicTacToeMove(PLAYER_X, 2, 0)); // X
            s = game.applyMove(s, new TicTacToeMove(PLAYER_O, 2, 1)); // O
            s = game.applyMove(s, new TicTacToeMove(PLAYER_X, 2, 2)); // X wins diagonal

            assertTrue(s.isGameOver());
            assertEquals(9, s.getMoveCount());
            Outcome outcome = game.checkOutcome(s);
            assertNotNull(outcome);
            assertTrue(outcome.isWinFor(PLAYER_X));
            assertFalse(outcome.isDraw());
        }

        @Test
        @DisplayName("Unknown player has no legal moves")
        void unknownPlayerNoMoves() {
            PlayerId stranger = PlayerId.of("stranger");
            assertTrue(game.legalMoves(state, stranger).isEmpty());
        }
    }
}
