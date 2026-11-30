package ek.dk.kronborgbrass.dto;

import ek.dk.kronborgbrass.model.User;

public record UserResponse(long id,
                           String username,
                           String password,
                           Boolean isAdmin) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getUsername(), user.getPassword(), user.getIsAdmin());
    }

}
