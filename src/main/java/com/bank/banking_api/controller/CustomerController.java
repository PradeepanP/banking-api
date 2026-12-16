
package com.bank.banking_api.controller;

import com.bank.banking_api.dto.UserResponseDTO;
import com.bank.banking_api.service.UserService;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customer")
public class CustomerController {

    private final UserService userService;

    public CustomerController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/profile")
    public UserResponseDTO getProfile(Authentication authentication) {

        String username = authentication.getName();

        return userService.getUserProfile(username);
    }
}
