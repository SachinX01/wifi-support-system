package com.wifi.wifi_support_system.model;

import java.io.Serializable;

/**
 * The logged-in user. One object is stored in the HttpSession after login
 * and is used to check what the user is allowed to do.
 */
public class LoginUser implements Serializable {

    private int id;
    private Role role;
    private String name;

    public LoginUser() {
    }

    public LoginUser(int id, Role role, String name) {
        this.id = id;
        this.role = role;
        this.name = name;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
