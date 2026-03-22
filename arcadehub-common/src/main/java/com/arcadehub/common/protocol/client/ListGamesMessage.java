package com.arcadehub.common.protocol.client;

import com.arcadehub.common.protocol.Message;
import com.fasterxml.jackson.annotation.JsonTypeName;

/**
 * Client requests the list of available games.
 */
@JsonTypeName("LIST_GAMES")
public class ListGamesMessage extends Message {
    
    public ListGamesMessage() {
        super();
    }
    
    public ListGamesMessage(String requestId) {
        super(requestId);
    }
}
