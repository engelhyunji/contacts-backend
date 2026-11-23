package com.example.contacts.service;

import com.example.contacts.dto.ContactCreateRequest;
import com.example.contacts.dto.ContactResponse;
import com.example.contacts.dto.ContactUpdateRequest;
import com.example.contacts.exception.ContactNotFoundException;
import com.example.contacts.repository.ContactRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class ContactServiceTest {

    @Autowired
    private ContactService contactService;

    @Autowired
    private ContactRepository contactRepository;

    @BeforeEach
    void setUp() {
        contactRepository.deleteAll();
    }

    @Test
    void createContactSucceeds() {
        ContactResponse response = createContact("Kim Minjun", "010-1111-2222", "kim@example.com");

        assertThat(response.id()).isNotNull();
        assertThat(response.name()).isEqualTo("Kim Minjun");
        assertThat(response.phoneNumber()).isEqualTo("010-1111-2222");
        assertThat(response.email()).isEqualTo("kim@example.com");
    }

    @Test
    void getAllContactsSucceeds() {
        createContact("Kim Minjun", "010-1111-2222", "kim@example.com");
        createContact("Lee Seoyeon", "010-3333-4444", "lee@example.com");

        List<ContactResponse> responses = contactService.getAllContacts();

        assertThat(responses).hasSize(2);
    }

    @Test
    void getContactSucceeds() {
        ContactResponse created = createContact("Kim Minjun", "010-1111-2222", "kim@example.com");

        ContactResponse response = contactService.getContact(created.id());

        assertThat(response.id()).isEqualTo(created.id());
        assertThat(response.name()).isEqualTo("Kim Minjun");
    }

    @Test
    void getContactThrowsWhenContactDoesNotExist() {
        assertThatThrownBy(() -> contactService.getContact(999L))
                .isInstanceOf(ContactNotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    void updateContactSucceeds() {
        ContactResponse created = createContact("Kim Minjun", "010-1111-2222", "kim@example.com");
        ContactUpdateRequest request = new ContactUpdateRequest(
                "Kim Updated",
                "010-9999-8888",
                "updated@example.com",
                "Seoul",
                "updated memo"
        );

        ContactResponse response = contactService.updateContact(created.id(), request);

        assertThat(response.name()).isEqualTo("Kim Updated");
        assertThat(response.phoneNumber()).isEqualTo("010-9999-8888");
        assertThat(response.email()).isEqualTo("updated@example.com");
        assertThat(response.address()).isEqualTo("Seoul");
        assertThat(response.memo()).isEqualTo("updated memo");
    }

    @Test
    void deleteContactSucceeds() {
        ContactResponse created = createContact("Kim Minjun", "010-1111-2222", "kim@example.com");

        contactService.deleteContact(created.id());

        assertThatThrownBy(() -> contactService.getContact(created.id()))
                .isInstanceOf(ContactNotFoundException.class);
    }

    @Test
    void searchContactsByNameOrPhoneNumberSucceeds() {
        createContact("Kim Minjun", "010-1111-2222", "kim@example.com");
        createContact("Lee Seoyeon", "010-3333-4444", "lee@example.com");

        List<ContactResponse> nameResults = contactService.searchContacts("kim");
        List<ContactResponse> phoneResults = contactService.searchContacts("3333");

        assertThat(nameResults).extracting(ContactResponse::name).containsExactly("Kim Minjun");
        assertThat(phoneResults).extracting(ContactResponse::phoneNumber).containsExactly("010-3333-4444");
    }

    private ContactResponse createContact(String name, String phoneNumber, String email) {
        return contactService.createContact(new ContactCreateRequest(name, phoneNumber, email, "Seoul", "memo"));
    }
}
