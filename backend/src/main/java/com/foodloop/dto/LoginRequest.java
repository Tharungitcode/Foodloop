package com.foodloop.dto;

import jakarta.validation.constraints.NotBlank;

/** Data sent by the login form. */
public record LoginRequest(

        @NotBlank(message = "Email is required")
        String email,

        @NotBlank(message = "Password is required")
        String password
) {
}
