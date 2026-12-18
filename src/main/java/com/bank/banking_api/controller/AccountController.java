package com.bank.banking_api.controller;

import com.bank.banking_api.dto.AccountDTO;
import com.bank.banking_api.service.AccountService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    public ResponseEntity<?> createAccount(
            @RequestBody AccountDTO accountDTO,
            Authentication authentication) {

        Long accountId = accountService.createAccount(
                authentication.getName(),
                accountDTO.getAccountType()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body("Account created successfully. Account ID: " + accountId);
    }

    @GetMapping
    public ResponseEntity<?> getAccounts(Authentication authentication) {

        return ResponseEntity.ok(
                accountService.getAccounts(authentication.getName())
        );
    }
}