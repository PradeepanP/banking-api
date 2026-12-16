
package com.bank.banking_api.dao;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class TokenDAO {

    private final JdbcTemplate jdbcTemplate;

    public TokenDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Store a newly generated JWT
    public void saveToken(Long userId, String token) {

        String sql = """
                INSERT INTO user_tokens (user_id, token)
                VALUES (?, ?)
                """;

        jdbcTemplate.update(sql, userId, token);
    }

    // Check whether a JWT is active
    public boolean isTokenActive(String token) {

        String sql = """
                SELECT COUNT(*)
                FROM user_tokens
                WHERE token = ?
                AND is_revoked = FALSE
                """;

        Integer count = jdbcTemplate.queryForObject(
                sql,
                Integer.class,
                token
        );

        return count != null && count > 0;
    }

    // Revoke a JWT
    public void revokeToken(String token) {

        String sql = """
                UPDATE user_tokens
                SET is_revoked = TRUE
                WHERE token = ?
                """;

        jdbcTemplate.update(sql, token);
    }
}
