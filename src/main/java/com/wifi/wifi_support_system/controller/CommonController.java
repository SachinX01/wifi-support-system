package com.wifi.wifi_support_system.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RestController;

import com.wifi.wifi_support_system.model.Category;
import com.wifi.wifi_support_system.model.LoginUser;
import com.wifi.wifi_support_system.model.Ticket;
import com.wifi.wifi_support_system.model.TicketHistory;
import com.wifi.wifi_support_system.service.CategoryService;
import com.wifi.wifi_support_system.service.NotificationService;
import com.wifi.wifi_support_system.service.TicketService;

/** APIs shared by all logged-in roles; the service layer checks who may see what. */
@RestController
public class CommonController {

    private final TicketService ticketService;
    private final NotificationService notificationService;
    private final CategoryService categoryService;

    public CommonController(TicketService ticketService, NotificationService notificationService,
            CategoryService categoryService) {
        this.ticketService = ticketService;
        this.notificationService = notificationService;
        this.categoryService = categoryService;
    }

    @GetMapping("/api/tickets/{id}")
    public Ticket getTicket(@RequestAttribute("loginUser") LoginUser user, @PathVariable int id) {
        return ticketService.getTicketForUser(user, id);
    }

    @GetMapping("/api/tickets/{id}/history")
    public List<TicketHistory> getHistory(@RequestAttribute("loginUser") LoginUser user, @PathVariable int id) {
        return ticketService.getHistoryForUser(user, id);
    }

    @GetMapping("/api/notifications")
    public List<TicketHistory> notifications(@RequestAttribute("loginUser") LoginUser user) {
        return notificationService.getNotifications(user);
    }

    /** Active categories for the complaint form. */
    @GetMapping("/api/categories")
    public List<Category> categories() {
        return categoryService.getActiveCategories();
    }
}
