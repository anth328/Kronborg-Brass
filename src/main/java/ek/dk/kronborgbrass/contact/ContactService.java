
package ek.dk.kronborgbrass.contact;

import org.springframework.stereotype.Service;

@Service
public class ContactService {

    private final ContactRepository contactRepository;

    public ContactService(ContactRepository contactRepository) {
        this.contactRepository = contactRepository;
    }

    public ContactMessage sendContactMessage(ContactRequest request) {

        ContactMessage contactMessage = new ContactMessage(
                request.firstName(),
                request.lastName(),
                request.email(),
                request.title(),
                request.message()
        );

        return contactRepository.save(contactMessage);
    }
}
