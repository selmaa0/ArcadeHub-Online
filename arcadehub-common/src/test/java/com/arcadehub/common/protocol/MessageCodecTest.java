package com.arcadehub.common.protocol;

import com.arcadehub.common.protocol.client.*;
import com.arcadehub.common.protocol.server.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class MessageCodecTest {

    @Nested
    @DisplayName("Client Message Encoding/Decoding")
    class ClientMessages {

        @Test
        @DisplayName("HELLO round-trips correctly")
        void helloRoundTrip() {
            HelloMessage msg = new HelloMessage("req-1", "Alice");
            String json = MessageCodec.encode(msg);

            assertTrue(json.contains("\"type\":\"HELLO\""));
            assertTrue(json.contains("\"username\":\"Alice\""));
            assertFalse(json.contains("\n"), "JSONL must be single-line");

            Message decoded = MessageCodec.decode(json);
            assertInstanceOf(HelloMessage.class, decoded);
            HelloMessage hello = (HelloMessage) decoded;
            assertEquals("req-1", hello.getRequestId());
            assertEquals("Alice", hello.getUsername());
        }

        @Test
        @DisplayName("CREATE_LOBBY round-trips correctly")
        void createLobbyRoundTrip() {
            CreateLobbyMessage msg = new CreateLobbyMessage("req-2");
            String json = MessageCodec.encode(msg);
            Message decoded = MessageCodec.decode(json);
            assertInstanceOf(CreateLobbyMessage.class, decoded);
            assertEquals("req-2", decoded.getRequestId());
        }

        @Test
        @DisplayName("JOIN_LOBBY round-trips correctly")
        void joinLobbyRoundTrip() {
            JoinLobbyMessage msg = new JoinLobbyMessage("req-3", "ABC123", "SPECTATOR");
            String json = MessageCodec.encode(msg);
            Message decoded = MessageCodec.decode(json);
            assertInstanceOf(JoinLobbyMessage.class, decoded);
            JoinLobbyMessage join = (JoinLobbyMessage) decoded;
            assertEquals("ABC123", join.getCode());
            assertEquals("SPECTATOR", join.getRole());
        }

        @Test
        @DisplayName("SELECT_GAME round-trips correctly")
        void selectGameRoundTrip() {
            SelectGameMessage msg = new SelectGameMessage("req-4", "LOBBY1", "tictactoe");
            String json = MessageCodec.encode(msg);
            Message decoded = MessageCodec.decode(json);
            assertInstanceOf(SelectGameMessage.class, decoded);
            SelectGameMessage sel = (SelectGameMessage) decoded;
            assertEquals("LOBBY1", sel.getLobbyCode());
            assertEquals("tictactoe", sel.getGameId());
        }

        @Test
        @DisplayName("SUBMIT_MOVE round-trips with map payload")
        void submitMoveRoundTrip() {
            SubmitMoveMessage msg = new SubmitMoveMessage("req-5", "LOBBY1",
                    Map.of("row", 1, "col", 2));
            String json = MessageCodec.encode(msg);
            Message decoded = MessageCodec.decode(json);
            assertInstanceOf(SubmitMoveMessage.class, decoded);
            SubmitMoveMessage move = (SubmitMoveMessage) decoded;
            assertEquals("LOBBY1", move.getLobbyCode());
            assertNotNull(move.getMove());
        }

        @Test
        @DisplayName("SEND_CHAT round-trips correctly")
        void sendChatRoundTrip() {
            SendChatMessage msg = new SendChatMessage("req-6", "LOBBY1", "Hello world!");
            String json = MessageCodec.encode(msg);
            Message decoded = MessageCodec.decode(json);
            assertInstanceOf(SendChatMessage.class, decoded);
            SendChatMessage chat = (SendChatMessage) decoded;
            assertEquals("LOBBY1", chat.getLobbyCode());
            assertEquals("Hello world!", chat.getText());
        }

        @Test
        @DisplayName("PING round-trips correctly")
        void pingRoundTrip() {
            PingMessage msg = new PingMessage("req-7");
            String json = MessageCodec.encode(msg);
            Message decoded = MessageCodec.decode(json);
            assertInstanceOf(PingMessage.class, decoded);
        }
    }

    @Nested
    @DisplayName("Server Message Encoding/Decoding")
    class ServerMessages {

        @Test
        @DisplayName("WELCOME round-trips correctly")
        void welcomeRoundTrip() {
            WelcomeMessage msg = new WelcomeMessage("req-1", "tok-abc-123");
            String json = MessageCodec.encode(msg);

            assertTrue(json.contains("\"type\":\"WELCOME\""));

            Message decoded = MessageCodec.decode(json);
            assertInstanceOf(WelcomeMessage.class, decoded);
            WelcomeMessage welcome = (WelcomeMessage) decoded;
            assertEquals("tok-abc-123", welcome.getSessionToken());
        }

        @Test
        @DisplayName("ERROR round-trips correctly")
        void errorRoundTrip() {
            ErrorMessage msg = new ErrorMessage("req-2", "Something went wrong");
            String json = MessageCodec.encode(msg);
            Message decoded = MessageCodec.decode(json);
            assertInstanceOf(ErrorMessage.class, decoded);
            assertEquals("Something went wrong", ((ErrorMessage) decoded).getMessage());
        }

        @Test
        @DisplayName("LOBBY_CREATED round-trips correctly")
        void lobbyCreatedRoundTrip() {
            LobbyCreatedMessage msg = new LobbyCreatedMessage("req-3", "XYZ789");
            String json = MessageCodec.encode(msg);
            Message decoded = MessageCodec.decode(json);
            assertInstanceOf(LobbyCreatedMessage.class, decoded);
            assertEquals("XYZ789", ((LobbyCreatedMessage) decoded).getCode());
        }

        @Test
        @DisplayName("LOBBY_UPDATED round-trips correctly")
        void lobbyUpdatedRoundTrip() {
            LobbyUpdatedMessage msg = new LobbyUpdatedMessage("req-4", "XYZ789",
                    List.of("Alice", "Bob"), 3, "tictactoe", "WAITING");
            String json = MessageCodec.encode(msg);
            Message decoded = MessageCodec.decode(json);
            assertInstanceOf(LobbyUpdatedMessage.class, decoded);
            LobbyUpdatedMessage lobby = (LobbyUpdatedMessage) decoded;
            assertEquals(2, lobby.getPlayers().size());
            assertEquals(3, lobby.getSpectatorsCount());
            assertEquals("tictactoe", lobby.getSelectedGameId());
            assertEquals("WAITING", lobby.getStatus());
        }

        @Test
        @DisplayName("GAME_LIST round-trips correctly")
        void gameListRoundTrip() {
            GameListMessage msg = new GameListMessage("req-5", List.of(
                    new GameListMessage.GameInfo("tictactoe", "Tic-Tac-Toe"),
                    new GameListMessage.GameInfo("connect4", "Connect Four")
            ));
            String json = MessageCodec.encode(msg);
            Message decoded = MessageCodec.decode(json);
            assertInstanceOf(GameListMessage.class, decoded);
            assertEquals(2, ((GameListMessage) decoded).getGames().size());
        }

        @Test
        @DisplayName("MATCH_STARTED round-trips correctly")
        void matchStartedRoundTrip() {
            MatchStartedMessage msg = new MatchStartedMessage("req-6", "XYZ789",
                    "tictactoe", "PLAYER", "p1-id");
            String json = MessageCodec.encode(msg);
            Message decoded = MessageCodec.decode(json);
            assertInstanceOf(MatchStartedMessage.class, decoded);
            MatchStartedMessage started = (MatchStartedMessage) decoded;
            assertEquals("PLAYER", started.getYourRole());
            assertEquals("p1-id", started.getYourPlayerId());
        }

        @Test
        @DisplayName("CHAT_BROADCAST round-trips correctly")
        void chatBroadcastRoundTrip() {
            ChatBroadcastMessage msg = new ChatBroadcastMessage(null, "XYZ789",
                    "Alice", "GG!", 1700000000000L);
            String json = MessageCodec.encode(msg);
            Message decoded = MessageCodec.decode(json);
            assertInstanceOf(ChatBroadcastMessage.class, decoded);
            ChatBroadcastMessage chat = (ChatBroadcastMessage) decoded;
            assertEquals("Alice", chat.getFromUsername());
            assertEquals("GG!", chat.getText());
            assertEquals(1700000000000L, chat.getTimestamp());
        }

        @Test
        @DisplayName("MATCH_ENDED round-trips correctly")
        void matchEndedRoundTrip() {
            MatchEndedMessage msg = new MatchEndedMessage("req-7", "XYZ789",
                    "WIN", "Alice", "Three in a row", Map.of("Alice", 15, "Bob", -15));
            String json = MessageCodec.encode(msg);
            Message decoded = MessageCodec.decode(json);
            assertInstanceOf(MatchEndedMessage.class, decoded);
            MatchEndedMessage ended = (MatchEndedMessage) decoded;
            assertEquals("WIN", ended.getResult());
            assertEquals("Alice", ended.getWinner());
        }

        @Test
        @DisplayName("PONG round-trips correctly")
        void pongRoundTrip() {
            PongMessage msg = new PongMessage("req-8");
            String json = MessageCodec.encode(msg);
            Message decoded = MessageCodec.decode(json);
            assertInstanceOf(PongMessage.class, decoded);
        }
    }

    @Nested
    @DisplayName("Error Handling")
    class ErrorHandling {

        @Test
        @DisplayName("Decoding invalid JSON throws ProtocolException")
        void invalidJsonThrows() {
            assertThrows(ProtocolException.class, () -> MessageCodec.decode("not json"));
        }

        @Test
        @DisplayName("Decoding unknown type throws ProtocolException")
        void unknownTypeThrows() {
            assertThrows(ProtocolException.class, () ->
                    MessageCodec.decode("{\"type\":\"UNKNOWN\",\"requestId\":\"1\"}"));
        }

        @Test
        @DisplayName("Null fields are omitted in encoding")
        void nullFieldsOmitted() {
            WelcomeMessage msg = new WelcomeMessage(null, "tok");
            String json = MessageCodec.encode(msg);
            assertFalse(json.contains("requestId"));
        }

        @Test
        @DisplayName("Extra fields in JSON are ignored during decode")
        void extraFieldsIgnored() {
            String json = "{\"type\":\"PING\",\"requestId\":\"1\",\"extraField\":\"ignored\"}";
            Message msg = MessageCodec.decode(json);
            assertInstanceOf(PingMessage.class, msg);
        }
    }
}
