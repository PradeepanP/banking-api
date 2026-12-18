
package com.bank.banking_api.service;

import com.bank.banking_api.dao.LoanDAO;
import com.bank.banking_api.dao.LoanTransactionDAO;
import com.bank.banking_api.dao.UserDAO;
import com.bank.banking_api.dto.LoanRequestDTO;
import com.bank.banking_api.dto.LoanResponseDTO;
import com.bank.banking_api.model.Loan;
import com.bank.banking_api.model.User;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LoanService {

    private final LoanDAO loanDAO;
    private final LoanTransactionDAO loanTransactionDAO;
    private final UserDAO userDAO;

    public LoanService(
            LoanDAO loanDAO,
            LoanTransactionDAO loanTransactionDAO,
            UserDAO userDAO
    ) {
        this.loanDAO = loanDAO;
        this.loanTransactionDAO = loanTransactionDAO;
        this.userDAO = userDAO;
    }

    @Transactional
    public LoanResponseDTO applyForLoan(
            String username,
            LoanRequestDTO request
    ) {

        User user = userDAO.findByUsername(username);

        if (user == null || !user.isActive() || user.isDeleted()) {
            throw new RuntimeException("User not found or inactive");
        }

        int loanCount = loanDAO.countLoansByUserId(user.getUserId());

        if (loanCount >= 3) {
            throw new RuntimeException("Maximum limit of 3 loans reached");
        }

        Loan loan = new Loan();

        loan.setUserId(user.getUserId());
        loan.setAmount(request.getAmount());

        Long loanId = loanDAO.createLoan(loan);

        Loan savedLoan = loanDAO.findByLoanId(loanId);

        loanTransactionDAO.createLoanTransaction(
                loanId,
                user.getUserId(),
                request.getAmount()
        );

        return mapToResponse(savedLoan, user.getFullName());
    }

    public List<LoanResponseDTO> getMyLoans(String username) {

        User user = userDAO.findByUsername(username);

        if (user == null || !user.isActive() || user.isDeleted()) {
            throw new RuntimeException("User not found or inactive");
        }

        return loanDAO.findLoansByUserId(user.getUserId())
                .stream()
                .map(loan -> mapToResponse(loan, user.getFullName()))
                .toList();
    }

    public LoanResponseDTO getMyLoan(
            String username,
            Long loanId
    ) {

        User user = userDAO.findByUsername(username);

        if (user == null || !user.isActive() || user.isDeleted()) {
            throw new RuntimeException("User not found or inactive");
        }

        Loan loan = loanDAO.findByLoanId(loanId);

        if (loan == null || !loan.getUserId().equals(user.getUserId())) {
            throw new RuntimeException("Loan not found");
        }

        return mapToResponse(loan, user.getFullName());
    }

    public List<LoanResponseDTO> getAllLoans() {

        return loanDAO.findAllLoans()
                .stream()
                .map(loan -> {
                    User user = userDAO.findById(loan.getUserId());

                    return mapToResponse(
                            loan,
                            user == null ? null : user.getFullName()
                    );
                })
                .toList();
    }

    private LoanResponseDTO mapToResponse(
            Loan loan,
            String fullName
    ) {

        LoanResponseDTO response = new LoanResponseDTO();

        response.setLoanId(loan.getLoanId());
        response.setUserId(loan.getUserId());
        response.setFullName(fullName);
        response.setAmount(loan.getAmount());
        response.setCreatedAt(loan.getCreatedAt());

        return response;
    }
}
