package com.redfury.phone2book.exception.handler;

import com.redfury.phone2book.exception.*;
import com.redfury.phone2book.model.CommandResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Global exception handler for the Phone2Book API.
 * <p>
 * Catches exceptions thrown by controllers and services,
 * and converts them into meaningful HTTP responses with
 * appropriate status codes and messages.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {


    /**
     * Handles LLM service unavailability exceptions.
     *
     * @param ex the {@link LlmUnavailableException} thrown when the LLM service is down
     * @return a 503 Service Unavailable response with error message
     */
    @ExceptionHandler(LlmUnavailableException.class)
    public ResponseEntity<CommandResponse> handleLlmUnavailable(LlmUnavailableException ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new CommandResponse(ex.getMessage(), null));
    }

    /**
     * Handles LLM parsing exceptions.
     *
     * @param ex the {@link LlmParseException} thrown when parsing LLM output fails
     * @return a 422 Unprocessable Entity response with error message
     */
    @ExceptionHandler(LlmParseException.class)
    public ResponseEntity<CommandResponse> handleLlmParse(LlmParseException ex) {
        return ResponseEntity.unprocessableEntity()
                .body(new CommandResponse(ex.getMessage(), null));
    }

    /**
     * Handles unknown command exceptions.
     *
     * @param ex the {@link UnknownCommandException} thrown when the user command is not recognized
     * @return a 400 Bad Request response with error message
     */
    @ExceptionHandler(UnknownCommandException.class)
    public ResponseEntity<CommandResponse> handleUnknownCommand(UnknownCommandException ex) {
        return ResponseEntity.badRequest()
                .body(new CommandResponse(ex.getMessage(), null));
    }

    /**
     * Handles contact not found exceptions.
     *
     * @param ex the {@link ContactNotFoundException} thrown when a requested contact does not exist
     * @return a 404 Not Found response with error message
     */
    @ExceptionHandler(ContactNotFoundException.class)
    public ResponseEntity<CommandResponse> handleContactNotFound(ContactNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new CommandResponse(ex.getMessage(), null));
    }

    /**
     * Handles invalid contact data exceptions.
     *
     * @param ex the {@link InvalidContactDataException} thrown when contact data is invalid
     * @return a 400 Bad Request response with error message
     */
    @ExceptionHandler(InvalidContactDataException.class)
    public ResponseEntity<CommandResponse> handleInvalidData(InvalidContactDataException ex) {
        return ResponseEntity.badRequest()
                .body(new CommandResponse(ex.getMessage(), null));
    }

    /**
     * Handles any other unexpected exceptions.
     *
     * @param ex the {@link Exception} thrown unexpectedly
     * @return a 500 Internal Server Error response with generic error message
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<CommandResponse> handleGeneric(Exception ex) {
        return ResponseEntity.internalServerError()
                .body(new CommandResponse("Unexpected error occurred", null));
    }
}
