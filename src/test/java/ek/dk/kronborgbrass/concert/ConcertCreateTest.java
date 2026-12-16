package ek.dk.kronborgbrass.concert;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.LocalTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import ek.dk.kronborgbrass.config.SecurityConfig;

@WebMvcTest(ConcertController.class)
@Import(SecurityConfig.class)
class ConcertCreateTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    ConcertService concertService;

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void admin_canCreateConcert() throws Exception {
        when(concertService.save(any())).thenReturn(new Concert("Sommerkoncert", LocalDate.of(2026, 6, 20), LocalTime.of(19, 0), "Kronborg Slot", null, ConcertType.CONCERT, null, null));
        String json = """
                {
                  "title": "Sommerkoncert",
                  "date": "2026-06-20",
                  "time": "19:00",
                  "location": "Kronborg Slot",
                  "concertType": "CONCERT"
                }
                """;

        mockMvc.perform(post("/api/concerts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isCreated());


    }

        private static final String VALID_JSON = """
            {
              "title": "Sommerkoncert",
              "date": "2026-06-20",
              "time": "19:00",
              "location": "Kronborg Slot",
              "concertType": "CONCERT"
            }
            """;

    @Test
    @WithMockUser(username = "medlem", roles = "MEMBER")
    void member_isRejectedFromCreatingConcert() throws Exception {
        mockMvc.perform(post("/api/concerts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    void anonymous_isRejectedFromCreatingConcert() throws Exception {
        mockMvc.perform(post("/api/concerts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_JSON))
                .andExpect(status().isUnauthorized());
    }

        @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void admin_missingTitle_isRejected() throws Exception {
        String json = VALID_JSON.replace("\"title\": \"Sommerkoncert\",", "");

        mockMvc.perform(post("/api/concerts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void admin_missingDate_isRejected() throws Exception {
        String json = VALID_JSON.replace("\"date\": \"2026-06-20\",", "");

        mockMvc.perform(post("/api/concerts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }
}