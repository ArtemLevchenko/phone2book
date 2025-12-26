package com.redfury.phone2book.exception;

/**
 * Exception thrown when a contact is not found in the phone book.
 * <p>
 * This exception can be used to indicate that an operation (such as GET, UPDATE, or DELETE)
 * failed because the specified contact does not exist.
 */
public class ContactNotFoundException extends RuntimeException {

    /**
     * Constructs a new {@code ContactNotFoundException} with a message
     * indicating that the contact with the given name was not found.
     *
     * @param name the name of the contact that was not found
     */
    public ContactNotFoundException(String name) {
        super("Contact not found: " + name);
    }

    /**
     * Constructs a new {@code ContactNotFoundException} with a message
     * indicating that the contact with the given name was not found
     * for a specific action.
     *
     * @param name   the name of the contact that was not found
     * @param action the action that was attempted (e.g., GET, UPDATE, DELETE)
     */
    public ContactNotFoundException(String name, String action) {
        super("Contact not found: " + name + " for action: " + action);
    }
}
