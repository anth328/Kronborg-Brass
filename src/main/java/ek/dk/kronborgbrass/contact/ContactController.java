package ek.dk.kronborgbrass.contact;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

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

    @GetMapping("/admin/inquiries")
    public List<ContactMessage> showInquiries(){
        return contactService.getAllContactMessages();
    }
}
