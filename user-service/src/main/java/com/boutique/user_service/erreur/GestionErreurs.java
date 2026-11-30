package com.boutique.user_service.erreur;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice // attrape les exceptions lancées par tous les contrôleurs
public class GestionErreurs {

    // Nos erreurs métier (401, 404, 409)
    @ExceptionHandler(ErreurMetier.class)
    public ResponseEntity<Map<String, String>> erreurMetier(ErreurMetier e) {
        return ResponseEntity.status(e.getStatus())
                .body(Map.of("erreur", e.getMessage()));
    }

    // Champ vide ou e-mail mal écrit (@Valid)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> validation(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + " : " + f.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return ResponseEntity.badRequest().body(Map.of("erreur", message));
    }
}