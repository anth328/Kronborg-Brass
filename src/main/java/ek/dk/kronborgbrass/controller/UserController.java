package ek.dk.kronborgbrass.controller;

import ek.dk.kronborgbrass.dto.LoginRequest;
import ek.dk.kronborgbrass.dto.UserResponse;
import ek.dk.kronborgbrass.model.User;
import ek.dk.kronborgbrass.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/login")
    public UserResponse login(@Valid @RequestBody LoginRequest body, HttpServletRequest request) {
        User user = userService.login(body.username(), body.password());

        HttpSession session = request.getSession(true);
        session.setAttribute("userId", user.getId());
        session.setAttribute("isAdmin", user.getIsAdmin());

        return UserResponse.from(user);
    }
}
