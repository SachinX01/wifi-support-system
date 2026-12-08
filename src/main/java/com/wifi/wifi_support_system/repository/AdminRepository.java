package com.wifi.wifi_support_system.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.wifi.wifi_support_system.model.Admin;

/** Data access for the admins table. */
@Repository
public class AdminRepository {

    // RowMapper written as a lambda expression (rs = ResultSet, rowNum = row number)
    private static final RowMapper<Admin> MAPPER = (rs, rowNum) -> new Admin(
            rs.getInt("admin_id"),
            rs.getString("username"),
            rs.getString("password"),
            rs.getTimestamp("created_at").toLocalDateTime());

    private final JdbcTemplate jdbcTemplate;

    public AdminRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<Admin> findByUsername(String username) {
        List<Admin> list = jdbcTemplate.query("SELECT * FROM admins WHERE username = ?", MAPPER, username);
        return list.stream().findFirst();
    }
}
