package com.arcadehub.common.protocol;

import com.arcadehub.common.protocol.client.*;
import com.arcadehub.common.protocol.server.*;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

/**
 * Base class for all protocol messages.
 * All messages are JSONL: one JSON object per line over TCP.
 * Each message has a type discriminator and an optional requestId for correlation.
 */
@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.PROPERTY,
    property = "type"
)
@JsonSubTypes({
    // Client -> Server messages
    @JsonSubTypes.Type(value = HelloMessage.class, name = "HELLO"),
    @JsonSubTypes.Type(value = CreateLobbyMessage.class, name = "CREATE_LOBBY"),
    @JsonSubTypes.Type(value = JoinLobbyMessage.class, name = "JOIN_LOBBY"),
    @JsonSubTypes.Type(value = ListGamesMessage.class, name = "LIST_GAMES"),
    @JsonSubTypes.Type(value = SelectGameMessage.class, name = "SELECT_GAME"),
    @JsonSubTypes.Type(value = StartMatchMessage.class, name = "START_MATCH"),
    @JsonSubTypes.Type(value = SubmitMoveMessage.class, name = "SUBMIT_MOVE"),
    @JsonSubTypes.Type(value = RequestStateMessage.class, name = "REQUEST_STATE"),
    @JsonSubTypes.Type(value = GetLeaderboardMessage.class, name = "GET_LEADERBOARD"),
    @JsonSubTypes.Type(value = SendChatMessage.class, name = "SEND_CHAT"),
    @JsonSubTypes.Type(value = PingMessage.class, name = "PING"),

    // Server -> Client messages
    @JsonSubTypes.Type(value = WelcomeMessage.class, name = "WELCOME"),
    @JsonSubTypes.Type(value = ErrorMessage.class, name = "ERROR"),
    @JsonSubTypes.Type(value = LobbyCreatedMessage.class, name = "LOBBY_CREATED"),
    @JsonSubTypes.Type(value = LobbyUpdatedMessage.class, name = "LOBBY_UPDATED"),
    @JsonSubTypes.Type(value = GameListMessage.class, name = "GAME_LIST"),
    @JsonSubTypes.Type(value = MatchStartedMessage.class, name = "MATCH_STARTED"),
    @JsonSubTypes.Type(value = StateUpdateMessage.class, name = "STATE_UPDATE"),
    @JsonSubTypes.Type(value = MatchEndedMessage.class, name = "MATCH_ENDED"),
    @JsonSubTypes.Type(value = LeaderboardMessage.class, name = "LEADERBOARD"),
    @JsonSubTypes.Type(value = ChatBroadcastMessage.class, name = "CHAT_BROADCAST"),
    @JsonSubTypes.Type(value = PongMessage.class, name = "PONG")
})
public abstract class Message {

    protected String requestId;

    protected Message() {}

    protected Message(String requestId) {
        this.requestId = requestId;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }
}
