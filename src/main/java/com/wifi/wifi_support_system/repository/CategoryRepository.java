package com.wifi.wifi_support_system.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.wifi.wifi_support_system.model.Category;

/** Data access for the categories table. */
@Repository
public class CategoryRepository {

    static class CategoryRowMapper implements RowMapper<Category> {
        @Override
        public Category mapRow(ResultSet rs, int rowNum) throws SQLException {
            return new Category(
                    rs.getInt("category_id"),
                    rs.getString("category_name"),
                    rs.getString("description"),
                    rs.getBoolean("active"));
        }
    }

    private static final RowMapper<Category> MAPPER = new CategoryRowMapper();

    private final JdbcTemplate jdbcTemplate;

    public CategoryRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Category> findAll() {
        return jdbcTemplate.query("SELECT * FROM categories ORDER BY category_id", MAPPER);
    }

    public List<Category> findActive() {
        return jdbcTemplate.query("SELECT * FROM categories WHERE active = TRUE ORDER BY category_id", MAPPER);
    }

    public Optional<Category> findById(int id) {
        return jdbcTemplate.query("SELECT * FROM categories WHERE category_id = ?", MAPPER, id)
                .stream().findFirst();
    }

    public int save(Category c) {
        return jdbcTemplate.update(
                "INSERT INTO categories (category_name, description, active) VALUES (?, ?, ?)",
                c.getCategoryName(), c.getDescription(), c.isActive());
    }

    public int update(int id, Category c) {
        return jdbcTemplate.update(
                "UPDATE categories SET category_name = ?, description = ?, active = ? WHERE category_id = ?",
                c.getCategoryName(), c.getDescription(), c.isActive(), id);
    }

    public int delete(int id) {
        return jdbcTemplate.update("DELETE FROM categories WHERE category_id = ?", id);
    }
}
