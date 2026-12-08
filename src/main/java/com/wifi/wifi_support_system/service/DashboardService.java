package com.wifi.wifi_support_system.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.wifi.wifi_support_system.repository.CustomerRepository;
import com.wifi.wifi_support_system.repository.TechnicianRepository;
import com.wifi.wifi_support_system.repository.TicketRepository;

/** Admin dashboard statistics and basic reports (all values come from PostgreSQL). */
@Service
public class DashboardService {

    private final TicketRepository ticketRepository;
    private final CustomerRepository customerRepository;
    private final TechnicianRepository technicianRepository;

    public DashboardService(TicketRepository ticketRepository, CustomerRepository customerRepository,
            TechnicianRepository technicianRepository) {
        this.ticketRepository = ticketRepository;
        this.customerRepository = customerRepository;
        this.technicianRepository = technicianRepository;
    }

    public Map<String, Integer> getStats() {
        // LinkedHashMap keeps the insertion order for display
        Map<String, Integer> stats = new LinkedHashMap<>();
        stats.put("totalTickets", ticketRepository.countAll());
        stats.put("openTickets", ticketRepository.countByStatus("OPEN"));
        stats.put("inProgressTickets", ticketRepository.countByStatus("IN_PROGRESS"));
        stats.put("resolvedTickets", ticketRepository.countByStatus("RESOLVED"));
        stats.put("totalCustomers", customerRepository.count());
        stats.put("totalTechnicians", technicianRepository.count());
        return stats;
    }

    public Map<String, List<Map<String, Object>>> getReports() {
        Map<String, List<Map<String, Object>>> reports = new LinkedHashMap<>();
        reports.put("byStatus", ticketRepository.countGroupedByStatus());
        reports.put("byCategory", ticketRepository.countGroupedByCategory());
        reports.put("byPriority", ticketRepository.countGroupedByPriority());
        reports.put("byAgent", ticketRepository.countGroupedByAgent());
        reports.put("byTechnician", ticketRepository.countGroupedByTechnician());
        return reports;
    }
}
