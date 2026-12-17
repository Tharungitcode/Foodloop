package com.foodloop.controller;

import com.foodloop.config.AuthUser;
import com.foodloop.config.RequireRole;
import com.foodloop.dto.DonationRequest;
import com.foodloop.dto.DonationResponse;
import com.foodloop.entity.Role;
import com.foodloop.service.DonationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/** REST endpoints for food donations. */
@RestController
@RequestMapping("/api/donations")
public class DonationController {

    private final DonationService donationService;

    public DonationController(DonationService donationService) {
        this.donationService = donationService;
    }

    // POST /api/donations  (donors only)
    @PostMapping
    @RequireRole(Role.DONOR)
    public ResponseEntity<DonationResponse> create(@Valid @RequestBody DonationRequest request,
                                                   @RequestAttribute("authUser") AuthUser authUser) {
        return ResponseEntity.status(HttpStatus.CREATED).body(donationService.create(request, authUser));
    }

    // GET /api/donations?search=rice  (any logged-in user; the result depends on the role)
    @GetMapping
    @RequireRole
    public List<DonationResponse> list(@RequestParam(name = "search", required = false) String search,
                                       @RequestAttribute("authUser") AuthUser authUser) {
        return donationService.list(authUser, search);
    }

    // GET /api/donations/{id}
    @GetMapping("/{id}")
    @RequireRole
    public DonationResponse get(@PathVariable("id") Long id,
                                @RequestAttribute("authUser") AuthUser authUser) {
        return donationService.get(id, authUser);
    }

    // PUT /api/donations/{id}  (donor who owns it)
    @PutMapping("/{id}")
    @RequireRole(Role.DONOR)
    public DonationResponse update(@PathVariable("id") Long id,
                                   @Valid @RequestBody DonationRequest request,
                                   @RequestAttribute("authUser") AuthUser authUser) {
        return donationService.update(id, request, authUser);
    }

    // DELETE /api/donations/{id}  (donor who owns it)
    @DeleteMapping("/{id}")
    @RequireRole(Role.DONOR)
    public Map<String, String> delete(@PathVariable("id") Long id,
                                      @RequestAttribute("authUser") AuthUser authUser) {
        donationService.delete(id, authUser);
        return Map.of("message", "Donation removed successfully.");
    }
}
