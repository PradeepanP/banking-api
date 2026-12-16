package com.bank.banking_api.dao;

import com.bank.banking_api.model.Account;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

@Repository
public class AccountDAO {

    private final JdbcTemplate jdbcTemplate;

    public AccountDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Long createAccount(Account account) {

        String sql = """
                INSERT INTO bank_accounts
                (user_id, account_number, account_type, balance, status)
                VALUES (?, ?, ?, ?, ?)
                """;

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS
            );

            ps.setLong(1, account.getUserId());
            ps.setString(2, account.getAccountNumber());
            ps.setString(3, account.getAccountType());
            ps.setBigDecimal(4, account.getBalance());
            ps.setString(5, account.getStatus());

            return ps;
        }, keyHolder);

        return keyHolder.getKey().longValue();
    }

    public List<Account> findAccountsByUserId(Long userId) {

        String sql = """
                SELECT * FROM bank_accounts
                WHERE user_id = ?
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> {

            Account account = new Account();

            account.setAccountId(rs.getLong("account_id"));
            account.setUserId(rs.getLong("user_id"));
            account.setAccountNumber(rs.getString("account_number"));
            account.setAccountType(rs.getString("account_type"));
            account.setBalance(rs.getBigDecimal("balance"));
            account.setStatus(rs.getString("status"));

            return account;

        }, userId);
    }
}