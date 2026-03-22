package com.arcadehub.fx;

import com.arcadehub.common.protocol.Message;
import com.arcadehub.common.protocol.server.*;
import com.arcadehub.fx.net.FxServerConnection;
import com.arcadehub.fx.screen.*;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

/**
 * JavaFX client application for ArcadeHub Online.
 */
public class ArcadeHubFx extends Application {

    private Stage primaryStage;
    private FxServerConnection connection;
    private BorderPane root;

    // State
    private String sessionToken;
    private String username;
    private String currentLobbyCode;
    private String currentRole;
    private String currentPlayerId;

    // Screens
    private ConnectScreen connectScreen;
    private LobbyScreen lobbyScreen;
    private GameScreen gameScreen;
    private LeaderboardScreen leaderboardScreen;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        this.connection = new FxServerConnection();
        this.root = new BorderPane();

        connectScreen = new ConnectScreen(this);
        lobbyScreen = new LobbyScreen(this);
        gameScreen = new GameScreen(this);
        leaderboardScreen = new LeaderboardScreen(this);

        connection.addListener(this::onMessage);
        connection.setOnDisconnect(reason -> showConnect("Disconnected: " + reason));

        showConnect(null);

        Scene scene = new Scene(root, 950, 720);
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        stage.setTitle("ArcadeHub Online");
        stage.setScene(scene);
        stage.setOnCloseRequest(e -> {
            connection.disconnect("Window closed");
            System.exit(0);
        });
        stage.show();
    }

    // ---- Navigation ----

    public void showConnect(String errorMsg) {
        connectScreen.reset(errorMsg);
        root.setCenter(connectScreen.getView());
    }

    public void showLobby() {
        lobbyScreen.reset();
        root.setCenter(lobbyScreen.getView());
    }

    public void showGame() {
        gameScreen.reset();
        root.setCenter(gameScreen.getView());
    }

    public void showLeaderboard() {
        root.setCenter(leaderboardScreen.getView());
    }

    // ---- Message Handling ----

    private void onMessage(Message msg) {
        switch (msg) {
            case WelcomeMessage w -> {
                sessionToken = w.getSessionToken();
                showLobby();
            }
            case ErrorMessage e -> {
                // Show error on current screen
                if (lobbyScreen.getView().getScene() != null) lobbyScreen.showError(e.getMessage());
                else if (gameScreen.getView().getScene() != null) gameScreen.showError(e.getMessage());
                else connectScreen.showError(e.getMessage());
            }
            case LobbyCreatedMessage lc -> {
                currentLobbyCode = lc.getCode();
                currentRole = "PLAYER";
                lobbyScreen.onLobbyCreated(lc.getCode());
            }
            case LobbyUpdatedMessage lu -> lobbyScreen.onLobbyUpdated(lu);
            case GameListMessage gl -> lobbyScreen.onGameList(gl);
            case MatchStartedMessage ms -> {
                currentRole = ms.getYourRole();
                currentPlayerId = ms.getYourPlayerId();
                currentLobbyCode = ms.getCode();
                gameScreen.onMatchStarted(ms);
                showGame();
            }
            case StateUpdateMessage su -> gameScreen.onStateUpdate(su);
            case MatchEndedMessage me -> gameScreen.onMatchEnded(me);
            case ChatBroadcastMessage cb -> {
                lobbyScreen.onChat(cb);
                gameScreen.onChat(cb);
            }
            case LeaderboardMessage lb -> leaderboardScreen.onLeaderboard(lb);
            default -> {}
        }
    }

    // ---- Accessors ----

    public FxServerConnection getConnection() { return connection; }
    public String getSessionToken() { return sessionToken; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getCurrentLobbyCode() { return currentLobbyCode; }
    public void setCurrentLobbyCode(String code) { this.currentLobbyCode = code; }
    public String getCurrentRole() { return currentRole; }
    public void setCurrentRole(String role) { this.currentRole = role; }
    public String getCurrentPlayerId() { return currentPlayerId; }
    public Stage getPrimaryStage() { return primaryStage; }

    public static void main(String[] args) {
        launch(args);
    }
}
