# WiFi Customer Support Management System

FY MCA – Advanced Java project · Spring Boot 4.2 · Spring JDBC (JdbcTemplate) · PostgreSQL · HTML/CSS/JavaScript

Customers register WiFi complaints, support agents investigate and resolve them or assign a technician, technicians fix technical faults, and the admin manages users, categories, assignments, the dashboard and reports.

More documents are in [project-docs/](project-docs/) (plan, decisions, change log, error log, testing log, task list).

## Project Video

<iframe width="560" height="315" src="https://www.youtube.com/embed/PjqMnQtaBa4?si=QXh13JC-t17Z33gN" title="YouTube video player" frameborder="0" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin" allowfullscreen></iframe>

---

## 1. Requirements
- Java 21 (JDK)
- PostgreSQL 13 or newer running on `localhost:5432`
- No separate Maven installation needed – use the Maven Wrapper `mvnw` / `mvnw.cmd`

## 2. Database setup (one time)
1. Create the database (psql or pgAdmin):
   ```
   "C:\Program Files\PostgreSQL\13\bin\psql.exe" -U postgres -h localhost -f db/create-database.sql
   ```
   (or in pgAdmin: *Create → Database → `wifi_support_db`*)
2. Check the username/password in `src/main/resources/application.properties`:
   ```
   spring.datasource.url=jdbc:postgresql://localhost:5432/wifi_support_db
   spring.datasource.username=postgres
   spring.datasource.password=<your postgres password>
   ```
3. Tables are created **automatically** when the application starts (`src/main/resources/schema.sql`, safe to re-run – no DROP statements). It also inserts the 6 categories, the admin account, one demo agent and one demo technician.

## 3. Run the application
```
cd wifi-support-system
mvnw.cmd spring-boot:run        (Windows CMD / PowerShell: .\mvnw.cmd spring-boot:run)
./mvnw spring-boot:run          (Git Bash / Linux / macOS)
```
Open **http://localhost:8080** . Stop with `Ctrl + C`.

Run the tests: `mvnw.cmd test` (the context test needs PostgreSQL running).

### Demo accounts (inserted by `schema.sql`)
| Role | Login (select role on login page) | Password |
|---|---|---|
| Admin | username `admin` | see `schema.sql` |
| Support agent | `agent@wifi.com` | see `schema.sql` |
| Technician | `tech@wifi.com` | see `schema.sql` |
| Customer | register from the *Register here* link | chosen by you |

> Passwords are stored as plain text – a deliberate simplification for this academic project (see `project-docs/DECISIONS.md`, D03). They are never returned by any API.

## 4. Project structure
```
src/main/java/com/wifi/wifi_support_system/
├── WifiSupportSystemApplication.java   @SpringBootApplication – starts the IoC container
├── config/       WebConfig (bean configuration), AuthInterceptor (login + role check)
├── controller/   AuthController, CustomerController, AgentController,
│                 TechnicianController, AdminController, CommonController
├── service/      AuthService, TicketService, UserManagementService, CategoryService,
│                 DashboardService, NotificationService, Validator
├── repository/   7 repositories using JdbcTemplate, each with a RowMapper
├── model/        POJOs: Admin, Customer, Agent, Technician, Category, Ticket, TicketHistory
│                 enums: Role, Priority, TicketStatus; requests: LoginRequest, TicketRequest, LoginUser
└── exception/    ApiException + 6 specific exceptions, GlobalExceptionHandler (@RestControllerAdvice)
src/main/resources/
├── application.properties   DataSource, SQL init, session timeout
├── schema.sql               7 tables, indexes, seed data
└── static/                  index.html (login), register.html, customer-dashboard.html,
                             new-complaint.html, customer-complaints.html, agent-dashboard.html,
                             technician-dashboard.html, admin-dashboard.html, ticket-details.html,
                             css/style.css, js/app.js
db/create-database.sql       creates wifi_support_db
```

## 5. Complaint workflow
```
Customer submits ............................ OPEN
Admin assigns agent / agent picks ........... ASSIGNED
Agent starts investigation .................. IN_PROGRESS
Agent/admin assigns technician (optional) ... TECHNICIAN_ASSIGNED
Technician or agent resolves (remarks) ...... RESOLVED
Agent/admin closes .......................... CLOSED
Customer cancels before resolution .......... CANCELLED
```
No reopening, escalation or scheduling. Invalid moves return HTTP 409. Every change is saved in `ticket_history`.

