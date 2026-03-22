package com.arcadehub.engine.event;

import com.arcadehub.common.domain.Move;
import com.arcadehub.common.domain.Outcome;
import com.arcadehub.common.domain.PlayerId;

/**
 * Events emitted by the MatchRunner during a match.
 * Used with Observer pattern to notify listeners.
 */
public sealed interface MatchEvent {

    record MatchStarted(String gameId, PlayerId player1, PlayerId player2) implements MatchEvent {}

    record TurnStarted(PlayerId player, int turnNumber) implements MatchEvent {}

    record MoveMade(PlayerId player, Move move, Object newState) implements MatchEvent {}

    record InvalidMoveAttempted(PlayerId player, Move move, String reason) implements MatchEvent {}

    record MatchEnded(Outcome outcome, int totalMoves) implements MatchEvent {}
}
