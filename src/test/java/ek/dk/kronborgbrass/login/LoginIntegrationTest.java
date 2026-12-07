package ek.dk.kronborgbrass.login;

import ek.dk.kronborgbrass.userlogin.User;
import ek.dk.kronborgbrass.userlogin.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
// Spring Boot 4: hvis denne import ikke findes, så lad IDE'en foreslå den rigtige pakke
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class LoginIntegrationTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    UserRepository userRepository;

    @Autowired
    PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
        userRepository.saveAll(List.of(
                new User(0, "admin", passwordEncoder.encode("hemmeligt"), true),
                new User(0, "medlem", passwordEncoder.encode("hemmeligt"), false)
        ));
    }

    private ResultActions login(String username, String password) throws Exception {
        return mockMvc.perform(post("/login")
                .param("username", username)
                .param("password", password));
    }

    private MockHttpSession loginAs(String username) throws Exception {
        return (MockHttpSession) login(username, "hemmeligt")
                .andExpect(status().isOk())
                .andReturn().getRequest().getSession();
    }

    // --- Login ---

    @Test
    void login_withCorrectCredentials_returns200() throws Exception {
        login("admin", "hemmeligt")
                .andExpect(status().isOk());
    }

    @Test
    void login_withWrongPassword_returns401() throws Exception {
        login("admin", "forkert")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Forkert brugernavn eller adgangskode"));
    }

    @Test
    void login_withUnknownUser_returns401() throws Exception {
        login("ukendt", "hemmeligt")
                .andExpect(status().isUnauthorized());
    }

    // --- /me og logout ---

    @Test
    void me_withoutLogin_returns401() throws Exception {
        mockMvc.perform(get("/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Du skal være logget ind"));
    }

    @Test
    void me_afterLogin_returnsUserWithoutPassword() throws Exception {
        mockMvc.perform(get("/me").session(loginAs("admin")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("admin"))
                .andExpect(jsonPath("$.isAdmin").value(true))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void me_afterLogout_returns401() throws Exception {
        MockHttpSession session = loginAs("admin");

        mockMvc.perform(post("/logout").session(session))
                .andExpect(status().isOk());

        mockMvc.perform(get("/me").session(session))
                .andExpect(status().isUnauthorized());
    }

    // --- Adgang til admin ---

    @Test
    void adminCheck_withoutLogin_returns401() throws Exception {
        mockMvc.perform(get("/admin/check"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void adminCheck_asMember_returns403() throws Exception {
        mockMvc.perform(get("/admin/check").session(loginAs("medlem")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("Kun administratorer har adgang"));
    }

    @Test
    void adminCheck_asAdmin_returns200() throws Exception {
        mockMvc.perform(get("/admin/check").session(loginAs("admin")))
                .andExpect(status().isOk());
    }
}