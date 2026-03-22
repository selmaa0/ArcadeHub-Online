package com.arcadehub.server;

import com.arcadehub.common.protocol.Message;
import com.arcadehub.common.protocol.ProtocolException;
import com.arcadehub.server.chat.ChatRateLimiter;
import com.arcadehub.server.game.GameRegistry;
import com.arcadehub.server.handler.MessageRouter;
import com.arcadehub.server.lobby.LobbyManager;
import com.arcadehub.server.persistence.PersistenceService;
import com.arcadehub.server.session.ClientSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Main TCP server for ArcadeHub Online.
 * Accepts client connections, creates sessions, and delegates to the MessageRouter.
 */
public class ArcadeHubServer {

    private static final Logger log = LoggerFactory.getLogger(ArcadeHubServer.class);
    private static final int DEFAULT_PORT = 7890;

    private final int port;
    private final ExecutorService threadPool;
    private final Map<String, ClientSession> sessions = new ConcurrentHashMap<>();

    private final LobbyManager lobbyManager;
    private final GameRegistry gameRegistry;
    private final ChatRateLimiter chatRateLimiter;
    private final PersistenceService persistence;
    private final MessageRouter router;

    private volatile boolean running;
    private ServerSocket serverSocket;

    public ArcadeHubServer(int port, String dbPath) {
        this.port = port;
        this.threadPool = Executors.newCachedThreadPool(r -> {
            Thread t = new Thread(r);
            t.setDaemon(true);
            return t;
        });
        this.lobbyManager = new LobbyManager();
        this.gameRegistry = new GameRegistry();
        this.chatRateLimiter = new ChatRateLimiter();
        this.persistence = new PersistenceService(dbPath);
        this.router = new MessageRouter(lobbyManager, gameRegistry, chatRateLimiter, persistence);
    }

    /**
     * Starts the server and begins accepting connections.
     */
    public void start() throws IOException {
        serverSocket = new ServerSocket(port);
        running = true;
        log.info("ArcadeHub Server started on port {}", port);

        while (running) {
            try {
                Socket clientSocket = serverSocket.accept();
                threadPool.submit(() -> handleClient(clientSocket));
            } catch (IOException e) {
                if (running) {
                    log.error("Error accepting connection: {}", e.getMessage());
                }
            }
        }
    }

    /**
     * Stops the server gracefully.
     */
    public void stop() {
        running = false;
        try {
            if (serverSocket != null) serverSocket.close();
        } catch (IOException ignored) {}
        sessions.values().forEach(ClientSession::close);
        persistence.close();
        threadPool.shutdownNow();
        log.info("ArcadeHub Server stopped");
    }

    private void handleClient(Socket socket) {
        ClientSession session = null;
        try {
            session = new ClientSession(socket);
            sessions.put(session.getSessionToken(), session);
            log.debug("New connection from {}", socket.getRemoteSocketAddress());

            while (session.isConnected()) {
                Message message = session.readMessage();
                if (message == null) {
                    // Client disconnected
                    break;
                }
                router.route(session, message);
            }
        } catch (ProtocolException e) {
            log.warn("Protocol error from {}: {}", socket.getRemoteSocketAddress(), e.getMessage());
        } catch (IOException e) {
            log.debug("Connection closed: {}", e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error handling client: {}", e.getMessage(), e);
        } finally {
            if (session != null) {
                handleDisconnect(session);
            }
        }
    }

    private void handleDisconnect(ClientSession session) {
        session.markDisconnected();
        sessions.remove(session.getSessionToken());
        chatRateLimiter.removeSession(session.getSessionToken());

        // Handle lobby disconnect
        String lobbyCode = session.getLobbyCode();
        if (lobbyCode != null) {
            var lobby = lobbyManager.getLobby(lobbyCode);
            if (lobby != null) {
                if (session.getLobbyRole() == com.arcadehub.common.domain.LobbyRole.SPECTATOR) {
                    lobby.removeSpectator(session);
                } else {
                    lobby.handlePlayerDisconnect(session);
                }
            }
        }

        session.close();
        log.info("Client disconnected: {}", session.getUsername());
    }

    // Getters for testing
    public LobbyManager getLobbyManager() { return lobbyManager; }
    public GameRegistry getGameRegistry() { return gameRegistry; }
    public ChatRateLimiter getChatRateLimiter() { return chatRateLimiter; }
    public MessageRouter getRouter() { return router; }
    public boolean isRunning() { return running; }

    public static void main(String[] args) {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : DEFAULT_PORT;
        String dbPath = args.length > 1 ? args[1] : "arcadehub.db";

        ArcadeHubServer server = new ArcadeHubServer(port, dbPath);
        Runtime.getRuntime().addShutdownHook(new Thread(server::stop));

        try {
            server.start();
        } catch (IOException e) {
            log.error("Failed to start server: {}", e.getMessage(), e);
            System.exit(1);
        }
    }
}
