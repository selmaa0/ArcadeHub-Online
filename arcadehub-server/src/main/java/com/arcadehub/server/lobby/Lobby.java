package com.arcadehub.server.lobby;

import com.arcadehub.common.domain.LobbyRole;
import com.arcadehub.common.domain.PlayerId;
import com.arcadehub.engine.MatchRunner;
import com.arcadehub.server.session.ClientSession;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Represents a game lobby on the server.
 * Holds players, spectators, selected game, and the active match.
 */
public class Lobby {

    public enum Status {
        WAITING,
        IN_GAME,
        FINISHED
    }

    private final String code;
    private final String creatorSessionToken;
    private final Map<String, ClientSession> playerSessions = new ConcurrentHashMap<>(); // sessionToken -> session
    private final List<ClientSession> spectators = new CopyOnWriteArrayList<>();
    private volatile String selectedGameId;
    private volatile Status status = Status.WAITING;
    private volatile MatchRunner<?, ?> matchRunner;

    // Player seat reservation for disconnect handling
    private final Map<String, Long> reservedSeats = new ConcurrentHashMap<>(); // sessionToken -> disconnectTime
    private static final long SEAT_RESERVATION_MS = 5 * 60 * 1000; // 5 minutes

    public Lobby(String code, String creatorSessionToken) {
        this.code = code;
        this.creatorSessionToken = creatorSessionToken;
    }

    /**
     * Adds a player to the lobby. Max 2 players.
     * @return true if added successfully
     */
    public synchronized boolean addPlayer(ClientSession session) {
        if (playerSessions.size() >= 2) return false;
        if (status != Status.WAITING) return false;
        session.setLobbyCode(code);
        session.setLobbyRole(LobbyRole.PLAYER);
        playerSessions.put(session.getSessionToken(), session);
        return true;
    }

    /**
     * Adds a spectator to the lobby.
     */
    public void addSpectator(ClientSession session) {
        session.setLobbyCode(code);
        session.setLobbyRole(LobbyRole.SPECTATOR);
        spectators.add(session);
    }

    /**
     * Removes a spectator from the lobby.
     */
    public void removeSpectator(ClientSession session) {
        spectators.remove(session);
        session.setLobbyCode(null);
        session.setLobbyRole(null);
    }

    /**
     * Handles a player disconnecting — reserves their seat for reconnection.
     */
    public synchronized void handlePlayerDisconnect(ClientSession session) {
        reservedSeats.put(session.getSessionToken(), System.currentTimeMillis());
    }

    /**
     * Attempts to reconnect a player by session token.
     * @return true if reconnection succeeded
     */
    public synchronized boolean reconnectPlayer(ClientSession newSession, String oldSessionToken) {
        Long disconnectTime = reservedSeats.get(oldSessionToken);
        if (disconnectTime == null) return false;
        if (System.currentTimeMillis() - disconnectTime > SEAT_RESERVATION_MS) {
            reservedSeats.remove(oldSessionToken);
            return false;
        }
        ClientSession old = playerSessions.remove(oldSessionToken);
        if (old != null) {
            newSession.setPlayerId(old.getPlayerId());
        }
        newSession.setLobbyCode(code);
        newSession.setLobbyRole(LobbyRole.PLAYER);
        playerSessions.put(newSession.getSessionToken(), newSession);
        reservedSeats.remove(oldSessionToken);
        return true;
    }

    /**
     * Gets all sessions (players + spectators) in this lobby.
     */
    public List<ClientSession> getAllSessions() {
        List<ClientSession> all = new ArrayList<>(playerSessions.values());
        all.addAll(spectators);
        return all;
    }

    /**
     * Gets player usernames.
     */
    public List<String> getPlayerUsernames() {
        return playerSessions.values().stream()
                .map(ClientSession::getUsername)
                .filter(Objects::nonNull)
                .toList();
    }

    /**
     * Finds a player session by PlayerId.
     */
    public ClientSession getPlayerByPlayerId(PlayerId playerId) {
        return playerSessions.values().stream()
                .filter(s -> playerId.equals(s.getPlayerId()))
                .findFirst()
                .orElse(null);
    }

    /**
     * Gets player session by session token.
     */
    public ClientSession getPlayerByToken(String token) {
        return playerSessions.get(token);
    }

    // --- Getters & Setters ---

    public String getCode() { return code; }
    public String getCreatorSessionToken() { return creatorSessionToken; }
    public Map<String, ClientSession> getPlayerSessions() { return Collections.unmodifiableMap(playerSessions); }
    public List<ClientSession> getSpectators() { return Collections.unmodifiableList(spectators); }
    public int getSpectatorCount() { return spectators.size(); }
    public String getSelectedGameId() { return selectedGameId; }
    public void setSelectedGameId(String selectedGameId) { this.selectedGameId = selectedGameId; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public MatchRunner<?, ?> getMatchRunner() { return matchRunner; }
    public void setMatchRunner(MatchRunner<?, ?> matchRunner) { this.matchRunner = matchRunner; }
    public int getPlayerCount() { return playerSessions.size(); }
}
