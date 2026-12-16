
package com.bank.banking_api.service;

import com.bank.banking_api.dao.UserDAO;
import com.bank.banking_api.dto.LoginDTO;
import com.bank.banking_api.dto.UserDTO;
import com.bank.banking_api.model.User;
import com.bank.banking_api.dto.UserResponseDTO;
import com.bank.banking_api.dao.TokenDAO;

import com.bank.banking_api.security.JwtUtil;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

@Service
public class UserService {

    private final UserDAO userDAO;
    private final JwtUtil jwtUtil;
    private final TokenDAO tokenDAO;

    public UserService(
            UserDAO userDAO,
            JwtUtil jwtUtil,
            TokenDAO tokenDAO) {

        this.userDAO = userDAO;
        this.jwtUtil = jwtUtil;
        this.tokenDAO = tokenDAO;
    }

    public Long registerUser(UserDTO userDTO) {

        if (userDAO.existsByUsername(userDTO.getUsername())) {
            throw new RuntimeException("Username already exists");
        }

        if (userDAO.existsByEmail(userDTO.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        User user = new User();

        user.setFullName(userDTO.getFullName());
        user.setUsername(userDTO.getUsername());
        user.setEmail(userDTO.getEmail());
        user.setPhone(userDTO.getPhone());
        user.setAddress(userDTO.getAddress());

        user.setPasswordHash(hashPassword(userDTO.getPassword()));

        user.setRole("CUSTOMER");
        user.setActive(true);
        user.setDeleted(false);

        return userDAO.registerUser(user);
    }

    public String generateLoginToken(User user) {

        // Generate JWT
        String token = jwtUtil.generateToken(
                user.getUserId(),
                user.getUsername(),
                user.getRole()
        );

        // Save JWT in PostgreSQL
        tokenDAO.saveToken(user.getUserId(), token);

        // Return JWT
        return token;
    }

    public User login(LoginDTO loginDTO) {

        // Find user using username
        User user = userDAO.findByUsername(loginDTO.getUsername());

        // Check whether user exists
        if (user == null) {
            throw new RuntimeException("Invalid username or password");
        }

        // Check account status
        if (!user.isActive() || user.isDeleted()) {
            throw new RuntimeException("Account is inactive");
        }

        // Hash the entered password
        String enteredPasswordHash = hashPassword(loginDTO.getPassword());

        // Compare with database password hash
        if (!enteredPasswordHash.equals(user.getPasswordHash())) {
            throw new RuntimeException("Invalid username or password");
        }

        return user;
    }

    private String hashPassword(String password) {

        try {

            MessageDigest messageDigest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = messageDigest.digest(
                    password.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Password hashing failed", e);
        }
    }

    public UserResponseDTO getUserProfile(String username) {

        // 1. Find user from database
        User user = userDAO.findByUsername(username);

        // 2. Check whether user exists
        if (user == null) {
            throw new RuntimeException("User not found");
        }

        // 3. Check account status
        if (!user.isActive() || user.isDeleted()) {
            throw new RuntimeException("Account is inactive");
        }

        // 4. Convert User into UserResponseDTO
        UserResponseDTO response = new UserResponseDTO();

        response.setUserId(user.getUserId());
        response.setFullName(user.getFullName());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setRole(user.getRole());
        response.setPhone(user.getPhone());
        response.setAddress(user.getAddress());

        // 5. Return profile
        return response;
    }
    public void logout(String token) {
        tokenDAO.revokeToken(token);
    }

}
