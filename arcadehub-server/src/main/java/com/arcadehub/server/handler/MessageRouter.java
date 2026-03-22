package com.arcadehub.server.handler;

import com.arcadehub.common.domain.*;
import com.arcadehub.common.protocol.Message;
import com.arcadehub.common.protocol.MessageCodec;
import com.arcadehub.common.protocol.client.*;
import com.arcadehub.common.protocol.server.*;
import com.arcadehub.engine.MatchRunner;
import com.arcadehub.engine.event.MatchEvent;
import com.arcadehub.server.chat.ChatRateLimiter;
import com.arcadehub.server.game.GameRegistry;
import com.arcadehub.server.lobby.Lobby;
import com.arcadehub.server.lobby.LobbyManager;
import com.arcadehub.server.persistence.PersistenceService;
import com.arcadehub.server.session.ClientSession;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

/**
 * Routes incoming messages to the appropriate handler.
 * Central server-side logic for all protocol operations.
 */
public class MessageRouter {

    private static final Logger log = LoggerFactory.getLogger(MessageRouter.class);
    private static final ObjectMapper MAPPER = MessageCodec.mapper();

    private final LobbyManager lobbyManager;
    private final GameRegistry gameRegistry;
    private final ChatRateLimiter chatRateLimiter;
    private final PersistenceService persistence;

    public MessageRouter(LobbyManager lobbyManager, GameRegistry gameRegistry,
                         ChatRateLimiter chatRateLimiter, PersistenceService persistence) {
        this.lobbyManager = lobbyManager;
        this.gameRegistry = gameRegistry;
        this.chatRateLimiter = chatRateLimiter;
        this.persistence = persistence;
    }

    /**
     * Processes a single incoming message from a client session.
     */
    public void route(ClientSession session, Message message) {
        try {
            switch (message) {
                case HelloMessage msg -> handleHello(session, msg);
                case CreateLobbyMessage msg -> handleCreateLobby(session, msg);
                case JoinLobbyMessage msg -> handleJoinLobby(session, msg);
                case ListGamesMessage msg -> handleListGames(session, msg);
                case SelectGameMessage msg -> handleSelectGame(session, msg);
                case StartMatchMessage msg -> handleStartMatch(session, msg);
                case SubmitMoveMessage msg -> handleSubmitMove(session, msg);
                case RequestStateMessage msg -> handleRequestState(session, msg);
                case GetLeaderboardMessage msg -> handleGetLeaderboard(session, msg);
                case SendChatMessage msg -> handleSendChat(session, msg);
                case PingMessage msg -> session.sendMessage(new PongMessage(msg.getRequestId()));
                default -> sendError(session, message.getRequestId(), "Unknown message type");
            }
        } catch (Exception e) {
            log.error("Error routing message from {}: {}", session, e.getMessage(), e);
            sendError(session, message.getRequestId(), "Internal server error");
        }
    }

    // ---- HELLO ----

    private void handleHello(ClientSession session, HelloMessage msg) {
        String username = msg.getUsername();
        if (username == null || username.isBlank() || username.length() > 20) {
            sendError(session, msg.getRequestId(), "Username must be 1-20 characters");
            return;
        }
        session.setUsername(username.trim());
        persistence.ensureUser(username.trim());
        session.sendMessage(new WelcomeMessage(msg.getRequestId(), session.getSessionToken()));
        log.info("User '{}' connected (session {})", username, session.getSessionToken().substring(0, 8));
    }

    // ---- CREATE_LOBBY ----

    private void handleCreateLobby(ClientSession session, CreateLobbyMessage msg) {
        if (!requireAuth(session, msg.getRequestId())) return;
        Lobby lobby = lobbyManager.createLobby(session.getSessionToken());
        lobby.addPlayer(session);
        session.setPlayerId(PlayerId.generate());
        session.sendMessage(new LobbyCreatedMessage(msg.getRequestId(), lobby.getCode()));
        broadcastLobbyUpdate(lobby);
    }

    // ---- JOIN_LOBBY ----

