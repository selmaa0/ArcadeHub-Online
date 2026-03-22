package com.arcadehub.common.protocol.server;

import com.arcadehub.common.protocol.Message;
import com.fasterxml.jackson.annotation.JsonTypeName;

import java.util.List;

@JsonTypeName("GAME_LIST")
public class GameListMessage extends Message {

    private List<GameInfo> games;

    public GameListMessage() {}

    public GameListMessage(String requestId, List<GameInfo> games) {
        super(requestId);
        this.games = games;
    }

    public List<GameInfo> getGames() { return games; }
    public void setGames(List<GameInfo> games) { this.games = games; }

    public static class GameInfo {
        private String id;
        private String displayName;

        public GameInfo() {}

        public GameInfo(String id, String displayName) {
            this.id = id;
            this.displayName = displayName;
        }

        public String getId() { return id; }
        public void setId(String id) { this.id = id; }

        public String getDisplayName() { return displayName; }
        public void setDisplayName(String displayName) { this.displayName = displayName; }
    }
}
