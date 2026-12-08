# Administrator Module: Two-Minute Presentation

**Target time: 2 minutes.** Focus on system oversight, assignments, reports, and management CRUD. Refer to `PRESENTATION_GENERAL.md` for shared connection and Spring concepts.

## Suggested spoken script

“I am presenting the administrator module. The admin dashboard displays ticket statistics and reports. The administrator can view and filter tickets, assign agents and technicians, and manage support agents, technicians, categories, and existing customer records.

The controller is `AdminController`; it delegates to services such as `DashboardService`, `TicketService`, `UserManagementService`, and `CategoryService`. For a clear JDBC example, `CategoryRepository` implements category CRUD. It uses `JdbcTemplate.query()` to retrieve categories and `JdbcTemplate.update()` for INSERT, UPDATE, and DELETE. The SQL uses `?` parameters, and a `RowMapper<Category>` converts rows to `Category` objects.

For a single result, such as the number of tickets, the repository uses `queryForObject()` with `Integer.class`. Ticket assignment and status changes go through transactional methods in `TicketService`, which also record history. User and category management methods are not all annotated with `@Transactional`, so we distinguish those CRUD operations from transactional ticket workflow operations. Database foreign keys prevent deleting records still used by tickets. Admins can edit customers, but customers register themselves; there is no general ticket-delete endpoint.”

## Snippet to show: category CRUD

From `CategoryRepository`:

```java
public List<Category> findAll() {
    return jdbcTemplate.query(
            "SELECT * FROM categories ORDER BY category_id", MAPPER);
}

public int save(Category c) {
    return jdbcTemplate.update(
            "INSERT INTO categories (category_name, description, active) "
                    + "VALUES (?, ?, ?)",
            c.getCategoryName(), c.getDescription(), c.isActive());
}

public int update(int id, Category c) {
    return jdbcTemplate.update(
            "UPDATE categories SET category_name = ?, description = ?, "
                    + "active = ? WHERE category_id = ?",
            c.getCategoryName(), c.getDescription(), c.isActive(), id);
}

public int delete(int id) {
    return jdbcTemplate.update(
            "DELETE FROM categories WHERE category_id = ?", id);
}
```

For a compact slide, show only `findAll`, `save`, and one of `update`/`delete`, then state that the repository uses the same pattern for the other DML operation.

## Concept → where used → feature

| Concept | Where | Feature it supports |
|---|---|---|
| REST API and constructor DI | `AdminController` | Connects dashboard and management requests to services |
| CRUD with `JdbcTemplate` | `CategoryRepository` and user repositories | Creates, displays, edits, and deletes supported records |
| `RowMapper<Category>` | `CategoryRepository` | Maps database rows to category objects |
| `queryForObject()` | `TicketRepository.countAll()` / dashboard queries | Returns a single count for statistics |
| Transaction management | Ticket operations in `TicketService` | Ticket mutation and its history entry stay consistent |
| Relational constraints | Foreign keys in `schema.sql` | Prevents deleting staff/category rows referenced by tickets |

## Quick demo

Show the dashboard and one report, filter tickets, then add or edit a category or agent. If demonstrating deletion, use a record not referenced by a ticket; otherwise show the constraint error and explain why it protects data.
