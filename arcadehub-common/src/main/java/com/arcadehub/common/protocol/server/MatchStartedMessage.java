package com.arcadehub.common.protocol.server;

import com.arcadehub.common.protocol.Message;
import com.fasterxml.jackson.annotation.JsonTypeName;

@JsonTypeName("MATCH_STARTED")
public class MatchStartedMessage extends Message {

    private String code;
    private String gameId;
    private String yourRole;
    private String yourPlayerId;

    public MatchStartedMessage() {}

    public MatchStartedMessage(String requestId, String code, String gameId,
                                String yourRole, String yourPlayerId) {
        super(requestId);
        this.code = code;
        this.gameId = gameId;
        this.yourRole = yourRole;
        this.yourPlayerId = yourPlayerId;
    }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getGameId() { return gameId; }
    public void setGameId(String gameId) { this.gameId = gameId; }

    public String getYourRole() { return yourRole; }
    public void setYourRole(String yourRole) { this.yourRole = yourRole; }

    public String getYourPlayerId() { return yourPlayerId; }
    public void setYourPlayerId(String yourPlayerId) { this.yourPlayerId = yourPlayerId; }
}
