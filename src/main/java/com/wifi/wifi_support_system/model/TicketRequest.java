package com.wifi.wifi_support_system.model;

/**
 * JSON body used by the complaint APIs.
 * Each API reads only the fields it needs, for example:
 *  - new complaint : categoryId, description, priority
 *  - status change : status
 *  - remarks       : remarks
 *  - resolve       : remarks, customerVisible
 *  - assignment    : agentId or technicianId
 */
public class TicketRequest {

    private Integer categoryId;
    private String description;
    private String priority;
    private String status;
    private String remarks;
    private boolean customerVisible;
    private Integer agentId;
    private Integer technicianId;

    public TicketRequest() {
    }

    public Integer getCategoryId() { return categoryId; }
    public void setCategoryId(Integer categoryId) { this.categoryId = categoryId; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public boolean isCustomerVisible() { return customerVisible; }
    public void setCustomerVisible(boolean customerVisible) { this.customerVisible = customerVisible; }

    public Integer getAgentId() { return agentId; }
    public void setAgentId(Integer agentId) { this.agentId = agentId; }

    public Integer getTechnicianId() { return technicianId; }
    public void setTechnicianId(Integer technicianId) { this.technicianId = technicianId; }
}
