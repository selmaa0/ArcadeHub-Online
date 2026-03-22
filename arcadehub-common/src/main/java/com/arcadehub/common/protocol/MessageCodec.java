package com.arcadehub.common.protocol;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Encodes and decodes protocol messages to/from JSONL format.
 * JSONL = one JSON object per line, newline-delimited.
 */
public final class MessageCodec {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .setSerializationInclusion(JsonInclude.Include.NON_NULL)
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private MessageCodec() {}

    /**
     * Serializes a message to a single-line JSON string (no trailing newline).
     */
    public static String encode(Message message) {
        try {
            return MAPPER.writeValueAsString(message);
        } catch (JsonProcessingException e) {
            throw new ProtocolException("Failed to encode message", e);
        }
    }

    /**
     * Deserializes a single-line JSON string into a Message.
     */
    public static Message decode(String json) {
        try {
            return MAPPER.readValue(json.trim(), Message.class);
        } catch (JsonProcessingException e) {
            throw new ProtocolException("Failed to decode message: " + json, e);
        }
    }

    /**
     * Returns the shared ObjectMapper for advanced usage (e.g., converting move payloads).
     */
    public static ObjectMapper mapper() {
        return MAPPER;
    }
}
