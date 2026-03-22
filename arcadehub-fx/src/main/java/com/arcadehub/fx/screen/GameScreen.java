package com.arcadehub.fx.screen;

import com.arcadehub.common.protocol.client.RequestStateMessage;
import com.arcadehub.common.protocol.client.SubmitMoveMessage;
import com.arcadehub.common.protocol.server.*;
import com.arcadehub.fx.ArcadeHubFx;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;

import java.util.List;
import java.util.Map;

/**
 * Game screen: board UI, move log, chat panel, spectator mode.
 */
public class GameScreen {

    private final ArcadeHubFx app;
    private final BorderPane view;
    private final ChatPanel chatPanel;

    private final GridPane boardGrid;
    private final Label turnLabel;
    private final Label roleLabel;
    private final Label errorLabel;
    private final TextArea eventLog;
    private final VBox matchEndBox;
    private final Label matchEndLabel;

    private String currentGameId;
    private List<Map<String, Object>> currentLegalMoves;

    public GameScreen(ArcadeHubFx app) {
        this.app = app;
        this.chatPanel = new ChatPanel(app);

        // --- Top bar ---
        roleLabel = new Label("Role: -");
        roleLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14; -fx-text-fill: #53d8fb;");
        turnLabel = new Label("Waiting...");
        turnLabel.getStyleClass().add("turn-opponent");
        errorLabel = new Label();
        errorLabel.getStyleClass().add("error-label");

        Button backBtn = new Button("Back to Lobby");
        backBtn.getStyleClass().add("btn-secondary");
        backBtn.setOnAction(e -> app.showLobby());

        Region topSpacer = new Region();
        HBox.setHgrow(topSpacer, Priority.ALWAYS);

        HBox topBar = new HBox(15, roleLabel, turnLabel, errorLabel, topSpacer, backBtn);
        topBar.getStyleClass().add("game-topbar");

        // --- Board ---
        boardGrid = new GridPane();
        boardGrid.setAlignment(Pos.CENTER);
        boardGrid.setHgap(4);
        boardGrid.setVgap(4);
        boardGrid.setPadding(new Insets(20));

        // --- Event log ---
        eventLog = new TextArea();
        eventLog.setEditable(false);
        eventLog.setPrefHeight(100);
        eventLog.setWrapText(true);
        eventLog.getStyleClass().add("event-log");

        // --- Match end overlay ---
        matchEndLabel = new Label();
        matchEndLabel.getStyleClass().add("match-end-text");
        matchEndBox = new VBox(10, matchEndLabel);
        matchEndBox.getStyleClass().add("match-end-overlay");
        matchEndBox.setVisible(false);

        StackPane boardStack = new StackPane(boardGrid, matchEndBox);
        boardStack.setAlignment(Pos.CENTER);

        Label logTitle = new Label("Event Log");
        logTitle.getStyleClass().add("section-title");

        VBox centerPanel = new VBox(10, boardStack, logTitle, eventLog);
        centerPanel.setPadding(new Insets(10));
        centerPanel.setStyle("-fx-background-color: #1a1a2e;");

        // --- Layout ---
        view = new BorderPane();
        view.setStyle("-fx-background-color: #1a1a2e;");
        view.setTop(topBar);
        view.setCenter(centerPanel);
        view.setRight(chatPanel.getView());
    }

    public BorderPane getView() { return view; }

    public void reset() {
        boardGrid.getChildren().clear();
        eventLog.clear();
        errorLabel.setText("");
        matchEndBox.setVisible(false);
        chatPanel.clear();
    }

    public void showError(String msg) {
        errorLabel.setText(msg);
    }

    public void onMatchStarted(MatchStartedMessage ms) {
        currentGameId = ms.getGameId();
        roleLabel.setText("Role: " + ms.getYourRole());
        eventLog.appendText("Match started! Game: " + ms.getGameId() + "\n");
        if ("SPECTATOR".equals(ms.getYourRole())) {
            eventLog.appendText("You are spectating.\n");
        }
    }

    @SuppressWarnings("unchecked")
    public void onStateUpdate(StateUpdateMessage su) {
        Map<String, Object> state = su.getState();
        if (state == null) return;

        currentLegalMoves = su.getLegalMovesForYou();
        String whoseTurn = su.getWhoseTurn();

        if (whoseTurn != null) {
            String playerId = app.getCurrentPlayerId();
            if (whoseTurn.equals(playerId)) {
                turnLabel.setText("YOUR TURN");
                turnLabel.getStyleClass().removeAll("turn-your", "turn-opponent");
                turnLabel.getStyleClass().add("turn-your");
            } else {
                turnLabel.setText("Opponent's turn");
                turnLabel.getStyleClass().removeAll("turn-your", "turn-opponent");
                turnLabel.getStyleClass().add("turn-opponent");
            }
        } else {
            turnLabel.setText("Game over");
        }

        errorLabel.setText("");
        renderBoard(state);
    }

