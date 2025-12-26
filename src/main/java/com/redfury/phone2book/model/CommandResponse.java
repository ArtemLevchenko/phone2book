package com.redfury.phone2book.model;

import java.util.List;

/**
 * Represents the response returned by the phone book API for a command.
 *
 * <p>Fields:</p>
 * <ul>
 *     <li>{@code message} - A textual message describing the result of the command (e.g., success or error)</li>
 *     <li>{@code contacts} - A list of {@link ContactDTO} objects returned by the command, can be empty or null</li>
 * </ul>
 */
public record CommandResponse(
        String message,
        List<ContactDTO> contacts
) {}
