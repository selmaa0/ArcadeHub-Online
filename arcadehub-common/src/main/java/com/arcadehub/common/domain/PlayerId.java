package com.arcadehub.common.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Objects;
import java.util.UUID;

/**
 * Represents a unique player identifier.
 * Used to distinguish between players in multiplayer games.
 */
public final class PlayerId {
    
    private final String value;
    
    private PlayerId(String value) {
        this.value = Objects.requireNonNull(value, "Player ID cannot be null");
    }
    
    /**
     * Creates a new unique player ID.
     * 
     * @return new PlayerId with random UUID
     */
    public static PlayerId generate() {
        return new PlayerId(UUID.randomUUID().toString());
    }
    
    /**
     * Creates a PlayerId from an existing string value.
     * Used for deserialization and testing.
     * 
     * @param value the player ID string
     * @return PlayerId instance
     */
    @JsonCreator
    public static PlayerId of(String value) {
        return new PlayerId(value);
    }
    
    /**
     * Gets the string value of this player ID.
     * 
     * @return player ID string
     */
    @JsonValue
    public String value() {
        return value;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        PlayerId other = (PlayerId) obj;
        return value.equals(other.value);
    }
    
    @Override
    public int hashCode() {
        return value.hashCode();
    }
    
    @Override
    public String toString() {
        return value.substring(0, Math.min(8, value.length()));
    }
}
