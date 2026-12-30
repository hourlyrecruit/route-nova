# Route Nova – Security Testing

## Tests
- JWT validation (expired, invalid signature, tampered).
- RBAC enforcement per endpoint.
- Resource-level authorization (operator owns bus).
- Webhook signature verification.
- Rate limiting.
- CORS.
- SQL injection / XSS (input validation).
- Secret leakage scan.

## Tools
- OWASP ZAP (optional).
- Postman security tests.
