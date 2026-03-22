package com.arcadehub.common.protocol.server;

import com.arcadehub.common.protocol.Message;
import com.fasterxml.jackson.annotation.JsonTypeName;

import java.util.List;

@JsonTypeName("LEADERBOARD")
public class LeaderboardMessage extends Message {

    private String gameId;
    private List<LeaderboardEntry> entries;

    public LeaderboardMessage() {}

    public LeaderboardMessage(String requestId, String gameId, List<LeaderboardEntry> entries) {
        super(requestId);
        this.gameId = gameId;
        this.entries = entries;
    }

    public String getGameId() { return gameId; }
    public void setGameId(String gameId) { this.gameId = gameId; }

    public List<LeaderboardEntry> getEntries() { return entries; }
    public void setEntries(List<LeaderboardEntry> entries) { this.entries = entries; }

    public static class LeaderboardEntry {
        private int rank;
        private String username;
        private int rating;
        private int wins;
        private int losses;
        private int draws;

        public LeaderboardEntry() {}

        public LeaderboardEntry(int rank, String username, int rating, int wins, int losses, int draws) {
            this.rank = rank;
            this.username = username;
            this.rating = rating;
            this.wins = wins;
            this.losses = losses;
            this.draws = draws;
        }

        public int getRank() { return rank; }
        public void setRank(int rank) { this.rank = rank; }

        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }

        public int getRating() { return rating; }
        public void setRating(int rating) { this.rating = rating; }

        public int getWins() { return wins; }
        public void setWins(int wins) { this.wins = wins; }

        public int getLosses() { return losses; }
        public void setLosses(int losses) { this.losses = losses; }

        public int getDraws() { return draws; }
        public void setDraws(int draws) { this.draws = draws; }
    }
}
