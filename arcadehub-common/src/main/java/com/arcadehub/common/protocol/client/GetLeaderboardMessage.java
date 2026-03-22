package com.arcadehub.common.protocol.client;

import com.arcadehub.common.protocol.Message;
import com.fasterxml.jackson.annotation.JsonTypeName;

/**
 * Client requests the leaderboard for a specific game.
 */
@JsonTypeName("GET_LEADERBOARD")
public class GetLeaderboardMessage extends Message {
    
    private String gameId;
    
    public GetLeaderboardMessage() {
        super();
    }
    
    public GetLeaderboardMessage(String requestId, String gameId) {
        super(requestId);
        this.gameId = gameId;
    }
    
    public String getGameId() {
        return gameId;
    }
    
    public void setGameId(String gameId) {
        this.gameId = gameId;
    }
}
