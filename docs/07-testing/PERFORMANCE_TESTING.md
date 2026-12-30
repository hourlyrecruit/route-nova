# Route Nova – Performance Testing

## Targets
- Search < 2s.
- Seat lock < 200ms.
- Webhook processing < 5s.

## Tools
- k6 / JMeter for load.
- Concurrency test for seat locking (100 parallel requests same seat).

## Scenarios
- Search load.
- Concurrent seat selection.
- Payment webhook burst.

## Metrics
- p95 latency, error rate, throughput.
