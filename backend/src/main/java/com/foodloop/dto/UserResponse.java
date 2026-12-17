package com.foodloop.dto;

import com.foodloop.entity.Role;

/** A user as shown to the outside world. It never contains the password. */
public record UserResponse(Long id, String name, String email, Role role, String phone) {
}
