package com.arcadehub.common.protocol.server;

import com.arcadehub.common.protocol.Message;
import com.fasterxml.jackson.annotation.JsonTypeName;

@JsonTypeName("CHAT_BROADCAST")
public class ChatBroadcastMessage extends Message {

    private String code;
    private String fromUsername;
    private String text;
    private long timestamp;

    public ChatBroadcastMessage() {}

    public ChatBroadcastMessage(String requestId, String code, String fromUsername,
                                 String text, long timestamp) {
        super(requestId);
        this.code = code;
        this.fromUsername = fromUsername;
        this.text = text;
        this.timestamp = timestamp;
    }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getFromUsername() { return fromUsername; }
    public void setFromUsername(String fromUsername) { this.fromUsername = fromUsername; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
