package ek.dk.kronborgbrass.concert;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.mockito.Mockito.doThrow;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;

import ek.dk.kronborgbrass.config.SecurityConfig;

@WebMvcTest(ConcertController.class)
@Import(SecurityConfig.class)
class ConcertManageTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    ConcertService concertService;

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void admin_canGetAllConcerts() throws Exception {
        when(concertService.getAllConcerts()).thenReturn(List.of());

        mockMvc.perform(get("/api/concerts"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "medlem", roles = "MEMBER")
    void member_isRejectedFromGetAllConcerts() throws Exception {
        mockMvc.perform(get("/api/concerts"))
                .andExpect(status().isForbidden());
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
    @WithMockUser(username = "admin", roles = "ADMIN")
    void admin_canUpdateConcert() throws Exception {
        when(concertService.update(eq(1L), any())).thenReturn(new Concert("Sommerkoncert",
                LocalDate.of(2026, 6, 20), LocalTime.of(19, 0), "Kronborg Slot", null,
                ConcertType.CONCERT, null, null));

        mockMvc.perform(put("/api/concerts/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(VALID_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "medlem", roles = "MEMBER")
    void member_isRejectedFromUpdatingConcert() throws Exception {
        mockMvc.perform(put("/api/concerts/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(VALID_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void admin_updatingUnknownConcert_returnsNotFound() throws Exception {
        when(concertService.update(eq(99L), any()))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND));

        mockMvc.perform(put("/api/concerts/99")
                .contentType(MediaType.APPLICATION_JSON)
                .content(VALID_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void admin_canDeleteConcert() throws Exception {
        mockMvc.perform(delete("/api/concerts/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(username = "medlem", roles = "MEMBER")
    void member_isRejectedFromDeletingConcert() throws Exception {
        mockMvc.perform(delete("/api/concerts/1"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void admin_deletingUnknownConcert_returnsNotFound() throws Exception {
        doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND))
                .when(concertService).delete(99L);

        mockMvc.perform(delete("/api/concerts/99"))
                .andExpect(status().isNotFound());
    }
}