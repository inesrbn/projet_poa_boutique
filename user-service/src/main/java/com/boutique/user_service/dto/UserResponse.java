package com.boutique.user_service.dto;

import com.boutique.user_service.model.User;

// ce qu'on renvoie pour un utilisateur
public record UserResponse(Long id, String email, String nom) {

    // Transforme l'entité (avec le hash) en réponse (sans le hash)
    public static UserResponse from(User u) {
        return new UserResponse(u.getId(), u.getEmail(), u.getNom());
    }
}