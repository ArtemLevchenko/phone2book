package com.redfury.phone2book.service;

import com.redfury.phone2book.model.Contact;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Repository interface for managing {@link Contact} entities.
 * Provides methods for standard CRUD operations, as well as custom
 * methods for deleting and updating contacts by name and phone number.
 */
public interface ContactRepository extends JpaRepository<Contact, Long> {
    /**
     * Finds all contacts where the name contains the given substring (case-insensitive).
     *
     * @param name the substring to search for in contact names
     * @return list of matching contacts
     */
    List<Contact> findByNameContainingIgnoreCase(String name);

    /**
     * Deletes contacts matching the given name and, optionally, the given phone number.
     * If {@code phone} is null, all contacts with the matching name are deleted.
     *
     * @param name  the name of the contact to delete
     * @param phone the phone number of the contact to delete (optional)
     * @return the number of rows affected
     */
    @Modifying
    @Query("""
        DELETE FROM Contact c 
        WHERE lower(c.name) = lower(:name)
        AND (:phone IS NULL OR c.phoneNumber = :phone)
    """)
    int deleteByParams(@Param("name") String name, @Param("phone") String phone);

    /**
     * Updates the phone number of all contacts with the given name (case-insensitive).
     *
     * @param name  the name of the contact(s) to update
     * @param phone the new phone number to set
     * @return the number of rows affected
     */
    @Modifying
    @Query("""
        UPDATE Contact c
        SET c.phoneNumber = :phone
        WHERE lower(c.name) = lower(:name)
    """)
    int updatePhoneByName(
            @Param("name") String name,
            @Param("phone") String phone
    );

    /**
     * Checks whether a contact with the given name already exists.
     * <p>
     * The comparison is case-insensitive.
     *
     * @param name the contact name to check
     * @return {@code true} if at least one contact with the given name exists,
     *         {@code false} otherwise
     */
    boolean existsByNameIgnoreCase(String name);
}
