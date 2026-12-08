# Task Checklist

Status values: NOT STARTED · IN PROGRESS · COMPLETED · BLOCKED

## Priority 1 – Foundation
| Task | Status | Verified by |
|---|---|---|
| Inspect workspace, Git baseline | COMPLETED | commit 2c4c5a2 |
| Create database `wifi_support_db` | COMPLETED | psql |
| Spring Boot starts and connects to PostgreSQL | COMPLETED | startup log |
| 7 tables + indexes + seed data (`schema.sql`) | COMPLETED | psql table list |
| POJO models (7 + enums) | COMPLETED | compile |
| JdbcTemplate repositories + RowMappers | COMPLETED | API tests |
| Customer registration & login | COMPLETED | T01–T06 |
| Complaint registration | COMPLETED | T08, T12 |
| Duplicate complaint prevention | COMPLETED | T09, T18 |
| View complaints / complaint history | COMPLETED | T13, T34, T44 |
| Status updates with transition validation | COMPLETED | T29, T30, T47, U01–U05 |

## Priority 2 – Employee workflows
| Task | Status | Verified by |
|---|---|---|
| Agent login & dashboard | COMPLETED | T23–T24 |
| Agent pick complaint | COMPLETED | T26–T27 |
| Admin assigns agent | COMPLETED | T54 |
| Technician login & job dashboard | COMPLETED | T37–T38 |
| Technician assignment (agent/admin, one per ticket) | COMPLETED | T32, T55 |
| Internal remarks (hidden from customer) | COMPLETED | T31, T34b |
| Resolution remarks with optional customer visibility | COMPLETED | T42, T44b, T56, T57b |
| Complaint closure | COMPLETED | T46 |
| Customer cancellation before resolution | COMPLETED | T16, T45 |

## Priority 3 – Administration
| Task | Status | Verified by |
|---|---|---|
| Admin login | COMPLETED | T48–T49 |
| Manage customers / agents / technicians | COMPLETED | T58–T62, T65–T66 |
| Category management | COMPLETED | T63–T64 |
| Dashboard statistics | COMPLETED | T50 |
| Reports | COMPLETED | T51 |
| In-app notifications | COMPLETED | T67–T68 |
| Role-based access control | COMPLETED | T05, T14, T15, T21, T22, T33, T40, T43, T70 |
| Centralised error handling | COMPLETED | T02, T10, T35, T36, T62 |

## Frontend
| Task | Status | Verified by |
|---|---|---|
| Login, registration pages | COMPLETED | HTTP 200 + JS syntax check |
| Customer dashboard / new complaint / my complaints | COMPLETED | HTTP 200 + JS syntax check |
| Agent, technician, admin dashboards | COMPLETED | HTTP 200 + JS syntax check |
| Complaint details page (role-aware actions) | COMPLETED | HTTP 200 + JS syntax check |
| Manual browser walkthrough of all pages | NOT STARTED | to be done by the student (README §8) |

## Documentation
| Task | Status |
|---|---|
| README (run, DB setup, API, syllabus, demo, viva) | COMPLETED |
| project-docs records | COMPLETED |

## Not in scope (by requirement)
Scheduling, escalation, reopening, technician availability/acceptance, password hashing (student decision D03).
