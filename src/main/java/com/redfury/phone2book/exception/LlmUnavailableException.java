package com.redfury.phone2book.exception;

/**
 * Exception thrown when the LLM service is unavailable or cannot be reached.
 * <p>
 * This may occur due to network issues, service downtime, or misconfiguration.
 * It signals that the system cannot process LLM requests at the moment.
 */
public class LlmUnavailableException extends RuntimeException {
    /**
     * Constructs a new {@code LlmUnavailableException} with the specified detail message.
     *
     * @param message the detail message describing the unavailability reason
     */
    public LlmUnavailableException(String message) {
        super(message);
    }
}

