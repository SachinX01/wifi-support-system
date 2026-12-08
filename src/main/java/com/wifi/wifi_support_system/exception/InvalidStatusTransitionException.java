package com.wifi.wifi_support_system.exception;

/** Requested status change is not allowed by the lifecycle (HTTP 409). */
public class InvalidStatusTransitionException extends ApiException {

    public InvalidStatusTransitionException(String message) {
        super(409, message);
    }
}
