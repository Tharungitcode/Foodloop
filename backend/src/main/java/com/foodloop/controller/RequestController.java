package com.foodloop.controller;

import com.foodloop.config.AuthUser;
import com.foodloop.config.RequireRole;
import com.foodloop.dto.CreateRequestDto;
import com.foodloop.dto.RequestResponse;
import com.foodloop.entity.Role;
import com.foodloop.service.RequestService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** REST endpoints for NGO food requests and the tracking workflow. */
@RestController
@RequestMapping("/api/requests")
public class RequestController {

    private final RequestService requestService;

    public RequestController(RequestService requestService) {
        this.requestService = requestService;
    }

    // POST /api/requests  (NGOs only)
    @PostMapping
    @RequireRole(Role.NGO)
    public ResponseEntity<RequestResponse> create(@Valid @RequestBody CreateRequestDto dto,
                                                  @RequestAttribute("authUser") AuthUser authUser) {
        return ResponseEntity.status(HttpStatus.CREATED).body(requestService.create(dto, authUser));
    }

    // GET /api/requests  (any logged-in user; the result depends on the role)
    @GetMapping
    @RequireRole
    public List<RequestResponse> list(@RequestAttribute("authUser") AuthUser authUser) {
        return requestService.list(authUser);
    }

    // PUT /api/requests/{id}/approve  (donor who owns the donation)
    @PutMapping("/{id}/approve")
    @RequireRole(Role.DONOR)
    public RequestResponse approve(@PathVariable("id") Long id,
                                   @RequestAttribute("authUser") AuthUser authUser) {
        return requestService.approve(id, authUser);
    }

    // PUT /api/requests/{id}/reject  (donor who owns the donation)
    @PutMapping("/{id}/reject")
    @RequireRole(Role.DONOR)
    public RequestResponse reject(@PathVariable("id") Long id,
                                  @RequestAttribute("authUser") AuthUser authUser) {
        return requestService.reject(id, authUser);
    }

    // PUT /api/requests/{id}/collect  (the NGO that made the request)
    @PutMapping("/{id}/collect")
    @RequireRole(Role.NGO)
    public RequestResponse collect(@PathVariable("id") Long id,
                                   @RequestAttribute("authUser") AuthUser authUser) {
        return requestService.collect(id, authUser);
    }

    // PUT /api/requests/{id}/complete  (donor confirms the handover)
    @PutMapping("/{id}/complete")
    @RequireRole(Role.DONOR)
    public RequestResponse complete(@PathVariable("id") Long id,
                                    @RequestAttribute("authUser") AuthUser authUser) {
        return requestService.complete(id, authUser);
    }
}
