package com.redfury.phone2book.exception;

/**
 * Exception thrown when the provided contact data is invalid.
 * <p>
 * This can occur when required fields are missing or the phone number
 * does not meet the expected format.
 */
public class InvalidContactDataException extends RuntimeException {
    /**
     * Constructs a new {@code InvalidContactDataException} with the specified detail message.
     *
     * @param message the detail message explaining why the contact data is invalid
     */
    public InvalidContactDataException(String message) {
        super(message);
    }
}
