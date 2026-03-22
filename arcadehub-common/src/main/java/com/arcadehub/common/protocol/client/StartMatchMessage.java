package com.arcadehub.common.protocol.client;

import com.arcadehub.common.protocol.Message;
import com.fasterxml.jackson.annotation.JsonTypeName;

/**
 * Client requests to start the match in a lobby.
 */
@JsonTypeName("START_MATCH")
public class StartMatchMessage extends Message {
    
    private String lobbyCode;
    
    public StartMatchMessage() {
        super();
    }
    
    public StartMatchMessage(String requestId, String lobbyCode) {
        super(requestId);
        this.lobbyCode = lobbyCode;
    }
    
    public String getLobbyCode() {
        return lobbyCode;
    }
    
    public void setLobbyCode(String lobbyCode) {
        this.lobbyCode = lobbyCode;
    }
}
