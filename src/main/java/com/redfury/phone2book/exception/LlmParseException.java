package com.redfury.phone2book.exception;

/**
 * Exception thrown when a prompt from the user could not be parsed correctly by the LLM.
 */
public class LlmParseException extends RuntimeException {
    /**
     * Constructs a new {@code LlmParseException} with the specified detail message.
     *
     * @param message the detail message explaining why the parsing failed
     */
    public LlmParseException(String message) {
        super(message);
    }
}
