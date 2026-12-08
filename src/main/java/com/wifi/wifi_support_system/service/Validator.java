package com.wifi.wifi_support_system.service;

import com.wifi.wifi_support_system.exception.BadRequestException;

/** Small helper with common input checks used by the service classes. */
public final class Validator {

    private Validator() {
    }

    public static String required(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new BadRequestException(fieldName + " is required.");
        }
        return value.trim();
    }

    public static String email(String value) {
        String email = required(value, "Email").toLowerCase();
        if (!email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            throw new BadRequestException("Please enter a valid email address.");
        }
        return email;
    }

    public static String phone(String value) {
        if (value == null || value.isBlank()) {
            return null; // phone is optional
        }
        String phone = value.trim();
        if (!phone.matches("^[0-9+\\- ]{7,20}$")) {
            throw new BadRequestException("Phone number must contain 7 to 20 digits.");
        }
        return phone;
    }

    public static String password(String value) {
        String password = required(value, "Password");
        if (password.length() < 4) {
            throw new BadRequestException("Password must be at least 4 characters.");
        }
        return password;
    }
}
