package com.arcadehub.common.protocol.server;

import com.arcadehub.common.protocol.Message;
import com.fasterxml.jackson.annotation.JsonTypeName;

@JsonTypeName("WELCOME")
public class WelcomeMessage extends Message {

    private String sessionToken;

    public WelcomeMessage() {}

    public WelcomeMessage(String requestId, String sessionToken) {
        super(requestId);
        this.sessionToken = sessionToken;
    }

    public String getSessionToken() { return sessionToken; }
    public void setSessionToken(String sessionToken) { this.sessionToken = sessionToken; }
}
