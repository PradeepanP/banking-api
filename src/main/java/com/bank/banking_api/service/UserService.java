
package com.bank.banking_api.service;

import com.bank.banking_api.dao.UserDAO;
import com.bank.banking_api.dao.TokenDAO;
import com.bank.banking_api.dto.LoginDTO;
import com.bank.banking_api.dto.UserDTO;
import com.bank.banking_api.dto.UserResponseDTO;
import com.bank.banking_api.model.User;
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

        user.setActive(true);
        user.setDeleted(false);

        return registerUser(user, "CUSTOMER");
    }

    public Long registerUser(User user, String role) {

        user.setRole(role);

        return userDAO.registerUser(user);
    }

    public String generateLoginToken(User user) {

        String token = jwtUtil.generateToken(
                user.getUserId(),
                user.getUsername(),
                user.getRole()
        );

        tokenDAO.saveToken(user.getUserId(), token);

        return token;
    }

    public User login(LoginDTO loginDTO) {

        User user = userDAO.findByUsername(loginDTO.getUsername());

        if (user == null) {
            throw new RuntimeException("Invalid username or password");
        }

        if (!user.isActive() || user.isDeleted()) {
            throw new RuntimeException("Account is inactive");
        }

        String enteredPasswordHash = hashPassword(loginDTO.getPassword());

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

        User user = userDAO.findByUsername(username);

        if (user == null) {
            throw new RuntimeException("User not found");
        }

        if (!user.isActive() || user.isDeleted()) {
            throw new RuntimeException("Account is inactive");
        }

        UserResponseDTO response = new UserResponseDTO();

        response.setUserId(user.getUserId());
        response.setFullName(user.getFullName());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setRole(user.getRole());
        response.setPhone(user.getPhone());
        response.setAddress(user.getAddress());

        return response;
    }

    public void logout(String token) {
        tokenDAO.revokeToken(token);
    }
}
