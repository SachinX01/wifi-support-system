package com.wifi.wifi_support_system.model;

import java.time.LocalDateTime;

/**
 * POJO for one row of ticket_history.
 * Stores status changes, internal remarks, technician work notes and resolution remarks.
 */
public class TicketHistory {

    private int historyId;
    private int ticketId;
    private String action;
    private String oldStatus;
    private String newStatus;
    private String remarks;
    private String updatedByRole;
    private Integer updatedById;
    private boolean customerVisible;
    private LocalDateTime createdAt;

    public TicketHistory() {
    }

    public TicketHistory(int ticketId, String action, String oldStatus, String newStatus, String remarks,
            String updatedByRole, Integer updatedById, boolean customerVisible) {
        this.ticketId = ticketId;
        this.action = action;
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
        this.remarks = remarks;
        this.updatedByRole = updatedByRole;
        this.updatedById = updatedById;
        this.customerVisible = customerVisible;
    }

    public int getHistoryId() { return historyId; }
    public void setHistoryId(int historyId) { this.historyId = historyId; }

    public int getTicketId() { return ticketId; }
    public void setTicketId(int ticketId) { this.ticketId = ticketId; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getOldStatus() { return oldStatus; }
    public void setOldStatus(String oldStatus) { this.oldStatus = oldStatus; }

    public String getNewStatus() { return newStatus; }
    public void setNewStatus(String newStatus) { this.newStatus = newStatus; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public String getUpdatedByRole() { return updatedByRole; }
    public void setUpdatedByRole(String updatedByRole) { this.updatedByRole = updatedByRole; }

    public Integer getUpdatedById() { return updatedById; }
    public void setUpdatedById(Integer updatedById) { this.updatedById = updatedById; }

    public boolean isCustomerVisible() { return customerVisible; }
    public void setCustomerVisible(boolean customerVisible) { this.customerVisible = customerVisible; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
