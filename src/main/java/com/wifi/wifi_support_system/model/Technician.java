package com.wifi.wifi_support_system.model;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonProperty;

/** POJO that represents one row of the technicians table. */
public class Technician {

    private int technicianId;
    private String name;
    private String email;
    private String phone;

    // WRITE_ONLY: the password can be received in a request but is never sent back in a response
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    private LocalDateTime createdAt;

    public Technician() {
    }

    public Technician(int technicianId, String name, String email, String phone, String password, LocalDateTime createdAt) {
        this.technicianId = technicianId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.password = password;
        this.createdAt = createdAt;
    }

    public int getTechnicianId() { return technicianId; }
    public void setTechnicianId(int technicianId) { this.technicianId = technicianId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
