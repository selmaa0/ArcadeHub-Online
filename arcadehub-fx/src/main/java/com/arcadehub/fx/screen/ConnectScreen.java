package com.arcadehub.fx.screen;

import com.arcadehub.common.protocol.client.HelloMessage;
import com.arcadehub.fx.ArcadeHubFx;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

/**
 * Connect screen: host, port, username input.
 */
public class ConnectScreen {

    private final ArcadeHubFx app;
    private final VBox view;
    private final TextField hostField;
    private final TextField portField;
    private final TextField usernameField;
    private final Label statusLabel;
    private final Button connectBtn;

    public ConnectScreen(ArcadeHubFx app) {
        this.app = app;

        Label title = new Label("ArcadeHub Online");
        title.getStyleClass().add("connect-title");

        Label subtitle = new Label("Multi-Game Platform");
        subtitle.getStyleClass().add("connect-subtitle");

        hostField = new TextField("localhost");
        hostField.setPromptText("Server host");
        hostField.getStyleClass().add("connect-field");

        portField = new TextField("7890");
        portField.setPromptText("Server port");
        portField.getStyleClass().add("connect-field");

        usernameField = new TextField();
        usernameField.setPromptText("Choose a username");
        usernameField.getStyleClass().add("connect-field");

        connectBtn = new Button("Connect");
        connectBtn.getStyleClass().add("btn-primary");
        connectBtn.setDefaultButton(true);
        connectBtn.setOnAction(e -> doConnect());

        statusLabel = new Label();
        statusLabel.getStyleClass().add("error-label");

        Region spacer = new Region();
        spacer.setPrefHeight(10);

        view = new VBox(title, subtitle, spacer, hostField, portField, usernameField, connectBtn, statusLabel);
        view.getStyleClass().add("connect-screen");
        view.setAlignment(Pos.CENTER);
    }

    public VBox getView() { return view; }

    public void reset(String error) {
        usernameField.clear();
        statusLabel.setText(error != null ? error : "");
        connectBtn.setDisable(false);
    }

    public void showError(String msg) {
        statusLabel.setText(msg);
        connectBtn.setDisable(false);
    }

    private void doConnect() {
        String host = hostField.getText().trim();
        int port;
        try {
            port = Integer.parseInt(portField.getText().trim());
        } catch (NumberFormatException ex) {
            statusLabel.setText("Invalid port number");
            return;
        }
        String username = usernameField.getText().trim();
        if (username.isEmpty()) {
            statusLabel.setText("Username is required");
            return;
        }

        connectBtn.setDisable(true);
        statusLabel.setText("Connecting...");

        new Thread(() -> {
            try {
                app.getConnection().connect(host, port);
                app.setUsername(username);
                app.getConnection().send(new HelloMessage(app.getConnection().nextRequestId(), username));
            } catch (Exception ex) {
                javafx.application.Platform.runLater(() -> {
                    statusLabel.setText("Connection failed: " + ex.getMessage());
                    connectBtn.setDisable(false);
                });
            }
        }).start();
    }
}
