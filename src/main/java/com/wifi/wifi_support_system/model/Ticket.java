package com.wifi.wifi_support_system.model;

import java.time.LocalDateTime;

/**
 * POJO that represents one complaint (row of the tickets table).
 * The "display" fields (customerName, categoryName, agentName, technicianName)
 * are filled from JOIN queries so the frontend can show names instead of IDs.
 */
public class Ticket {

    // ---- columns of the tickets table ----
    private int ticketId;
    private int customerId;
    private Integer agentId;        // nullable: no agent yet
    private Integer technicianId;   // nullable: technician is optional
    private int categoryId;
    private String description;
    private String priority;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // ---- display fields from joined tables ----
    private String customerName;
    private String customerEmail;
    private String customerPhone;
    private String categoryName;
    private String agentName;
    private String technicianName;

    // Final resolution remarks (filled only when they are allowed to be shown)
    private String resolutionRemarks;

    public Ticket() {
    }

    public Ticket(int customerId, int categoryId, String description, String priority) {
        this.customerId = customerId;
        this.categoryId = categoryId;
        this.description = description;
        this.priority = priority;
        this.status = TicketStatus.OPEN.name();
    }

    public int getTicketId() { return ticketId; }
    public void setTicketId(int ticketId) { this.ticketId = ticketId; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public Integer getAgentId() { return agentId; }
    public void setAgentId(Integer agentId) { this.agentId = agentId; }

    public Integer getTechnicianId() { return technicianId; }
    public void setTechnicianId(Integer technicianId) { this.technicianId = technicianId; }

    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getCustomerEmail() { return customerEmail; }
    public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }

    public String getCustomerPhone() { return customerPhone; }
    public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getAgentName() { return agentName; }
    public void setAgentName(String agentName) { this.agentName = agentName; }

    public String getTechnicianName() { return technicianName; }
    public void setTechnicianName(String technicianName) { this.technicianName = technicianName; }

    public String getResolutionRemarks() { return resolutionRemarks; }
    public void setResolutionRemarks(String resolutionRemarks) { this.resolutionRemarks = resolutionRemarks; }
}
