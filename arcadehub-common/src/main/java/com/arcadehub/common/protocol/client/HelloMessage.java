package com.arcadehub.common.protocol.client;

import com.arcadehub.common.protocol.Message;
import com.fasterxml.jackson.annotation.JsonTypeName;

/**
 * Client sends HELLO to initiate connection.
 */
@JsonTypeName("HELLO")
public class HelloMessage extends Message {
    
    private String username;
    
    public HelloMessage() {
        super();
    }
    
    public HelloMessage(String requestId, String username) {
        super(requestId);
        this.username = username;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
}
