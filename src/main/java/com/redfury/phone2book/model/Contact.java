package com.redfury.phone2book.model;

import jakarta.persistence.*;
import lombok.Data;

/**
 * Entity representing a contact in the Phone2Book application.
 * Maps to the "contact" table in the database.
 */
@Entity
@Data
@Table(name = "contact")
public class Contact {
    /** The unique identifier of the contact. Auto-generated. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    /** The name of the contact. */
    private String name;
    /** The phone number of the contact. Maps to "phone_number" column. */
    @Column(name = "phone_number")
    private String phoneNumber;

    public Contact() {
    }

}
