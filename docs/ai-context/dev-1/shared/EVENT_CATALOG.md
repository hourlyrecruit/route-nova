# Route Nova – Event Catalog

## User
- UserRegistered (publisher User)
- UserVerified (User)
- UserSuspended (User)

## Operator
- OperatorRegistered (Operator)
- OperatorApproved (Operator)
- OperatorRejected (Operator)
- BusCreated (Operator)
- BusUpdated (Operator)
- RoutePublished (Operator)
- RouteUpdated (Operator)
- TripPublished (Operator)
- TripUpdated (Operator)
- TripCancelled (Operator)
- FareUpdated (Operator)

## Search (consumer only)
- Consumes all Operator events above to update projections.

## Seat
- SeatsLocked (Seat)
- SeatsReleased (Seat)
- SeatsConfirmed (Seat)
- SeatsExpired (Seat)

## Booking
- BookingCreated (Booking)
- BookingConfirmed (Booking)
- BookingCancelled (Booking)
- BookingExpired (Booking)

## Payment
- PaymentOrderCreated (Payment)
- PaymentSucceeded (Payment)
- PaymentFailed (Payment)
- RefundInitiated (Payment)
- RefundCompleted (Payment)
- RefundFailed (Payment)

## Tracking
- TripStarted (Tracking)
- TripCompleted (Tracking)
- BusLocationUpdated (Tracking)
- DelayDetected (Tracking)

## Notification (consumer)
- Consumes Booking, Payment, Tracking events.

## Analytics (consumer, Dev 3)
- Consumes Booking, Payment, Tracking, Operator events.

## AI (consumer, Dev 5)
- Consumes Booking, Search events (batch).
