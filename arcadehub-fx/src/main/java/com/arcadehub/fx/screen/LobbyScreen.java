package com.arcadehub.fx.screen;

import com.arcadehub.common.protocol.client.*;
import com.arcadehub.common.protocol.server.*;
import com.arcadehub.fx.ArcadeHubFx;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Lobby screen: create/join lobby, select game via clickable cards, start match, chat.
 */
public class LobbyScreen {

    private final ArcadeHubFx app;
    private final BorderPane view;
    private final ChatPanel chatPanel;

    private final Label lobbyCodeLabel;
    private final Label playersLabel;
    private final Label spectatorsLabel;
    private final Label gameLabel;
    private final Label statusLabel;
    private final Label errorLabel;
    private final Label needPlayersLabel;
    private final HBox gameCardsBox;
    private final Button startBtn;

    private String selectedGameId;
    private final List<VBox> gameCards = new ArrayList<>();

    public LobbyScreen(ArcadeHubFx app) {
        this.app = app;
        this.chatPanel = new ChatPanel(app);

        // ===== TOP BAR =====
        Label title = new Label("ArcadeHub Lobby");
        title.getStyleClass().add("lobby-title");

        Button leaderboardBtn = new Button("Leaderboard");
        leaderboardBtn.getStyleClass().add("btn-secondary");
        leaderboardBtn.setOnAction(e -> app.showLeaderboard());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox topBar = new HBox(15, title, spacer, leaderboardBtn);
        topBar.getStyleClass().add("lobby-topbar");

        // ===== LOBBY INFO =====
        lobbyCodeLabel = new Label("Create or join a lobby");
        lobbyCodeLabel.getStyleClass().add("lobby-code");

        Button copyCodeBtn = new Button("Copy Code");
        copyCodeBtn.getStyleClass().add("btn-secondary");
        copyCodeBtn.setOnAction(e -> {
            String code = app.getCurrentLobbyCode();
            if (code != null) {
                javafx.scene.input.Clipboard.getSystemClipboard().setContent(
                        java.util.Collections.singletonMap(javafx.scene.input.DataFormat.PLAIN_TEXT, code));
                copyCodeBtn.setText("Copied!");
                new Thread(() -> {
                    try { Thread.sleep(1500); } catch (InterruptedException ignored) {}
                    javafx.application.Platform.runLater(() -> copyCodeBtn.setText("Copy Code"));
                }).start();
            }
        });

        HBox codeRow = new HBox(10, lobbyCodeLabel, copyCodeBtn);
        codeRow.setAlignment(Pos.CENTER_LEFT);

        playersLabel = new Label("Players: —");
        playersLabel.getStyleClass().add("info-text");
        spectatorsLabel = new Label("Spectators: —");
        spectatorsLabel.getStyleClass().add("info-text");
        gameLabel = new Label("Game: not selected");
        gameLabel.getStyleClass().add("info-text");
        statusLabel = new Label("Status: —");
        statusLabel.getStyleClass().add("status-badge");

        needPlayersLabel = new Label();
        needPlayersLabel.getStyleClass().add("error-label");

        errorLabel = new Label();
        errorLabel.getStyleClass().add("error-label");

        VBox infoBox = new VBox(5, codeRow, playersLabel, spectatorsLabel, gameLabel, statusLabel, needPlayersLabel, errorLabel);
        infoBox.getStyleClass().add("lobby-info-box");

        // ===== CREATE / JOIN =====
        Label actionsTitle = new Label("LOBBY");
        actionsTitle.getStyleClass().add("section-title");

        Button createBtn = new Button("+ Create Lobby");
        createBtn.getStyleClass().add("btn-accent");
        createBtn.setOnAction(e -> {
            app.getConnection().send(new CreateLobbyMessage(app.getConnection().nextRequestId()));
        });

        TextField joinCodeField = new TextField();
        joinCodeField.setPromptText("Enter lobby code");
        joinCodeField.getStyleClass().add("dark-field");
        joinCodeField.setMaxWidth(150);

        Button joinPlayerBtn = new Button("Join as Player");
        joinPlayerBtn.getStyleClass().add("btn-secondary");
        joinPlayerBtn.setOnAction(e -> {
            String code = joinCodeField.getText().trim().toUpperCase();
            if (!code.isEmpty()) {
                app.getConnection().send(new JoinLobbyMessage(app.getConnection().nextRequestId(), code, "PLAYER"));
                app.setCurrentLobbyCode(code);
                app.setCurrentRole("PLAYER");
            }
        });

        Button joinSpecBtn = new Button("Spectate");
        joinSpecBtn.getStyleClass().add("btn-secondary");
        joinSpecBtn.setOnAction(e -> {
            String code = joinCodeField.getText().trim().toUpperCase();
            if (!code.isEmpty()) {
                app.getConnection().send(new JoinLobbyMessage(app.getConnection().nextRequestId(), code, "SPECTATOR"));
                app.setCurrentLobbyCode(code);
                app.setCurrentRole("SPECTATOR");
            }
        });

        HBox joinRow = new HBox(8, joinCodeField, joinPlayerBtn, joinSpecBtn);
        joinRow.setAlignment(Pos.CENTER_LEFT);

        // ===== GAME SELECTION (clickable cards) =====
        Label gameTitle = new Label("SELECT GAME");
        gameTitle.getStyleClass().add("section-title");

        gameCardsBox = new HBox(15);
        gameCardsBox.setAlignment(Pos.CENTER_LEFT);
        gameCardsBox.setPadding(new Insets(5, 0, 5, 0));

        // Pre-populate with known games (will be refreshed from server)
        addGameCard("tictactoe", "Tic-Tac-Toe", "X O");
        addGameCard("connect4", "Connect Four", "● ●");

        // ===== START MATCH =====
        startBtn = new Button("Start Match");
        startBtn.getStyleClass().add("btn-start");
        startBtn.setOnAction(e -> {
            String code = app.getCurrentLobbyCode();
            if (code != null) {
                app.getConnection().send(new StartMatchMessage(app.getConnection().nextRequestId(), code));
            }
        });

        // ===== LEFT PANEL ASSEMBLY =====
        VBox leftPanel = new VBox(14,
                infoBox,
                actionsTitle, createBtn, joinRow,
                gameTitle, gameCardsBox,
                startBtn
        );
        leftPanel.setPadding(new Insets(16));
        leftPanel.setStyle("-fx-background-color: #1a1a2e;");

        ScrollPane scrollPane = new ScrollPane(leftPanel);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #1a1a2e; -fx-background-color: #1a1a2e;");

        // ===== LAYOUT =====
        view = new BorderPane();
        view.getStyleClass().add("lobby-root");
        view.setTop(topBar);
        view.setCenter(scrollPane);
        view.setRight(chatPanel.getView());
    }

