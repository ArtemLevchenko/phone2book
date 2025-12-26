package com.redfury.phone2book.model;

import lombok.Data;

/**
 * Data Transfer Object representing a parsed command from the user.
 *
 * <p>Fields:</p>
 * <ul>
 *     <li>{@code action} - The type of action (ADD, GET, DELETE, UPDATE)</li>
 *     <li>{@code name} - The name of the contact</li>
 *     <li>{@code phone} - The phone number of the contact (used for ADD and UPDATE)</li>
 * </ul>
 */
@Data
public class CommandDTO {
    private String action;
    private String name;
    private String phone;
}
