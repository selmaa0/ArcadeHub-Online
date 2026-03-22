package com.arcadehub.engine;

import com.arcadehub.common.domain.*;
import com.arcadehub.engine.event.MatchEvent;
import com.arcadehub.engine.event.MatchListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Authoritative match runner that validates moves and manages game state.
 * Uses the Observer pattern to emit MatchEvents to listeners.
 *
 * @param <M> Move type
 * @param <S> State type
 */
public class MatchRunner<M, S> {

    private static final Logger log = LoggerFactory.getLogger(MatchRunner.class);

    private final Game<M, S> game;
    private final PlayerId player1;
    private final PlayerId player2;
    private final List<MatchListener> listeners = new CopyOnWriteArrayList<>();

    private S currentState;
    private Outcome outcome;
    private boolean started;

    public MatchRunner(Game<M, S> game, PlayerId player1, PlayerId player2) {
        this.game = Objects.requireNonNull(game);
        this.player1 = Objects.requireNonNull(player1);
        this.player2 = Objects.requireNonNull(player2);
    }

    /**
     * Registers a listener to receive match events.
     */
    public void addListener(MatchListener listener) {
        listeners.add(listener);
    }

    /**
     * Removes a previously registered listener.
     */
    public void removeListener(MatchListener listener) {
        listeners.remove(listener);
    }

    /**
     * Starts the match by initializing the game state.
     */
    public synchronized void start() {
        if (started) {
            throw new IllegalStateException("Match already started");
        }
        started = true;
        currentState = game.initialState();
        emit(new MatchEvent.MatchStarted(game.id(), player1, player2));

        GameState gs = (GameState) currentState;
        gs.getCurrentPlayer().ifPresent(p ->
                emit(new MatchEvent.TurnStarted(p, gs.getMoveCount() + 1)));
    }

    /**
     * Submits a move from a player. The move is validated against current state.
     *
     * @param playerId the player submitting the move
     * @param move     the move to apply
     * @return true if the move was accepted, false if rejected
     */
    public synchronized boolean submitMove(PlayerId playerId, M move) {
        if (!started) {
            throw new IllegalStateException("Match has not started");
        }
        if (outcome != null) {
            throw new IllegalStateException("Match is already over");
        }

        // Validate it's this player's turn
        GameState gs = (GameState) currentState;
        if (!gs.getCurrentPlayer().map(playerId::equals).orElse(false)) {
            emit(new MatchEvent.InvalidMoveAttempted(playerId, (Move) move, "Not your turn"));
            return false;
        }

        // Validate move is legal
        List<M> legal = game.legalMoves(currentState, playerId);
        if (!legal.contains(move)) {
            emit(new MatchEvent.InvalidMoveAttempted(playerId, (Move) move, "Illegal move"));
            return false;
        }

        // Apply move
        try {
            currentState = game.applyMove(currentState, move);
        } catch (Exception e) {
            log.error("Error applying move: {}", e.getMessage(), e);
            emit(new MatchEvent.InvalidMoveAttempted(playerId, (Move) move, e.getMessage()));
            return false;
        }

        emit(new MatchEvent.MoveMade(playerId, (Move) move, currentState));

        // Check outcome
        outcome = game.checkOutcome(currentState);
        if (outcome != null) {
            GameState afterGs = (GameState) currentState;
            emit(new MatchEvent.MatchEnded(outcome, afterGs.getMoveCount()));
        } else {
            GameState afterGs = (GameState) currentState;
            afterGs.getCurrentPlayer().ifPresent(p ->
                    emit(new MatchEvent.TurnStarted(p, afterGs.getMoveCount() + 1)));
        }

        return true;
    }

    /**
     * Aborts the match with the given reason.
     */
    public synchronized void abort(String reason) {
        if (outcome != null) return;
        outcome = Outcome.aborted(reason);
        GameState gs = (GameState) currentState;
        emit(new MatchEvent.MatchEnded(outcome, gs != null ? gs.getMoveCount() : 0));
    }

    public synchronized S getCurrentState() {
        return currentState;
    }

    public synchronized Outcome getOutcome() {
        return outcome;
    }

    public synchronized boolean isOver() {
        return outcome != null;
    }

    public boolean isStarted() {
        return started;
    }

    public Game<M, S> getGame() {
        return game;
    }

    public PlayerId getPlayer1() {
        return player1;
    }

    public PlayerId getPlayer2() {
        return player2;
    }

    private void emit(MatchEvent event) {
        for (MatchListener listener : listeners) {
            try {
                listener.onEvent(event);
            } catch (Exception e) {
                log.warn("Listener threw exception on event {}: {}", event, e.getMessage());
            }
        }
    }
}
