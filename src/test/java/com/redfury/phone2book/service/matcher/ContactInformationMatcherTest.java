package com.redfury.phone2book.service.matcher;

import com.redfury.phone2book.exception.LlmParseException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class ContactInformationMatcherTest {

    // ---------------------- extractName ----------------------
    @Test
    void extractName_validAdd_shouldReturnName() {
        String prompt = "Add John 12345";
        String name = ContactInformationMatcher.extractName(prompt);
        assertThat(name).isEqualTo("John");
    }

    @Test
    void extractName_validDelete_shouldReturnName() {
        String prompt = "Delete Joanna";
        String name = ContactInformationMatcher.extractName(prompt);
        assertThat(name).isEqualTo("Joanna");
    }

    @Test
    void extractName_validFor_shouldReturnName() {
        String prompt = "for Alex";
        String name = ContactInformationMatcher.extractName(prompt);
        assertThat(name).isEqualTo("Alex");
    }

    @Test
    void extractName_invalidPrompt_shouldThrow() {
        String prompt = "Hello world";
        assertThatThrownBy(() -> ContactInformationMatcher.extractName(prompt))
                .isInstanceOf(LlmParseException.class)
                .hasMessageContaining("Extract name failed");
    }

    // ---------------------- extractPhone ----------------------
    @Test
    void extractPhone_validNumber_shouldReturnPhone() {
        String prompt = "Add John 123456789";
        String phone = ContactInformationMatcher.extractPhone(prompt);
        assertThat(phone).isEqualTo("123456789");
    }

    @Test
    void extractPhone_multipleNumbers_shouldReturnFirst() {
        String prompt = "Update John phone 555 666";
        String phone = ContactInformationMatcher.extractPhone(prompt);
        assertThat(phone).isEqualTo("555");
    }

    @Test
    void extractPhone_invalidPrompt_shouldThrow() {
        String prompt = "Add John with no phone";
        assertThatThrownBy(() -> ContactInformationMatcher.extractPhone(prompt))
                .isInstanceOf(LlmParseException.class)
                .hasMessageContaining("Extract phone failed");
    }

    // ---------------------- isValidPhoneNumber ----------------------
    @Test
    void isValidPhoneNumber_valid_shouldReturnTrue() {
        assertThat(ContactInformationMatcher.isValidPhoneNumber("12345")).isTrue();
        assertThat(ContactInformationMatcher.isValidPhoneNumber("987654321")).isTrue();
    }

    @Test
    void isValidPhoneNumber_invalid_shouldReturnFalse() {
        assertThat(ContactInformationMatcher.isValidPhoneNumber("abc123")).isFalse();
        assertThat(ContactInformationMatcher.isValidPhoneNumber("phone")).isFalse();
        assertThat(ContactInformationMatcher.isValidPhoneNumber("")).isFalse();
    }
}


