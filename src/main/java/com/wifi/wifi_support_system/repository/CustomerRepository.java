package com.wifi.wifi_support_system.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.wifi.wifi_support_system.model.Customer;

/**
 * Data access for the customers table using Spring JdbcTemplate.
 * All SQL uses ? placeholders (parameterised queries) to prevent SQL injection.
 */
@Repository
public class CustomerRepository {

    /** RowMapper: converts one row of the ResultSet into a Customer Java object. */
    static class CustomerRowMapper implements RowMapper<Customer> {
        @Override
        public Customer mapRow(ResultSet rs, int rowNum) throws SQLException {
            return new Customer(
                    rs.getInt("customer_id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("phone"),
                    rs.getString("password"),
                    rs.getTimestamp("created_at").toLocalDateTime());
        }
    }

    private static final RowMapper<Customer> MAPPER = new CustomerRowMapper();

    private final JdbcTemplate jdbcTemplate;

    // Constructor injection: Spring passes the JdbcTemplate bean automatically
    public CustomerRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // ---------- SELECT ----------
    public List<Customer> findAll() {
        return jdbcTemplate.query("SELECT * FROM customers ORDER BY customer_id", MAPPER);
    }

    public Optional<Customer> findById(int id) {
        List<Customer> list = jdbcTemplate.query("SELECT * FROM customers WHERE customer_id = ?", MAPPER, id);
        return list.stream().findFirst();
    }

    public Optional<Customer> findByEmail(String email) {
        List<Customer> list = jdbcTemplate.query("SELECT * FROM customers WHERE LOWER(email) = LOWER(?)", MAPPER, email);
        return list.stream().findFirst();
    }

    public int count() {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM customers", Integer.class);
    }

    // ---------- INSERT ----------
    public int save(Customer obj) {
        return jdbcTemplate.update(
                "INSERT INTO customers (name, email, phone, password) VALUES (?, ?, ?, ?)",
                obj.getName(), obj.getEmail(), obj.getPhone(), obj.getPassword());
    }

    // ---------- UPDATE ----------
    public int update(int id, Customer obj) {
        return jdbcTemplate.update(
                "UPDATE customers SET name = ?, email = ?, phone = ? WHERE customer_id = ?",
                obj.getName(), obj.getEmail(), obj.getPhone(), id);
    }

    public int updatePassword(int id, String password) {
        return jdbcTemplate.update("UPDATE customers SET password = ? WHERE customer_id = ?", password, id);
    }

    // ---------- DELETE ----------
    public int delete(int id) {
        return jdbcTemplate.update("DELETE FROM customers WHERE customer_id = ?", id);
    }
}
