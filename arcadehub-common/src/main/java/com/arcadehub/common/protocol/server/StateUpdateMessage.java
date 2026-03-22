package com.arcadehub.common.protocol.server;

import com.arcadehub.common.protocol.Message;
import com.fasterxml.jackson.annotation.JsonTypeName;

import java.util.List;
import java.util.Map;

@JsonTypeName("STATE_UPDATE")
public class StateUpdateMessage extends Message {

    private String code;
    private Map<String, Object> state;
    private String whoseTurn;
    private List<Map<String, Object>> legalMovesForYou;

    public StateUpdateMessage() {}

    public StateUpdateMessage(String requestId, String code, Map<String, Object> state,
                               String whoseTurn, List<Map<String, Object>> legalMovesForYou) {
        super(requestId);
        this.code = code;
        this.state = state;
        this.whoseTurn = whoseTurn;
        this.legalMovesForYou = legalMovesForYou;
    }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public Map<String, Object> getState() { return state; }
    public void setState(Map<String, Object> state) { this.state = state; }

    public String getWhoseTurn() { return whoseTurn; }
    public void setWhoseTurn(String whoseTurn) { this.whoseTurn = whoseTurn; }

    public List<Map<String, Object>> getLegalMovesForYou() { return legalMovesForYou; }
    public void setLegalMovesForYou(List<Map<String, Object>> legalMovesForYou) { this.legalMovesForYou = legalMovesForYou; }
}
