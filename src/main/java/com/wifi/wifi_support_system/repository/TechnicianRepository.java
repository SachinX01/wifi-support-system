package com.wifi.wifi_support_system.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.wifi.wifi_support_system.model.Technician;

/**
 * Data access for the technicians table using Spring JdbcTemplate.
 * All SQL uses ? placeholders (parameterised queries) to prevent SQL injection.
 */
@Repository
public class TechnicianRepository {

    /** RowMapper: converts one row of the ResultSet into a Technician Java object. */
    static class TechnicianRowMapper implements RowMapper<Technician> {
        @Override
        public Technician mapRow(ResultSet rs, int rowNum) throws SQLException {
            return new Technician(
                    rs.getInt("technician_id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("phone"),
                    rs.getString("password"),
                    rs.getTimestamp("created_at").toLocalDateTime());
        }
    }

    private static final RowMapper<Technician> MAPPER = new TechnicianRowMapper();

    private final JdbcTemplate jdbcTemplate;

    // Constructor injection: Spring passes the JdbcTemplate bean automatically
    public TechnicianRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // ---------- SELECT ----------
    public List<Technician> findAll() {
        return jdbcTemplate.query("SELECT * FROM technicians ORDER BY technician_id", MAPPER);
    }

    public Optional<Technician> findById(int id) {
        List<Technician> list = jdbcTemplate.query("SELECT * FROM technicians WHERE technician_id = ?", MAPPER, id);
        return list.stream().findFirst();
    }

    public Optional<Technician> findByEmail(String email) {
        List<Technician> list = jdbcTemplate.query("SELECT * FROM technicians WHERE LOWER(email) = LOWER(?)", MAPPER, email);
        return list.stream().findFirst();
    }

    public int count() {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM technicians", Integer.class);
    }

    // ---------- INSERT ----------
    public int save(Technician obj) {
        return jdbcTemplate.update(
                "INSERT INTO technicians (name, email, phone, password) VALUES (?, ?, ?, ?)",
                obj.getName(), obj.getEmail(), obj.getPhone(), obj.getPassword());
    }

    // ---------- UPDATE ----------
    public int update(int id, Technician obj) {
        return jdbcTemplate.update(
                "UPDATE technicians SET name = ?, email = ?, phone = ? WHERE technician_id = ?",
                obj.getName(), obj.getEmail(), obj.getPhone(), id);
    }

    public int updatePassword(int id, String password) {
        return jdbcTemplate.update("UPDATE technicians SET password = ? WHERE technician_id = ?", password, id);
    }

    // ---------- DELETE ----------
    public int delete(int id) {
        return jdbcTemplate.update("DELETE FROM technicians WHERE technician_id = ?", id);
    }
}
