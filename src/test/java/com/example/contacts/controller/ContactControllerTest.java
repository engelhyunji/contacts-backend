package com.example.contacts.controller;

import com.example.contacts.dto.ContactCreateRequest;
import com.example.contacts.dto.ContactResponse;
import com.example.contacts.repository.ContactRepository;
import com.example.contacts.service.ContactService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ContactControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ContactService contactService;

    @Autowired
    private ContactRepository contactRepository;

    @BeforeEach
    void setUp() {
        contactRepository.deleteAll();
    }

    @Test
    void createContactSucceeds() throws Exception {
        mockMvc.perform(post("/api/contacts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Kim Minjun",
                                  "phoneNumber": "010-1111-2222",
                                  "email": "kim@example.com",
                                  "address": "Seoul",
                                  "memo": "friend"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Kim Minjun"))
                .andExpect(jsonPath("$.phoneNumber").value("010-1111-2222"));
    }

    @Test
    void getAllContactsSucceeds() throws Exception {
        createContact("Kim Minjun", "010-1111-2222", "kim@example.com");
        createContact("Lee Seoyeon", "010-3333-4444", "lee@example.com");

        mockMvc.perform(get("/api/contacts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void getContactSucceeds() throws Exception {
        ContactResponse created = createContact("Kim Minjun", "010-1111-2222", "kim@example.com");

        mockMvc.perform(get("/api/contacts/{id}", created.id()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(created.id()))
                .andExpect(jsonPath("$.name").value("Kim Minjun"));
    }

    @Test
    void getContactReturnsNotFoundWhenContactDoesNotExist() throws Exception {
        mockMvc.perform(get("/api/contacts/{id}", 999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Contact not found. id=999"))
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.fieldErrors").isArray());
    }

    @Test
    void updateContactSucceeds() throws Exception {
        ContactResponse created = createContact("Kim Minjun", "010-1111-2222", "kim@example.com");

        mockMvc.perform(put("/api/contacts/{id}", created.id())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Kim Updated",
                                  "phoneNumber": "010-9999-8888",
                                  "email": "updated@example.com",
                                  "address": "Busan",
                                  "memo": "updated memo"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Kim Updated"))
                .andExpect(jsonPath("$.phoneNumber").value("010-9999-8888"))
                .andExpect(jsonPath("$.email").value("updated@example.com"));
    }

    @Test
    void deleteContactSucceeds() throws Exception {
        ContactResponse created = createContact("Kim Minjun", "010-1111-2222", "kim@example.com");

        mockMvc.perform(delete("/api/contacts/{id}", created.id()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/contacts/{id}", created.id()))
                .andExpect(status().isNotFound());
    }

    @Test
    void searchContactsByNameOrPhoneNumberSucceeds() throws Exception {
        createContact("Kim Minjun", "010-1111-2222", "kim@example.com");
        createContact("Lee Seoyeon", "010-3333-4444", "lee@example.com");

        mockMvc.perform(get("/api/contacts/search").param("keyword", "kim"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("Kim Minjun"));

        mockMvc.perform(get("/api/contacts/search").param("keyword", "3333"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].phoneNumber").value("010-3333-4444"));
    }

    @Test
    void createContactFailsWhenNameIsBlank() throws Exception {
        mockMvc.perform(post("/api/contacts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "",
                                  "phoneNumber": "010-1111-2222",
                                  "email": "kim@example.com"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors[0].field").value("name"));
    }

    @Test
    void createContactFailsWhenPhoneNumberIsBlank() throws Exception {
        mockMvc.perform(post("/api/contacts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Kim Minjun",
                                  "phoneNumber": "",
                                  "email": "kim@example.com"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors[0].field").value("phoneNumber"));
    }

    @Test
    void createContactFailsWhenEmailIsInvalid() throws Exception {
        mockMvc.perform(post("/api/contacts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Kim Minjun",
                                  "phoneNumber": "010-1111-2222",
                                  "email": "invalid-email"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors[0].field").value("email"));
    }

    private ContactResponse createContact(String name, String phoneNumber, String email) throws Exception {
        ContactCreateRequest request = new ContactCreateRequest(name, phoneNumber, email, "Seoul", "memo");
        String content = mockMvc.perform(post("/api/contacts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return objectMapper.readValue(content, ContactResponse.class);
    }
}
