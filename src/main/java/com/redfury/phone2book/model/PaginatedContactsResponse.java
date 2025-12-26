package com.redfury.phone2book.model;

import java.util.List;


/**
 * Represents a paginated response of contacts for the Phone2Book application.
 *
 * @param contacts      the list of contacts on the current page
 * @param totalPages    the total number of pages available
 * @param totalElements the total number of contacts across all pages
 * @param currentPage   the current page number
 */
public record PaginatedContactsResponse(
        List<ContactDTO> contacts,
        int totalPages,
        long totalElements,
        int currentPage
) {}
