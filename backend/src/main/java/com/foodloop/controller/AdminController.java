package com.foodloop.controller;

import com.foodloop.config.AuthUser;
import com.foodloop.config.RequireRole;
import com.foodloop.dto.DonationResponse;
import com.foodloop.dto.RequestResponse;
import com.foodloop.dto.UserResponse;
import com.foodloop.entity.Role;
import com.foodloop.service.AdminService;
import com.foodloop.service.DonationService;
import com.foodloop.service.RequestService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/** Admin-only endpoints. @RequireRole on the class protects every method below. */
@RestController
@RequestMapping("/api/admin")
@RequireRole(Role.ADMIN)
public class AdminController {

    private final AdminService adminService;
    private final DonationService donationService;
    private final RequestService requestService;

    public AdminController(AdminService adminService,
                           DonationService donationService,
                           RequestService requestService) {
        this.adminService = adminService;
        this.donationService = donationService;
        this.requestService = requestService;
    }

    // GET /api/admin/summary
    @GetMapping("/summary")
    public Map<String, Object> summary() {
        return adminService.summary();
    }

    // GET /api/admin/users
    @GetMapping("/users")
    public List<UserResponse> users() {
        return adminService.users();
    }

    // GET /api/admin/donations  (reuses the ADMIN branch of DonationService.list)
    @GetMapping("/donations")
    public List<DonationResponse> donations(@RequestAttribute("authUser") AuthUser authUser) {
        return donationService.list(authUser, null);
    }

    // GET /api/admin/requests  (reuses the ADMIN branch of RequestService.list)
    @GetMapping("/requests")
    public List<RequestResponse> requests(@RequestAttribute("authUser") AuthUser authUser) {
        return requestService.list(authUser);
    }
}
