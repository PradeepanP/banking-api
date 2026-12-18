
package com.bank.banking_api.controller;

import com.bank.banking_api.dto.LoanTransactionResponseDTO;
import com.bank.banking_api.service.LoanTransactionService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class TransactionController {

    private final LoanTransactionService loanTransactionService;

    public TransactionController(
            LoanTransactionService loanTransactionService
    ) {
        this.loanTransactionService = loanTransactionService;
    }

    @GetMapping("/transactions/my")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<List<LoanTransactionResponseDTO>> getMyTransactions(
            Authentication authentication
    ) {

        return ResponseEntity.ok(
                loanTransactionService.getMyTransactions(
                        authentication.getName()
                )
        );
    }

    @GetMapping("/admin/transactions")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<LoanTransactionResponseDTO>> getAllTransactions() {

        return ResponseEntity.ok(
                loanTransactionService.getAllTransactions()
        );
    }
}
