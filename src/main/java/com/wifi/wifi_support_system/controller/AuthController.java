package com.wifi.wifi_support_system.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.wifi.wifi_support_system.config.AuthInterceptor;
import com.wifi.wifi_support_system.exception.UnauthorizedException;
import com.wifi.wifi_support_system.model.Customer;
import com.wifi.wifi_support_system.model.LoginRequest;
import com.wifi.wifi_support_system.model.LoginUser;
import com.wifi.wifi_support_system.service.AuthService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/** Login, logout, current user and customer registration. */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public LoginUser login(@RequestBody LoginRequest req, HttpServletRequest request) {
        LoginUser user = authService.login(req.getRole(), req.getLoginId(), req.getPassword());
        // Start a fresh session and remember the user in it
        HttpSession old = request.getSession(false);
        if (old != null) {
            old.invalidate();
        }
        request.getSession(true).setAttribute(AuthInterceptor.SESSION_KEY, user);
        return user;
    }

    @PostMapping("/logout")
    public Map<String, String> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return Map.of("message", "Logged out successfully.");
    }

    @GetMapping("/me")
    public LoginUser me(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        LoginUser user = session == null ? null : (LoginUser) session.getAttribute(AuthInterceptor.SESSION_KEY);
        if (user == null) {
            throw new UnauthorizedException("Not logged in.");
        }
        return user;
    }

    @PostMapping("/register")
    public Map<String, String> register(@RequestBody Customer customer) {
        authService.registerCustomer(customer);
        return Map.of("message", "Registration successful. You can login now.");
    }
}
