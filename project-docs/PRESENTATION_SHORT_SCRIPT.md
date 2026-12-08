# Simple Presentation Script

## How to present

First, one person gives the short common introduction. Then each team member explains their module for about two minutes. For every code example, explain three things: **what concept it shows, what the code does, and which project feature uses it.**

The snippets below are taken from the project. Each presenter can put the snippet beside a screenshot of the related page.

---

## Common introduction: project and shared concepts

### Say this

“Our project is a WiFi Customer Support Management System. We developed it using Java, Spring Boot, Spring JDBC, and PostgreSQL.

The application has layers. A controller receives a web request, a service checks the rules, and a repository communicates with the database. Spring Boot starts and manages these parts as objects called beans. This is Spring IoC. Spring also connects the objects using dependency injection. In our project, we use constructor injection.

The database settings are in `application.properties`. Spring creates the database connection pool and `JdbcTemplate` from those settings. `JdbcTemplate` uses JDBC internally and manages the normal connection and statement handling for us.

In repository classes, `update()` is used for INSERT, UPDATE, and DELETE. `query()` reads multiple rows, and `queryForObject()` reads one result such as a count. We use `?` placeholders for values, and `RowMapper` converts database rows into Java objects such as `Ticket`. Ticket service methods use `@Transactional` when a ticket change and its history must be saved together.”

### Code 1: PostgreSQL configuration

From `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/wifi_support_db
spring.datasource.username=postgres
spring.datasource.password=<your password>
spring.datasource.driver-class-name=org.postgresql.Driver
```

**Explain simply:** “These properties tell Spring Boot where the PostgreSQL database is and which login and driver to use. We hide the real password in the presentation.”

### Code 2: Spring injects JdbcTemplate

From `TicketRepository`:

```java
private final JdbcTemplate jdbcTemplate;

public TicketRepository(JdbcTemplate jdbcTemplate) {
    this.jdbcTemplate = jdbcTemplate;
}
```

**Explain simply:** “`TicketRepository` needs `JdbcTemplate`. Spring creates the repository and passes `JdbcTemplate` into its constructor. This is constructor dependency injection. Spring manages these objects through IoC.”

### Other shared concepts to name

- `@SpringBootApplication` starts the Spring Boot application and its Spring container.
- `@RestController` and mappings such as `@GetMapping` and `@PostMapping` create REST endpoints.
- `@Service` marks business logic; `@Repository` marks database access.
- `JdbcTemplate.query()` reads rows; a `RowMapper` turns each row into a Java object.
- `JdbcTemplate.queryForObject()` is useful for one value, such as `COUNT(*)`.
- `@Transactional` uses Spring's transaction support around a method. In this project it helps keep ticket updates and ticket-history inserts together. We do not have a custom `@Aspect`.
- The pages are HTML, CSS, and JavaScript. **This project does not use JSP.**

### Understand how the concepts work

These notes are for learning and questions after the presentation. You do not need to read them all aloud.

#### 1. Spring Boot and auto-configuration

`WifiSupportSystemApplication` has `@SpringBootApplication`. When its `main` method runs, Spring Boot starts the application context and scans the project packages for components. Boot also looks at the dependencies and settings: because the project includes Spring Web MVC, JDBC, and the PostgreSQL driver, Boot configures the web server and database infrastructure. The application-specific settings are in `application.properties`; the schema is run from `schema.sql` because SQL initialization is enabled.

#### 2. IoC, beans, and dependency injection

IoC means the application does not create every service and repository itself using `new`. Spring creates and manages objects marked with annotations such as `@RestController`, `@Service`, and `@Repository`; these managed objects are called beans. A controller declares the service it needs in its constructor. Spring finds the matching service bean and passes it in. The service and repositories use the same pattern. This is constructor dependency injection, also called autowiring by type when Spring resolves the constructor parameters.

#### 3. Controller, service, and repository responsibilities

The controller translates web requests into method calls and responses. The service applies application rules, such as whether a user may work on a ticket or whether a status change is allowed. The repository contains SQL and handles reading or writing database records. Keeping these responsibilities separate makes the workflow easier to follow and test. In this project, for example, `CustomerController` calls `TicketService`, which calls `TicketRepository`.

