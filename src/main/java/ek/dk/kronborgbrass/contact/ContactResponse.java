package ek.dk.kronborgbrass.contact;

import java.time.LocalDateTime;

public record ContactResponse(String firstName,
                              String lastName,
                              String email,
                              String title,
                              String message,
                              LocalDateTime sentAt) {
}