## 6. REST API
All bodies are JSON. Errors: `{"status": <code>, "error": "<message>"}`.
Codes: 400 invalid input · 401 not logged in / wrong login · 403 wrong role or not your ticket · 404 not found · 409 duplicate complaint / invalid status change / record in use.

### Authentication (public)
| Method | URL | Body | Description |
|---|---|---|---|
| POST | /api/auth/register | `{name, email, phone, password}` | Customer self-registration |
| POST | /api/auth/login | `{role, loginId, password}` | role = CUSTOMER / AGENT / TECHNICIAN / ADMIN; loginId = email (admin: username) |
| POST | /api/auth/logout | – | Ends the session |
| GET | /api/auth/me | – | Current logged-in user |
| GET | /api/categories | – | Active categories (complaint form) |

### Any logged-in user (access checked in service)
| Method | URL | Description |
|---|---|---|
| GET | /api/tickets/{id} | Complaint details (customer: own only; resolution remarks only if customer-visible) |
| GET | /api/tickets/{id}/history | History (customer: customer-visible entries only) |
| GET | /api/notifications | In-app notifications for the current user |

### Customer – `/api/customer`
| Method | URL | Body | Description |
|---|---|---|---|
| POST | /tickets | `{categoryId, priority, description}` | Submit complaint (409 if active duplicate) |
| GET | /tickets | – | My complaints |
| PUT | /tickets/{id}/cancel | – | Cancel before resolution |

### Support agent – `/api/agent`
| Method | URL | Body | Description |
|---|---|---|---|
| GET | /tickets/unassigned | – | Available (OPEN, unassigned) complaints |
| GET | /tickets | – | Complaints assigned to me |
| PUT | /tickets/{id}/pick | – | Pick an unassigned complaint |
| PUT | /tickets/{id}/status | `{status}` | IN_PROGRESS or CLOSED |
| POST | /tickets/{id}/remarks | `{remarks}` | Internal troubleshooting remark |
| PUT | /tickets/{id}/technician | `{technicianId}` | Assign / change technician |
| PUT | /tickets/{id}/resolve | `{remarks, customerVisible}` | Resolve basic issue |
| GET | /technicians | – | Technician list for drop-down |

### Technician – `/api/technician`
| Method | URL | Body | Description |
|---|---|---|---|
| GET | /jobs | – | My assigned jobs |
| POST | /jobs/{id}/remarks | `{remarks}` | Technical work update (internal) |
| PUT | /jobs/{id}/resolve | `{remarks, customerVisible}` | Mark job resolved |

### Admin – `/api/admin`
| Method | URL | Body | Description |
|---|---|---|---|
| GET | /dashboard | – | Total / open / in-progress / resolved tickets, total customers, total technicians |
| GET | /reports | – | Counts by status, category, priority, agent, technician |
| GET | /tickets?status= | – | All complaints (optional status filter) |
| PUT | /tickets/{id}/agent | `{agentId}` | Assign / change support agent |
| PUT | /tickets/{id}/technician | `{technicianId}` | Assign / change technician |
| PUT | /tickets/{id}/status | `{status}` | IN_PROGRESS, CLOSED or CANCELLED |
| POST | /tickets/{id}/remarks | `{remarks}` | Internal remark |
| PUT | /tickets/{id}/resolve | `{remarks, customerVisible}` | Resolve |
| GET / PUT / DELETE | /customers, /customers/{id} | `{name, email, phone, password?}` | Manage customers |
| GET / POST / PUT / DELETE | /agents, /agents/{id} | `{name, email, phone, password}` | Manage support agents |
| GET / POST / PUT / DELETE | /technicians, /technicians/{id} | `{name, email, phone, password}` | Manage technicians |
| GET / POST / PUT / DELETE | /categories, /categories/{id} | `{categoryName, description, active}` | Manage categories |

---

## 7. Advanced Java syllabus concepts demonstrated

