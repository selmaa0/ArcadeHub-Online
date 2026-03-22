package com.arcadehub.server.session;

import com.arcadehub.common.domain.LobbyRole;
import com.arcadehub.common.domain.PlayerId;
import com.arcadehub.common.protocol.Message;
import com.arcadehub.common.protocol.MessageCodec;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.net.Socket;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Represents a connected client's session on the server.
 * Manages the TCP socket, read/write, and session state.
 */
public class ClientSession {

    private static final Logger log = LoggerFactory.getLogger(ClientSession.class);

    private final String sessionToken;
    private final Socket socket;
    private final BufferedReader reader;
    private final BufferedWriter writer;
    private final BlockingQueue<Message> outbox = new LinkedBlockingQueue<>();

    private volatile String username;
    private volatile String lobbyCode;
    private volatile LobbyRole lobbyRole;
    private volatile PlayerId playerId;
    private volatile boolean connected = true;
    private volatile long disconnectedAt;

    public ClientSession(Socket socket) throws IOException {
        this.sessionToken = UUID.randomUUID().toString();
        this.socket = Objects.requireNonNull(socket);
        this.reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), "UTF-8"));
        this.writer = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"));
    }

    /**
     * Reads one JSONL line from the client. Blocks until data is available.
     * Returns null if the connection is closed.
     */
    public Message readMessage() throws IOException {
        String line = reader.readLine();
        if (line == null) return null;
        return MessageCodec.decode(line);
    }

    /**
     * Sends a message to the client as a single JSONL line.
     */
    public synchronized void sendMessage(Message message) {
        if (!connected) return;
        try {
            String json = MessageCodec.encode(message);
            writer.write(json);
            writer.newLine();
            writer.flush();
        } catch (IOException e) {
            log.warn("Failed to send message to {}: {}", username, e.getMessage());
            markDisconnected();
        }
    }

    /**
     * Closes the session's socket and streams.
     */
    public void close() {
        connected = false;
        try { reader.close(); } catch (IOException ignored) {}
        try { writer.close(); } catch (IOException ignored) {}
        try { socket.close(); } catch (IOException ignored) {}
    }

    public void markDisconnected() {
        connected = false;
        disconnectedAt = System.currentTimeMillis();
    }

    // --- Getters & Setters ---

    public String getSessionToken() { return sessionToken; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getLobbyCode() { return lobbyCode; }
    public void setLobbyCode(String lobbyCode) { this.lobbyCode = lobbyCode; }
    public LobbyRole getLobbyRole() { return lobbyRole; }
    public void setLobbyRole(LobbyRole lobbyRole) { this.lobbyRole = lobbyRole; }
    public PlayerId getPlayerId() { return playerId; }
    public void setPlayerId(PlayerId playerId) { this.playerId = playerId; }
    public boolean isConnected() { return connected; }
    public long getDisconnectedAt() { return disconnectedAt; }
    public Socket getSocket() { return socket; }

    @Override
    public String toString() {
        return "Session{token=%s, user=%s}".formatted(
                sessionToken.substring(0, 8), username);
    }
}
