package com.bank.banking_api.service;

import com.bank.banking_api.dao.AccountDAO;
import com.bank.banking_api.dao.UserDAO;
import com.bank.banking_api.model.Account;
import com.bank.banking_api.model.User;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class AccountService {

    private final AccountDAO accountDAO;
    private final UserDAO userDAO;

    public AccountService(AccountDAO accountDAO, UserDAO userDAO) {
        this.accountDAO = accountDAO;
        this.userDAO = userDAO;
    }

    public Long createAccount(String username, String accountType) {

        // Validate account type
        if (!accountType.equals("SAVINGS") &&
                !accountType.equals("CURRENT")) {
            throw new IllegalArgumentException("Invalid account type");
        }

        // Find the authenticated user
        User user = userDAO.findByUsername(username);

        if (user == null || !user.isActive() || user.isDeleted()) {
            throw new IllegalArgumentException("User not found or inactive");
        }

        // Create account
        Account account = new Account();

        account.setUserId(user.getUserId());
        account.setAccountNumber(generateAccountNumber());
        account.setAccountType(accountType);
        account.setBalance(BigDecimal.ZERO);
        account.setStatus("ACTIVE");

        return accountDAO.createAccount(account);
    }

    public List<Account> getAccounts(String username) {

        User user = userDAO.findByUsername(username);

        if (user == null) {
            throw new IllegalArgumentException("User not found");
        }

        return accountDAO.findAccountsByUserId(user.getUserId());
    }

    private String generateAccountNumber() {
        return "AC" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 12)
                .toUpperCase();
    }
}