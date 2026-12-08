package com.wifi.wifi_support_system.repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import com.wifi.wifi_support_system.model.Ticket;

/**
 * Data access for the tickets table.
 * SELECT queries JOIN customers, categories, agents and technicians so that names can be shown.
 */
@Repository
public class TicketRepository {

    /** RowMapper: converts one joined row into a Ticket object. */
    static class TicketRowMapper implements RowMapper<Ticket> {
        @Override
        public Ticket mapRow(ResultSet rs, int rowNum) throws SQLException {
            Ticket t = new Ticket();
            t.setTicketId(rs.getInt("ticket_id"));
            t.setCustomerId(rs.getInt("customer_id"));
            // getObject(..., Integer.class) returns null when the column is NULL (no agent / technician yet)
            t.setAgentId(rs.getObject("agent_id", Integer.class));
            t.setTechnicianId(rs.getObject("technician_id", Integer.class));
            t.setCategoryId(rs.getInt("category_id"));
            t.setDescription(rs.getString("description"));
            t.setPriority(rs.getString("priority"));
            t.setStatus(rs.getString("status"));
            t.setCreatedAt(toLocal(rs.getTimestamp("created_at")));
            t.setUpdatedAt(toLocal(rs.getTimestamp("updated_at")));
            t.setCustomerName(rs.getString("customer_name"));
            t.setCustomerEmail(rs.getString("customer_email"));
            t.setCustomerPhone(rs.getString("customer_phone"));
            t.setCategoryName(rs.getString("category_name"));
            t.setAgentName(rs.getString("agent_name"));
            t.setTechnicianName(rs.getString("technician_name"));
            return t;
        }

        private static java.time.LocalDateTime toLocal(Timestamp ts) {
            return ts == null ? null : ts.toLocalDateTime();
        }
    }

    private static final RowMapper<Ticket> MAPPER = new TicketRowMapper();

    private static final String SELECT_JOINED = """
            SELECT t.*,
                   c.name   AS customer_name,
                   c.email  AS customer_email,
                   c.phone  AS customer_phone,
                   cat.category_name,
                   a.name   AS agent_name,
                   tech.name AS technician_name
            FROM tickets t
            JOIN customers c        ON c.customer_id = t.customer_id
            JOIN categories cat     ON cat.category_id = t.category_id
            LEFT JOIN agents a      ON a.agent_id = t.agent_id
            LEFT JOIN technicians tech ON tech.technician_id = t.technician_id
            """;

    private static final String ACTIVE_STATUSES = "('OPEN', 'ASSIGNED', 'IN_PROGRESS', 'TECHNICIAN_ASSIGNED')";

    private final JdbcTemplate jdbcTemplate;

    public TicketRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // ===================== INSERT =====================