    private void handleJoinLobby(ClientSession session, JoinLobbyMessage msg) {
        if (!requireAuth(session, msg.getRequestId())) return;
        Lobby lobby = lobbyManager.getLobby(msg.getCode());
        if (lobby == null) {
            sendError(session, msg.getRequestId(), "Lobby not found: " + msg.getCode());
            return;
        }

        String role = msg.getRole();
        if ("PLAYER".equalsIgnoreCase(role)) {
            if (!lobby.addPlayer(session)) {
                sendError(session, msg.getRequestId(), "Lobby is full or match already started");
                return;
            }
            session.setPlayerId(PlayerId.generate());
        } else if ("SPECTATOR".equalsIgnoreCase(role)) {
            lobby.addSpectator(session);
        } else {
            sendError(session, msg.getRequestId(), "Invalid role: " + role);
            return;
        }

        broadcastLobbyUpdate(lobby);
    }

    // ---- LIST_GAMES ----

    private void handleListGames(ClientSession session, ListGamesMessage msg) {
        session.sendMessage(new GameListMessage(msg.getRequestId(), gameRegistry.listGames()));
    }

    // ---- SELECT_GAME ----

    private void handleSelectGame(ClientSession session, SelectGameMessage msg) {
        if (!requireAuth(session, msg.getRequestId())) return;
        Lobby lobby = lobbyManager.getLobby(msg.getLobbyCode());
        if (lobby == null) {
            sendError(session, msg.getRequestId(), "Lobby not found");
            return;
        }
        if (!lobby.getCreatorSessionToken().equals(session.getSessionToken())) {
            sendError(session, msg.getRequestId(), "Only the lobby creator can select a game");
            return;
        }
        if (!gameRegistry.hasGame(msg.getGameId())) {
            sendError(session, msg.getRequestId(), "Unknown game: " + msg.getGameId());
            return;
        }
        lobby.setSelectedGameId(msg.getGameId());
        broadcastLobbyUpdate(lobby);
    }

    // ---- START_MATCH ----

    private void handleStartMatch(ClientSession session, StartMatchMessage msg) {
        if (!requireAuth(session, msg.getRequestId())) return;
        Lobby lobby = lobbyManager.getLobby(msg.getLobbyCode());
        if (lobby == null) {
            sendError(session, msg.getRequestId(), "Lobby not found");
            return;
        }
        if (lobby.getStatus() != Lobby.Status.WAITING) {
            sendError(session, msg.getRequestId(), "Match already in progress or finished");
            return;
        }
        if (lobby.getPlayerCount() < 2) {
            sendError(session, msg.getRequestId(), "Need 2 players to start");
            return;
        }
        if (lobby.getSelectedGameId() == null) {
            sendError(session, msg.getRequestId(), "No game selected");
            return;
        }

        // Get player sessions
        List<ClientSession> players = new ArrayList<>(lobby.getPlayerSessions().values());
        ClientSession p1Session = players.get(0);
        ClientSession p2Session = players.get(1);
        PlayerId p1 = p1Session.getPlayerId();
        PlayerId p2 = p2Session.getPlayerId();

        // Create game and match runner
        Game<Object, Object> game = gameRegistry.createGame(lobby.getSelectedGameId(), p1, p2);
        MatchRunner<Object, Object> runner = new MatchRunner<>(game, p1, p2);

        // Register match event listener for broadcasting
        runner.addListener(event -> onMatchEvent(lobby, event));

        lobby.setMatchRunner(runner);
        lobby.setStatus(Lobby.Status.IN_GAME);

        // Notify all participants
        for (ClientSession ps : players) {
            ps.sendMessage(new MatchStartedMessage(
                    msg.getRequestId(), lobby.getCode(), game.id(),
                    "PLAYER", ps.getPlayerId().value()));
        }
        for (ClientSession spec : lobby.getSpectators()) {
            spec.sendMessage(new MatchStartedMessage(
                    null, lobby.getCode(), game.id(),
                    "SPECTATOR", null));
        }

        runner.start();
        broadcastStateUpdate(lobby);
    }

    // ---- SUBMIT_MOVE ----

    @SuppressWarnings("unchecked")
    private void handleSubmitMove(ClientSession session, SubmitMoveMessage msg) {
        if (!requireAuth(session, msg.getRequestId())) return;
        Lobby lobby = lobbyManager.getLobby(msg.getLobbyCode());
        if (lobby == null) {
            sendError(session, msg.getRequestId(), "Lobby not found");
            return;
        }
        if (session.getLobbyRole() != LobbyRole.PLAYER) {
            sendError(session, msg.getRequestId(), "Spectators cannot submit moves");
            return;
        }

        MatchRunner<Object, Object> runner = (MatchRunner<Object, Object>) lobby.getMatchRunner();
        if (runner == null || runner.isOver()) {
            sendError(session, msg.getRequestId(), "No active match");
            return;
        }

        // Decode move from payload based on game type
        Object moveData = msg.getMove();
        Object typedMove = decodeMoveForGame(lobby.getSelectedGameId(), session.getPlayerId(), moveData);
        if (typedMove == null) {
            sendError(session, msg.getRequestId(), "Invalid move format");
            return;
        }

        boolean accepted = runner.submitMove(session.getPlayerId(), typedMove);
        if (!accepted) {
            sendError(session, msg.getRequestId(), "Move rejected");
        }
        // State broadcast happens via MatchEvent listener
    }

