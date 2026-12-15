package com.boutique.order_service.client;

import org.springframework.http.HttpStatus;

public class ServiceExterneException extends RuntimeException {
    private final HttpStatus status;

    public ServiceExterneException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() { return status; }
}
