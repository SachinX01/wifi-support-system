# Customer Flow: Presentation and Technology Notes

This guide follows the customer demonstration documented in `PRESENTATION_CUSTOMER.md` and the end-to-end sequence in `README.md`. No PowerPoint flowchart was present in the workspace, so use this as the source-aligned version of that flow. If the slide uses different step names, keep the same implementation mapping and adjust the labels.

## Flow at a glance

```mermaid
flowchart TD
    A[Register and log in] --> B[Open customer dashboard]
    B --> C[Choose active category, priority, and description]
    C --> D{Request valid and no active duplicate?}
    D -- No --> E[Show validation or duplicate message]
    E --> C
    D -- Yes --> F[Save OPEN ticket and CREATED history]
    F --> G[View own complaints and ticket details]
    G --> H{Resolved yet?}
    H -- No --> I{Customer cancels?}
    H -- Yes --> J[Show resolution and customer-visible remarks]
    I -- Yes --> L[Mark ticket CANCELLED]
    I -- No --> K[Agent / optional technician handles the ticket]
    K --> G
```

## Step-by-step flow and concepts

| Flow step | What happens in the demo | Technology or concept to explain |
|---|---|---|
| 1. Register and log in | A customer registers, then signs in with their chosen account. | Static HTML forms and JavaScript `fetch()` send JSON to Spring REST endpoints. The auth controller creates a `LoginUser` in the HTTP session. The session cookie identifies later requests. Explain that this project uses session-based authentication, not JWT. |
| 2. Open the customer area | The customer dashboard checks the current user's role and loads their data. | `requireRole()` in `app.js` calls `/api/auth/me`. Spring's `AuthInterceptor` checks the session and URL role before protected API calls reach a controller. Role checks at the page improve navigation; the backend checks are the security boundary. |
| 3. Load complaint categories | The new-complaint form requests the available categories. | `GET /api/categories` is a REST read endpoint. `@GetMapping` maps the URL to a controller method; the service returns active categories. The frontend fills a select control with the JSON response. |
| 4. Enter and submit a complaint | The customer selects a category and priority, writes a description, and submits. | The browser serializes the form data as JSON. `POST /api/customer/tickets` is mapped by `@PostMapping`; `@RequestBody` converts JSON into `TicketRequest`, and `@RequestAttribute("loginUser")` receives the authenticated customer. `@ResponseStatus(HttpStatus.CREATED)` signals successful creation with HTTP 201. |
| 5. Validate and prevent duplicates | The application checks required fields, priority, category availability, and whether that customer already has an active complaint in the category. | `TicketService` owns business rules and uses `Validator`, the `Priority` enum, and `CategoryRepository`. `TicketRepository.countActiveForCustomerAndCategory()` uses `queryForObject()` with SQL parameters. A database unique index is a second safeguard against simultaneous duplicate submissions. Invalid input returns a client error; a duplicate is reported as a conflict. |
| 6. Save the complaint and its history | A valid complaint is inserted with status `OPEN`, then an initial `CREATED` event is recorded. | `@Transactional` on `TicketService.createTicket()` groups both writes: they commit together or roll back together. The repository uses `JdbcTemplate`, parameterized SQL (`?` placeholders), and a `KeyHolder` to return the generated ticket ID. `ticket_history` provides the audit trail. |
| 7. Show the customer's complaints | The customer opens My Complaints and sees status, category, priority, and assignment information. | `GET /api/customer/tickets` calls the service, which queries by the logged-in customer's ID. `JdbcTemplate.query()` reads rows, and `TicketRowMapper` maps each row into a `Ticket` POJO. This is the controller -> service -> repository layering pattern. |
| 8. Open details and history | The customer opens a ticket and follows its progress. | Shared ticket detail/history endpoints check access in `TicketService`; a customer can view only their own ticket. History queries return customer-visible entries only. Internal agent notes and technician work updates are stored with `is_customer_visible = FALSE`, so they are not shown to the customer. |
| 9. Cancel before resolution | The customer can cancel an eligible complaint while it has not been resolved. | `PUT /api/customer/tickets/{id}/cancel` uses `@PathVariable` to read the ticket ID. The service verifies ownership and checks the allowed status transition through `TicketStatus`; it updates the ticket and writes history in a transaction. The customer cannot cancel after resolution, and there is no general customer ticket-delete endpoint. |
| 10. Follow employee handling (optional extended demo) | An agent investigates; a technician may be assigned for a technical issue; the ticket is resolved and later may be closed. The customer sees only updates marked visible. | Employee actions change the ticket state and append history. The normal statuses include `OPEN`, `ASSIGNED`, `IN_PROGRESS`, optional `TECHNICIAN_ASSIGNED`, `RESOLVED`, and `CLOSED`; cancellation is `CANCELLED`. The technician path is optional, not required for every complaint. Resolution remarks are customer-visible only when the corresponding option is selected. |

