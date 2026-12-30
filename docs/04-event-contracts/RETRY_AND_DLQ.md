# Route Nova – Retry and DLQ

## Retry
- Consumer retry: 3 attempts with exponential backoff (1s, 5s, 25s).
- Then publish to DLQ topic: route-nova.<domain>.<event>.dlq.v1.

## DLQ handling
- Alert on DLQ message.
- Manual replay tooling (Spring Kafka).
- Reconciliation jobs for critical flows (payments, seats).

## Idempotency
- Consumers dedup by eventId via inbox table.
- Producers use outbox; publisher retries until ack.

## Poison messages
- Logged with payload (sanitized PII).
- Moved to DLQ; not retried automatically.
