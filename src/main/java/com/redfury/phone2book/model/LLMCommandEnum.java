package com.redfury.phone2book.model;

/**
 * Enum representing the possible commands that can be parsed and executed
 * by the phone book application through the LLM (Language Model) interface.
 *
 * <ul>
 *     <li>{@link #ADD} - Add a new contact</li>
 *     <li>{@link #UPDATE} - Update an existing contact's phone number</li>
 *     <li>{@link #DELETE} - Delete a contact</li>
 *     <li>{@link #GET} - Retrieve contact information</li>
 * </ul>
 */
public enum LLMCommandEnum {
    ADD, UPDATE, DELETE, GET;
}
