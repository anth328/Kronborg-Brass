package ek.dk.kronborgbrass.userlogin;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthController {

    @GetMapping("/login")
    public UserResponse login(Authentication authentication) {
        return toResponse(authentication);
    }

    @GetMapping("/me")
    public UserResponse me(Authentication authentication) {
        return toResponse(authentication);
    }

    // Returnerer 200 for admins og 403 for alle andre (via security-reglen for /admin/**)
    @GetMapping("/admin/check")
    public void adminCheck() {
    }

    private UserResponse toResponse(Authentication authentication) {
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
        return new UserResponse(authentication.getName(), isAdmin);
    }
}