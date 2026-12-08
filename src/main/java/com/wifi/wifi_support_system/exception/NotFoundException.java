package com.wifi.wifi_support_system.exception;

/** Requested record does not exist (HTTP 404). */
public class NotFoundException extends ApiException {

    public NotFoundException(String message) {
        super(404, message);
    }
}
