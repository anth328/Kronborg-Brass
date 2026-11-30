package ek.dk.kronborgbrass.config;

import ek.dk.kronborgbrass.model.User;
import ek.dk.kronborgbrass.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Opretter en admin-bruger ved opstart, hvis den ikke findes.
 * Adgangskoden læses fra miljøvariablen ADMIN_PASSWORD (må ikke committes til Git).
 */
@Component
public class AdminSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminPassword;

    public AdminSeeder(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       @Value("${ADMIN_PASSWORD}") String adminPassword) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(String... args) {
        if (userRepository.findByUsername("admin").isEmpty()) {
            userRepository.save(new User(0, "admin", passwordEncoder.encode(adminPassword), true));
        }
    }
}