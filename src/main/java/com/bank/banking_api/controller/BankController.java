
package com.bank.banking_api.controller;

import com.bank.banking_api.dto.LoanRequestDTO;
import com.bank.banking_api.dto.LoanResponseDTO;
import com.bank.banking_api.service.LoanService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class BankController {

    private final LoanService loanService;

    public BankController(LoanService loanService) {
        this.loanService = loanService;
    }

    @PostMapping("/loans")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<LoanResponseDTO> applyForLoan(
            @Valid @RequestBody LoanRequestDTO request,
            Authentication authentication
    ) {

        LoanResponseDTO response = loanService.applyForLoan(
                authentication.getName(),
                request
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/loans/my")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<List<LoanResponseDTO>> getMyLoans(
            Authentication authentication
    ) {

        return ResponseEntity.ok(
                loanService.getMyLoans(authentication.getName())
        );
    }

    @GetMapping("/loans/{loanId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<LoanResponseDTO> getMyLoan(
            @PathVariable Long loanId,
            Authentication authentication
    ) {

        return ResponseEntity.ok(
                loanService.getMyLoan(
                        authentication.getName(),
                        loanId
                )
        );
    }

    @GetMapping("/admin/loans")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<LoanResponseDTO>> getAllLoans() {

        return ResponseEntity.ok(
                loanService.getAllLoans()
        );
    }
}
