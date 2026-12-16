package ek.dk.kronborgbrass.contact;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ContactRequest(
        @NotBlank(message = "Fornavn skal udfyldes")
        String firstName,
        @NotBlank(message = "Efternavn skal udfyldes")
        String lastName,
        @NotBlank(message = "E-mail skal udfyldes")
        @Email(message = "Indtast gyldig e-mail adresse")
        String email,
        @NotBlank(message = "Oplys hvad din henvendelse, drejer sig om")
        String title,
        @NotBlank(message = "Skrib noget tekst")
        String message) {
}
