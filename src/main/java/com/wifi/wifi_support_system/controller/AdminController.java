package com.wifi.wifi_support_system.controller;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.wifi.wifi_support_system.model.Agent;
import com.wifi.wifi_support_system.model.Category;
import com.wifi.wifi_support_system.model.Customer;
import com.wifi.wifi_support_system.model.LoginUser;
import com.wifi.wifi_support_system.model.Technician;
import com.wifi.wifi_support_system.model.Ticket;
import com.wifi.wifi_support_system.model.TicketRequest;
import com.wifi.wifi_support_system.service.CategoryService;
import com.wifi.wifi_support_system.service.DashboardService;
import com.wifi.wifi_support_system.service.TicketService;
import com.wifi.wifi_support_system.service.UserManagementService;

/** Administrator APIs (only role ADMIN can reach /api/admin/**). */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final DashboardService dashboardService;
    private final TicketService ticketService;
    private final UserManagementService userService;
    private final CategoryService categoryService;

    public AdminController(DashboardService dashboardService, TicketService ticketService,
            UserManagementService userService, CategoryService categoryService) {
        this.dashboardService = dashboardService;
        this.ticketService = ticketService;
        this.userService = userService;
        this.categoryService = categoryService;
    }

    private static Map<String, String> msg(String text) {
        return Map.of("message", text);
    }

    // ===================== Dashboard & reports =====================

    @GetMapping("/dashboard")
    public Map<String, Integer> dashboard() {
        return dashboardService.getStats();
    }

    @GetMapping("/reports")
    public Map<String, List<Map<String, Object>>> reports() {
        return dashboardService.getReports();
    }

    // ===================== Complaints =====================

    @GetMapping("/tickets")
    public List<Ticket> tickets(@RequestParam(required = false) String status) {
        return ticketService.getAllTickets(status);
    }

    @PutMapping("/tickets/{id}/agent")
    public Map<String, String> assignAgent(@RequestAttribute("loginUser") LoginUser admin, @PathVariable int id,
            @RequestBody TicketRequest req) {
        ticketService.assignAgent(admin, id, req.getAgentId());
        return msg("Support agent assigned.");
    }

    @PutMapping("/tickets/{id}/technician")
    public Map<String, String> assignTechnician(@RequestAttribute("loginUser") LoginUser admin,
            @PathVariable int id, @RequestBody TicketRequest req) {
        ticketService.assignTechnician(admin, id, req.getTechnicianId());
        return msg("Technician assigned.");
    }

    @PutMapping("/tickets/{id}/status")
    public Map<String, String> status(@RequestAttribute("loginUser") LoginUser admin, @PathVariable int id,
            @RequestBody TicketRequest req) {
        ticketService.changeStatus(admin, id, req.getStatus());
        return msg("Status updated.");
    }

    @PostMapping("/tickets/{id}/remarks")
    public Map<String, String> remarks(@RequestAttribute("loginUser") LoginUser admin, @PathVariable int id,
            @RequestBody TicketRequest req) {
        ticketService.addInternalRemark(admin, id, req.getRemarks());
        return msg("Internal remark added.");
    }

    @PutMapping("/tickets/{id}/resolve")
    public Map<String, String> resolve(@RequestAttribute("loginUser") LoginUser admin, @PathVariable int id,
            @RequestBody TicketRequest req) {
        ticketService.resolve(admin, id, req.getRemarks(), req.isCustomerVisible());
        return msg("Complaint resolved.");
    }

    // ===================== Customers =====================

    @GetMapping("/customers")
    public List<Customer> customers() {
        return userService.getCustomers();
    }

    @PutMapping("/customers/{id}")
    public Map<String, String> updateCustomer(@PathVariable int id, @RequestBody Customer c) {
        userService.updateCustomer(id, c);
        return msg("Customer updated.");
    }

    @DeleteMapping("/customers/{id}")
    public Map<String, String> deleteCustomer(@PathVariable int id) {
        userService.deleteCustomer(id);
        return msg("Customer removed.");
    }

    // ===================== Support agents =====================

    @GetMapping("/agents")
    public List<Agent> agents() {
        return userService.getAgents();
    }

    @PostMapping("/agents")
    public Map<String, String> addAgent(@RequestBody Agent a) {
        userService.addAgent(a);
        return msg("Support agent added.");
    }

    @PutMapping("/agents/{id}")
    public Map<String, String> updateAgent(@PathVariable int id, @RequestBody Agent a) {
        userService.updateAgent(id, a);
        return msg("Support agent updated.");
    }

    @DeleteMapping("/agents/{id}")
    public Map<String, String> deleteAgent(@PathVariable int id) {
        userService.deleteAgent(id);
        return msg("Support agent removed.");
    }

    // ===================== Technicians =====================

    @GetMapping("/technicians")
    public List<Technician> technicians() {
        return userService.getTechnicians();
    }

    @PostMapping("/technicians")
    public Map<String, String> addTechnician(@RequestBody Technician t) {
        userService.addTechnician(t);
        return msg("Technician added.");
    }

    @PutMapping("/technicians/{id}")
    public Map<String, String> updateTechnician(@PathVariable int id, @RequestBody Technician t) {
        userService.updateTechnician(id, t);
        return msg("Technician updated.");
    }

    @DeleteMapping("/technicians/{id}")
    public Map<String, String> deleteTechnician(@PathVariable int id) {
        userService.deleteTechnician(id);
        return msg("Technician removed.");
    }

    // ===================== Categories =====================

    @GetMapping("/categories")
    public List<Category> categories() {
        return categoryService.getAllCategories();
    }

    @PostMapping("/categories")
    public Map<String, String> addCategory(@RequestBody Category c) {
        categoryService.addCategory(c);
        return msg("Category added.");
    }

    @PutMapping("/categories/{id}")
    public Map<String, String> updateCategory(@PathVariable int id, @RequestBody Category c) {
        categoryService.updateCategory(id, c);
        return msg("Category updated.");
    }

    @DeleteMapping("/categories/{id}")
    public Map<String, String> deleteCategory(@PathVariable int id) {
        categoryService.deleteCategory(id);
        return msg("Category deleted.");
    }
}
