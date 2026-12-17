package com.foodloop.controller;

import com.foodloop.config.AuthUser;
import com.foodloop.config.RequireRole;
import com.foodloop.dto.AuthResponse;
import com.foodloop.dto.LoginRequest;
import com.foodloop.dto.RegisterRequest;
import com.foodloop.dto.UserResponse;
import com.foodloop.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** REST endpoints for registration, login, logout and "who am I". */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // POST /api/users/register  (public)
    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.register(request));
    }

    // POST /api/users/login  (public)
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return userService.login(request);
    }

    // POST /api/users/logout  (any logged-in user)
    @PostMapping("/logout")
    @RequireRole
    public Map<String, String> logout(@RequestHeader("Authorization") String authorization) {
        userService.logout(authorization.substring(7).trim());
        return Map.of("message", "Logged out successfully.");
    }

    // GET /api/users/me  (any logged-in user)
    @GetMapping("/me")
    @RequireRole
    public UserResponse me(@RequestAttribute("authUser") AuthUser authUser) {
        return userService.getProfile(authUser.id());
    }
}
