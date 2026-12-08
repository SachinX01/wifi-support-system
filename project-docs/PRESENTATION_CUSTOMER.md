# Customer Module: Two-Minute Presentation

**Target time: 2 minutes.** Focus on submitting and tracking a complaint. The shared JDBC and Spring overview is in `PRESENTATION_GENERAL.md`; briefly connect your example to it rather than repeating the full explanation.

## Suggested spoken script

“I am presenting the customer module. A customer selects an active complaint category, enters a description and priority, and submits the form. The browser sends the request to `CustomerController`. The controller receives the logged-in `LoginUser` and a `TicketRequest`, then delegates to `TicketService`.

In `TicketService.createTicket`, the application validates the request and category, then checks whether the customer already has an active complaint in that category. If there is no duplicate, `TicketRepository.save` inserts the ticket using parameterized SQL and returns its generated ID. The service also inserts a `CREATED` entry into `ticket_history`.

This demonstrates REST controllers, Java request and domain objects, service/repository separation, `JdbcTemplate`, parameterized SQL, and `@Transactional`. The transaction matters because the ticket and its initial history entry must not get out of sync. The customer can then view only their own complaints and cancel one before it is resolved. There is no general customer ticket-delete operation.”

## Snippet to show: service workflow

From `TicketService.createTicket` (shortened for the slide):

```java
@Transactional
public int createTicket(LoginUser customer, Integer categoryId,
        String description, String priorityText) {
    // Validate request and confirm category is active.
    if (ticketRepository.countActiveForCustomerAndCategory(
            customer.getId(), categoryId) > 0) {
        throw duplicateError(category);
    }

    int ticketId = ticketRepository.save(
            new Ticket(customer.getId(), categoryId, desc, priority.name()));
    addHistory(ticketId, "CREATED", null, TicketStatus.OPEN.name(),
            "Complaint submitted", customer, true);
    return ticketId;
}
```

The omitted setup lines define `desc`, `priority`, and the active `category`; say this is an excerpt, not the full method.

## Concept → where used → feature

| Concept | Where | Feature it supports |
|---|---|---|
| REST API and Java request object | `CustomerController.createTicket`, `TicketRequest` | Receives the submitted form as JSON |
| Constructor injection | `CustomerController(TicketService)` | Spring supplies the service bean |
| Transaction management | `TicketService.createTicket()` | Ticket insert and initial history insert stay consistent |
| `queryForObject()` | `TicketRepository.countActiveForCustomerAndCategory()` | Counts active duplicates before insertion |
| Parameterized INSERT and generated key | `TicketRepository.save()` | Saves a `Ticket` and returns its database ID |
| POJO/domain modelling | `Ticket`, `LoginUser` | Carries ticket and identity data between layers |

## Quick demo

Submit one complaint, show its new ticket ID, then try another active complaint in the same category to show duplicate protection. Show the customer's ticket list and, if time permits, cancel an eligible ticket.
