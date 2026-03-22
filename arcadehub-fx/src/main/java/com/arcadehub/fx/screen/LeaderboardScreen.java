package com.arcadehub.fx.screen;

import com.arcadehub.common.protocol.client.GetLeaderboardMessage;
import com.arcadehub.common.protocol.server.LeaderboardMessage;
import com.arcadehub.fx.ArcadeHubFx;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

/**
 * Leaderboard screen: view rankings per game.
 */
public class LeaderboardScreen {

    private final ArcadeHubFx app;
    private final VBox view;
    private final ListView<String> listView;
    private final Label titleLabel;

    public LeaderboardScreen(ArcadeHubFx app) {
        this.app = app;

        titleLabel = new Label("Leaderboard");
        titleLabel.setStyle("-fx-font-size: 20; -fx-font-weight: bold;");

        TextField gameIdField = new TextField();
        gameIdField.setPromptText("Game ID (tictactoe / connect4)");
        gameIdField.setMaxWidth(200);

        Button fetchBtn = new Button("Fetch");
        fetchBtn.setOnAction(e -> {
            String gid = gameIdField.getText().trim().toLowerCase();
            if (!gid.isEmpty()) {
                app.getConnection().send(new GetLeaderboardMessage(app.getConnection().nextRequestId(), gid));
            }
        });

        Button backBtn = new Button("Back to Lobby");
        backBtn.setOnAction(e -> app.showLobby());

        HBox controls = new HBox(10, gameIdField, fetchBtn, backBtn);
        controls.setAlignment(Pos.CENTER_LEFT);

        listView = new ListView<>();
        listView.setPlaceholder(new Label("No entries yet. Select a game and click Fetch."));
        VBox.setVgrow(listView, Priority.ALWAYS);

        view = new VBox(10, titleLabel, controls, listView);
        view.setPadding(new Insets(15));
    }

    public VBox getView() { return view; }

    public void onLeaderboard(LeaderboardMessage lb) {
        titleLabel.setText("Leaderboard: " + lb.getGameId());
        listView.getItems().clear();
        for (var e : lb.getEntries()) {
            listView.getItems().add("#%d  %s  —  Rating: %d  (W:%d L:%d D:%d)"
                    .formatted(e.getRank(), e.getUsername(), e.getRating(),
                            e.getWins(), e.getLosses(), e.getDraws()));
        }
        if (lb.getEntries().isEmpty()) {
            listView.getItems().add("(no entries)");
        }
    }
}