### Unit 3 – Spring Framework
| Concept | Where |
|---|---|
| POJO programming model | `model/*.java` – plain classes, constructors, getters/setters, no framework base class |
| IoC container | `SpringApplication.run(...)` creates the `ApplicationContext`, which creates all beans |
| Dependency Injection – constructor injection | every service/controller/repository, e.g. `TicketService(TicketRepository, TicketHistoryRepository, ...)` |
| Autowiring | single-constructor beans are autowired automatically by type (no `@Autowired` needed) |
| Stereotype annotations | `@Repository` (repositories), `@Service` (services), `@RestController` (controllers), `@Component` (`AuthInterceptor`), `@RestControllerAdvice` |
| Bean configuration | `@Configuration WebConfig` registers the interceptor bean; DataSource/JdbcTemplate beans configured from `application.properties` |

### Unit 5 – JDBC data access with Spring
| Concept | Where |
|---|---|
| DataSource configuration & connection management | `application.properties` → Spring Boot creates a HikariCP connection pool; JdbcTemplate opens/closes connections automatically |
| JdbcTemplate | injected into all 7 repositories |
| INSERT | `jdbcTemplate.update("INSERT ...")` – `CustomerRepository.save`, `TicketHistoryRepository.save`; `TicketRepository.save` uses `PreparedStatementCreator` + `KeyHolder` to get the generated id |
| SELECT | `jdbcTemplate.query(sql, rowMapper, args)` – lists; `queryForObject(sql, Integer.class, ...)` – counts; `queryForList` – reports as `List<Map<String,Object>>` |
| UPDATE | `TicketRepository.updateStatus / pickTicket / assignTechnician` |
| DELETE | `AgentRepository.delete`, `CategoryRepository.delete` |
| RowMapper | `CustomerRowMapper`, `TicketRowMapper`, `TicketHistoryRowMapper`, `CategoryRowMapper` (classes) and a lambda RowMapper in `AdminRepository` |
| Records as Java objects | each table row ↔ POJO |
| Parameterised SQL | every query uses `?` placeholders (prevents SQL injection) |
| Exception translation | `DuplicateKeyException`, `DataIntegrityViolationException`, `DataAccessException` handled in `GlobalExceptionHandler` |

### Unit 6 – Spring Boot
| Concept | Where |
|---|---|
| Spring Boot web app & auto-configuration | `@SpringBootApplication`, starters in `pom.xml` |
| PostgreSQL integration | `postgresql` driver + `spring.datasource.*` |
| RESTful web services | 6 `@RestController`s, `@GetMapping/@PostMapping/@PutMapping/@DeleteMapping`, `@PathVariable`, `@RequestBody`, `@RequestParam`, JSON |
| Transaction management | `@Transactional` on `TicketService` methods – ticket update + history insert succeed or roll back together |
| Database initialisation | `spring.sql.init.mode=always` + `schema.sql` |

### Other Java concepts
- **Collections & Generics:** `List<Ticket>`, `Map<TicketStatus, Set<TicketStatus>>`, `EnumSet`, `Optional<Customer>`, `RowMapper<T>`
- **Lambda expressions & streams:** lambda RowMapper, `Optional.filter(...).map(...)`, `list.stream().findFirst()`
- **Enums & switch expressions:** `Role`, `Priority`, `TicketStatus`; `switch (role) { case ADMIN -> ... }`
- **Exception handling:** custom exception hierarchy (`ApiException` → `NotFoundException`, ...) + `@RestControllerAdvice`
- **Text blocks:** multi-line SQL in `TicketRepository`

## 8. Demonstration sequence (about 10 minutes)
1. Show `schema.sql` and the 7 tables in pgAdmin; start the app (`mvnw.cmd spring-boot:run`).
2. **Customer:** register → login → New Complaint (*Slow Internet Speed*, HIGH) → submit the same category again → duplicate error shown.
3. Submit a second complaint (*Router Problem*) → My Complaints → cancel it → status CANCELLED.
4. **Agent** (new browser/incognito window): Available complaints → Pick → open it → status IN_PROGRESS → add an internal remark → assign technician.
5. **Customer:** open the complaint → technician name visible, internal remark NOT visible, notifications show updates.
6. **Technician:** My jobs → open → add work update → resolution remarks with "Customer can see" ticked → Mark as resolved.
7. **Customer:** sees RESOLVED + resolution remarks; cancel button gone (cannot cancel / reopen).
8. **Agent:** close the complaint → CLOSED.
9. **Admin:** dashboard numbers, reports, complaints filter, add a technician, add a category, try to delete an agent who has tickets → refused.
10. Show the `ticket_history` table in pgAdmin – full audit trail, `is_customer_visible` column.
11. Show code: a RowMapper, `JdbcTemplate` calls, `@Transactional`, constructor injection, `TicketStatus` transition map.

