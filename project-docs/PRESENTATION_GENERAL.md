# Shared Opening: Project and Common Concepts

**Target time: 2 minutes.** One presenter can deliver this before the four role presentations. Together, the shared opening and four role talks take about 10 minutes, excluding transitions and live demo time.

## Suggested spoken script

“Our project is a WiFi Customer Support Management System. Customers submit complaints, support agents investigate them, technicians handle assigned technical work, and administrators manage the system.

The application follows a layered architecture: the browser sends a request to a REST controller; the controller calls a service; the service applies business rules and calls a repository; the repository uses Spring `JdbcTemplate` to communicate with PostgreSQL.

Our database connection is configured in `application.properties`. Spring Boot creates the `DataSource` and `JdbcTemplate`, so repositories do not manually open and close a JDBC connection for every operation. We use parameterized SQL with `?` placeholders. `JdbcTemplate.update()` performs INSERT, UPDATE, and DELETE statements; `query()` retrieves multiple rows; and `queryForObject()` retrieves one value, such as a count.

The application uses Spring IoC. Annotations such as `@RestController`, `@Service`, and `@Repository` register beans. Dependencies are supplied through constructors, which is constructor-based dependency injection. A `RowMapper` converts each database result row into a Java object such as `Ticket` or `Category`.

For ticket workflows, service methods use `@Transactional` when a ticket change and its history entry must succeed together. Spring applies this transaction behavior using proxy-based AOP. We do not write a custom aspect in this project. After this overview, each presenter will show how these shared concepts support their role’s workflow.”

## Shared code snippets for slides

### PostgreSQL DataSource configuration

From `src/main/resources/application.properties`; replace the password with a placeholder in the slide:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/wifi_support_db
spring.datasource.username=postgres
spring.datasource.password=<your local database password>
spring.datasource.driver-class-name=org.postgresql.Driver
spring.sql.init.mode=always
```

**Concept → where used → feature:** DataSource configuration → Spring Boot properties → connects the application to PostgreSQL and initializes `schema.sql` at startup.

### Repository constructor injection and JDBC query

From `TicketRepository`:

```java
private final JdbcTemplate jdbcTemplate;

public TicketRepository(JdbcTemplate jdbcTemplate) {
    this.jdbcTemplate = jdbcTemplate;
}

public List<Ticket> findByCustomer(int customerId) {
    return jdbcTemplate.query(
            SELECT_JOINED + " WHERE t.customer_id = ? ORDER BY t.ticket_id DESC",
            MAPPER, customerId);
}
```

**Concept → where used → feature:** IoC and constructor injection → Spring supplies `JdbcTemplate` to `@Repository` → repository can run SQL without creating its own connection manager. `query()` and `RowMapper` → ticket retrieval → PostgreSQL rows become `Ticket` objects.

### Transaction and AOP connection

From `TicketService`:

```java
@Transactional
public int createTicket(...) {
    int ticketId = ticketRepository.save(ticket);
    addHistory(ticketId, "CREATED", ...);
    return ticketId;
}
```

This is a shortened illustration; use the actual method in `TicketService` if showing a complete code block. **Concept → where used → feature:** Spring transaction management, applied through a proxy/AOP mechanism → service operation → ticket creation and its history entry commit or roll back together. The project uses `@Transactional`; it does not define a custom `@Aspect` class.

## Hand-off order

1. Shared overview: architecture, database connection, Spring IoC/DI, JdbcTemplate, RowMapper, and transactions.
2. Customer: complaint submission and customer-owned records.
3. Agent: picking and investigating complaints.
4. Technician: work updates and technical resolution.
5. Admin: reports, assignments, and management CRUD.

Keep the common explanation here brief. Each role presenter should focus on their own code snippet and explain the chain: **concept → source location → feature/result**.
