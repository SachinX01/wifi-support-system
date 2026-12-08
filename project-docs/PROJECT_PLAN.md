# Project Plan – WiFi Customer Support Management System

FY MCA – Advanced Java project (Spring Boot + Spring JDBC + PostgreSQL)

## 1. Objective
Build a simple web application that tracks WiFi/internet complaints from registration to resolution and closure, while demonstrating Spring Framework, Spring JDBC (JdbcTemplate, RowMapper) and Spring Boot.

## 2. Problem statement
Internet service customers face problems such as no internet, slow speed, frequent disconnections, router faults and WiFi configuration issues. Without a system, complaints are lost, duplicated, and customers cannot see progress. This system lets customers register complaints, support agents investigate them, technicians fix technical faults, and an administrator monitor everything.

## 3. Technology stack
| Layer | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4.2.0 (Spring Framework, Spring MVC) |
| Data access | Spring JDBC – JdbcTemplate, RowMapper (no JPA / Hibernate) |
| Database | PostgreSQL 13 – database `wifi_support_db` |
| Build | Maven (Maven Wrapper `mvnw`) |
| Frontend | HTML5, CSS3, vanilla JavaScript (`fetch()`) |
| IDE | VS Code |

Not used: JPA, Hibernate, Spring Data, Lombok, React/Angular, Docker, microservices, JWT, Spring Security.

## 4. Actors
1. **Customer** – self-register, login/logout, submit complaint (category, priority, description), view own complaints, status and history, cancel before resolution, see assigned technician and customer-visible resolution remarks.
2. **Support Agent** – login/logout, view unassigned complaints, pick a complaint, view complaints assigned to them, update status, add internal remarks, assign one technician, resolve basic issues, close resolved complaints.
3. **Technician** – login/logout, view assigned jobs with customer details, add technical work updates, submit resolution remarks and mark the job resolved.
4. **Admin** (single account) – login/logout, manage customers, agents, technicians and categories, view and manage all complaints, assign agents and technicians, dashboard statistics, basic reports.

## 5. Modules
| # | Module | Main classes |
|---|---|---|
| 1 | Authentication & user management | AuthController, AuthService, AuthInterceptor, UserManagementService |
| 2 | Customer management | AdminController (customers), CustomerRepository |
| 3 | Complaint registration | CustomerController, TicketService.createTicket |
| 4 | Complaint management | AdminController (tickets), TicketService |
| 5 | Complaint assignment | TicketService.pickTicket / assignAgent / assignTechnician |
| 6 | Technician management | AdminController (technicians), TechnicianController |
| 7 | Complaint status management | TicketStatus (transition map), TicketService.changeStatus |
| 8 | Internal & resolution remarks | TicketService.addInternalRemark / resolve |
| 9 | Category management | CategoryService, CategoryRepository |
| 10 | Admin dashboard | DashboardService.getStats |
| 11 | Reports | DashboardService.getReports |
| 12 | History & audit tracking | TicketHistoryRepository (every change is recorded) |
| 13 | In-app notifications | NotificationService (built from ticket_history) |

Not included (by requirement): scheduling, escalation, reopening, technician availability, technician acceptance.

## 6. Business rules
| Rule | Implementation |
|---|---|
| Duplicate complaints | Service checks for an active ticket (OPEN, ASSIGNED, IN_PROGRESS, TECHNICIAN_ASSIGNED) for same customer + category inside a transaction; a partial unique index in the database is a second safety net. HTTP 409. |
| Complaint editing | No edit API exists for customers. |
| Cancellation | Customer can cancel only while the ticket is active (before RESOLVED). |
| Reopening | Not allowed – RESOLVED can only go to CLOSED; CLOSED / CANCELLED are final. |
| Technician assignment | One `technician_id` column per ticket; re-assignment replaces it. |
| Technician acceptance / availability | Not implemented (not required). |
| Internal remarks | Saved with `is_customer_visible = FALSE`; customer APIs filter them out in SQL. |
| Resolution remarks | Customer visibility chosen with a checkbox when resolving. |
| Notifications | In-app only (latest relevant history entries). |

## 7. Status lifecycle
```
OPEN ──► ASSIGNED ──► IN_PROGRESS ──► TECHNICIAN_ASSIGNED ──► RESOLVED ──► CLOSED
  │          │  └──────────────► TECHNICIAN_ASSIGNED      ▲
  │          └──────────────────────────────► RESOLVED ────┘ (basic issue)
  └── any active status ──► CANCELLED (customer / admin)
```
Allowed transitions are kept in a `Map<TicketStatus, Set<TicketStatus>>` in `TicketStatus.java`. Every change is written to `ticket_history`.

## 8. Database design (7 tables)
`admins`, `customers`, `agents`, `technicians`, `categories`, `tickets`, `ticket_history` – see `src/main/resources/schema.sql`.

- `tickets.customer_id → customers`, `tickets.agent_id → agents` (nullable), `tickets.technician_id → technicians` (nullable), `tickets.category_id → categories`.
- `ticket_history.ticket_id → tickets`; the actor is stored as `updated_by_role` + `updated_by_id` because users live in four different tables.
- Indexes on ticket foreign keys and status; partial unique index `uq_active_ticket_per_category`.

## 9. Architecture
```
Browser (HTML/CSS/JS, fetch)
   ↓ JSON over HTTP, session cookie
@RestController  (controller package)
   ↓
@Service         (service package – business rules, @Transactional)
   ↓
@Repository      (repository package – SQL + JdbcTemplate + RowMapper)
   ↓
JdbcTemplate → DataSource (HikariCP) → PostgreSQL
```
Package root: `com.wifi.wifi_support_system` (model, repository, service, controller, exception, config).

## 10. MVP and future enhancements
**MVP (implemented):** all four actors, complete workflow, 7 tables, dashboard, reports, notifications, history.

**Future enhancements:** password hashing (BCrypt), email/SMS notifications, pagination and search, file attachments, customer feedback rating, SLA timers.
