# Support Agent Module: Two-Minute Presentation

**Target time: 2 minutes.** Focus on how an agent claims and investigates work. Refer to `PRESENTATION_GENERAL.md` for the shared architecture and JDBC concepts.

## Suggested spoken script

“I am presenting the support agent module. The agent can view open, unassigned complaints, view tickets assigned to them, and pick a complaint to investigate. The REST endpoint is in `AgentController`; it gets the ticket ID from the URL and the current agent from the authenticated session data, then calls `TicketService`.

The important operation is `TicketRepository.pickTicket`. It uses `JdbcTemplate.update()` with a parameterized UPDATE. Its WHERE clause only matches a ticket that is still open and unassigned. If two agents try to pick the same ticket at once, only one update changes a row. The service checks the affected-row count and adds an `AGENT_ASSIGNED` history record in the same transaction.

After picking, the agent can move a ticket to `IN_PROGRESS`, add internal remarks, assign a technician, or resolve a basic issue. Internal remarks are recorded as not customer-visible, and customer history queries filter them out. This module demonstrates RESTful services, constructor injection, conditional SQL updates, transactions, and service-layer workflow rules.”

## Snippet to show: race-safe pick

From `TicketRepository.pickTicket`:

```java
public int pickTicket(int ticketId, int agentId) {
    return jdbcTemplate.update(
            "UPDATE tickets SET agent_id = ?, status = 'ASSIGNED', "
                    + "updated_at = CURRENT_TIMESTAMP "
                    + "WHERE ticket_id = ? AND agent_id IS NULL AND status = 'OPEN'",
            agentId, ticketId);
}
```

The service wraps picking and history creation in `@Transactional` and treats an update count of zero as “no longer available.”

## Concept → where used → feature

| Concept | Where | Feature it supports |
|---|---|---|
| REST endpoint and constructor DI | `AgentController` | Routes agent actions to `TicketService` |
| `JdbcTemplate.update()` | `TicketRepository.pickTicket()` | Assigns the ticket and changes its status |
| Parameterized SQL | `?` placeholders for agent and ticket IDs | Binds values safely and keeps SQL reusable |
| Transaction management | `TicketService.pickTicket()` | Ticket assignment and history entry are one operation |
| SQL condition / affected rows | `agent_id IS NULL AND status = 'OPEN'` | Prevents two agents from claiming the same ticket |
| Role/business-rule checks | `TicketService.checkCanWork()` | Limits work to the assigned agent or admin |

## Quick demo

Show an unassigned ticket, pick it, and show that it becomes assigned. Add a sample internal remark, then compare the agent history with the customer view to demonstrate that internal notes are hidden.
