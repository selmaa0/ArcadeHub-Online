# ArcadeHub Online

A multi-game platform with a dedicated TCP server, CLI client, and JavaFX client.
Supports **players**, **spectators**, and **live chat** in lobbies and matches.

## Architecture

```
arcadehub/
├── arcadehub-common/   Domain models, Game interface, protocol DTOs, JSONL codec
├── arcadehub-engine/   MatchRunner, AI strategies (Random, Heuristic, Minimax)
├── arcadehub-server/   TCP server, lobbies, matches, chat, SQLite persistence
├── arcadehub-cli/      Command-line client
└── arcadehub-fx/       JavaFX graphical client
```

## Requirements

- **Java 21+**
- **Maven 3.8+**

## Build

```bash
mvn clean install
```

## Running

### 1. Start the Server

```bash
# Default: port 7890, database file arcadehub.db
java -jar arcadehub-server/target/arcadehub-server-1.0.0.jar

# Custom port and database path
java -jar arcadehub-server/target/arcadehub-server-1.0.0.jar 8080 /path/to/data.db
```

### 2. CLI Client

```bash
java -jar arcadehub-cli/target/arcadehub-cli-1.0.0.jar
```

Follow the interactive prompts:
- Enter server host/port
- Choose a username
- Create or join a lobby
- Select a game and start a match
- Use `/chat <message>` to chat in lobbies and matches

### 3. JavaFX Client

```bash
cd arcadehub-fx
mvn javafx:run
```

Or run directly:
```bash
java --module-path /path/to/javafx/lib --add-modules javafx.controls,javafx.fxml -jar arcadehub-fx/target/arcadehub-fx-1.0.0.jar
```

## Games

| Game | ID | Description |
|------|------|-------------|
| Tic-Tac-Toe | `tictactoe` | Classic 3×3 grid, get three in a row |
| Connect Four | `connect4` | 6×7 board, drop discs to get four in a row |

## Protocol

All communication uses **JSONL** (newline-delimited JSON) over TCP sockets.

### Client → Server Messages

| Type | Payload |
|------|---------|
| `HELLO` | `{ username }` |
| `CREATE_LOBBY` | — |
| `JOIN_LOBBY` | `{ code, role: "PLAYER" \| "SPECTATOR" }` |
| `LIST_GAMES` | — |
| `SELECT_GAME` | `{ lobbyCode, gameId }` |
| `START_MATCH` | `{ lobbyCode }` |
| `SUBMIT_MOVE` | `{ lobbyCode, move }` |
| `REQUEST_STATE` | `{ lobbyCode }` |
| `GET_LEADERBOARD` | `{ gameId }` |
| `SEND_CHAT` | `{ lobbyCode, text }` |
| `PING` | — |

### Server → Client Messages

| Type | Payload |
|------|---------|
| `WELCOME` | `{ sessionToken }` |
| `ERROR` | `{ message }` |
| `LOBBY_CREATED` | `{ code }` |
| `LOBBY_UPDATED` | `{ code, players[], spectatorsCount, selectedGameId, status }` |
| `GAME_LIST` | `{ games[] }` |
| `MATCH_STARTED` | `{ code, gameId, yourRole, yourPlayerId? }` |
| `STATE_UPDATE` | `{ code, state, whoseTurn, legalMovesForYou[] }` |
| `MATCH_ENDED` | `{ code, outcome, ratingsDelta? }` |
| `LEADERBOARD` | `{ gameId, entries[] }` |
| `CHAT_BROADCAST` | `{ code, fromUsername, text, timestamp }` |
| `PONG` | — |

### Rules

- Spectators receive `STATE_UPDATE` with `legalMovesForYou` always empty
- Only the current player receives their legal moves
- Spectators **cannot** submit moves (server rejects with ERROR)

## Chat

- Chat works in both lobby and match phases
- Anyone in the lobby (players + spectators) can send and receive messages
- Anti-spam: max 240 characters per message, max 5 messages per 10 seconds per session
- CLI: use `/chat <message>` command
- JavaFX: built-in chat panel on lobby and game screens

## Persistence (SQLite)

Server-side SQLite database stores:
- **users** — registered usernames
- **matches** — game results with players, winner, move count, timestamp
- **ratings** — per-game Elo-like ratings with win/loss/draw counts
- **chat_messages** — chat history per lobby

## LAN & Internet Deployment

### LAN
1. Start the server on any machine on your local network
2. Find the server's LAN IP (e.g., `192.168.1.100`)
3. Clients connect to that IP on port `7890`

### Internet
1. Run the server on a VPS or cloud instance
2. **Or** port-forward port `7890` on your router to the server machine
3. Clients connect to your public IP or domain name

### Security Disclaimer

> **This is an MVP.** Communication is unencrypted plain TCP. Do not send sensitive
> information over the protocol. For production use, wrap the TCP connection in TLS
> or use a VPN tunnel.

## Running Tests

```bash
mvn test
```

Tests include:
- TicTacToe rule tests (initial state, moves, wins, draws, edge cases)
- Connect4 rule tests (drops, stacking, horizontal/vertical/diagonal wins)
- Protocol encode/decode round-trip tests for all message types
- Server lobby tests (player limits, roles, spectator management)
- Chat rate limiter tests (length, rate limiting, per-session isolation)
- Spectator move rejection test

## Technology Stack

- **Java 21** — sealed interfaces, pattern matching in switch, text blocks, records
- **Maven** — multi-module build
- **Jackson** — JSON serialization/deserialization
- **SQLite** (via JDBC) — server-side persistence
- **JavaFX 21** — graphical client
- **JUnit 5** — testing
- **SLF4J + Logback** — logging
