package com.arcadehub.cli;

import com.arcadehub.cli.net.ServerConnection;
import com.arcadehub.common.protocol.Message;
import com.arcadehub.common.protocol.client.*;
import com.arcadehub.common.protocol.server.*;

import java.io.IOException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Interactive command-line client for ArcadeHub Online.
 */
public class ArcadeHubCli {

    private static final DateTimeFormatter TIME_FMT =
            DateTimeFormatter.ofPattern("HH:mm:ss").withZone(ZoneId.systemDefault());

    private ServerConnection connection;
    private String sessionToken;
    private String username;
    private String currentLobbyCode;
    private String currentRole;
    private String currentGameId;
    private boolean inMatch;
    private final Scanner scanner = new Scanner(System.in);

    public void run() {
        printBanner();
        connectToServer();
        if (!connection.isConnected()) return;

        // Register global message listener
        connection.addListener(this::onServerMessage);

        doHandshake();
        mainLoop();

        connection.disconnect();
        println("Goodbye!");
    }

    // ---- Connection ----

    private void connectToServer() {
        print("Server host [localhost]: ");
        String host = scanner.nextLine().trim();
        if (host.isEmpty()) host = "localhost";

        print("Server port [7890]: ");
        String portStr = scanner.nextLine().trim();
        int port = portStr.isEmpty() ? 7890 : Integer.parseInt(portStr);

        connection = new ServerConnection(host, port);
        try {
            connection.connect();
            println("Connected to %s:%d".formatted(host, port));
        } catch (IOException e) {
            println("Failed to connect: " + e.getMessage());
        }
    }

    private void doHandshake() {
        print("Username: ");
        username = scanner.nextLine().trim();
        if (username.isEmpty()) username = "Player" + new Random().nextInt(1000);

        String reqId = connection.nextRequestId();
        connection.send(new HelloMessage(reqId, username));
        // Wait briefly for WELCOME
        sleep(500);
    }

    // ---- Main Loop ----

    private void mainLoop() {
        while (connection.isConnected()) {
            if (currentLobbyCode == null) {
                showMainMenu();
            } else if (!inMatch) {
                showLobbyMenu();
            } else {
                showMatchMenu();
            }
        }
    }

