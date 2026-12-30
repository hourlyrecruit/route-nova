# Route Nova – Kafka Architecture

## 1. Topics
Naming: route-nova.<domain>.<event>.v<version>. Example: route-nova.booking.created.v1.

## 2. Partitions
Partition key = aggregate ID (bookingId, tripId, userId) to preserve ordering per aggregate.

## 3. Replication
Replication factor 3 in prod, 1 in dev.

## 4. Producers
Use transactional outbox. Write event to outbox table in same DB transaction. Separate publisher polls outbox and publishes to Kafka.

## 5. Consumers
Idempotent via inbox table (eventId). Manual ack after processing. Retry with backoff. DLQ on exhaustion.

## 6. Schema
JSON payloads with schemaVersion field. Backward compatible evolution.

## 7. Ordering
Per partition key ordering guaranteed.

## 8. Monitoring
Consumer lag metrics via Micrometer/Prometheus.