#### 4. REST and JSON request handling

The browser sends an HTTP request to a URL such as `POST /api/customer/tickets`. Spring MVC matches the URL and method to an annotated controller method. `@RequestBody` asks Spring to convert the JSON body into a Java object such as `TicketRequest`; `@PathVariable` reads an ID from the URL. The method calls the service and returns an object, which Spring serializes to JSON for the browser. The frontend uses JavaScript `fetch()` to send and receive these requests.

#### 5. DataSource and JDBC connection management

The `spring.datasource.*` settings identify the PostgreSQL server, database, username, password, and driver. Spring Boot uses them to configure a `DataSource`, which supplies database connections; the project uses the default HikariCP connection pool. A pool reuses available connections instead of creating a brand-new database connection for every query. `JdbcTemplate` obtains a connection from the `DataSource`, runs the SQL, and releases the JDBC resources after the operation. Repository code normally does not manually close connections or statements.

#### 6. What the JdbcTemplate methods mean

- `update(sql, values...)` executes a DML statement: INSERT, UPDATE, or DELETE. Its return value is the number of rows affected. The project uses it for ticket inserts, status changes, history inserts, and category management.
- `query(sql, rowMapper, values...)` runs a SELECT that can return many rows. It applies the `RowMapper` to each row and returns a Java `List`.
- `queryForObject(sql, type, values...)` is for one result, such as `SELECT COUNT(*)`, returned as an `Integer`.

#### 7. Parameterized SQL

In SQL such as `SELECT ... WHERE technician_id = ?`, the question mark is a placeholder. The repository passes the technician ID as a separate argument to `JdbcTemplate`. JDBC binds it as a value instead of treating it as part of the SQL command. This is safer and handles data types correctly. Avoid constructing SQL by concatenating text entered by a user.

#### 8. RowMapper and POJOs

The database returns columns in a `ResultSet`. A `RowMapper<Ticket>` reads those columns, creates a `Ticket` object, and fills its fields. A POJO is an ordinary Java object used to hold data; `Ticket`, `Category`, and `TicketHistory` are examples. The controller can return these objects, and Spring converts them to JSON. `TicketRequest` is an example of a Java object used for incoming request data.

#### 9. DML and CRUD in this project

DML means Data Manipulation Language: INSERT, SELECT, UPDATE, and DELETE. CRUD describes the similar application actions Create, Read, Update, and Delete. The repository methods contain the SQL, while the service decides when an operation is allowed. For example, an admin can delete an unused category, but a database foreign key prevents deleting one still referenced by a ticket. Tickets use workflow actions such as cancel or resolve; there is no general ticket-delete endpoint.

#### 10. Transactions and `@Transactional`

Creating or changing a ticket often requires more than one SQL statement: update the `tickets` row and insert a `ticket_history` row. `@Transactional` tells Spring to run the service method within a database transaction. If the operation completes normally, Spring commits the changes. If an eligible exception escapes the method, Spring rolls the transaction back, avoiding a ticket update without its matching history entry. Spring applies this behavior using a proxy around the service bean; this is the relevant AOP mechanism in the project. There is no custom `@Aspect` written by the project.

#### 11. Interceptors and role checks

After login, `AuthController` stores a `LoginUser` in the HTTP session. `WebConfig` registers `AuthInterceptor` for API routes, except the public login/registration/category routes. Before a protected request reaches its controller, the interceptor checks for a session and checks that the user's role matches the URL prefix. It then places the user on the request so controller methods can receive it. Ticket ownership and assignment are checked again in `TicketService` for operations on individual tickets.

#### 12. Exception handling

If a service throws an application exception, `GlobalExceptionHandler` catches it through `@RestControllerAdvice` and returns a JSON error with an HTTP status. For example, a missing login becomes an unauthorized response, and a duplicate record or database relationship violation becomes a conflict response. This keeps error formatting in one place instead of repeating it in every controller.

