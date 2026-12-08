package com.wifi.wifi_support_system.exception;

/** User is logged in but is not allowed to do this (HTTP 403). */
public class ForbiddenException extends ApiException {

    public ForbiddenException(String message) {
        super(403, message);
    }
}
