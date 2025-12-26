package com.redfury.phone2book.exception;

/**
 * Exception thrown when a user issues a command that is not recognized
 * or supported by the phone book system.
 */
public class UnknownCommandException extends RuntimeException {
    /**
     * Constructs a new {@code UnknownCommandException} with a detail message
     * indicating the unrecognized command.
     *
     * @param command the command string that is unknown or unsupported
     */
    public UnknownCommandException(String command) {
        super("Unknown command: " + command);
    }
}
