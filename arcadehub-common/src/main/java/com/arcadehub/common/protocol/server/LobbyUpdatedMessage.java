package com.arcadehub.common.protocol.server;

import com.arcadehub.common.protocol.Message;
import com.fasterxml.jackson.annotation.JsonTypeName;

import java.util.List;

@JsonTypeName("LOBBY_UPDATED")
public class LobbyUpdatedMessage extends Message {

    private String code;
    private List<String> players;
    private int spectatorsCount;
    private String selectedGameId;
    private String status;

    public LobbyUpdatedMessage() {}

    public LobbyUpdatedMessage(String requestId, String code, List<String> players,
                                int spectatorsCount, String selectedGameId, String status) {
        super(requestId);
        this.code = code;
        this.players = players;
        this.spectatorsCount = spectatorsCount;
        this.selectedGameId = selectedGameId;
        this.status = status;
    }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public List<String> getPlayers() { return players; }
    public void setPlayers(List<String> players) { this.players = players; }

    public int getSpectatorsCount() { return spectatorsCount; }
    public void setSpectatorsCount(int spectatorsCount) { this.spectatorsCount = spectatorsCount; }

    public String getSelectedGameId() { return selectedGameId; }
    public void setSelectedGameId(String selectedGameId) { this.selectedGameId = selectedGameId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
