package com.wifi.wifi_support_system.exception;

/** Invalid input from the user (HTTP 400). */
public class BadRequestException extends ApiException {

    public BadRequestException(String message) {
        super(400, message);
    }
}
