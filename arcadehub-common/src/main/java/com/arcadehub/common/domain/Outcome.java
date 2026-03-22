package com.arcadehub.common.domain;

import java.util.Optional;

/**
 * Represents the outcome of a game.
 */
public final class Outcome {
    
    public enum Result {
        WIN,
        LOSS,
        DRAW,
        ABORTED
    }
    
    private final Result result;
    private final PlayerId winner;
    private final String reason;
    
    private Outcome(Result result, PlayerId winner, String reason) {
        this.result = result;
        this.winner = winner;
        this.reason = reason;
    }
    
    /**
     * Creates a win outcome for the specified player.
     * 
     * @param winner the player who won
     * @param winReason description of how the win occurred
     * @return win outcome
     */
    public static Outcome win(PlayerId winner, String winReason) {
        return new Outcome(Result.WIN, winner, winReason);
    }
    
    /**
     * Creates a draw outcome.
     * 
     * @param drawReason description of why the game ended in a draw
     * @return draw outcome
     */
    public static Outcome draw(String drawReason) {
        return new Outcome(Result.DRAW, null, drawReason);
    }
    
    /**
     * Creates an aborted outcome (e.g., due to disconnection).
     * 
     * @param abortReason description of why the game was aborted
     * @return aborted outcome
     */
    public static Outcome aborted(String abortReason) {
        return new Outcome(Result.ABORTED, null, abortReason);
    }
    
    /**
     * Gets the result type.
     * 
     * @return the result
     */
    public Result getResult() {
        return result;
    }
    
    /**
     * Gets the winner, if any.
     * 
     * @return optional winner
     */
    public Optional<PlayerId> getWinner() {
        return Optional.ofNullable(winner);
    }
    
    /**
     * Gets the reason for the outcome.
     * 
     * @return outcome description
     */
    public String getReason() {
        return reason;
    }
    
    /**
     * Checks if the outcome is a win for the specified player.
     * 
     * @param player the player to check
     * @return true if this player won
     */
    public boolean isWinFor(PlayerId player) {
        return result == Result.WIN && winner.equals(player);
    }
    
    /**
     * Checks if the outcome is a loss for the specified player.
     * 
     * @param player the player to check
     * @return true if this player lost
     */
    public boolean isLossFor(PlayerId player) {
        return result == Result.WIN && !winner.equals(player);
    }
    
    /**
     * Checks if the outcome is a draw.
     * 
     * @return true if the game ended in a draw
     */
    public boolean isDraw() {
        return result == Result.DRAW;
    }
    
    /**
     * Checks if the game was aborted.
     * 
     * @return true if the game was aborted
     */
    public boolean isAborted() {
        return result == Result.ABORTED;
    }
    
    @Override
    public String toString() {
        switch (result) {
            case WIN:
                return "Win for " + winner + ": " + reason;
            case DRAW:
                return "Draw: " + reason;
            case ABORTED:
                return "Aborted: " + reason;
            default:
                return "Unknown outcome";
        }
    }
}
