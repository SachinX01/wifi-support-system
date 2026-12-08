package com.wifi.wifi_support_system.controller;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.wifi.wifi_support_system.model.LoginUser;
import com.wifi.wifi_support_system.model.Technician;
import com.wifi.wifi_support_system.model.Ticket;
import com.wifi.wifi_support_system.model.TicketRequest;
import com.wifi.wifi_support_system.service.TicketService;
import com.wifi.wifi_support_system.service.UserManagementService;

/** Support agent APIs (only role AGENT can reach /api/agent/**). */
@RestController
@RequestMapping("/api/agent")
public class AgentController {

    private final TicketService ticketService;
    private final UserManagementService userService;

    public AgentController(TicketService ticketService, UserManagementService userService) {
        this.ticketService = ticketService;
        this.userService = userService;
    }

    @GetMapping("/tickets/unassigned")
    public List<Ticket> unassigned() {
        return ticketService.getUnassignedTickets();
    }

    @GetMapping("/tickets")
    public List<Ticket> myTickets(@RequestAttribute("loginUser") LoginUser user) {
        return ticketService.getAgentTickets(user);
    }

    @PutMapping("/tickets/{id}/pick")
    public Map<String, String> pick(@RequestAttribute("loginUser") LoginUser user, @PathVariable int id) {
        ticketService.pickTicket(user, id);
        return Map.of("message", "Complaint #" + id + " is now assigned to you.");
    }

    @PutMapping("/tickets/{id}/status")
    public Map<String, String> status(@RequestAttribute("loginUser") LoginUser user, @PathVariable int id,
            @RequestBody TicketRequest req) {
        ticketService.changeStatus(user, id, req.getStatus());
        return Map.of("message", "Status updated.");
    }

    @PostMapping("/tickets/{id}/remarks")
    public Map<String, String> remarks(@RequestAttribute("loginUser") LoginUser user, @PathVariable int id,
            @RequestBody TicketRequest req) {
        ticketService.addInternalRemark(user, id, req.getRemarks());
        return Map.of("message", "Internal remark added.");
    }

    @PutMapping("/tickets/{id}/technician")
    public Map<String, String> assignTechnician(@RequestAttribute("loginUser") LoginUser user,
            @PathVariable int id, @RequestBody TicketRequest req) {
        ticketService.assignTechnician(user, id, req.getTechnicianId());
        return Map.of("message", "Technician assigned.");
    }

    @PutMapping("/tickets/{id}/resolve")
    public Map<String, String> resolve(@RequestAttribute("loginUser") LoginUser user, @PathVariable int id,
            @RequestBody TicketRequest req) {
        ticketService.resolve(user, id, req.getRemarks(), req.isCustomerVisible());
        return Map.of("message", "Complaint resolved.");
    }

    /** Technician list for the "assign technician" drop-down. */
    @GetMapping("/technicians")
    public List<Technician> technicians() {
        return userService.getTechnicians();
    }
}
