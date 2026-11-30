package ek.dk.kronborgbrass.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "Brugernavn skal udfyldes") String username,
        @NotBlank(message = "Adgangskode skal udfyldes") String password) {
}