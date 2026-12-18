
package com.bank.banking_api.service;

import com.bank.banking_api.dao.LoanTransactionDAO;
import com.bank.banking_api.dao.UserDAO;
import com.bank.banking_api.dto.LoanTransactionResponseDTO;
import com.bank.banking_api.model.User;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LoanTransactionService {

    private final LoanTransactionDAO loanTransactionDAO;
    private final UserDAO userDAO;

    public LoanTransactionService(
            LoanTransactionDAO loanTransactionDAO,
            UserDAO userDAO
    ) {
        this.loanTransactionDAO = loanTransactionDAO;
        this.userDAO = userDAO;
    }

    public List<LoanTransactionResponseDTO> getMyTransactions(
            String username
    ) {

        User user = userDAO.findByUsername(username);

        if (user == null || !user.isActive() || user.isDeleted()) {
            throw new RuntimeException("User not found or inactive");
        }

        return loanTransactionDAO.findByUserId(user.getUserId());
    }

    public List<LoanTransactionResponseDTO> getAllTransactions() {

        return loanTransactionDAO.findAllTransactions();
    }
}