    /** Inserts a new ticket and returns the generated ticket_id (using a KeyHolder). */
    public int save(Ticket t) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO tickets (customer_id, category_id, description, priority, status) VALUES (?, ?, ?, ?, ?)",
                    new String[] { "ticket_id" });
            ps.setInt(1, t.getCustomerId());
            ps.setInt(2, t.getCategoryId());
            ps.setString(3, t.getDescription());
            ps.setString(4, t.getPriority());
            ps.setString(5, t.getStatus());
            return ps;
        }, keyHolder);
        return keyHolder.getKey().intValue();
    }

    // ===================== SELECT =====================

    public Optional<Ticket> findById(int ticketId) {
        return jdbcTemplate.query(SELECT_JOINED + " WHERE t.ticket_id = ?", MAPPER, ticketId)
                .stream().findFirst();
    }

    public List<Ticket> findByCustomer(int customerId) {
        return jdbcTemplate.query(SELECT_JOINED + " WHERE t.customer_id = ? ORDER BY t.ticket_id DESC",
                MAPPER, customerId);
    }

    public List<Ticket> findUnassigned() {
        return jdbcTemplate.query(SELECT_JOINED + " WHERE t.agent_id IS NULL AND t.status = 'OPEN' ORDER BY t.ticket_id",
                MAPPER);
    }

    public List<Ticket> findByAgent(int agentId) {
        return jdbcTemplate.query(SELECT_JOINED + " WHERE t.agent_id = ? ORDER BY t.ticket_id DESC", MAPPER, agentId);
    }

    public List<Ticket> findByTechnician(int technicianId) {
        return jdbcTemplate.query(SELECT_JOINED + " WHERE t.technician_id = ? ORDER BY t.ticket_id DESC",
                MAPPER, technicianId);
    }

    public List<Ticket> findAll() {
        return jdbcTemplate.query(SELECT_JOINED + " ORDER BY t.ticket_id DESC", MAPPER);
    }

    public List<Ticket> findByStatus(String status) {
        return jdbcTemplate.query(SELECT_JOINED + " WHERE t.status = ? ORDER BY t.ticket_id DESC", MAPPER, status);
    }

    /** Used by the duplicate-complaint rule. */
    public int countActiveForCustomerAndCategory(int customerId, int categoryId) {
        return jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM tickets WHERE customer_id = ? AND category_id = ? AND status IN " + ACTIVE_STATUSES,
                Integer.class, customerId, categoryId);
    }

    // ===================== UPDATE =====================

    public int updateStatus(int ticketId, String status) {
        return jdbcTemplate.update(
                "UPDATE tickets SET status = ?, updated_at = CURRENT_TIMESTAMP WHERE ticket_id = ?",
                status, ticketId);
    }

    public int assignAgent(int ticketId, int agentId, String status) {
        return jdbcTemplate.update(
                "UPDATE tickets SET agent_id = ?, status = ?, updated_at = CURRENT_TIMESTAMP WHERE ticket_id = ?",
                agentId, status, ticketId);
    }

    /**
     * Agent picks an unassigned ticket.
     * The WHERE condition makes it safe: if two agents click at the same time,
     * only one UPDATE matches (returns 1), the other returns 0.
     */
    public int pickTicket(int ticketId, int agentId) {
        return jdbcTemplate.update(
                "UPDATE tickets SET agent_id = ?, status = 'ASSIGNED', updated_at = CURRENT_TIMESTAMP "
                        + "WHERE ticket_id = ? AND agent_id IS NULL AND status = 'OPEN'",
                agentId, ticketId);
    }

    public int assignTechnician(int ticketId, int technicianId, String status) {
        return jdbcTemplate.update(
                "UPDATE tickets SET technician_id = ?, status = ?, updated_at = CURRENT_TIMESTAMP WHERE ticket_id = ?",
                technicianId, status, ticketId);
    }

    // ===================== COUNTS & REPORTS =====================

    public int countAll() {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM tickets", Integer.class);
    }

    public int countByStatus(String status) {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM tickets WHERE status = ?", Integer.class, status);
    }

    /** Each row becomes a Map of column name -> value, e.g. {status=OPEN, total=3}. */
    public List<Map<String, Object>> countGroupedByStatus() {
        return jdbcTemplate.queryForList(
                "SELECT status AS label, COUNT(*) AS total FROM tickets GROUP BY status ORDER BY total DESC");
    }

    public List<Map<String, Object>> countGroupedByCategory() {
        return jdbcTemplate.queryForList("""
                SELECT cat.category_name AS label, COUNT(t.ticket_id) AS total
                FROM categories cat LEFT JOIN tickets t ON t.category_id = cat.category_id
                GROUP BY cat.category_name ORDER BY total DESC""");
    }

    public List<Map<String, Object>> countGroupedByPriority() {
        return jdbcTemplate.queryForList(
                "SELECT priority AS label, COUNT(*) AS total FROM tickets GROUP BY priority ORDER BY total DESC");
    }

    public List<Map<String, Object>> countGroupedByAgent() {
        return jdbcTemplate.queryForList("""
                SELECT a.name AS label, COUNT(t.ticket_id) AS total,
                       COUNT(t.ticket_id) FILTER (WHERE t.status IN ('RESOLVED', 'CLOSED')) AS resolved
                FROM agents a LEFT JOIN tickets t ON t.agent_id = a.agent_id
                GROUP BY a.name ORDER BY total DESC""");
    }

    public List<Map<String, Object>> countGroupedByTechnician() {
        return jdbcTemplate.queryForList("""
                SELECT tech.name AS label, COUNT(t.ticket_id) AS total,
                       COUNT(t.ticket_id) FILTER (WHERE t.status IN ('RESOLVED', 'CLOSED')) AS resolved
                FROM technicians tech LEFT JOIN tickets t ON t.technician_id = tech.technician_id
                GROUP BY tech.name ORDER BY total DESC""");
    }
}
