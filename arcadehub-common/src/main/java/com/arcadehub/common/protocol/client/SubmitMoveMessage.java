package com.arcadehub.common.protocol.client;

import com.arcadehub.common.protocol.Message;
import com.fasterxml.jackson.annotation.JsonTypeName;

/**
 * Client submits a move during a match.
 */
@JsonTypeName("SUBMIT_MOVE")
public class SubmitMoveMessage extends Message {
    
    private String lobbyCode;
    private Object move; // Serialized move data
    
    public SubmitMoveMessage() {
        super();
    }
    
    public SubmitMoveMessage(String requestId, String lobbyCode, Object move) {
        super(requestId);
        this.lobbyCode = lobbyCode;
        this.move = move;
    }
    
    public String getLobbyCode() {
        return lobbyCode;
    }
    
    public void setLobbyCode(String lobbyCode) {
        this.lobbyCode = lobbyCode;
    }
    
    public Object getMove() {
        return move;
    }
    
    public void setMove(Object move) {
        this.move = move;
    }
}
