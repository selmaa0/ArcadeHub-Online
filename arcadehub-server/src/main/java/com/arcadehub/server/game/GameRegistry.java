package com.arcadehub.server.game;

import com.arcadehub.common.domain.Game;
import com.arcadehub.common.domain.PlayerId;
import com.arcadehub.common.game.connect4.Connect4Game;
import com.arcadehub.common.game.tictactoe.TicTacToeGame;
import com.arcadehub.common.protocol.server.GameListMessage;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;

/**
 * Registry of all available games on the server.
 * Provides factories to instantiate games with specific players.
 */
public class GameRegistry {

    /** Game factory: (player1, player2) -> Game instance */
    private final Map<String, GameEntry> games = new LinkedHashMap<>();

    public GameRegistry() {
        register("tictactoe", "Tic-Tac-Toe", TicTacToeGame::new);
        register("connect4", "Connect Four", Connect4Game::new);
    }

    private void register(String id, String displayName, BiFunction<PlayerId, PlayerId, Game<?, ?>> factory) {
        games.put(id, new GameEntry(id, displayName, factory));
    }

    /**
     * Creates a new game instance for two players.
     */
    @SuppressWarnings("unchecked")
    public Game<Object, Object> createGame(String gameId, PlayerId player1, PlayerId player2) {
        GameEntry entry = games.get(gameId);
        if (entry == null) {
            throw new IllegalArgumentException("Unknown game: " + gameId);
        }
        return (Game<Object, Object>) entry.factory.apply(player1, player2);
    }

    /**
     * Returns the list of available games as protocol DTOs.
     */
    public List<GameListMessage.GameInfo> listGames() {
        return games.values().stream()
                .map(e -> new GameListMessage.GameInfo(e.id, e.displayName))
                .toList();
    }

    public boolean hasGame(String gameId) {
        return games.containsKey(gameId);
    }

    private record GameEntry(String id, String displayName, BiFunction<PlayerId, PlayerId, Game<?, ?>> factory) {}
}
