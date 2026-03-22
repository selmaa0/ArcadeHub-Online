package com.arcadehub.server.handler;

import com.arcadehub.common.domain.LobbyRole;
import com.arcadehub.common.domain.PlayerId;
import com.arcadehub.common.protocol.Message;
import com.arcadehub.common.protocol.client.SubmitMoveMessage;
import com.arcadehub.common.protocol.server.ErrorMessage;
import com.arcadehub.server.chat.ChatRateLimiter;
import com.arcadehub.server.game.GameRegistry;
import com.arcadehub.server.lobby.Lobby;
import com.arcadehub.server.lobby.LobbyManager;
import com.arcadehub.server.persistence.PersistenceService;
import com.arcadehub.server.session.ClientSession;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SpectatorMoveRejectionTest {

    private Socket[] createSocketPair() throws IOException {
        ServerSocket ss = new ServerSocket(0);
        Socket client = new Socket("localhost", ss.getLocalPort());
        Socket server = ss.accept();
        ss.close();
        return new Socket[]{client, server};
    }

    @Test
    @DisplayName("Spectator cannot submit moves — server sends ERROR")
    void spectatorCannotSubmitMove() throws IOException {
        // Set up a lobby with a spectator
        LobbyManager lobbyManager = new LobbyManager();
        GameRegistry gameRegistry = new GameRegistry();
        ChatRateLimiter rateLimiter = new ChatRateLimiter();

        // Use in-memory SQLite for test
        PersistenceService persistence = new PersistenceService(":memory:");
        MessageRouter router = new MessageRouter(lobbyManager, gameRegistry, rateLimiter, persistence);

        // Create lobby
        Lobby lobby = lobbyManager.createLobby("creator-tok");

        // Create spectator session
        Socket[] pair = createSocketPair();
        ClientSession spectator = new ClientSession(pair[1]);
        spectator.setUsername("Viewer");
        spectator.setLobbyRole(LobbyRole.SPECTATOR);

        // Spectator tries to submit a move
        SubmitMoveMessage moveMsg = new SubmitMoveMessage("req-1", lobby.getCode(), Map.of("row", 0, "col", 0));
        router.route(spectator, moveMsg);

        // Read the response from the client side of the socket
        java.io.BufferedReader reader = new java.io.BufferedReader(
                new java.io.InputStreamReader(pair[0].getInputStream()));
        String responseLine = reader.readLine();
        assertNotNull(responseLine);

        Message response = com.arcadehub.common.protocol.MessageCodec.decode(responseLine);
        assertInstanceOf(ErrorMessage.class, response);
        ErrorMessage error = (ErrorMessage) response;
        assertTrue(error.getMessage().toLowerCase().contains("spectator"),
                "Error should mention spectator restriction, got: " + error.getMessage());

        // Cleanup
        pair[0].close();
        pair[1].close();
        persistence.close();
    }
}
