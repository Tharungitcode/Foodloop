package com.foodloop.dto;

import com.foodloop.entity.Role;

/** Sent back after a successful login. The frontend stores the token. */
public record AuthResponse(String token, Long id, String name, String email, Role role) {
}
