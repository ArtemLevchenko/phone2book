package com.redfury.phone2book.controller;

import com.redfury.phone2book.exception.UnknownCommandException;
import com.redfury.phone2book.model.*;
import com.redfury.phone2book.service.ContactService;
import com.redfury.phone2book.service.LlmService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 * REST controller for managing the phone book.
 * <p>
 * Provides endpoints to process natural language commands (add, get, delete, update)
 * and to retrieve paginated contact lists.
 */
@RestController
@RequestMapping("/v1/api")
public class PhoneBookController {

    private final LlmService llmService;
    private final ContactService contactService;

    public PhoneBookController(LlmService llmService, ContactService contactService) {
        this.llmService = llmService;
        this.contactService = contactService;
    }

    /**
     * Handles a natural language command to add, get, delete, or update a contact.
     *
     * @param prompt the natural language command, e.g., "Add John 123456"
     * @return a {@link CommandResponse} containing the operation result message
     *         and any relevant contact data
     * @throws UnknownCommandException if the command cannot be recognized
     */
    @PostMapping("/command")
    public ResponseEntity<CommandResponse> handleCommand(@RequestBody String prompt) {

        CommandDTO cmd = llmService.parse(prompt);
        StringBuilder response = new StringBuilder();
        List<ContactDTO> responseData = new ArrayList<>();

        switch (LLMCommandEnum.valueOf(cmd.getAction())) {

            case LLMCommandEnum.ADD -> {
                Contact contact = contactService.addContact(cmd.getName(), cmd.getPhone());
                responseData.add(new ContactDTO(contact.getId(), contact.getName(), contact.getPhoneNumber()));
                response.append("Contact added successfully");
            }

            case LLMCommandEnum.GET -> {
                var contactList = contactService.search(cmd.getName());
                for (Contact contact : contactList) {
                    responseData.add(new ContactDTO(contact.getId(), contact.getName(), contact.getPhoneNumber()));
                }
                response.append("Contact found successfully");
            }

            case LLMCommandEnum.DELETE -> {
                contactService.delete(cmd.getName(), cmd.getPhone());
                response.append("Contact deleted successfully");
            }

            case LLMCommandEnum.UPDATE -> {
                contactService.update(cmd.getName(), cmd.getPhone());
                response.append("Contact updated successfully");
            }

            default -> throw new UnknownCommandException(cmd.getAction());
        }

        return ResponseEntity.ok(
                new CommandResponse(
                        response.toString(),
                        responseData
                )
        );
    }

    /**
     * Returns a paginated list of all contacts.
     *
     * @param page the page number to retrieve (0-based)
     * @param size the number of contacts per page
     * @return a {@link PaginatedContactsResponse} containing the contacts,
     *         total pages, total elements, and current page number
     */
    @GetMapping("/contacts")
    public ResponseEntity<PaginatedContactsResponse> getContacts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        var contactsPage = contactService.getContacts(page, size);

        List<ContactDTO> responseData = new ArrayList<>();
        for (Contact contact : contactsPage.getContent()) {
            responseData.add(new ContactDTO(contact.getId(), contact.getName(), contact.getPhoneNumber()));
        }

        return ResponseEntity.ok(
                new PaginatedContactsResponse(
                        responseData,
                        contactsPage.getTotalPages(),
                        contactsPage.getTotalElements(),
                        contactsPage.getNumber()
                )
        );
    }

}
