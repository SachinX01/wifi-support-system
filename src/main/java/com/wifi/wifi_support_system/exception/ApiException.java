package com.wifi.wifi_support_system.exception;

/**
 * Base exception for all expected business errors.
 * Each error carries the HTTP status code that should be sent to the browser.
 */
public class ApiException extends RuntimeException {

    private final int status;

    public ApiException(int status, String message) {
        super(message);
        this.status = status;
    }

    public int getStatus() {
        return status;
    }
}
