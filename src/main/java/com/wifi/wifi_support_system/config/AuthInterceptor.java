package com.wifi.wifi_support_system.config;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.wifi.wifi_support_system.exception.ForbiddenException;
import com.wifi.wifi_support_system.exception.UnauthorizedException;
import com.wifi.wifi_support_system.model.LoginUser;
import com.wifi.wifi_support_system.model.Role;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Runs before every /api/** request (except login/register).
 * 1. Checks that the user is logged in (LoginUser present in the HttpSession).
 * 2. Checks that the user's role matches the URL prefix:
 *    /api/customer/**   -> CUSTOMER
 *    /api/agent/**      -> AGENT
 *    /api/technician/** -> TECHNICIAN
 *    /api/admin/**      -> ADMIN
 * 3. Puts the LoginUser into the request so controllers can use @RequestAttribute("loginUser").
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    public static final String SESSION_KEY = "LOGIN_USER";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        HttpSession session = request.getSession(false);
        LoginUser user = session == null ? null : (LoginUser) session.getAttribute(SESSION_KEY);
        if (user == null) {
            throw new UnauthorizedException("Please login first.");
        }

        String path = request.getRequestURI();
        Role required = null;
        if (path.startsWith("/api/customer/")) {
            required = Role.CUSTOMER;
        } else if (path.startsWith("/api/agent/")) {
            required = Role.AGENT;
        } else if (path.startsWith("/api/technician/")) {
            required = Role.TECHNICIAN;
        } else if (path.startsWith("/api/admin/")) {
            required = Role.ADMIN;
        }
        if (required != null && user.getRole() != required) {
            throw new ForbiddenException("Access denied for role " + user.getRole() + ".");
        }

        request.setAttribute("loginUser", user);
        return true;
    }
}
