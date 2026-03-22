package com.arcadehub.server.lobby;

import com.arcadehub.common.domain.LobbyRole;
import com.arcadehub.server.session.ClientSession;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

import static org.junit.jupiter.api.Assertions.*;

class LobbyTest {

    /**
     * Helper: creates a pair of connected sockets for testing.
     */
    private Socket[] createSocketPair() throws IOException {
        ServerSocket ss = new ServerSocket(0); // random free port
        Socket client = new Socket("localhost", ss.getLocalPort());
        Socket server = ss.accept();
        ss.close();
        return new Socket[]{client, server};
    }

    private ClientSession createTestSession(String username) throws IOException {
        Socket[] pair = createSocketPair();
        ClientSession session = new ClientSession(pair[1]);
        session.setUsername(username);
        // Close the client side to avoid resource leaks in test
        // (we only need the session wrapper, not actual I/O for these tests)
        return session;
    }

    @Test
    @DisplayName("Lobby accepts up to 2 players")
    void lobbyAcceptsTwoPlayers() throws IOException {
        Lobby lobby = new Lobby("TEST01", "creator-tok");
        ClientSession p1 = createTestSession("Alice");
        ClientSession p2 = createTestSession("Bob");
        ClientSession p3 = createTestSession("Charlie");

        assertTrue(lobby.addPlayer(p1));
        assertTrue(lobby.addPlayer(p2));
        assertFalse(lobby.addPlayer(p3), "Should reject 3rd player");
        assertEquals(2, lobby.getPlayerCount());
    }

    @Test
    @DisplayName("Spectators can join without limit")
    void spectatorsCanJoin() throws IOException {
        Lobby lobby = new Lobby("TEST02", "creator-tok");
        for (int i = 0; i < 10; i++) {
            ClientSession spec = createTestSession("Spec" + i);
            lobby.addSpectator(spec);
        }
        assertEquals(10, lobby.getSpectatorCount());
    }

    @Test
    @DisplayName("Players have PLAYER role after joining")
    void playerRole() throws IOException {
        Lobby lobby = new Lobby("TEST03", "creator-tok");
        ClientSession p1 = createTestSession("Alice");
        lobby.addPlayer(p1);
        assertEquals(LobbyRole.PLAYER, p1.getLobbyRole());
    }

    @Test
    @DisplayName("Spectators have SPECTATOR role after joining")
    void spectatorRole() throws IOException {
        Lobby lobby = new Lobby("TEST04", "creator-tok");
        ClientSession spec = createTestSession("Viewer");
        lobby.addSpectator(spec);
        assertEquals(LobbyRole.SPECTATOR, spec.getLobbyRole());
    }

    @Test
    @DisplayName("Cannot add player after match starts")
    void cannotAddPlayerAfterStart() throws IOException {
        Lobby lobby = new Lobby("TEST05", "creator-tok");
        ClientSession p1 = createTestSession("Alice");
        lobby.addPlayer(p1);
        lobby.setStatus(Lobby.Status.IN_GAME);

        ClientSession p2 = createTestSession("Bob");
        assertFalse(lobby.addPlayer(p2), "Should reject player when match is in progress");
    }

    @Test
    @DisplayName("getAllSessions returns players and spectators")
    void getAllSessions() throws IOException {
        Lobby lobby = new Lobby("TEST06", "creator-tok");
        ClientSession p1 = createTestSession("Alice");
        ClientSession spec = createTestSession("Viewer");
        lobby.addPlayer(p1);
        lobby.addSpectator(spec);
        assertEquals(2, lobby.getAllSessions().size());
    }

    @Test
    @DisplayName("Spectator can be removed")
    void removeSpectator() throws IOException {
        Lobby lobby = new Lobby("TEST07", "creator-tok");
        ClientSession spec = createTestSession("Viewer");
        lobby.addSpectator(spec);
        assertEquals(1, lobby.getSpectatorCount());

        lobby.removeSpectator(spec);
        assertEquals(0, lobby.getSpectatorCount());
        assertNull(spec.getLobbyCode());
    }

    @Test
    @DisplayName("LobbyManager creates lobbies with unique codes")
    void lobbyManagerCreatesCodes() {
        LobbyManager manager = new LobbyManager();
        Lobby l1 = manager.createLobby("tok1");
        Lobby l2 = manager.createLobby("tok2");
        assertNotEquals(l1.getCode(), l2.getCode());
        assertEquals(6, l1.getCode().length());
        assertEquals(6, l2.getCode().length());
    }

    @Test
    @DisplayName("LobbyManager retrieves lobby by code")
    void lobbyManagerGetLobby() {
        LobbyManager manager = new LobbyManager();
        Lobby lobby = manager.createLobby("tok1");
        assertSame(lobby, manager.getLobby(lobby.getCode()));
        assertNull(manager.getLobby("NONEXISTENT"));
    }
}
