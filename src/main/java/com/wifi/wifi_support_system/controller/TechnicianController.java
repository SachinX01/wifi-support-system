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
import com.wifi.wifi_support_system.model.Ticket;
import com.wifi.wifi_support_system.model.TicketRequest;
import com.wifi.wifi_support_system.service.TicketService;

/** Technician APIs (only role TECHNICIAN can reach /api/technician/**). */
@RestController
@RequestMapping("/api/technician")
public class TechnicianController {

    private final TicketService ticketService;

    public TechnicianController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @GetMapping("/jobs")
    public List<Ticket> myJobs(@RequestAttribute("loginUser") LoginUser user) {
        return ticketService.getTechnicianJobs(user);
    }

    /** Technical work update (internal, not visible to customer). */
    @PostMapping("/jobs/{id}/remarks")
    public Map<String, String> workUpdate(@RequestAttribute("loginUser") LoginUser user, @PathVariable int id,
            @RequestBody TicketRequest req) {
        ticketService.addInternalRemark(user, id, req.getRemarks());
        return Map.of("message", "Work update saved.");
    }

    @PutMapping("/jobs/{id}/resolve")
    public Map<String, String> resolve(@RequestAttribute("loginUser") LoginUser user, @PathVariable int id,
            @RequestBody TicketRequest req) {
        ticketService.resolve(user, id, req.getRemarks(), req.isCustomerVisible());
        return Map.of("message", "Job marked as resolved.");
    }
}
