
package ek.dk.kronborgbrass.contact;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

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

    public List<ContactMessage> getAllContactMessages() {
        //descending sortering, hvis samme tidsslætt navn først
        Sort s = Sort.by(
                Sort.Order.desc("sentAt"),
                Sort.Order.asc("firstName")
        );

        return contactRepository.findAll(s);
    }
}
