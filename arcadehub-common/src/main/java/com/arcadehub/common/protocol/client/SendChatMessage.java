package com.arcadehub.common.protocol.client;

import com.arcadehub.common.protocol.Message;
import com.fasterxml.jackson.annotation.JsonTypeName;

/**
 * Client sends a chat message.
 */
@JsonTypeName("SEND_CHAT")
public class SendChatMessage extends Message {
    
    private String lobbyCode;
    private String text;
    
    public SendChatMessage() {
        super();
    }
    
    public SendChatMessage(String requestId, String lobbyCode, String text) {
        super(requestId);
        this.lobbyCode = lobbyCode;
        this.text = text;
    }
    
    public String getLobbyCode() {
        return lobbyCode;
    }
    
    public void setLobbyCode(String lobbyCode) {
        this.lobbyCode = lobbyCode;
    }
    
    public String getText() {
        return text;
    }
    
    public void setText(String text) {
        this.text = text;
    }
}
