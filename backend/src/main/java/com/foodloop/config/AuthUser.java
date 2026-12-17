package com.foodloop.config;

import com.foodloop.entity.Role;

/** The logged-in user, as remembered by the server for one request. */
public record AuthUser(Long id, String name, Role role) {
}