    // ---- REQUEST_STATE ----

    private void handleRequestState(ClientSession session, RequestStateMessage msg) {
        Lobby lobby = lobbyManager.getLobby(msg.getLobbyCode());
        if (lobby == null) {
            sendError(session, msg.getRequestId(), "Lobby not found");
            return;
        }
        if (lobby.getMatchRunner() == null) {
            sendError(session, msg.getRequestId(), "No active match");
            return;
        }
        sendStateToSession(lobby, session, msg.getRequestId());
    }

    // ---- GET_LEADERBOARD ----

    private void handleGetLeaderboard(ClientSession session, GetLeaderboardMessage msg) {
        List<LeaderboardMessage.LeaderboardEntry> entries = persistence.getLeaderboard(msg.getGameId());
        session.sendMessage(new LeaderboardMessage(msg.getRequestId(), msg.getGameId(), entries));
    }

    // ---- SEND_CHAT ----

    private void handleSendChat(ClientSession session, SendChatMessage msg) {
        if (!requireAuth(session, msg.getRequestId())) return;
        Lobby lobby = lobbyManager.getLobby(msg.getLobbyCode());
        if (lobby == null) {
            sendError(session, msg.getRequestId(), "Lobby not found");
            return;
        }

        String error = chatRateLimiter.validate(session.getSessionToken(), msg.getText());
        if (error != null) {
            sendError(session, msg.getRequestId(), error);
            return;
        }

        ChatBroadcastMessage broadcast = new ChatBroadcastMessage(
                null, lobby.getCode(), session.getUsername(),
                msg.getText(), System.currentTimeMillis());

        for (ClientSession s : lobby.getAllSessions()) {
            s.sendMessage(broadcast);
        }
    }

    // ---- Match Events ----

    private void onMatchEvent(Lobby lobby, MatchEvent event) {
        switch (event) {
            case MatchEvent.MoveMade mm -> broadcastStateUpdate(lobby);
            case MatchEvent.MatchEnded me -> {
                broadcastStateUpdate(lobby);
                broadcastMatchEnded(lobby, me.outcome(), me.totalMoves());
                lobby.setStatus(Lobby.Status.FINISHED);
            }
            default -> { /* TurnStarted, InvalidMoveAttempted handled elsewhere */ }
        }
    }

    // ---- Broadcasting ----

    private void broadcastLobbyUpdate(Lobby lobby) {
        LobbyUpdatedMessage update = new LobbyUpdatedMessage(
                null, lobby.getCode(), lobby.getPlayerUsernames(),
                lobby.getSpectatorCount(), lobby.getSelectedGameId(),
                lobby.getStatus().name());
        for (ClientSession s : lobby.getAllSessions()) {
            s.sendMessage(update);
        }
    }

    @SuppressWarnings("unchecked")
    private void broadcastStateUpdate(Lobby lobby) {
        MatchRunner<Object, Object> runner = (MatchRunner<Object, Object>) lobby.getMatchRunner();
        if (runner == null) return;

        Object state = runner.getCurrentState();
        GameState gs = (GameState) state;
        Map<String, Object> stateMap = MAPPER.convertValue(state, Map.class);
        String whoseTurn = gs.getCurrentPlayer().map(PlayerId::value).orElse(null);

        // Send to players with their legal moves
        for (ClientSession ps : lobby.getPlayerSessions().values()) {
            List<Map<String, Object>> legalMoves;
            Game<Object, Object> game = runner.getGame();
            if (gs.getCurrentPlayer().map(ps.getPlayerId()::equals).orElse(false)) {
                List<Object> moves = game.legalMoves(state, ps.getPlayerId());
                legalMoves = moves.stream()
                        .map(m -> (Map<String, Object>) MAPPER.convertValue(m, Map.class))
                        .toList();
            } else {
                legalMoves = List.of();
            }
            ps.sendMessage(new StateUpdateMessage(null, lobby.getCode(), stateMap, whoseTurn, legalMoves));
        }

        // Send to spectators with empty legal moves
        for (ClientSession spec : lobby.getSpectators()) {
            spec.sendMessage(new StateUpdateMessage(null, lobby.getCode(), stateMap, whoseTurn, List.of()));
        }
    }

