package com.routenova.common.security;

public final class SecurityHeaders {
    public static final String CORRELATION_ID = "X-Correlation-Id";
    public static final String USER_ID = "X-User-Id";
    public static final String USER_ROLE = "X-User-Role";
    public static final String GATEWAY = "X-Gateway";

    private SecurityHeaders() {
    }
}