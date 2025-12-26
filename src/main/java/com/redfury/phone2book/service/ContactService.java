package com.redfury.phone2book.service;

import com.redfury.phone2book.service.matcher.ContactInformationMatcher;
import com.redfury.phone2book.exception.ContactNotFoundException;
import com.redfury.phone2book.exception.InvalidContactDataException;
import com.redfury.phone2book.model.Contact;
import com.redfury.phone2book.model.LLMCommandEnum;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

/**
 * Service layer for managing {@link Contact} entities.
 * Handles CRUD operations, validation, and optional filtering by phone number.
 */
@Service
public class ContactService {

    private final ContactRepository repository;

    public ContactService(ContactRepository repository) {
        this.repository = repository;
    }

    /**
     * Adds a new contact.
     *
     * @param name  the contact name
     * @param phone the contact phone number
     * @return the saved {@link Contact}
     * @throws InvalidContactDataException if name or phone is null/blank or phone is invalid
     */
    @Transactional
    public Contact addContact(String name, String phone) {
        if(Objects.isNull(name) || Objects.isNull(phone)) {
            throw new InvalidContactDataException("Error in adding contact data. Some fields are missing.");
        }
        if (!ContactInformationMatcher.isValidPhoneNumber(phone)) {
            throw new InvalidContactDataException("Phone number is invalid: " + phone);
        }
        if (repository.existsByNameIgnoreCase(name)) {
            throw new InvalidContactDataException(
                    "Contact with name '" + name + "' already exists"
            );
        }
        Contact contact = new Contact();
        contact.setName(name);
        contact.setPhoneNumber(phone);
        return repository.save(contact);
    }

    /**
     * Updates the phone number of contacts matching the given name.
     *
     * @param name  the name of the contact(s) to update
     * @param phone the new phone number
     * @throws InvalidContactDataException if name or phone is invalid
     * @throws ContactNotFoundException    if no contacts were updated
     */
    @Transactional
    public void update(String name, String phone) {

        if (Objects.isNull(phone) || phone.isBlank()) {
            throw new InvalidContactDataException("Phone number is empty");
        }

        if (!ContactInformationMatcher.isValidPhoneNumber(phone)) {
            throw new InvalidContactDataException("Phone number is invalid: " + phone);
        }

        if (Objects.isNull(name) || name.isBlank()) {
            throw new InvalidContactDataException("Contact name is empty");
        }

        int countUpdatedRows = repository.updatePhoneByName(name, phone);

        if (countUpdatedRows == 0) {
            throw new ContactNotFoundException(name, String.valueOf(LLMCommandEnum.UPDATE));
        }
    }

    /**
     * Deletes contacts by name and optionally phone number.
     *
     * @param name  the contact name to delete
     * @param phone the optional phone number; if null, deletes all contacts with the name
     * @throws InvalidContactDataException if name is null or blank
     * @throws ContactNotFoundException    if no contacts were deleted
     */
    @Transactional
    public void delete(String name, String phone) {

        if (Objects.isNull(name) || name.isBlank()) {
            throw new InvalidContactDataException("Contact name is empty");
        }

        int removedContacts = repository.deleteByParams(name, phone);

        if (removedContacts == 0) {
            throw new ContactNotFoundException(name, String.valueOf(LLMCommandEnum.DELETE));
        }
    }

    /**
     * Searches contacts by name (case-insensitive, partial match).
     *
     * @param name the name to search for
     * @return list of matching contacts
     * @throws ContactNotFoundException if no contacts match
     */
    public List<Contact> search(String name) {
        var resultList = repository.findByNameContainingIgnoreCase(name);
        if (resultList.isEmpty()) {
            throw new ContactNotFoundException(name);
        }
        return resultList;
    }

    /**
     * Returns a paginated list of all contacts.
     *
     * @param page the page number (0-based)
     * @param size the page size
     * @return a {@link Page} containing contacts for the requested page
     */
    public Page<Contact> getContacts(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return repository.findAll(pageable);
    }
}
