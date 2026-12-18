
package com.bank.banking_api.dao;

import com.bank.banking_api.model.User;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

@Repository
public class UserDAO {

    private final JdbcTemplate jdbcTemplate;

    public UserDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Long registerUser(User user) {

        String sql = """
                INSERT INTO users
                (full_name, username, email, password_hash,
                 role, phone, address)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {

            PreparedStatement ps = connection.prepareStatement(
                    sql,
                    new String[]{"user_id"}
            );

            ps.setString(1, user.getFullName());
            ps.setString(2, user.getUsername());
            ps.setString(3, user.getEmail());
            ps.setString(4, user.getPasswordHash());
            ps.setString(5, user.getRole());
            ps.setString(6, user.getPhone());
            ps.setString(7, user.getAddress());

            return ps;

        }, keyHolder);

        return keyHolder.getKey().longValue();
    }

    public boolean existsByUsername(String username) {

        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";

        Integer count = jdbcTemplate.queryForObject(
                sql,
                Integer.class,
                username
        );

        return count != null && count > 0;
    }


    public boolean existsByEmail(String email) {

        String sql = "SELECT COUNT(*) FROM users WHERE email = ?";

        Integer count = jdbcTemplate.queryForObject(
                sql,
                Integer.class,
                email
        );

        return count != null && count > 0;
    }
    public User findByUsername(String username) {

        String sql = """
            SELECT user_id, full_name, username, email,
                   password_hash, role, phone, address,
                   is_active, is_deleted
            FROM users
            WHERE username = ?
            """;

        List<User> users = jdbcTemplate.query(sql, (rs, rowNum) -> {

            User user = new User();

            user.setUserId(rs.getLong("user_id"));
            user.setFullName(rs.getString("full_name"));
            user.setUsername(rs.getString("username"));
            user.setEmail(rs.getString("email"));
            user.setPasswordHash(rs.getString("password_hash"));
            user.setRole(rs.getString("role"));
            user.setPhone(rs.getString("phone"));
            user.setAddress(rs.getString("address"));
            user.setActive(rs.getBoolean("is_active"));
            user.setDeleted(rs.getBoolean("is_deleted"));

            return user;
        }, username);

        return users.isEmpty() ? null : users.get(0);
    }

    public User findById(Long userId) {

        String sql = """
            SELECT *
            FROM users
            WHERE user_id = ?
            """;

        List<User> users = jdbcTemplate.query(sql, (rs, rowNum) -> {

            User user = new User();

            user.setUserId(rs.getLong("user_id"));
            user.setFullName(rs.getString("full_name"));
            user.setUsername(rs.getString("username"));
            user.setEmail(rs.getString("email"));
            user.setRole(rs.getString("role"));
            user.setActive(rs.getBoolean("is_active"));
            user.setDeleted(rs.getBoolean("is_deleted"));

            return user;

        }, userId);

        return users.isEmpty() ? null : users.get(0);
    }

}