#### 13. JSP clarification

JSP is a Java server-side page technology, but it is **not part of this project**. Spring Boot serves static HTML, CSS, and JavaScript files from `src/main/resources/static/`. The pages call REST APIs to get or change data. For the presentation, explain the actual HTML/JavaScript plus REST architecture rather than claiming JSP is used.

---

## Customer: about two minutes

### Say this

“I will explain the customer module and the Java concepts used in it.

The customer submits a complaint through the website. `CustomerController` receives the form data as a `TicketRequest` object and calls `TicketService`. This demonstrates a Spring REST controller and Java objects carrying data between layers.

The main business logic is in `TicketService.createTicket`. It checks the complaint details and prevents the same customer from having two active complaints in the same category. The method saves a `Ticket` and a history record. It uses `@Transactional`, so these related database changes are treated as one operation.

For JDBC, `TicketRepository.save` inserts the complaint using `JdbcTemplate.update()` and parameterized SQL. It also gets the generated ticket ID. The customer ticket list uses `JdbcTemplate.query()` and a `RowMapper` to convert database rows into `Ticket` objects. These concepts let the customer submit and view complaints.”

### Code to show: controller calls service

From `CustomerController`:

```java
int id = ticketService.createTicket(
        user, req.getCategoryId(), req.getDescription(), req.getPriority());
```

**Explain simply:** “The controller gets the customer information and request object, then passes them to the service. The controller handles the web request; the service handles the complaint rules.”

### Optional code if there is time: transaction

From `TicketService`:

```java
@Transactional
public int createTicket(LoginUser customer, Integer categoryId,
                String description, String priorityText) {
        if (categoryId == null) {
                throw new BadRequestException("Please select a category.");
        }
        String desc = Validator.required(description, "Description");
        Priority priority = parsePriority(priorityText);
        Category category = categoryRepository.findById(categoryId)
                        .filter(Category::isActive)
                        .orElseThrow(() -> new BadRequestException("Selected category is not available."));

        if (ticketRepository.countActiveForCustomerAndCategory(
                        customer.getId(), categoryId) > 0) {
                throw duplicateError(category);
        }

        int ticketId;
        try {
                ticketId = ticketRepository.save(
                                new Ticket(customer.getId(), categoryId, desc, priority.name()));
        } catch (DuplicateKeyException e) {
                throw duplicateError(category);
        }
        addHistory(ticketId, "CREATED", null, TicketStatus.OPEN.name(),
                        "Complaint submitted", customer, true);
    return ticketId;
}
```

**Explain simply:** “The ticket and its history are saved together. If the operation fails, Spring can roll back the transaction so the database does not keep only half of the operation.”

**Show:** customer complaint form, submitted complaint, and optionally the duplicate-complaint message.

---

## Support agent: about two minutes

### Say this

“I will explain the support agent module. The agent can see open complaints, pick one, investigate it, add an internal note, and assign a technician.

`AgentController` provides the REST endpoints and calls `TicketService`. When the agent picks a complaint, the service checks the workflow and calls `TicketRepository.pickTicket`.

This repository method demonstrates JDBC DML using `JdbcTemplate.update()`. The SQL changes the ticket to `ASSIGNED`, but only if it is still open and unassigned. The values use `?` placeholders, so they are bound as parameters. If two agents try to pick the same ticket, the first update succeeds and the other does not match the WHERE condition.

The service also writes a history record inside a transaction. Internal notes are saved as not customer-visible. This demonstrates how SQL, service rules, and transaction management work together for safe complaint assignment.”

### Code to show: safe ticket assignment

From `TicketRepository.pickTicket`:

```java
return jdbcTemplate.update(
        "UPDATE tickets SET agent_id = ?, status = 'ASSIGNED' "
                + "WHERE ticket_id = ? AND agent_id IS NULL AND status = 'OPEN'",
        agentId, ticketId);
```

**Explain simply:** “`update()` runs the SQL UPDATE. The `?` marks values supplied separately. The WHERE condition makes sure only an open, unassigned complaint can be picked.”

