# Changelog

## 2026-12-08 00:05 IST – Task 0: baseline
- **Task:** inspect workspace, create Git baseline, create database.
- **Files created:** none (git repository initialised; baseline commit `2c4c5a2` of the Spring Initializr project).
- **Other:** created PostgreSQL database `wifi_support_db`.
- **Reason:** safe starting point before changes.

## 2026-12-08 00:08 IST – Task 1–2: configuration, schema, models, repositories
- **Files modified:** `src/main/resources/application.properties` (DataSource, SQL init, session timeout, error settings).
- **Files created:** `src/main/resources/schema.sql`; `model/` Admin, Customer, Agent, Technician, Category, Ticket, TicketHistory, Role, Priority, TicketStatus, LoginUser, LoginRequest, TicketRequest; `repository/` AdminRepository, CustomerRepository, AgentRepository, TechnicianRepository, CategoryRepository, TicketRepository, TicketHistoryRepository.
- **Summary:** 7 tables with PK/FK/NOT NULL, indexes and partial unique index for active complaints; seed data. POJOs with constructors/getters/setters. Every repository uses JdbcTemplate and a RowMapper.

## 2026-12-08 00:10 IST – Task 3–4: exceptions, services, security, controllers
- **Files created:** `exception/` ApiException, BadRequestException, UnauthorizedException, ForbiddenException, NotFoundException, DuplicateComplaintException, InvalidStatusTransitionException, GlobalExceptionHandler; `service/` Validator, AuthService, UserManagementService, CategoryService, TicketService, DashboardService, NotificationService; `config/` AuthInterceptor, WebConfig; `controller/` AuthController, CommonController, CustomerController, AgentController, TechnicianController, AdminController.
- **Summary:** full complaint workflow, duplicate prevention, status transition validation, history, remarks, assignment, dashboard, reports, notifications, session login with role checks.
- **Compilation:** `mvnw compile` – success.
- **Test:** API run 1 – 23 PASS / 48 FAIL (see ERROR_LOG E01).

## 2026-12-08 00:14 IST – Fix E01
- **Files modified:** `application.properties` (`spring.jackson.deserialization.fail-on-null-for-primitives=false`), `GlobalExceptionHandler.java` (log real cause of bad-request errors on the server).
- **Reason:** Jackson 3 refused JSON without primitive id fields.
- **Test:** API run 2/3 – 70 PASS / 1 FAIL (T71: frontend not yet created).

## 2026-12-08 00:22 IST – Task 5: frontend
- **Files created:** `static/index.html`, `register.html`, `customer-dashboard.html`, `new-complaint.html`, `customer-complaints.html`, `agent-dashboard.html`, `technician-dashboard.html`, `admin-dashboard.html`, `ticket-details.html`, `css/style.css`, `js/app.js`.
- **Summary:** fetch()-based pages for all four actors; role-aware actions on the complaint details page; status and priority badges; responsive layout.
- **Test:** all pages HTTP 200; JavaScript syntax check PASS.

## 2026-12-08 00:25 IST – Task 6: tests
- **Files created:** `src/test/java/.../TicketStatusTest.java`, `project-docs/api_test.sh`.
- **Test:** `mvnw test` – 7 run, 0 failures. API run 4 (fresh restart) – 71 PASS / 0 FAIL.

## 2026-12-08 00:30 IST – Task 7: documentation
- **Files created:** `README.md`, `db/create-database.sql`, `project-docs/` PROJECT_PLAN.md, DECISIONS.md, CHANGELOG.md, DEVELOPMENT_LOG.md, ERROR_LOG.md, TESTING_LOG.md, CODEX_TASKS.md.
