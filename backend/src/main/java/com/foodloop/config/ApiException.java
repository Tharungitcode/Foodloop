package com.foodloop.config;

import org.springframework.http.HttpStatus;

/** Throw this anywhere to send an error with a specific HTTP status to the frontend. */
public class ApiException extends RuntimeException {

    private final HttpStatus status;

    public ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
