
package com.bank.banking_api.dao;

import com.bank.banking_api.model.Loan;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

@Repository
public class LoanDAO {

    private final JdbcTemplate jdbcTemplate;

    public LoanDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Long createLoan(Loan loan) {

        String sql = """
            INSERT INTO loans (user_id, amount)
            VALUES (?, ?)
            """;

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {

            PreparedStatement ps = connection.prepareStatement(
                    sql,
                    new String[]{"loan_id"}
            );

            ps.setLong(1, loan.getUserId());
            ps.setBigDecimal(2, loan.getAmount());

            return ps;

        }, keyHolder);

        return keyHolder.getKey().longValue();
    }

    public int countLoansByUserId(Long userId) {

        String sql = """
                SELECT COUNT(*)
                FROM loans
                WHERE user_id = ?
                """;

        return jdbcTemplate.queryForObject(
                sql,
                Integer.class,
                userId
        );
    }

    public Loan findByLoanId(Long loanId) {

        String sql = """
                SELECT *
                FROM loans
                WHERE loan_id = ?
                """;

        List<Loan> loans = jdbcTemplate.query(
                sql,
                (rs, rowNum) -> {
                    Loan loan = new Loan();

                    loan.setLoanId(rs.getLong("loan_id"));
                    loan.setUserId(rs.getLong("user_id"));
                    loan.setAmount(rs.getBigDecimal("amount"));
                    loan.setCreatedAt(
                            rs.getTimestamp("created_at").toLocalDateTime()
                    );

                    return loan;
                },
                loanId
        );

        return loans.isEmpty() ? null : loans.get(0);
    }

    public List<Loan> findLoansByUserId(Long userId) {

        String sql = """
                SELECT *
                FROM loans
                WHERE user_id = ?
                ORDER BY created_at DESC
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Loan loan = new Loan();

            loan.setLoanId(rs.getLong("loan_id"));
            loan.setUserId(rs.getLong("user_id"));
            loan.setAmount(rs.getBigDecimal("amount"));
            loan.setCreatedAt(
                    rs.getTimestamp("created_at").toLocalDateTime()
            );

            return loan;
        }, userId);
    }

    public List<Loan> findAllLoans() {

        String sql = """
                SELECT *
                FROM loans
                ORDER BY created_at DESC
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Loan loan = new Loan();

            loan.setLoanId(rs.getLong("loan_id"));
            loan.setUserId(rs.getLong("user_id"));
            loan.setAmount(rs.getBigDecimal("amount"));
            loan.setCreatedAt(
                    rs.getTimestamp("created_at").toLocalDateTime()
            );

            return loan;
        });
    }
}
