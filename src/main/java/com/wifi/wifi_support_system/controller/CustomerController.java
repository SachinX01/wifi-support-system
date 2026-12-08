package com.wifi.wifi_support_system.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.wifi.wifi_support_system.model.LoginUser;
import com.wifi.wifi_support_system.model.Ticket;
import com.wifi.wifi_support_system.model.TicketRequest;
import com.wifi.wifi_support_system.service.TicketService;

/** Customer APIs (only role CUSTOMER can reach /api/customer/**). */
@RestController
@RequestMapping("/api/customer")
public class CustomerController {

    private final TicketService ticketService;

    public CustomerController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @PostMapping("/tickets")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> createTicket(@RequestAttribute("loginUser") LoginUser user,
            @RequestBody TicketRequest req) {
        int id = ticketService.createTicket(user, req.getCategoryId(), req.getDescription(), req.getPriority());
        return Map.of("ticketId", id, "message", "Complaint #" + id + " submitted successfully.");
    }

    @GetMapping("/tickets")
    public List<Ticket> myTickets(@RequestAttribute("loginUser") LoginUser user) {
        return ticketService.getCustomerTickets(user);
    }

    @PutMapping("/tickets/{id}/cancel")
    public Map<String, String> cancel(@RequestAttribute("loginUser") LoginUser user, @PathVariable int id) {
        ticketService.cancelByCustomer(user, id);
        return Map.of("message", "Complaint #" + id + " cancelled.");
    }
}
