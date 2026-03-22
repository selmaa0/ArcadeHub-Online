package com.arcadehub.common.protocol.server;

import com.arcadehub.common.protocol.Message;
import com.fasterxml.jackson.annotation.JsonTypeName;

@JsonTypeName("ERROR")
public class ErrorMessage extends Message {

    private String message;

    public ErrorMessage() {}

    public ErrorMessage(String requestId, String message) {
        super(requestId);
        this.message = message;
    }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
