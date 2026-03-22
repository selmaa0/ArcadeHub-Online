package com.arcadehub.fx.screen;

import com.arcadehub.common.protocol.client.SendChatMessage;
import com.arcadehub.common.protocol.server.ChatBroadcastMessage;
import com.arcadehub.fx.ArcadeHubFx;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/**
 * Reusable chat panel component for lobby and game screens.
 */
public class ChatPanel {

    private final ArcadeHubFx app;
    private final VBox view;
    private final TextArea chatArea;

    private static final DateTimeFormatter TIME_FMT =
            DateTimeFormatter.ofPattern("HH:mm:ss").withZone(ZoneId.systemDefault());

    public ChatPanel(ArcadeHubFx app) {
        this.app = app;

        Label title = new Label("Chat");
        title.getStyleClass().add("chat-title");

        chatArea = new TextArea();
        chatArea.setEditable(false);
        chatArea.setWrapText(true);
        chatArea.setPrefWidth(230);
        chatArea.getStyleClass().add("chat-area");
        VBox.setVgrow(chatArea, Priority.ALWAYS);

        TextField inputField = new TextField();
        inputField.setPromptText("Type a message...");
        inputField.getStyleClass().add("chat-input");

        Button sendBtn = new Button("Send");
        sendBtn.getStyleClass().add("chat-send-btn");
        sendBtn.setOnAction(e -> {
            String text = inputField.getText().trim();
            if (!text.isEmpty() && app.getCurrentLobbyCode() != null) {
                app.getConnection().send(new SendChatMessage(
                        app.getConnection().nextRequestId(), app.getCurrentLobbyCode(), text));
                inputField.clear();
            }
        });
        inputField.setOnAction(sendBtn.getOnAction());

        HBox inputRow = new HBox(5, inputField, sendBtn);
        HBox.setHgrow(inputField, Priority.ALWAYS);

        view = new VBox(8, title, chatArea, inputRow);
        view.getStyleClass().add("chat-box");
    }

    public VBox getView() { return view; }

    public void onChat(ChatBroadcastMessage cb) {
        String time = TIME_FMT.format(Instant.ofEpochMilli(cb.getTimestamp()));
        chatArea.appendText("[%s] %s: %s\n".formatted(time, cb.getFromUsername(), cb.getText()));
    }

    public void appendSystem(String text) {
        chatArea.appendText("*** %s ***\n".formatted(text));
    }

    public void clear() {
        chatArea.clear();
    }

}
