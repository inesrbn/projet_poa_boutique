package com.boutique.user_service.dto;

import jakarta.validation.constraints.NotBlank;

// connexion : email, mot de passe
public record LoginRequest(
        @NotBlank String email,
        @NotBlank String password
) {}