    private void addGameCard(String gameId, String displayName, String icon) {
        Label iconLabel = new Label(icon);
        iconLabel.getStyleClass().add("game-card-icon");

        Label nameLabel = new Label(displayName);
        nameLabel.getStyleClass().add("game-card-name");

        Label idLabel = new Label(gameId);
        idLabel.getStyleClass().add("game-card-id");

        VBox card = new VBox(8, iconLabel, nameLabel, idLabel);
        card.getStyleClass().add("game-card");
        card.setAlignment(Pos.CENTER);

        card.setOnMouseClicked(e -> selectGame(gameId, card));

        gameCardsBox.getChildren().add(card);
        gameCards.add(card);
    }

    private void selectGame(String gameId, VBox card) {
        // Visual selection
        for (VBox c : gameCards) {
            c.getStyleClass().remove("game-card-selected");
        }
        card.getStyleClass().add("game-card-selected");
        selectedGameId = gameId;

        // Send to server
        String code = app.getCurrentLobbyCode();
        if (code != null) {
            app.getConnection().send(new SelectGameMessage(app.getConnection().nextRequestId(), code, gameId));
        }
    }

    public BorderPane getView() { return view; }

    public void reset() {
        chatPanel.clear();
        errorLabel.setText("");
        needPlayersLabel.setText("");
        selectedGameId = null;
        for (VBox c : gameCards) {
            c.getStyleClass().remove("game-card-selected");
        }
    }

    public void showError(String msg) {
        errorLabel.setText(msg);
    }

    public void onLobbyCreated(String code) {
        lobbyCodeLabel.setText("Lobby: " + code);
        chatPanel.appendSystem("Lobby " + code + " created");
        // Auto-fetch game list
        app.getConnection().send(new ListGamesMessage(app.getConnection().nextRequestId()));
    }

    public void onLobbyUpdated(LobbyUpdatedMessage lu) {
        lobbyCodeLabel.setText("Lobby: " + lu.getCode());
        playersLabel.setText("Players: " + String.join(", ", lu.getPlayers()));
        spectatorsLabel.setText("Spectators: " + lu.getSpectatorsCount());
        String gameName = lu.getSelectedGameId() != null ? lu.getSelectedGameId() : "not selected";
        gameLabel.setText("Game: " + gameName);
        statusLabel.setText("Status: " + lu.getStatus());

        int playerCount = lu.getPlayers().size();
        if (playerCount < 2) {
            needPlayersLabel.setText("Need " + (2 - playerCount) + " more player(s) to start");
        } else {
            needPlayersLabel.setText("Ready to start!");
            needPlayersLabel.setStyle("-fx-text-fill: #00b894; -fx-font-weight: bold;");
        }

        // Auto-highlight selected game card
        if (lu.getSelectedGameId() != null) {
            for (VBox c : gameCards) {
                Label idLabel = (Label) c.getChildren().get(2);
                if (idLabel.getText().equals(lu.getSelectedGameId())) {
                    c.getStyleClass().remove("game-card-selected");
                    c.getStyleClass().add("game-card-selected");
                } else {
                    c.getStyleClass().remove("game-card-selected");
                }
            }
        }
    }

    public void onGameList(GameListMessage gl) {
        gameCardsBox.getChildren().clear();
        gameCards.clear();
        for (var g : gl.getGames()) {
            String icon = switch (g.getId()) {
                case "tictactoe" -> "X O";
                case "connect4" -> "● ●";
                default -> "?";
            };
            addGameCard(g.getId(), g.getDisplayName(), icon);
        }
        // Re-highlight if already selected
        if (selectedGameId != null) {
            for (VBox c : gameCards) {
                Label idLabel = (Label) c.getChildren().get(2);
                if (idLabel.getText().equals(selectedGameId)) {
                    c.getStyleClass().add("game-card-selected");
                }
            }
        }
    }

    public void onChat(ChatBroadcastMessage cb) {
        chatPanel.onChat(cb);
    }
}
