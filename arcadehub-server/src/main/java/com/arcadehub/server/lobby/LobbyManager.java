package com.arcadehub.server.lobby;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.security.SecureRandom;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages all active lobbies on the server.
 */
public class LobbyManager {

    private static final Logger log = LoggerFactory.getLogger(LobbyManager.class);
    private static final String CODE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int CODE_LENGTH = 6;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final Map<String, Lobby> lobbies = new ConcurrentHashMap<>();

    /**
     * Creates a new lobby with a unique join code.
     */
    public Lobby createLobby(String creatorSessionToken) {
        String code = generateCode();
        Lobby lobby = new Lobby(code, creatorSessionToken);
        lobbies.put(code, lobby);
        log.info("Lobby created: {}", code);
        return lobby;
    }

    /**
     * Gets a lobby by its join code.
     */
    public Lobby getLobby(String code) {
        return lobbies.get(code);
    }

    /**
     * Removes a lobby.
     */
    public void removeLobby(String code) {
        lobbies.remove(code);
        log.info("Lobby removed: {}", code);
    }

    private String generateCode() {
        String code;
        do {
            StringBuilder sb = new StringBuilder(CODE_LENGTH);
            for (int i = 0; i < CODE_LENGTH; i++) {
                sb.append(CODE_CHARS.charAt(RANDOM.nextInt(CODE_CHARS.length())));
            }
            code = sb.toString();
        } while (lobbies.containsKey(code));
        return code;
    }
}
