package ek.dk.kronborgbrass.login;

import ek.dk.kronborgbrass.userlogin.User;
import ek.dk.kronborgbrass.userlogin.UserRepository;
import ek.dk.kronborgbrass.userlogin.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    UserRepository userRepository;

    @InjectMocks
    UserService userService;

    private boolean hasRole(UserDetails details, String role) {
        return details.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals(role));
    }

    @Test
    void loadUserByUsername_admin_getsAdminRole() {
        when(userRepository.findByUsername("admin"))
                .thenReturn(Optional.of(new User(1, "admin", "hash", true)));

        UserDetails details = userService.loadUserByUsername("admin");

        assertEquals("admin", details.getUsername());
        assertEquals("hash", details.getPassword());
        assertTrue(hasRole(details, "ROLE_ADMIN"));
    }

    @Test
    void loadUserByUsername_member_doesNotGetAdminRole() {
        when(userRepository.findByUsername("medlem"))
                .thenReturn(Optional.of(new User(2, "medlem", "hash", false)));

        UserDetails details = userService.loadUserByUsername("medlem");

        assertTrue(hasRole(details, "ROLE_MEMBER"));
        assertFalse(hasRole(details, "ROLE_ADMIN"));
    }

    @Test
    void loadUserByUsername_unknownUser_throwsException() {
        when(userRepository.findByUsername("ukendt")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class,
                () -> userService.loadUserByUsername("ukendt"));
    }
}