    private void broadcastMatchEnded(Lobby lobby, Outcome outcome, int totalMoves) {
        String result = outcome.isDraw() ? "DRAW" : (outcome.isAborted() ? "ABORTED" : "WIN");

        // Resolve winner username
        String winnerUsername = null;
        if (outcome.getWinner().isPresent()) {
            ClientSession winnerSession = lobby.getPlayerByPlayerId(outcome.getWinner().get());
            if (winnerSession != null) winnerUsername = winnerSession.getUsername();
        }

        // Compute ratings delta
        Map<String, Integer> ratingsDelta = null;
        if (!outcome.isAborted()) {
            ratingsDelta = new HashMap<>();
            for (ClientSession ps : lobby.getPlayerSessions().values()) {
                boolean isWinner = outcome.getWinner().map(ps.getPlayerId()::equals).orElse(false);
                int delta = outcome.isDraw() ? 0 : (isWinner ? 15 : -15);
                ratingsDelta.put(ps.getUsername(), delta);
                persistence.updateRating(ps.getUsername(), lobby.getSelectedGameId(), delta, isWinner, outcome.isDraw());
            }
            persistence.recordMatch(lobby.getSelectedGameId(), lobby.getPlayerUsernames(),
                    winnerUsername, totalMoves);
        }

        MatchEndedMessage endMsg = new MatchEndedMessage(
                null, lobby.getCode(), result, winnerUsername, outcome.getReason(), ratingsDelta);
        for (ClientSession s : lobby.getAllSessions()) {
            s.sendMessage(endMsg);
        }
    }

    // ---- Utilities ----

    private Object decodeMoveForGame(String gameId, PlayerId player, Object moveData) {
        try {
            Map<String, Object> map;
            if (moveData instanceof Map) {
                map = (Map<String, Object>) moveData;
            } else {
                map = MAPPER.convertValue(moveData, Map.class);
            }

            return switch (gameId) {
                case "tictactoe" -> {
                    int row = ((Number) map.get("row")).intValue();
                    int col = ((Number) map.get("col")).intValue();
                    yield new com.arcadehub.common.game.tictactoe.TicTacToeMove(player, row, col);
                }
                case "connect4" -> {
                    int column = ((Number) map.get("column")).intValue();
                    yield new com.arcadehub.common.game.connect4.Connect4Move(player, column);
                }
                default -> null;
            };
        } catch (Exception e) {
            log.warn("Failed to decode move for game {}: {}", gameId, e.getMessage());
            return null;
        }
    }

    private boolean requireAuth(ClientSession session, String requestId) {
        if (session.getUsername() == null) {
            sendError(session, requestId, "Not authenticated. Send HELLO first.");
            return false;
        }
        return true;
    }

    private void sendError(ClientSession session, String requestId, String message) {
        session.sendMessage(new ErrorMessage(requestId, message));
    }

    @SuppressWarnings("unchecked")
    private void sendStateToSession(Lobby lobby, ClientSession session, String requestId) {
        MatchRunner<Object, Object> runner = (MatchRunner<Object, Object>) lobby.getMatchRunner();
        if (runner == null) return;

        Object state = runner.getCurrentState();
        GameState gs = (GameState) state;
        Map<String, Object> stateMap = MAPPER.convertValue(state, Map.class);
        String whoseTurn = gs.getCurrentPlayer().map(PlayerId::value).orElse(null);

        List<Map<String, Object>> legalMoves = List.of();
        if (session.getLobbyRole() == LobbyRole.PLAYER && session.getPlayerId() != null) {
            Game<Object, Object> game = runner.getGame();
            if (gs.getCurrentPlayer().map(session.getPlayerId()::equals).orElse(false)) {
                List<Object> moves = game.legalMoves(state, session.getPlayerId());
                legalMoves = moves.stream()
                        .map(m -> (Map<String, Object>) MAPPER.convertValue(m, Map.class))
                        .toList();
            }
        }

        session.sendMessage(new StateUpdateMessage(requestId, lobby.getCode(), stateMap, whoseTurn, legalMoves));
    }
}
