package ek.dk.kronborgbrass.contact;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@SpringBootTest
@AutoConfigureMockMvc
public class ContactImplTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ContactRepository contactRepository;

    private ResultActions sendContactMessage(String json) throws Exception {
        return mockMvc.perform(post("/api/contact")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }

    @Test
    void validContactMessage_isSaved() throws Exception {

        long messagesBefore = contactRepository.count();

        sendContactMessage("""
                {
                    "firstName": "Elon",
                    "lastName": "Musk",
                    "email": "elonmusk@example.com",
                    "title": "Spørgsmål om koncert",
                    "message": "Jeg vil gerne høre mere om jeres næste koncert."
                }
                """)
                .andExpect(status().isCreated());

        assertEquals(messagesBefore + 1, contactRepository.count());

        assertTrue(contactRepository.findAll().stream()
                .anyMatch(contact ->
                        contact.getEmail().equals("elonmusk@example.com")));
    }

    @Test
    void invalidEmail_isRejected() throws Exception {

        long messagesBefore = contactRepository.count();

        sendContactMessage("""
                {
                          "firstName": "Elon",
                          "lastName": "Musk",
                          "email": "elonmusk.com",
                          "title": "Spørgsmål om koncert",
                          "message": "Jeg vil gerne høre mere om jeres næste koncert."
                      }
                """)
                .andExpect(status().isBadRequest());

        assertEquals(messagesBefore, contactRepository.count());
    }

    @Test
    void missingFirstName_isRejected() throws Exception {

        long messagesBefore = contactRepository.count();

        sendContactMessage("""
                {
                                "firstName": "",
                                "lastName": "Musk",
                                "email": "elonmusk@example.com",
                                "title": "Spørgsmål om koncert",
                                "message": "Jeg vil gerne høre mere om jeres næste koncert."
                            }
                """)
                .andExpect(status().isBadRequest());

        assertEquals(messagesBefore, contactRepository.count());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCanGetInquiries() throws Exception {

        ContactMessage contact = new ContactMessage(
                "Elon",
                "Musk",
                "elonmusk@example.com",
                "Spørgsmål om koncert",
                "Jeg vil gerne høre mere."
        );

        contactRepository.save(contact);

        assertTrue(contact.getSentAt() != null);

        mockMvc.perform(get("/admin/inquiries"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].firstName").value("Elon"))
                .andExpect(jsonPath("$[0].lastName").value("Musk"))
                .andExpect(jsonPath("$[0].email").value("elonmusk@example.com"))
                .andExpect(jsonPath("$[0].title").value("Spørgsmål om koncert"))
                .andExpect(jsonPath("$[0].message").value("Jeg vil gerne høre mere."))
                .andExpect(jsonPath("$[0].sentAt").exists());
    }

    @Test
    @WithMockUser(roles = "MEMBER")
    void memberCannotGetInquiries() throws Exception {
        mockMvc.perform(get("/admin/inquiries"))
                .andExpect(status().isForbidden());
    }

    @Test
    void visitorCannotGetInquiries() throws Exception {
        mockMvc.perform(get("/admin/inquiries"))
                .andExpect(status().isUnauthorized());
    }
}