## 9. Viva questions and answers
1. **What is Spring JDBC / JdbcTemplate?** – A Spring module that removes JDBC boilerplate. JdbcTemplate opens and closes connections, creates statements, sets parameters, iterates result sets and translates `SQLException` into Spring's `DataAccessException`.
2. **Why JdbcTemplate instead of plain JDBC?** – No manual `try/finally` closing of `Connection`, `PreparedStatement`, `ResultSet`; less code; consistent exceptions; works with Spring transactions.
3. **What is a RowMapper?** – An interface `RowMapper<T>` with `mapRow(ResultSet rs, int rowNum)` that converts one database row into one Java object. Example: `TicketRowMapper`.
4. **Difference between `update()`, `query()` and `queryForObject()`?** – `update()` runs INSERT/UPDATE/DELETE and returns affected rows; `query()` returns a list of objects using a RowMapper; `queryForObject()` returns exactly one value/object (e.g. `COUNT(*)`).
5. **How do you get the generated ticket id?** – `jdbcTemplate.update(PreparedStatementCreator, KeyHolder)` with `GeneratedKeyHolder`.
6. **What is a DataSource?** – A factory for database connections. Spring Boot creates a HikariCP pooled DataSource from `spring.datasource.*` properties.
7. **What is IoC?** – Inversion of Control: the Spring container creates objects (beans) and wires their dependencies instead of the code using `new`.
8. **What is Dependency Injection and which type did you use?** – Supplying a class's dependencies from outside. Constructor injection, e.g. `TicketService` receives its repositories in its constructor; fields are `final` and easy to test.
9. **What is autowiring?** – Spring automatically finds a bean of the required type and injects it; with a single constructor no `@Autowired` is needed.
10. **@Component vs @Repository vs @Service vs @RestController?** – All register beans. `@Repository` = data access (plus exception translation), `@Service` = business logic, `@RestController` = REST endpoints returning JSON, `@Component` = generic bean.
11. **How is SQL injection prevented?** – Only parameterised SQL with `?` placeholders; values are bound by PreparedStatement.
12. **How do you prevent duplicate complaints?** – In `TicketService.createTicket` (inside `@Transactional`) a COUNT query checks for an active ticket with the same customer and category; plus a partial unique index in PostgreSQL in case two requests arrive at the same time.
13. **Why `@Transactional`?** – A status change and its history row must both be saved or both rolled back.
14. **How is the status lifecycle validated?** – `TicketStatus` holds a `Map<TicketStatus, Set<TicketStatus>>` of allowed transitions; `canMoveTo()` is checked before every update; invalid changes throw `InvalidStatusTransitionException` (HTTP 409).
15. **How does login/authorization work?** – On login the `LoginUser` (id, role, name) is stored in `HttpSession`. `AuthInterceptor` runs before every `/api/**` call, rejects missing sessions (401) and wrong roles by URL prefix (403). `TicketService` checks ownership (own ticket / assigned ticket).
16. **How are internal remarks hidden from customers?** – They are saved with `is_customer_visible = FALSE`, and customer queries add `WHERE is_customer_visible = TRUE` in SQL.
17. **Why seven separate user/data tables and not one users table?** – It follows the approved design; each actor has its own table, and `ticket_history` identifies the actor with `updated_by_role` + `updated_by_id`.
18. **How are passwords handled?** – Stored as plain text for simplicity (academic decision); they are never returned in any API because of `@JsonProperty(access = WRITE_ONLY)`. In production we would use BCrypt hashing.
19. **How are errors handled?** – `GlobalExceptionHandler` (`@RestControllerAdvice`) converts exceptions into JSON with proper HTTP codes; stack traces are only logged on the server.
20. **How are notifications implemented without a table?** – `NotificationService` reads the latest relevant rows from `ticket_history` for the logged-in user.
21. **What happens when two agents pick the same complaint?** – `UPDATE ... WHERE ticket_id = ? AND agent_id IS NULL AND status = 'OPEN'`; only the first update matches a row, the second gets 0 rows and a 409 message.
22. **Why no JPA/Hibernate?** – The syllabus focus is Spring JDBC; writing SQL with JdbcTemplate shows exactly how data access works.
