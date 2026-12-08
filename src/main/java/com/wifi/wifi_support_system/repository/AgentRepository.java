package com.wifi.wifi_support_system.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.wifi.wifi_support_system.model.Agent;

/**
 * Data access for the agents table using Spring JdbcTemplate.
 * All SQL uses ? placeholders (parameterised queries) to prevent SQL injection.
 */
@Repository
public class AgentRepository {

    /** RowMapper: converts one row of the ResultSet into a Agent Java object. */
    static class AgentRowMapper implements RowMapper<Agent> {
        @Override
        public Agent mapRow(ResultSet rs, int rowNum) throws SQLException {
            return new Agent(
                    rs.getInt("agent_id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("phone"),
                    rs.getString("password"),
                    rs.getTimestamp("created_at").toLocalDateTime());
        }
    }

    private static final RowMapper<Agent> MAPPER = new AgentRowMapper();

    private final JdbcTemplate jdbcTemplate;

    // Constructor injection: Spring passes the JdbcTemplate bean automatically
    public AgentRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // ---------- SELECT ----------
    public List<Agent> findAll() {
        return jdbcTemplate.query("SELECT * FROM agents ORDER BY agent_id", MAPPER);
    }

    public Optional<Agent> findById(int id) {
        List<Agent> list = jdbcTemplate.query("SELECT * FROM agents WHERE agent_id = ?", MAPPER, id);
        return list.stream().findFirst();
    }

    public Optional<Agent> findByEmail(String email) {
        List<Agent> list = jdbcTemplate.query("SELECT * FROM agents WHERE LOWER(email) = LOWER(?)", MAPPER, email);
        return list.stream().findFirst();
    }

    public int count() {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM agents", Integer.class);
    }

    // ---------- INSERT ----------
    public int save(Agent obj) {
        return jdbcTemplate.update(
                "INSERT INTO agents (name, email, phone, password) VALUES (?, ?, ?, ?)",
                obj.getName(), obj.getEmail(), obj.getPhone(), obj.getPassword());
    }

    // ---------- UPDATE ----------
    public int update(int id, Agent obj) {
        return jdbcTemplate.update(
                "UPDATE agents SET name = ?, email = ?, phone = ? WHERE agent_id = ?",
                obj.getName(), obj.getEmail(), obj.getPhone(), id);
    }

    public int updatePassword(int id, String password) {
        return jdbcTemplate.update("UPDATE agents SET password = ? WHERE agent_id = ?", password, id);
    }

    // ---------- DELETE ----------
    public int delete(int id) {
        return jdbcTemplate.update("DELETE FROM agents WHERE agent_id = ?", id);
    }
}