    private void showMainMenu() {
        println("\n=== MAIN MENU ===");
        println("1) Create lobby");
        println("2) Join lobby");
        println("3) List games");
        println("4) Leaderboard");
        println("5) Quit");
        print("> ");

        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1" -> createLobby();
            case "2" -> joinLobby();
            case "3" -> listGames();
            case "4" -> showLeaderboard();
            case "5" -> {
                connection.disconnect();
            }
            default -> println("Invalid choice");
        }
    }

    private void showLobbyMenu() {
        println("\n=== LOBBY [%s] ===".formatted(currentLobbyCode));
        println("1) Select game");
        println("2) Start match");
        println("3) /chat <message>");
        println("4) Leave lobby");
        print("> ");

        String input = scanner.nextLine().trim();
        if (input.startsWith("/chat ")) {
            sendChat(input.substring(6));
        } else {
            switch (input) {
                case "1" -> selectGame();
                case "2" -> startMatch();
                case "4" -> {
                    currentLobbyCode = null;
                    currentRole = null;
                    println("Left lobby.");
                }
                default -> println("Invalid choice. Use /chat <msg> to chat.");
            }
        }
    }

    private void showMatchMenu() {
        if ("SPECTATOR".equals(currentRole)) {
            println("\n[SPECTATOR] Watching match. Type /chat <msg> to chat, or 'q' to leave.");
            print("> ");
            String input = scanner.nextLine().trim();
            if (input.startsWith("/chat ")) {
                sendChat(input.substring(6));
            } else if ("q".equals(input)) {
                inMatch = false;
                currentLobbyCode = null;
                currentRole = null;
            }
        } else {
            println("\nYour turn! Enter move (or /chat <msg>, /state, q to quit):");
            print("> ");
            String input = scanner.nextLine().trim();
            if (input.startsWith("/chat ")) {
                sendChat(input.substring(6));
            } else if ("/state".equals(input)) {
                connection.send(new RequestStateMessage(connection.nextRequestId(), currentLobbyCode));
            } else if ("q".equals(input)) {
                inMatch = false;
                currentLobbyCode = null;
            } else {
                submitMove(input);
            }
        }
    }

    // ---- Actions ----

    private void createLobby() {
        connection.send(new CreateLobbyMessage(connection.nextRequestId()));
        sleep(500);
    }

    private void joinLobby() {
        print("Lobby code: ");
        String code = scanner.nextLine().trim().toUpperCase();
        print("Join as (1=Player, 2=Spectator): ");
        String roleChoice = scanner.nextLine().trim();
        String role = "2".equals(roleChoice) ? "SPECTATOR" : "PLAYER";
        connection.send(new JoinLobbyMessage(connection.nextRequestId(), code, role));
        currentLobbyCode = code;
        currentRole = role;
        sleep(500);
    }

    private void listGames() {
        connection.send(new ListGamesMessage(connection.nextRequestId()));
        sleep(500);
    }

    private void selectGame() {
        print("Game ID (tictactoe / connect4): ");
        String gameId = scanner.nextLine().trim().toLowerCase();
        connection.send(new SelectGameMessage(connection.nextRequestId(), currentLobbyCode, gameId));
        currentGameId = gameId;
        sleep(300);
    }

    private void startMatch() {
        connection.send(new StartMatchMessage(connection.nextRequestId(), currentLobbyCode));
        sleep(500);
    }

    private void submitMove(String input) {
        Map<String, Object> moveData = parseMoveInput(input);
        if (moveData == null) {
            println("Invalid move format. For TicTacToe: row,col (e.g. 1,2). For Connect4: column (e.g. 3)");
            return;
        }
        connection.send(new SubmitMoveMessage(connection.nextRequestId(), currentLobbyCode, moveData));
    }

    private void sendChat(String text) {
        if (currentLobbyCode == null) {
            println("Not in a lobby.");
            return;
        }
        connection.send(new SendChatMessage(connection.nextRequestId(), currentLobbyCode, text));
    }

    private void showLeaderboard() {
        print("Game ID (tictactoe / connect4): ");
        String gameId = scanner.nextLine().trim().toLowerCase();
        connection.send(new GetLeaderboardMessage(connection.nextRequestId(), gameId));
        sleep(500);
    }

    // ---- Server Message Handler ----

    private void onServerMessage(Message msg) {
        switch (msg) {
            case WelcomeMessage w -> {
                sessionToken = w.getSessionToken();
                println("Authenticated as '%s' (token: %s)".formatted(username, sessionToken.substring(0, 8)));
            }
            case ErrorMessage e -> println("[ERROR] " + e.getMessage());
            case LobbyCreatedMessage lc -> {
                currentLobbyCode = lc.getCode();
                currentRole = "PLAYER";
                println("Lobby created! Code: " + lc.getCode());
            }
            case LobbyUpdatedMessage lu -> {
                println("[LOBBY %s] Players: %s | Spectators: %d | Game: %s | Status: %s"
                        .formatted(lu.getCode(), lu.getPlayers(), lu.getSpectatorsCount(),
                                lu.getSelectedGameId(), lu.getStatus()));
            }
            case GameListMessage gl -> {
                println("Available games:");
                for (var g : gl.getGames()) {
                    println("  - %s (%s)".formatted(g.getDisplayName(), g.getId()));
                }
            }
            case MatchStartedMessage ms -> {
                inMatch = true;
                currentRole = ms.getYourRole();
                println("Match started! Game: %s | Your role: %s".formatted(ms.getGameId(), ms.getYourRole()));
                if (ms.getYourPlayerId() != null) {
                    println("Your player ID: " + ms.getYourPlayerId());
                }
            }
            case StateUpdateMessage su -> renderState(su);
            case MatchEndedMessage me -> {
                println("\n=== MATCH ENDED ===");
                println("Result: %s | Winner: %s | Reason: %s".formatted(me.getResult(), me.getWinner(), me.getReason()));
                if (me.getRatingsDelta() != null) {
                    println("Rating changes: " + me.getRatingsDelta());
                }
                inMatch = false;
            }
            case LeaderboardMessage lb -> {
                println("Leaderboard for %s:".formatted(lb.getGameId()));
                for (var e : lb.getEntries()) {
                    println("  #%d %s - Rating: %d (W:%d L:%d D:%d)"
                            .formatted(e.getRank(), e.getUsername(), e.getRating(),
                                    e.getWins(), e.getLosses(), e.getDraws()));
                }
                if (lb.getEntries().isEmpty()) println("  (no entries yet)");
            }
            case ChatBroadcastMessage cb -> {
                String time = TIME_FMT.format(Instant.ofEpochMilli(cb.getTimestamp()));
                println("[CHAT %s] %s: %s".formatted(time, cb.getFromUsername(), cb.getText()));
            }
            case PongMessage ignored -> {}
            default -> {}
        }
    }

    // ---- Rendering ----

    @SuppressWarnings("unchecked")
    private void renderState(StateUpdateMessage su) {
        Map<String, Object> state = su.getState();
        String whoseTurn = su.getWhoseTurn();

        if (state == null) return;

        // Try to render based on game type
        Object boardObj = state.get("board");
        if (boardObj instanceof List<?> boardList) {
            println("\n--- Board ---");
            for (Object rowObj : boardList) {
                if (rowObj instanceof List<?> row) {
                    StringBuilder sb = new StringBuilder();
                    for (Object cell : row) {
                        int val = cell instanceof Number n ? n.intValue() : 0;
                        sb.append(switch (val) {
                            case 1 -> "X ";
                            case 2 -> "O ";
                            default -> ". ";
                        });
                    }
                    println(sb.toString().trim());
                }
            }
            println("-------------");
        }

        if (whoseTurn != null) {
            println("Turn: " + whoseTurn);
        }

        var legalMoves = su.getLegalMovesForYou();
        if (legalMoves != null && !legalMoves.isEmpty()) {
            println("Your legal moves:");
            for (var m : legalMoves) {
                if (m.containsKey("row") && m.containsKey("col")) {
                    println("  %s,%s".formatted(m.get("row"), m.get("col")));
                } else if (m.containsKey("column")) {
                    println("  column %s".formatted(m.get("column")));
                }
            }
        }
    }

    // ---- Utilities ----

    private Map<String, Object> parseMoveInput(String input) {
        try {
            String[] parts = input.split("[,\\s]+");
            if (parts.length == 2) {
                // TicTacToe: row,col
                return Map.of("row", Integer.parseInt(parts[0]), "col", Integer.parseInt(parts[1]));
            } else if (parts.length == 1) {
                // Connect4: column
                return Map.of("column", Integer.parseInt(parts[0]));
            }
        } catch (NumberFormatException ignored) {}
        return null;
    }

    private void printBanner() {
        println("╔═══════════════════════════════╗");
        println("║     ArcadeHub Online CLI      ║");
        println("╚═══════════════════════════════╝");
    }

    private void println(String s) { System.out.println(s); }
    private void print(String s) { System.out.print(s); }

    private void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException ignored) {}
    }

    public static void main(String[] args) {
        new ArcadeHubCli().run();
    }
}
