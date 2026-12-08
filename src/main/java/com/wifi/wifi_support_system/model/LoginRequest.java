package com.wifi.wifi_support_system.model;

/** JSON body of the login request. loginId = email (or username for admin). */
public class LoginRequest {

    private String role;
    private String loginId;
    private String password;

    public LoginRequest() {
    }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getLoginId() { return loginId; }
    public void setLoginId(String loginId) { this.loginId = loginId; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
