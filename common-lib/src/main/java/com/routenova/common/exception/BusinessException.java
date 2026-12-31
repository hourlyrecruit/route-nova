package com.routenova.common.exception;

public class BusinessException extends RuntimeException {

    private final String code;
    private final int status;

    public BusinessException(String code, int status, String message) {
        super(message);
        this.code = code;
        this.status = status;
    }

    public BusinessException(ErrorCode code, String message) {
        this(code.name(), statusFor(code), message);
    }

    private static int statusFor(ErrorCode code) {
        return switch (code) {
            case AUTH_INVALID_CREDENTIALS, AUTH_TOKEN_EXPIRED -> 401;
            case AUTH_FORBIDDEN -> 403;
            case RESOURCE_NOT_FOUND, TRIP_NOT_FOUND, TICKET_NOT_FOUND, BOOKING_NOT_FOUND -> 404;
            case DUPLICATE_RESOURCE -> 409;
            case OTP_EXPIRED, OTP_INVALID -> 422;
            case RATE_LIMITED -> 429;
            case SERVICE_UNAVAILABLE -> 503;
            default -> 400;
        };
    }

    public String getCode() {
        return code;
    }

    public int getStatus() {
        return status;
    }
}