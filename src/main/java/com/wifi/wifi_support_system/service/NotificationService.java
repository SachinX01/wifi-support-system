package com.wifi.wifi_support_system.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.wifi.wifi_support_system.model.LoginUser;
import com.wifi.wifi_support_system.model.TicketHistory;
import com.wifi.wifi_support_system.repository.TicketHistoryRepository;

/**
 * In-app notifications.
 * No extra table is needed: notifications are the latest ticket_history entries
 * that are relevant to the logged-in user (customers only get customer-visible entries).
 */
@Service
public class NotificationService {

    private final TicketHistoryRepository historyRepository;

    public NotificationService(TicketHistoryRepository historyRepository) {
        this.historyRepository = historyRepository;
    }

    public List<TicketHistory> getNotifications(LoginUser user) {
        return switch (user.getRole()) {
            case CUSTOMER -> historyRepository.notificationsForCustomer(user.getId());
            case AGENT -> historyRepository.notificationsForAgent(user.getId());
            case TECHNICIAN -> historyRepository.notificationsForTechnician(user.getId());
            case ADMIN -> historyRepository.notificationsForAdmin();
        };
    }
}
