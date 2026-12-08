# Testing Log

## Automated unit / context tests – `mvnw test` (2026-12-08 00:25 IST)
| Test ID | Feature | Expected | Actual | Result |
|---|---|---|---|---|
| U01 | `TicketStatusTest.normalWorkflowIsAllowed` | transitions allowed | allowed | PASS |
| U02 | `TicketStatusTest.basicIssueCanBeResolvedWithoutTechnician` | IN_PROGRESS → RESOLVED allowed | allowed | PASS |
| U03 | `TicketStatusTest.cancelOnlyBeforeResolution` | cancel only from active | as expected | PASS |
| U04 | `TicketStatusTest.noReopening` | RESOLVED only → CLOSED; CLOSED/CANCELLED final | as expected | PASS |
| U05 | `TicketStatusTest.cannotSkipAgentAssignment` | OPEN cannot go to RESOLVED/TECHNICIAN_ASSIGNED/CLOSED | as expected | PASS |
| U06 | `TicketStatusTest.activeStatusesMatchDuplicateRule` | 4 active statuses | as expected | PASS |
| U07 | `WifiSupportSystemApplicationTests.contextLoads` (needs PostgreSQL) | Spring context starts, schema.sql runs | started | PASS |

Maven output: `Tests run: 7, Failures: 0, Errors: 0, Skipped: 0 – BUILD SUCCESS`.

## End-to-end REST API tests – `project-docs/api_test.sh` (curl against running app)
Run 1 (00:13): 23 PASS / 48 FAIL → caused by ERROR_LOG E01 (JSON deserialisation).
Run 2 (00:16, after fix): 66 PASS / 5 FAIL → E02 (test-data id) and E03-related T71 (no frontend yet).
Run 3 (00:20): 70 PASS / 1 FAIL → T71 only (index.html not yet created).
**Run 4 (00:27, fresh restart, final): 71 PASS / 0 FAIL.**

| Test ID | Feature | Input | Expected | Actual (run 4) | Result |
|---|---|---|---|---|---|
| T01 | Customer registration | valid name/email/phone/password | 200 | 200 | PASS |
| T02 | Duplicate email registration | same email | 400 | 400 "account with this email already exists" | PASS |
| T03 | Email validation | email "bad" | 400 | 400 | PASS |
| T04 | Login – wrong password | customer, wrong password | 401 | 401 | PASS |
| T05 | API without session | GET /api/customer/tickets | 401 | 401 | PASS |
| T06 | Customer login | correct details | 200, no password in body | 200, no password | PASS |
| T07 | Category list | GET /api/categories | 200, 6+ active | 200 | PASS |
| T08 | Submit complaint | cat 2, HIGH | 201 + ticketId | 201 | PASS |
| T09 | **Duplicate active complaint** | cat 2 again | 409 | 409 "already have an active complaint in category 'Slow Internet Speed'" | PASS |
| T10 | Validation – no description | | 400 | 400 | PASS |
| T11 | Validation – bad priority | URGENT | 400 | 400 | PASS |
| T12 | Submit 2nd complaint | cat 1 | 201 | 201 | PASS |
| T13 | View own complaints | | 200 | 200 | PASS |
| T14 | Customer → agent API | | 403 | 403 | PASS |
| T15 | Customer → admin API | | 403 | 403 | PASS |
| T16 | Cancel OPEN complaint | | 200 | 200 | PASS |
| T17 | Cancel already cancelled | | 409 | 409 | PASS |
| T18 | New complaint after cancel (same category) | cat 1 | 201 | 201 | PASS |
| T19–T20 | Second customer register/login | | 200 | 200 | PASS |
| T21 | View another customer's ticket | | 403 | 403 | PASS |
| T22 | Cancel another customer's ticket | | 403 | 403 | PASS |
| T23 | Agent login | demo agent | 200 | 200 | PASS |
| T24 | Agent – unassigned list | | 200 | 200 | PASS |
| T25 | Agent assigns technician to unpicked ticket | | 403 | 403 | PASS |
| T26 | Agent picks complaint | | 200 → ASSIGNED | 200 | PASS |
| T27 | Pick the same complaint again | | 409 | 409 | PASS |
| T28 | RESOLVED via status API | | 400 | 400 | PASS |
| T29 | Set IN_PROGRESS | | 200 | 200 | PASS |
| T30 | Close before resolve | | 409 | 409 | PASS |
| T31 | Internal remark | text containing marker | 200 | 200 | PASS |
| T32 | Assign technician | technicianId 1 | 200 → TECHNICIAN_ASSIGNED | 200 | PASS |
| T33 | Agent → admin API | | 403 | 403 | PASS |
| T34 | Customer history | | 200, internal remark absent | 200, absent (T34b PASS) | PASS |
| T35 | Missing ticket | id 999999 | 404 | 404 | PASS |
| T36 | Invalid id format | /api/tickets/abc | 400 | 400 | PASS |
| T37–T38 | Technician login, job list | | 200 | 200 | PASS |
| T39 | Technician work update | | 200 | 200 | PASS |
| T40 | Technician → admin API | | 403 | 403 | PASS |
| T41 | Resolve without remarks | | 400 | 400 | PASS |
| T42 | Technician resolves (customer-visible) | | 200 → RESOLVED | 200 | PASS |
| T43 | Technician views unrelated ticket | | 403 | 403 | PASS |
| T44 | Customer ticket details | | technician name + visible resolution | "Amit Technician", RESOLVED, remarks shown | PASS |
| T45 | Cancel RESOLVED ticket | | 409 | 409 | PASS |
| T46 | Agent closes RESOLVED | | 200 → CLOSED | 200 | PASS |
| T47 | Reopen CLOSED | status OPEN | 400 | 400 | PASS |
| T48–T49 | Admin login wrong / correct | | 401 / 200 | 401 / 200 | PASS |
| T50 | Dashboard statistics | | 200, 6 counts | 200 | PASS |
| T51 | Reports | | 200, 5 reports | 200 | PASS |
| T52–T53 | All tickets / filter OPEN | | 200 | 200 | PASS |
| T54 | Admin assigns agent | | 200 → ASSIGNED | 200 | PASS |
| T55 | Admin assigns technician | | 200 | 200 | PASS |
| T56 | Admin resolves – NOT customer-visible | | 200 | 200 | PASS |
| T57 | Customer views that ticket | | resolution remarks hidden | hidden (T57b PASS) | PASS |
| T58–T61 | Admin add / list / update / delete agent | | 200; no passwords in list | 200; T59b PASS | PASS |
| T62 | Delete agent who has tickets | | 409 | 409 | PASS |
| T63–T64 | Add category / duplicate name | | 200 / 409 | 200 / 409 | PASS |
| T65 | List customers | | 200 | 200 | PASS |
| T66 | Delete missing technician | | 404 | 404 | PASS |
| T67–T68 | Notifications customer / agent | | 200 | 200 | PASS |
| T69–T70 | Logout, API after logout | | 200 / 401 | 200 / 401 | PASS |
| T71 | Login page served | GET / and /index.html | 200 | 200 | PASS |

## Frontend checks
| Test ID | Check | Result |
|---|---|---|
| F01 | All 9 pages + css + js return HTTP 200 | PASS |
| F02 | Inline JavaScript of every page parses without syntax errors (Node `vm.Script` check) | PASS |
| F03 | **Manual click-through in a browser** | **NOT YET DONE** – to be performed by the student using the demo sequence in README §8 |

## Notes
- Database tables verified with psql: 7 tables present; seed rows 6 categories, 1 admin, 1 agent, 1 technician.
- The API test script creates test customers/tickets in `wifi_support_db` each time it runs.
