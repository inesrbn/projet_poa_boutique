package com.boutique.product_service.erreur;

import java.util.HashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GestionErreurs {

    @ExceptionHandler(ErreurMetier.class)
    public ResponseEntity<Object> handleErreurMetier(ErreurMetier ex) {
        Map<String, String> corps = new HashMap<>();
        corps.put("erreur", ex.getMessage());
        return ResponseEntity.status(ex.getStatus()).body(corps);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Object> handleValidation(MethodArgumentNotValidException ex) {
        String message = "Requête invalide";
        if (ex.getBindingResult().getFieldError() != null) {
            message = ex.getBindingResult().getFieldError().getField()
                    + " : "
                    + ex.getBindingResult().getFieldError().getDefaultMessage();
        }
        Map<String, String> corps = new HashMap<>();
        corps.put("erreur", message);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(corps);
    }
}