package com.arcadehub.common.protocol.client;

import com.arcadehub.common.protocol.Message;
import com.fasterxml.jackson.annotation.JsonTypeName;

/**
 * Client selects a game for the lobby.
 */
@JsonTypeName("SELECT_GAME")
public class SelectGameMessage extends Message {
    
    private String lobbyCode;
    private String gameId;
    
    public SelectGameMessage() {
        super();
    }
    
    public SelectGameMessage(String requestId, String lobbyCode, String gameId) {
        super(requestId);
        this.lobbyCode = lobbyCode;
        this.gameId = gameId;
    }
    
    public String getLobbyCode() {
        return lobbyCode;
    }
    
    public void setLobbyCode(String lobbyCode) {
        this.lobbyCode = lobbyCode;
    }
    
    public String getGameId() {
        return gameId;
    }
    
    public void setGameId(String gameId) {
        this.gameId = gameId;
    }
}
