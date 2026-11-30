package ek.dk.kronborgbrass.dto;

public record UserResponse(long id,
                           String username,
                           String password,
                           boolean isAdmin) {

}