## Annotations and APIs worth pointing out

| Annotation / API | Meaning in this flow |
|---|---|
| `@RestController` | Declares a controller whose return values are serialized as JSON. |
| `@RequestMapping("/api/customer")` | Provides the shared URL prefix for customer endpoints. |
| `@PostMapping`, `@GetMapping`, `@PutMapping` | Map HTTP methods and paths to create, read, and update actions. |
| `@RequestBody` | Converts an incoming JSON body to a Java request object such as `TicketRequest`. |
| `@RequestAttribute("loginUser")` | Reads the authenticated user that the interceptor placed on the request. |
| `@PathVariable` | Reads an identifier such as `{id}` from the URL. |
| `@ResponseStatus(HttpStatus.CREATED)` | Returns HTTP 201 for a successfully created complaint. |
| `@Service` | Registers the service bean and marks the business-logic layer. |
| `@Repository` | Registers the data-access layer; here it contains SQL through `JdbcTemplate`. |
| `@Transactional` | Ensures related ticket and history writes succeed or roll back together. |
| `@Component` on `AuthInterceptor` | Registers the interceptor that checks the session and role before protected API handling. |

Spring also wires controller, service, and repository dependencies through constructors. This is constructor dependency injection: classes declare what they need, and Spring supplies managed beans. There is no custom `@Aspect` in this project; transaction behavior is supplied by Spring's transaction infrastructure.

## Short spoken explanation

"The customer flow starts with a browser form built from HTML and JavaScript. JavaScript sends JSON to our Spring REST API. Before the request reaches the customer controller, the interceptor checks the logged-in session and role. The controller converts the request into a Java object and delegates to `TicketService`, where we validate the category, priority, description, and duplicate rule. The service saves the ticket and its initial history in one transaction. `TicketRepository` uses Spring `JdbcTemplate` with parameterized SQL, and a `RowMapper` converts database rows back into Java objects. The customer can then see their own tickets and customer-visible history, and can cancel an eligible ticket before resolution."

## Suggested live demonstration

1. Register and log in as a customer.
2. Open New Complaint; point out that the category list comes from the API.
3. Submit one complaint and identify its `OPEN` status and ticket ID.
4. Submit another active complaint in the same category to demonstrate duplicate protection.
5. Open My Complaints and the ticket details/history to show ownership-scoped tracking.
6. Cancel an eligible complaint and point out that it is cancelled, not deleted.
7. For the extended flow, switch to an agent and optionally a technician, then return to the customer view to compare visible and internal history.

## Presenter accuracy notes

- The frontend is static HTML, CSS, and JavaScript. This project does not use JSP.
- Data access uses Spring JDBC / `JdbcTemplate`, not JPA or Hibernate.
- Authentication uses an HTTP session, not JWT.
- The duplicate check is enforced in the service and backed by a database unique index for concurrent requests.
- A customer can view only their own tickets. Customer-visible history is filtered separately from employee-only remarks.
- A technician is optional: an agent or admin can resolve a basic issue without technician assignment.
- Passwords are currently stored as plain text as an academic-project simplification. Do not describe that as production-ready; use a password hash such as BCrypt in a production system.

## Source files to open during questions

- `src/main/resources/static/new-complaint.html` and `src/main/resources/static/js/app.js` — customer form and API calls.
- `src/main/java/com/wifi/wifi_support_system/controller/CustomerController.java` — customer REST endpoints and annotations.
- `src/main/java/com/wifi/wifi_support_system/config/AuthInterceptor.java` — session and role checks.
- `src/main/java/com/wifi/wifi_support_system/service/TicketService.java` — validation, ownership, transaction, status, and history rules.
- `src/main/java/com/wifi/wifi_support_system/repository/TicketRepository.java` — SQL, generated ID, duplicate count, and row mapping.
- `src/main/resources/schema.sql` — tables, indexes, and history visibility flag.