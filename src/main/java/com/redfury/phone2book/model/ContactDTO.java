package com.redfury.phone2book.model;

/**
 * Data Transfer Object (DTO) representing a contact in the phone book.
 *
 * <p>Fields:</p>
 * <ul>
 *     <li>{@code id} - Unique identifier of the contact</li>
 *     <li>{@code name} - Name of the contact</li>
 *     <li>{@code phoneNumber} - Phone number of the contact</li>
 * </ul>
 */
public record ContactDTO(Long id, String name, String phoneNumber) {
}
