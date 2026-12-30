# Route Nova – Observability

## Standards
- Structured JSON logs (logback-spring.xml).
- Correlation ID (X-Correlation-Id) in MDC.
- Trace ID via OpenTelemetry.
- Request ID per request.

## Actuator
- /actuator/health, /info, /metrics, /prometheus.

## Metrics
- Micrometer + Prometheus.
- Kafka consumer lag.
- DB connection pool (HikariCP).
- Redis health.

## Tracing
- OpenTelemetry Java agent or Spring Boot 3 micrometer tracing.

## Dashboards
- Grafana: service health, latency, error rate, Kafka lag.

## Error monitoring
- Sentry or equivalent (optional).

## Logging conventions
- No PII in logs (mask emails/mobiles).
- Log business events at INFO, errors at ERROR with stack trace.
