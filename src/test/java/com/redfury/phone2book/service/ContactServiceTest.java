package com.redfury.phone2book.service;

import com.redfury.phone2book.exception.ContactNotFoundException;
import com.redfury.phone2book.exception.InvalidContactDataException;
import com.redfury.phone2book.model.Contact;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.data.domain.*;

import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class ContactServiceTest {

    @Mock
    private ContactRepository repository;

    @InjectMocks
    private ContactService contactService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    // ----------------------- ADD -----------------------
    @Test
    void addContact_validData_shouldSave() {
        Contact contact = new Contact();
        contact.setName("John");
        contact.setPhoneNumber("12345");

        when(repository.save(any(Contact.class))).thenReturn(contact);

        Contact result = contactService.addContact("John", "12345");
        assertThat(result.getName()).isEqualTo("John");
        assertThat(result.getPhoneNumber()).isEqualTo("12345");
        verify(repository).save(any(Contact.class));
    }

    @Test
    void addContact_missingData_shouldThrow() {
        assertThatThrownBy(() -> contactService.addContact(null, "12345"))
                .isInstanceOf(InvalidContactDataException.class);

        assertThatThrownBy(() -> contactService.addContact("John", null))
                .isInstanceOf(InvalidContactDataException.class);
    }

    @Test
    void addContact_invalidPhone_shouldThrow() {
        assertThatThrownBy(() -> contactService.addContact("John", "abc"))
                .isInstanceOf(InvalidContactDataException.class);
    }

    // ----------------------- UPDATE -----------------------
    @Test
    void update_valid_shouldCallRepository() {
        when(repository.updatePhoneByName("John", "55555")).thenReturn(1);
        contactService.update("John", "55555");
        verify(repository).updatePhoneByName("John", "55555");
    }

    @Test
    void update_noRows_shouldThrow() {
        when(repository.updatePhoneByName("John", "55555")).thenReturn(0);
        assertThatThrownBy(() -> contactService.update("John", "55555"))
                .isInstanceOf(ContactNotFoundException.class);
    }

    @Test
    void update_invalidData_shouldThrow() {
        assertThatThrownBy(() -> contactService.update("", "55555"))
                .isInstanceOf(InvalidContactDataException.class);
        assertThatThrownBy(() -> contactService.update("John", ""))
                .isInstanceOf(InvalidContactDataException.class);
        assertThatThrownBy(() -> contactService.update("John", "abc"))
                .isInstanceOf(InvalidContactDataException.class);
    }

    // ----------------------- DELETE -----------------------
    @Test
    void delete_valid_shouldCallRepository() {
        when(repository.deleteByParams("John", "12345")).thenReturn(1);
        contactService.delete("John", "12345");
        verify(repository).deleteByParams("John", "12345");
    }

    @Test
    void delete_noRows_shouldThrow() {
        when(repository.deleteByParams("John", "12345")).thenReturn(0);
        assertThatThrownBy(() -> contactService.delete("John", "12345"))
                .isInstanceOf(ContactNotFoundException.class);
    }

    @Test
    void delete_invalidName_shouldThrow() {
        assertThatThrownBy(() -> contactService.delete("", "12345"))
                .isInstanceOf(InvalidContactDataException.class);
    }

    // ----------------------- SEARCH -----------------------
    @Test
    void search_found_shouldReturnList() {
        Contact contact = new Contact();
        contact.setName("John");
        contact.setPhoneNumber("12345");
        when(repository.findByNameContainingIgnoreCase("John")).thenReturn(List.of(contact));

        List<Contact> results = contactService.search("John");
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getName()).isEqualTo("John");
    }

    @Test
    void search_notFound_shouldThrow() {
        when(repository.findByNameContainingIgnoreCase("John")).thenReturn(List.of());
        assertThatThrownBy(() -> contactService.search("John"))
                .isInstanceOf(ContactNotFoundException.class);
    }

    // ----------------------- PAGINATION -----------------------
    @Test
    void getContacts_shouldReturnPage() {
        Contact c1 = new Contact();
        c1.setName("John");
        c1.setPhoneNumber("12345");

        Page<Contact> page = new PageImpl<>(List.of(c1), PageRequest.of(0, 10), 1);
        when(repository.findAll(PageRequest.of(0, 10))).thenReturn(page);

        Page<Contact> result = contactService.getContacts(0, 10);
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getName()).isEqualTo("John");
    }
}
