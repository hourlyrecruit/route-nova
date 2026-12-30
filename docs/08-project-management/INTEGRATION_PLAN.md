# Route Nova – Integration Plan

## Order
1. Dev 1: auth + gateway.
2. Dev 2 & 3: operator/search + seat in parallel.
3. Dev 4: booking + payment, integrate seat.
4. Dev 5: tracking + notification + AI.
5. All: end-to-end integration testing.

## Integration checkpoints
- CP1: Auth works, gateway routes.
- CP2: Operator publishes trip; search projection updated.
- CP3: Seat reserve + lock works.
- CP4: Booking + payment saga works.
- CP5: Tracking + notifications work.
- CP6: Full E2E booking journey.

## Contract review cadence
Weekly. All devs attend.
