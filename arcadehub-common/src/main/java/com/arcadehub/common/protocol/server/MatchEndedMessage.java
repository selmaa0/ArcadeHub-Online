package com.arcadehub.common.protocol.server;

import com.arcadehub.common.protocol.Message;
import com.fasterxml.jackson.annotation.JsonTypeName;

import java.util.Map;

@JsonTypeName("MATCH_ENDED")
public class MatchEndedMessage extends Message {

    private String code;
    private String result;
    private String winner;
    private String reason;
    private Map<String, Integer> ratingsDelta;

    public MatchEndedMessage() {}

    public MatchEndedMessage(String requestId, String code, String result,
                              String winner, String reason, Map<String, Integer> ratingsDelta) {
        super(requestId);
        this.code = code;
        this.result = result;
        this.winner = winner;
        this.reason = reason;
        this.ratingsDelta = ratingsDelta;
    }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getResult() { return result; }
    public void setResult(String result) { this.result = result; }

    public String getWinner() { return winner; }
    public void setWinner(String winner) { this.winner = winner; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public Map<String, Integer> getRatingsDelta() { return ratingsDelta; }
    public void setRatingsDelta(Map<String, Integer> ratingsDelta) { this.ratingsDelta = ratingsDelta; }
}
