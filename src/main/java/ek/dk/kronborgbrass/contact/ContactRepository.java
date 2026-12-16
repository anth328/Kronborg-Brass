package ek.dk.kronborgbrass.contact;

import ek.dk.kronborgbrass.userlogin.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ContactRepository extends JpaRepository<ContactMessage, Long> {
    Optional<ContactMessage> findByTitle(String title);
}
