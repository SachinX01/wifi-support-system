# Technician Module: Two-Minute Presentation

**Target time: 2 minutes.** Focus on assigned jobs, internal work updates, and resolution. Refer to `PRESENTATION_GENERAL.md` for the shared JDBC/Spring overview.

## Suggested spoken script

“I am presenting the technician module. An agent or administrator assigns a technician to a complaint. The job then appears in that technician’s job list. `TechnicianController` exposes the job and update endpoints, while `TicketService` checks that the current technician is actually assigned before allowing changes.

The job list uses `TicketRepository.findByTechnician`. It calls `JdbcTemplate.query()` with a parameterized technician ID and a `RowMapper<Ticket>`. The RowMapper converts each PostgreSQL result row into a Java `Ticket` object, which the controller returns as JSON.

During investigation, a technician can add a work update. The service saves it in `ticket_history` with the action `WORK_UPDATE` and `is_customer_visible` set to false, so it remains internal. When the technician resolves the job, the service checks the ticket status, updates it to `RESOLVED`, and inserts a resolution history row. That operation is transactional. The technician can choose whether the resolution remarks are visible to the customer. This demonstrates object mapping, parameterized SELECT and INSERT/UPDATE operations, role checks, and transaction management.”

## Snippet to show: technician job query

From `TicketRepository.findByTechnician`:

```java
public List<Ticket> findByTechnician(int technicianId) {
    return jdbcTemplate.query(
            SELECT_JOINED + " WHERE t.technician_id = ? ORDER BY t.ticket_id DESC",
            MAPPER, technicianId);
}
```

`MAPPER` is a `RowMapper<Ticket>` that reads the `ResultSet` and creates a `Ticket` POJO.

## Concept → where used → feature

| Concept | Where | Feature it supports |
|---|---|---|
| REST and constructor injection | `TechnicianController` | Handles technician requests through `TicketService` |
| `JdbcTemplate.query()` | `TicketRepository.findByTechnician()` | Retrieves only jobs assigned to the signed-in technician |
| Parameterized SQL | Technician ID is bound to `?` | Avoids inserting user input into SQL text |
| `RowMapper` / POJO | `TicketRepository.TicketRowMapper` | Converts result rows to `Ticket` objects |
| `JdbcTemplate.update()` | `TicketHistoryRepository.save()` and ticket status update | Inserts work history and updates resolution status |
| Transaction and authorization | `TicketService.resolve()` | Only an assigned technician can resolve an eligible job, with history saved consistently |

## Quick demo

Open an assigned job, add a short work update, and resolve it with the customer-visible option selected. Show that the customer sees the resolution but not the internal work update.
