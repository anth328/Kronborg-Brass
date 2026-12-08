package ek.dk.kronborgbrass.login;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import ek.dk.kronborgbrass.config.SecurityConfig;
import ek.dk.kronborgbrass.userlogin.AuthController;

@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
class MemberAccessTest {
    
    @Autowired
    MockMvc mockMvc;

    @Test
    @WithMockUser(username = "medlem", roles = "MEMBER")
    void member_canAccessMe() throws Exception {
        mockMvc.perform(get("/me"))
                .andExpect(status().isOk());
    }

    @Test
    void anonymous_isRejectedFromMe() throws Exception {
        mockMvc.perform(get("/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "medlem", roles = "MEMBER")
    void member_isRejectedFromAdminCheck() throws Exception {
        mockMvc.perform(get("/admin/check"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void admin_canAccessAdminCheck() throws Exception {
        mockMvc.perform(get("/admin/check"))
                .andExpect(status().isOk());
    }

    @Test
    void anonymous_isRejectedFromAdminCheck() throws Exception {
        mockMvc.perform(get("/admin/check"))
                .andExpect(status().isUnauthorized());
    }
}