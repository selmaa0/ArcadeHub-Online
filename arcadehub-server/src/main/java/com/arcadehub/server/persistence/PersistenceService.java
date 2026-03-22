package com.arcadehub.server.persistence;

import com.arcadehub.common.protocol.server.LeaderboardMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * SQLite persistence service for users, matches, and ratings.
 */
public class PersistenceService {

    private static final Logger log = LoggerFactory.getLogger(PersistenceService.class);
    private final Connection conn;

    public PersistenceService(String dbPath) {
        try {
            conn = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
            conn.setAutoCommit(true);
            initSchema();
            log.info("SQLite database initialized at {}", dbPath);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to initialize SQLite", e);
        }
    }

    private void initSchema() throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS users (
                    username TEXT PRIMARY KEY,
                    created_at INTEGER DEFAULT (strftime('%s','now'))
                )
            """);
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS matches (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    game_id TEXT NOT NULL,
                    players TEXT NOT NULL,
                    winner TEXT,
                    move_count INTEGER,
                    timestamp INTEGER DEFAULT (strftime('%s','now'))
                )
            """);
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS ratings (
                    username TEXT NOT NULL,
                    game_id TEXT NOT NULL,
                    rating INTEGER DEFAULT 1200,
                    wins INTEGER DEFAULT 0,
                    losses INTEGER DEFAULT 0,
                    draws INTEGER DEFAULT 0,
                    PRIMARY KEY (username, game_id)
                )
            """);
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS chat_messages (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    lobby_code TEXT NOT NULL,
                    from_username TEXT NOT NULL,
                    text TEXT NOT NULL,
                    timestamp INTEGER DEFAULT (strftime('%s','now'))
                )
            """);
        }
    }

    public void ensureUser(String username) {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT OR IGNORE INTO users (username) VALUES (?)")) {
            ps.setString(1, username);
            ps.executeUpdate();
        } catch (SQLException e) {
            log.error("Failed to ensure user: {}", e.getMessage());
        }
    }

    public void recordMatch(String gameId, List<String> players, String winner, int moveCount) {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO matches (game_id, players, winner, move_count) VALUES (?, ?, ?, ?)")) {
            ps.setString(1, gameId);
            ps.setString(2, String.join(",", players));
            ps.setString(3, winner);
            ps.setInt(4, moveCount);
            ps.executeUpdate();
        } catch (SQLException e) {
            log.error("Failed to record match: {}", e.getMessage());
        }
    }

    public void updateRating(String username, String gameId, int delta, boolean isWin, boolean isDraw) {
        try {
            // Ensure rating row exists
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT OR IGNORE INTO ratings (username, game_id) VALUES (?, ?)")) {
                ps.setString(1, username);
                ps.setString(2, gameId);
                ps.executeUpdate();
            }
            // Update
            String winCol = isDraw ? "draws" : (isWin ? "wins" : "losses");
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE ratings SET rating = rating + ?, " + winCol + " = " + winCol + " + 1 WHERE username = ? AND game_id = ?")) {
                ps.setInt(1, delta);
                ps.setString(2, username);
                ps.setString(3, gameId);
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            log.error("Failed to update rating: {}", e.getMessage());
        }
    }

    public List<LeaderboardMessage.LeaderboardEntry> getLeaderboard(String gameId) {
        List<LeaderboardMessage.LeaderboardEntry> entries = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT username, rating, wins, losses, draws FROM ratings WHERE game_id = ? ORDER BY rating DESC LIMIT 50")) {
            ps.setString(1, gameId);
            try (ResultSet rs = ps.executeQuery()) {
                int rank = 1;
                while (rs.next()) {
                    entries.add(new LeaderboardMessage.LeaderboardEntry(
                            rank++,
                            rs.getString("username"),
                            rs.getInt("rating"),
                            rs.getInt("wins"),
                            rs.getInt("losses"),
                            rs.getInt("draws")
                    ));
                }
            }
        } catch (SQLException e) {
            log.error("Failed to get leaderboard: {}", e.getMessage());
        }
        return entries;
    }

    public void saveChatMessage(String lobbyCode, String fromUsername, String text) {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO chat_messages (lobby_code, from_username, text) VALUES (?, ?, ?)")) {
            ps.setString(1, lobbyCode);
            ps.setString(2, fromUsername);
            ps.setString(3, text);
            ps.executeUpdate();
        } catch (SQLException e) {
            log.error("Failed to save chat message: {}", e.getMessage());
        }
    }

    public void close() {
        try { conn.close(); } catch (SQLException ignored) {}
    }
}
