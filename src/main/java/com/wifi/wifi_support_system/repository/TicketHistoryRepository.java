package com.wifi.wifi_support_system.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.wifi.wifi_support_system.model.TicketHistory;

/**
 * Data access for ticket_history (audit trail + remarks + in-app notifications).
 * Customer-facing queries ALWAYS filter on is_customer_visible = TRUE,
 * so internal remarks can never reach a customer.
 */
@Repository
public class TicketHistoryRepository {

    static class TicketHistoryRowMapper implements RowMapper<TicketHistory> {
        @Override
        public TicketHistory mapRow(ResultSet rs, int rowNum) throws SQLException {
            TicketHistory h = new TicketHistory(
                    rs.getInt("ticket_id"),
                    rs.getString("action"),
                    rs.getString("old_status"),
                    rs.getString("new_status"),
                    rs.getString("remarks"),
                    rs.getString("updated_by_role"),
                    rs.getObject("updated_by_id", Integer.class),
                    rs.getBoolean("is_customer_visible"));
            h.setHistoryId(rs.getInt("history_id"));
            h.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
            return h;
        }
    }

    private static final RowMapper<TicketHistory> MAPPER = new TicketHistoryRowMapper();

    private final JdbcTemplate jdbcTemplate;

    public TicketHistoryRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public int save(TicketHistory h) {
        return jdbcTemplate.update("""
                INSERT INTO ticket_history
                  (ticket_id, action, old_status, new_status, remarks, updated_by_role, updated_by_id, is_customer_visible)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)""",
                h.getTicketId(), h.getAction(), h.getOldStatus(), h.getNewStatus(), h.getRemarks(),
                h.getUpdatedByRole(), h.getUpdatedById(), h.isCustomerVisible());
    }

    /** Full history (employees only). */
    public List<TicketHistory> findByTicket(int ticketId) {
        return jdbcTemplate.query(
                "SELECT * FROM ticket_history WHERE ticket_id = ? ORDER BY history_id", MAPPER, ticketId);
    }

    /** Customer-safe history: internal remarks are excluded in SQL. */
    public List<TicketHistory> findCustomerVisibleByTicket(int ticketId) {
        return jdbcTemplate.query(
                "SELECT * FROM ticket_history WHERE ticket_id = ? AND is_customer_visible = TRUE ORDER BY history_id",
                MAPPER, ticketId);
    }

    /** Latest resolution remark; when customerOnly is true only customer-visible remarks are returned. */
    public Optional<String> findLatestResolution(int ticketId, boolean customerOnly) {
        String sql = "SELECT remarks FROM ticket_history WHERE ticket_id = ? AND action = 'RESOLVED'"
                + (customerOnly ? " AND is_customer_visible = TRUE" : "")
                + " ORDER BY history_id DESC LIMIT 1";
        return jdbcTemplate.queryForList(sql, String.class, ticketId).stream().findFirst();
    }

    // ---------------- In-app notifications ----------------

    /** Visible updates on the customer's own tickets made by employees. */
    public List<TicketHistory> notificationsForCustomer(int customerId) {
        return jdbcTemplate.query("""
                SELECT h.* FROM ticket_history h JOIN tickets t ON t.ticket_id = h.ticket_id
                WHERE t.customer_id = ? AND h.is_customer_visible = TRUE AND h.updated_by_role <> 'CUSTOMER'
                ORDER BY h.history_id DESC LIMIT 20""", MAPPER, customerId);
    }

    /** Updates by other people on tickets assigned to this agent. */
    public List<TicketHistory> notificationsForAgent(int agentId) {
        return jdbcTemplate.query("""
                SELECT h.* FROM ticket_history h JOIN tickets t ON t.ticket_id = h.ticket_id
                WHERE t.agent_id = ? AND NOT (h.updated_by_role = 'AGENT' AND h.updated_by_id = ?)
                ORDER BY h.history_id DESC LIMIT 20""", MAPPER, agentId, agentId);
    }

    /** Updates by other people on tickets assigned to this technician. */
    public List<TicketHistory> notificationsForTechnician(int technicianId) {
        return jdbcTemplate.query("""
                SELECT h.* FROM ticket_history h JOIN tickets t ON t.ticket_id = h.ticket_id
                WHERE t.technician_id = ? AND NOT (h.updated_by_role = 'TECHNICIAN' AND h.updated_by_id = ?)
                ORDER BY h.history_id DESC LIMIT 20""", MAPPER, technicianId, technicianId);
    }

    /** Latest activity in the whole system not done by the admin. */
    public List<TicketHistory> notificationsForAdmin() {
        return jdbcTemplate.query(
                "SELECT * FROM ticket_history WHERE updated_by_role <> 'ADMIN' ORDER BY history_id DESC LIMIT 20",
                MAPPER);
    }
}
