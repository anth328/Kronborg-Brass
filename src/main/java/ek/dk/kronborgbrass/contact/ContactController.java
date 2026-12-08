package ek.dk.kronborgbrass.contact;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ContactController {

    private final ContactService contactService;

    public ContactController(ContactService contactService) {
        this.contactService = contactService;
    }

    @PostMapping("/api/contact")
    public ResponseEntity<Void> sendContactForm(
            @Valid @RequestBody ContactRequest request) {

        contactService.sendContactMessage(request);

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}
