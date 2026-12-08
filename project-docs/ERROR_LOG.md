# Error Log

## E01 – JSON requests rejected with HTTP 400 (registration, add agent, add category)
- **Date/time:** 2026-12-08 00:13 IST
- **Error message (to client):** `{"status":400,"error":"Invalid request data. Please check the values you entered."}`
- **Console output:** `WARN ... GlobalExceptionHandler : Bad request data: JSON parse error: Cannot map 'null' into type 'int' (set 'DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES' to 'false' to allow)`
- **Operation:** first API test run – `POST /api/auth/register`, `POST /api/admin/agents`, `POST /api/admin/categories` (tests T01, T19, T58, T63).
- **File / line:** model POJOs `Customer`, `Agent`, `Technician`, `Category` (all-args constructors with `int` id parameter).
- **Root cause:** Spring Boot 4 uses Jackson 3. Because the project is compiled with `-parameters`, Jackson 3 uses the all-args constructor to create the object and passes `null` for the missing `customerId`/`agentId`/`categoryId`, which it refuses for a primitive `int` by default.
- **Diagnosis step:** added `log.warn` of the real message in `GlobalExceptionHandler.handleBadInput` (message is still hidden from the browser).
- **Fix:** `spring.jackson.deserialization.fail-on-null-for-primitives=false` in `application.properties`.
- **Files changed:** `application.properties`, `GlobalExceptionHandler.java` (logging only).
- **Fix worked:** Yes – re-run gave 70/71 PASS (remaining failure was T71, see E03).
- **Remaining issues:** none.

## E02 – Test-data side effect: seeded agent deleted during the failed first run
- **Date/time:** 2026-12-08 00:13 IST
- **Symptom:** in the second run, T54 "Admin assigns agent" returned `404 Agent 1 not found.`
- **Root cause:** in the first run no tickets existed (because of E01), so test T62 "delete agent with tickets" actually deleted agent 1. On restart `schema.sql` re-inserted the demo agent with a new id (2). The test script hard-coded agent id 1.
- **Fix:** the test script now reads the agent id from the login response. Not an application bug.
- **Fix worked:** Yes.

## E03 – Login page not served at `/` (T71)
- **Date/time:** 2026-12-08 00:24 IST
- **Symptom:** `GET /` → 404 while `/index.html` → 200.
- **Root cause:** Spring Boot registers the welcome page (`index.html`) only at start-up; the application had been started before `index.html` was created (DevTools restart does not re-create it from new static files).
- **Fix:** restarted the application. `GET /` → 200.
- **Files changed:** none.
- **Fix worked:** Yes.

## E04 – Application kept running after stopping the background task
- **Date/time:** 2026-12-08 00:25 IST
- **Symptom:** port 8080 still answered after stopping the `mvnw spring-boot:run` task.
- **Root cause:** stopping the Maven wrapper shell does not stop the forked `java.exe` child process on Windows.
- **Fix:** found the PID listening on 8080 (it was the app's own java process) and stopped it, then restarted.
- **Note for the student:** stop the app with `Ctrl+C` in the terminal where it runs.
