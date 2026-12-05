package com.boutique.product_service.erreur;

import org.springframework.http.HttpStatus;

public class ErreurMetier extends RuntimeException {

    private final HttpStatus status;

    public ErreurMetier(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}