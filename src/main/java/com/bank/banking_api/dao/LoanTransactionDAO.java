
package com.bank.banking_api.dao;

import com.bank.banking_api.dto.LoanTransactionResponseDTO;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class LoanTransactionDAO {

    private final JdbcTemplate jdbcTemplate;

    public LoanTransactionDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void createLoanTransaction(
            Long loanId,
            Long userId,
            java.math.BigDecimal amount
    ) {

        String sql = """
                INSERT INTO loan_transactions
                (loan_id, user_id, transaction_type, amount)
                VALUES (?, ?, ?, ?)
                """;

        jdbcTemplate.update(
                sql,
                loanId,
                userId,
                "LOAN_ISSUED",
                amount
        );
    }

    public List<LoanTransactionResponseDTO> findByUserId(Long userId) {

        String sql = """
                SELECT t.*, u.full_name
                FROM loan_transactions t
                JOIN users u ON t.user_id = u.user_id
                WHERE t.user_id = ?
                ORDER BY t.transaction_date DESC
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> {

            LoanTransactionResponseDTO transaction =
                    new LoanTransactionResponseDTO();

            transaction.setTransactionId(
                    rs.getLong("transaction_id")
            );

            transaction.setLoanId(rs.getLong("loan_id"));
            transaction.setUserId(rs.getLong("user_id"));
            transaction.setFullName(rs.getString("full_name"));
            transaction.setTransactionType(
                    rs.getString("transaction_type")
            );
            transaction.setAmount(rs.getBigDecimal("amount"));
            transaction.setTransactionDate(
                    rs.getTimestamp("transaction_date").toLocalDateTime()
            );

            return transaction;

        }, userId);
    }

    public List<LoanTransactionResponseDTO> findAllTransactions() {

        String sql = """
                SELECT t.*, u.full_name
                FROM loan_transactions t
                JOIN users u ON t.user_id = u.user_id
                ORDER BY t.transaction_date DESC
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> {

            LoanTransactionResponseDTO transaction =
                    new LoanTransactionResponseDTO();

            transaction.setTransactionId(
                    rs.getLong("transaction_id")
            );

            transaction.setLoanId(rs.getLong("loan_id"));
            transaction.setUserId(rs.getLong("user_id"));
            transaction.setFullName(rs.getString("full_name"));
            transaction.setTransactionType(
                    rs.getString("transaction_type")
            );
            transaction.setAmount(rs.getBigDecimal("amount"));
            transaction.setTransactionDate(
                    rs.getTimestamp("transaction_date").toLocalDateTime()
            );

            return transaction;

        });
    }
}
