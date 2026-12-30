# Route Nova – Service Dependency Matrix

Legend: S = synchronous REST, A = async Kafka, W = WebSocket, - = none.

| Service | User | Search | Operator | Seat | Booking | Payment | Tracking | Notification |
|---|---|---|---|---|---|---|---|---|
| User | - | - | - | - | - | - | - | - |
| Search | S (auth) | - | A (consume) | - | - | - | - | - |
| Operator | S (auth) | A (publish) | - | - | - | - | - | A (publish) |
| Seat | S (auth) | - | S (trip info) | - | S (confirm) | - | - | A (publish) |
| Booking | S (auth) | - | S (trip info) | S (reserve/confirm) | - | S/A (payment) | - | A (publish) |
| Payment | S (auth) | - | - | - | A (consume/publish) | - | - | A (publish) |
| Tracking | S (auth) | - | S (route) | - | - | - | - | A (publish) |
| Notification | S (auth) | - | - | - | A (consume) | A (consume) | A (consume) | - |

## Notes
- Seat Service calls Operator Service synchronously for trip existence and fare. Cached where possible.
- Booking Service calls Seat and Operator synchronously.
- Payment Service integrates with Booking via Kafka events, not sync, for saga.
- No circular synchronous dependencies. Operator->Search is async only.
