package com.arcadehub.common.protocol.client;

import com.arcadehub.common.protocol.Message;
import com.fasterxml.jackson.annotation.JsonTypeName;

/**
 * Client requests the current game state.
 */
@JsonTypeName("REQUEST_STATE")
public class RequestStateMessage extends Message {
    
    private String lobbyCode;
    
    public RequestStateMessage() {
        super();
    }
    
    public RequestStateMessage(String requestId, String lobbyCode) {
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
