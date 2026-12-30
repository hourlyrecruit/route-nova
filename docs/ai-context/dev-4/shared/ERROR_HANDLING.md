# Route Nova – Error Handling

## 1. HTTP status codes
- 200 OK, 201 Created, 202 Accepted, 204 No Content.
- 400 Bad Request (validation).
- 401 Unauthorized.
- 403 Forbidden.
- 404 Not Found.
- 409 Conflict (duplicate, state conflict).
- 422 Unprocessable Entity (business rule).
- 429 Too Many Requests.
- 500 Internal Server Error.
- 503 Service Unavailable.

## 2. Error codes
AUTH_INVALID_CREDENTIALS, AUTH_TOKEN_EXPIRED, AUTH_FORBIDDEN, VALIDATION_ERROR, RESOURCE_NOT_FOUND, DUPLICATE_RESOURCE, SEAT_UNAVAILABLE, SEAT_LOCKED, PAYMENT_FAILED, PAYMENT_SIGNATURE_INVALID, BOOKING_NOT_FOUND, BOOKING_STATE_INVALID, OPERATOR_NOT_APPROVED, TRIP_NOT_FOUND, TICKET_INVALID, TICKET_NOT_FOUND, STAFF_NOT_ASSIGNED, ALREADY_BOARDED, TRIP_MISMATCH, OTP_EXPIRED, OTP_INVALID, RATE_LIMITED, INTERNAL_ERROR, SERVICE_UNAVAILABLE.

## 3. Handling
- Global exception handler (@RestControllerAdvice) per service.
- Log with correlation ID.
- Never leak stack traces to client.
- Retryable errors return 503/429 with Retry-After.
