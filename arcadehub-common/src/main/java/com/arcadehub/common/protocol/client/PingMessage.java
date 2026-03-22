package com.arcadehub.common.protocol.client;

import com.arcadehub.common.protocol.Message;
import com.fasterxml.jackson.annotation.JsonTypeName;

/**
 * Client sends ping to keep connection alive.
 */
@JsonTypeName("PING")
public class PingMessage extends Message {
    
    public PingMessage() {
        super();
    }
    
    public PingMessage(String requestId) {
        super(requestId);
    }
}
