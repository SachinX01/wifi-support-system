# Development Log

## Task 0 – Inspection and baseline (2026-12-08)
- **Objective:** understand the existing project before changing anything.
- **Work performed:** inspected pom.xml, application.properties, Java sources; checked tool versions; checked PostgreSQL service; plan approved by the student with changes (plain-text passwords, keep package name, simplest possible approach).
- **Findings:** Spring Initializr project, Spring Boot 4.2.0, Java 21 (Temurin 21.0.13), starters: jdbc, webmvc, validation, devtools, postgresql driver. No JPA/Lombok. `mvn` not on PATH → use `mvnw`. PostgreSQL 13 service running; `psql` at `C:\Program Files\PostgreSQL\13\bin`. No Git repo.
- **Commands:** `git init`, `git add -A`, `git commit` (baseline), `psql -c "CREATE DATABASE wifi_support_db"`.
- **Outcome:** baseline commit created; database created.
- **Next task:** configuration and schema.

## Task 1 – Configuration and schema
- **Objective:** connect to PostgreSQL and create the 7 tables.
- **Files:** application.properties, schema.sql.
- **Outcome:** app started (`Started WifiSupportSystemApplication in 5.4 s`); psql showed 7 tables and seed rows.

## Task 2 – Model and repository layer
- **Objective:** POJOs + JdbcTemplate repositories with RowMappers.
- **Files:** model/*, repository/*.
- **Outcome:** compiled.

## Task 3 – Service, security, controllers, error handling
- **Objective:** business rules and REST API.
- **Commands:** `./mvnw -q -DskipTests compile` → success; `./mvnw spring-boot:run`; API test script.
- **Outcome:** first API run failed for JSON requests (E01) → fixed with one property → 70/71.

## Task 4 – Frontend
- **Objective:** HTML/CSS/JS pages for all actors.
- **Commands:** `./mvnw process-resources`; curl status checks; Node syntax check of inline scripts.
- **Outcome:** all pages served, no syntax errors. `/` returned 404 until restart (E03).

## Task 5 – Testing
- **Commands:** `./mvnw test` (7 tests, all pass); restarted app; `bash project-docs/api_test.sh` → 71/71 PASS.

## Task 6 – Documentation
- README (run, DB setup, API, syllabus mapping, demo, viva) and all project-docs files.

## Current application state
- Backend: all four actors, all 13 modules, 7 tables – working and tested through the REST API.
- Frontend: all pages created and served; **not yet clicked through manually in a browser**.
- App runs on http://localhost:8080 with `mvnw.cmd spring-boot:run`.

## Next task
- Student performs the manual browser walkthrough (README §8) and reports any UI issue.
- Optional: remove test data created by the API test script before the demonstration.
