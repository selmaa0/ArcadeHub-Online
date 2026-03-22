package com.arcadehub.common.protocol.client;

import com.arcadehub.common.protocol.Message;
import com.fasterxml.jackson.annotation.JsonTypeName;

/**
 * Client requests to create a new lobby.
 */
@JsonTypeName("CREATE_LOBBY")
public class CreateLobbyMessage extends Message {
    
    public CreateLobbyMessage() {
        super();
    }
    
    public CreateLobbyMessage(String requestId) {
        super(requestId);
    }
}