    public void onMatchEnded(MatchEndedMessage me) {
        matchEndBox.setVisible(true);
        String text = switch (me.getResult()) {
            case "WIN" -> "Winner: " + me.getWinner();
            case "DRAW" -> "Draw!";
            case "ABORTED" -> "Match aborted";
            default -> me.getResult();
        };
        matchEndLabel.setText(text + "\n" + me.getReason());
        eventLog.appendText("MATCH ENDED: " + text + "\n");
        if (me.getRatingsDelta() != null) {
            eventLog.appendText("Rating changes: " + me.getRatingsDelta() + "\n");
        }
    }

    public void onChat(ChatBroadcastMessage cb) {
        chatPanel.onChat(cb);
    }

    // ---- Board Rendering ----

    @SuppressWarnings("unchecked")
    private void renderBoard(Map<String, Object> state) {
        boardGrid.getChildren().clear();
        Object boardObj = state.get("board");
        if (!(boardObj instanceof List<?> rows)) return;

        boolean isSpectator = "SPECTATOR".equals(app.getCurrentRole());
        int numRows = rows.size();

        // Detect game type by board dimensions
        if (numRows == 3) {
            renderTicTacToeBoard(rows, isSpectator);
        } else if (numRows == 6) {
            renderConnect4Board(rows, isSpectator);
        }
    }

    @SuppressWarnings("unchecked")
    private void renderTicTacToeBoard(List<?> rows, boolean isSpectator) {
        for (int r = 0; r < 3; r++) {
            List<?> row = (List<?>) rows.get(r);
            for (int c = 0; c < 3; c++) {
                int val = ((Number) row.get(c)).intValue();
                Button cell = new Button(switch (val) {
                    case 1 -> "X";
                    case 2 -> "O";
                    default -> "";
                });
                cell.getStyleClass().add("ttt-cell");

                if (val == 0 && !isSpectator && canPlayAt(r, c)) {
                    cell.getStyleClass().add("ttt-cell-empty");
                    final int fr = r, fc = c;
                    cell.setOnAction(e -> submitTicTacToeMove(fr, fc));
                } else if (val == 1) {
                    cell.getStyleClass().add("ttt-cell-x");
                } else if (val == 2) {
                    cell.getStyleClass().add("ttt-cell-o");
                } else {
                    cell.getStyleClass().add("ttt-cell-empty");
                    cell.setDisable(true);
                }

                boardGrid.add(cell, c, r);
            }
        }
    }

    @SuppressWarnings("unchecked")
    private void renderConnect4Board(List<?> rows, boolean isSpectator) {
        // Column buttons at top
        for (int c = 0; c < 7; c++) {
            Button dropBtn = new Button("▼");
            dropBtn.getStyleClass().add("c4-drop-btn");
            final int fc = c;
            if (!isSpectator && canDropInColumn(c)) {
                dropBtn.setOnAction(e -> submitConnect4Move(fc));
            } else {
                dropBtn.setDisable(true);
            }
            boardGrid.add(dropBtn, c, 0);
        }

        // Board cells
        for (int r = 0; r < 6; r++) {
            List<?> row = (List<?>) rows.get(r);
            for (int c = 0; c < 7; c++) {
                int val = ((Number) row.get(c)).intValue();
                StackPane cell = new StackPane();
                cell.setMinSize(50, 50);
                cell.setMaxSize(50, 50);

                Rectangle bg = new Rectangle(48, 48);
                bg.setFill(Color.NAVY);
                bg.setArcWidth(5);
                bg.setArcHeight(5);

                Circle disc = new Circle(20);
                disc.setFill(switch (val) {
                    case 1 -> Color.RED;
                    case 2 -> Color.YELLOW;
                    default -> Color.WHITE;
                });

                cell.getChildren().addAll(bg, disc);
                boardGrid.add(cell, c, r + 1); // +1 for column buttons row
            }
        }
    }

    private boolean canPlayAt(int row, int col) {
        if (currentLegalMoves == null) return false;
        return currentLegalMoves.stream().anyMatch(m ->
                ((Number) m.get("row")).intValue() == row &&
                ((Number) m.get("col")).intValue() == col);
    }

    private boolean canDropInColumn(int col) {
        if (currentLegalMoves == null) return false;
        return currentLegalMoves.stream().anyMatch(m ->
                ((Number) m.get("column")).intValue() == col);
    }

    private void submitTicTacToeMove(int row, int col) {
        app.getConnection().send(new SubmitMoveMessage(
                app.getConnection().nextRequestId(),
                app.getCurrentLobbyCode(),
                Map.of("row", row, "col", col)));
    }

    private void submitConnect4Move(int column) {
        app.getConnection().send(new SubmitMoveMessage(
                app.getConnection().nextRequestId(),
                app.getCurrentLobbyCode(),
                Map.of("column", column)));
    }
}
