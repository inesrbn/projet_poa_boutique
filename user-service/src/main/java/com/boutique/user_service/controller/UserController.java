package com.boutique.user_service.controller;

import com.boutique.user_service.dto.LoginRequest;
import com.boutique.user_service.dto.RegisterRequest;
import com.boutique.user_service.dto.TokenResponse;
import com.boutique.user_service.dto.UserResponse;
import com.boutique.user_service.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController // les méthodes répondent en JSON
@RequestMapping("/api/users") // toutes les routes commencent par /api/users
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {   // injection par constructeur
        this.userService = userService;
    }

    // POST /api/users/register
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest req) {
        return UserResponse.from(userService.inscrire(req.email(), req.password(), req.nom()));
    }

    // POST /api/users/login
    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest req) {
        return new TokenResponse(userService.connecter(req.email(), req.password()));
    }

    // GET /api/users/me (protégée par JwtFilter)
    @GetMapping("/me")
    public UserResponse me(@RequestAttribute("userId") Long userId) {
        return UserResponse.from(userService.profil(userId));
    }
}