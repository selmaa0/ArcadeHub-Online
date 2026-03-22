package com.arcadehub.common.protocol.server;

import com.arcadehub.common.protocol.Message;
import com.fasterxml.jackson.annotation.JsonTypeName;

@JsonTypeName("LOBBY_CREATED")
public class LobbyCreatedMessage extends Message {

    private String code;

    public LobbyCreatedMessage() {}

    public LobbyCreatedMessage(String requestId, String code) {
        super(requestId);
        this.code = code;
    }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
}
