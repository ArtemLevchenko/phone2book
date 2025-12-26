package com.redfury.phone2book.service.matcher;

import com.redfury.phone2book.exception.LlmParseException;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Utility class for extracting and validating contact information from user prompts.
 * Provides methods to extract names and phone numbers, and validate phone formats.
 */
public class ContactInformationMatcher {

    /** Regex pattern to match phone numbers (at least 3 digits). */
    private static final Pattern PHONE_PATTERN =
            Pattern.compile("\\b\\d{3,}\\b");

    /** Regex pattern to match contact names after commands (add, delete, update, for). */
    private static final Pattern NAME_PATTERN =
            Pattern.compile(
                    "(add|delete|update|for)\\s+(?<name>\\w+)",
                    Pattern.CASE_INSENSITIVE
            );
    /**
     * Extracts the contact name from the given prompt.
     *
     * @param prompt the input string from the user
     * @return the extracted contact name
     * @throws LlmParseException if no name can be extracted
     */
    public static String extractName(String prompt) {
        Matcher nameMatcher = ContactInformationMatcher.NAME_PATTERN.matcher(prompt);
        if (nameMatcher.find()) {
            return nameMatcher.group("name");
        }
        throw new LlmParseException("Extract name failed. Please try again.");
    }

    /**
     * Extracts the phone number from the given prompt.
     *
     * @param prompt the input string from the user
     * @return the extracted phone number
     * @throws LlmParseException if no phone number can be extracted
     */
    public static String extractPhone(String prompt) {
        Matcher phoneMatcher = ContactInformationMatcher.PHONE_PATTERN.matcher(prompt);
        if (phoneMatcher.find()) {
            return phoneMatcher.group();
        }
        throw new LlmParseException("Extract phone failed. Please try again.");
    }

    /**
     * Validates whether the provided string matches the phone number pattern.
     *
     * @param phone the phone number string
     * @return true if valid, false otherwise
     */
    public static boolean isValidPhoneNumber(String phone) {
        Matcher phoneMatcher = ContactInformationMatcher.PHONE_PATTERN.matcher(phone);
        return phoneMatcher.find();
    }


}
