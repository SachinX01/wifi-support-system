package com.wifi.wifi_support_system.exception;

/** User is not logged in or login details are wrong (HTTP 401). */
public class UnauthorizedException extends ApiException {

    public UnauthorizedException(String message) {
        super(401, message);
    }
}
