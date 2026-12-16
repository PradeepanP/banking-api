
package com.bank.banking_api.controller;

import com.bank.banking_api.dto.LoginDTO;
import com.bank.banking_api.dto.UserDTO;
import com.bank.banking_api.model.User;
import com.bank.banking_api.service.UserService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> registerUser(
            @RequestBody UserDTO userDTO) {

        Long userId = userService.registerUser(userDTO);

        Map<String, Object> response = Map.of(
                "message", "User registered successfully",
                "userId", userId
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(
            @RequestBody LoginDTO loginDTO) {

        User user = userService.login(loginDTO);

        String token = userService.generateLoginToken(user);

        Map<String, Object> response = Map.of(
                "message", "Login successful",
                "userId", user.getUserId(),
                "fullName", user.getFullName(),
                "username", user.getUsername(),
                "role", user.getRole(),
                "token", token
        );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, Object>> logout(
            @RequestHeader("Authorization") String authHeader) {

        String token = authHeader.substring(7);

        userService.logout(token);

        return ResponseEntity.ok(
                Map.of("message", "Logout successful")
        );
    }
}