**Show:** available complaints, pick one, then show its `ASSIGNED` status.

---

## Technician: about two minutes

### Say this

“I will explain the technician module. The technician sees jobs assigned to them, adds work updates, and resolves a technical job.

The jobs endpoint calls `TicketService`, which gets the technician's ID from the logged-in user. `TicketRepository.findByTechnician` uses `JdbcTemplate.query()` to retrieve multiple database rows. The technician ID is passed using a `?` parameter.

The `RowMapper<Ticket>` reads each database result row and fills a `Ticket` Java object. This demonstrates how database records are modelled as Java POJOs and returned to the dashboard.

When resolving a job, `TicketService` checks that the technician is assigned and that the ticket is in the correct status. It updates the ticket and inserts a history record in a transaction. Work updates are internal, while resolution remarks can be marked visible to the customer. These concepts ensure the correct technician updates the correct job.”

### Code to show: retrieve technician jobs

From `TicketRepository.findByTechnician`:

```java
return jdbcTemplate.query(
        SELECT_JOINED + " WHERE t.technician_id = ? ORDER BY t.ticket_id DESC",
        MAPPER, technicianId);
```

**Explain simply:** “`query()` gets a list of rows. `MAPPER` converts every row into a `Ticket` object. The parameter makes sure this query gets jobs for this technician.”

**Show:** technician jobs, add an internal update, then resolve one assigned job.

---

## Administrator: about two minutes

### Say this

“I will explain the administrator module. The admin manages categories, agents, technicians, and complaint assignments, and can view dashboard reports.

`AdminController` is a REST controller. Spring injects its service objects through the constructor. The controller passes requests to services, and repositories perform the database work.

`CategoryRepository` is a simple example of CRUD using JDBC. It uses `JdbcTemplate.update()` for INSERT, UPDATE, and DELETE. It uses `query()` to read category rows, and a `RowMapper` creates `Category` Java objects. For the dashboard, `TicketRepository.countAll` uses `queryForObject()` because it returns one number.

The admin API is protected by `AuthInterceptor`, which checks the logged-in user's role. Database foreign keys also prevent deleting a category or staff member that is still used by a ticket. This module demonstrates CRUD, dependency injection, JDBC, Java objects, and database integrity.”

### Code to show: category INSERT

From `CategoryRepository`:

```java
return jdbcTemplate.update(
        "INSERT INTO categories (category_name, description, active) "
                + "VALUES (?, ?, ?)",
        c.getCategoryName(), c.getDescription(), c.isActive());
```

**Explain simply:** “This inserts a category. The category is a Java object, and its values are passed as parameters instead of being joined into the SQL string.”

**Show:** admin dashboard, then add or edit a category or assign a ticket.

---

## Quick concept-to-code reminder

| Say the concept | Point to this code | Explain the result |
|---|---|---|
| DataSource configuration | `application.properties` | Spring Boot connects to PostgreSQL |
| IoC and dependency injection | Constructor in a repository/controller | Spring supplies the required object |
| REST API | Controller annotations | HTTP requests call Java methods |
| JDBC INSERT/UPDATE/DELETE | `JdbcTemplate.update()` | Database rows are created, changed, or removed |
| JDBC SELECT list | `JdbcTemplate.query()` | Multiple rows are retrieved |
| Single result | `JdbcTemplate.queryForObject()` | One count/value is retrieved |
| Row mapping | `RowMapper<Ticket>` or `RowMapper<Category>` | ResultSet rows become Java POJOs |
| Transaction management | `@Transactional` in `TicketService` | Related ticket/history writes stay consistent |

## Accuracy reminders

- This project uses Spring JDBC, not JPA/Hibernate.
- This project uses static HTML, CSS, and JavaScript, not JSP.
- It uses constructor injection; one-constructor beans do not need an explicit `@Autowired` annotation.
- Spring's `@Transactional` uses Spring transaction infrastructure, but there is no custom `@Aspect` in this project.
- Admin can edit customers, but customers register themselves. There is no general ticket-delete endpoint.
- Hide passwords and personal data in presentation screenshots.