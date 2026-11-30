package com.boutique.user_service.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// inscription : email, mot de passe, nom
public record RegisterRequest(
        @NotBlank @Email String email,// NotBlank : obligatoire
        @NotBlank @Size(min = 6) String password, //mot de passe au moins 6 caractères
        @NotBlank String nom
) {}