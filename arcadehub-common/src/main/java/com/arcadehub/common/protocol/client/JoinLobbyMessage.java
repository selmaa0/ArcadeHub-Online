package com.arcadehub.common.protocol.client;

import com.arcadehub.common.protocol.Message;
import com.fasterxml.jackson.annotation.JsonTypeName;

/**
 * Client requests to join an existing lobby.
 */
@JsonTypeName("JOIN_LOBBY")
public class JoinLobbyMessage extends Message {
    
    private String code;
    private String role; // "PLAYER" or "SPECTATOR"
    
    public JoinLobbyMessage() {
        super();
    }
    
    public JoinLobbyMessage(String requestId, String code, String role) {
        super(requestId);
        this.code = code;
        this.role = role;
    }
    
    public String getCode() {
        return code;
    }
    
    public void setCode(String code) {
        this.code = code;
    }
    
    public String getRole() {
        return role;
    }
    
    public void setRole(String role) {
        this.role = role;
    }
}
