package com.bank.banking_api.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, String> getAdminDashboard() {

        return Map.of(
                "message", "Welcome to Admin Dashboard",
                "access", "ADMIN"
        );
    }
}