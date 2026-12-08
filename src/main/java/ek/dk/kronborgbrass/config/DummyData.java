package ek.dk.kronborgbrass.config;

import ek.dk.kronborgbrass.userlogin.User;
import ek.dk.kronborgbrass.userlogin.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DummyData implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DummyData(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            userRepository.saveAll(List.of(
                    new User(0, "admin", passwordEncoder.encode("admin123"), true),
                    new User(0, "medlem", passwordEncoder.encode("medlem123"), false)
            ));
        }
    }
}