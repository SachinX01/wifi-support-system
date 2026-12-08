package com.wifi.wifi_support_system.exception;

/** Customer already has an active complaint in the same category (HTTP 409). */
public class DuplicateComplaintException extends ApiException {

    public DuplicateComplaintException(String message) {
        super(409, message);
    }
}
