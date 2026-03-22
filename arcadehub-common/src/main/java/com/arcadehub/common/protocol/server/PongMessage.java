package com.arcadehub.common.protocol.server;

import com.arcadehub.common.protocol.Message;
import com.fasterxml.jackson.annotation.JsonTypeName;

@JsonTypeName("PONG")
public class PongMessage extends Message {

    public PongMessage() {}

    public PongMessage(String requestId) {
        super(requestId);
    }
}
