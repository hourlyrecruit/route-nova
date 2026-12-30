# Route Nova – ER Diagrams

## user_db
```mermaid
erDiagram
  USER ||--o{ USER_ROLE : has
  USER ||--o{ REFRESH_TOKEN : has
  USER ||--o| PASSENGER_PROFILE : has
  USER {
    bigint id PK
    uuid public_id
    varchar email
    varchar mobile
    varchar password_hash
    varchar status
    timestamptz created_at
  }
```

## operator_db
```mermaid
erDiagram
  OPERATOR ||--o{ BUS : owns
  BUS ||--o{ PHYSICAL_SEAT : has
  BUS ||--o{ BUS_IMAGE : has
  OPERATOR ||--o{ ROUTE : owns
  ROUTE ||--o{ ROUTE_STOP : has
  ROUTE ||--o{ TRIP : has
  TRIP ||--o{ TRIP_SEAT : has
  TRIP ||--o{ FARE_CONFIG : has
```

## seat_db
```mermaid
erDiagram
  TRIP_SEAT ||--o{ SEAT_RESERVATION : has
  SEAT_RESERVATION ||--o{ RESERVATION_HISTORY : has
  SEAT_RESERVATION }o--|| BOOKING_REF : references
```

## booking_db
```mermaid
erDiagram
  BOOKING ||--o{ BOOKING_PASSENGER : has
  BOOKING ||--o{ BOOKING_SEAT : has
  BOOKING ||--o| TICKET : has
  BOOKING ||--o{ CANCELLATION : has
```

## payment_db
```mermaid
erDiagram
  PAYMENT_ORDER ||--o{ PAYMENT_ATTEMPT : has
  PAYMENT_ORDER ||--o{ PAYMENT_TRANSACTION : has
  PAYMENT_ORDER ||--o{ REFUND : has
  COUPON ||--o{ COUPON_USAGE : has
```

## tracking_db
```mermaid
erDiagram
  TRIP ||--o{ GPS_POINT : has
  TRIP ||--o{ TRIP_STATUS_EVENT : has
```

## notification_db
```mermaid
erDiagram
  NOTIFICATION ||--o{ DELIVERY_ATTEMPT : has
```

## search_db
```mermaid
erDiagram
  ROUTE_PROJECTION ||--o{ TRIP_PROJECTION : has
```

## analytics_db
```mermaid
erDiagram
  DAILY_BOOKING_STATS ||--o{ OPERATOR_PERFORMANCE : aggregates
  DAILY_BOOKING_STATS {
    date stat_date
    varchar source
    varchar destination
    bigint bookings
    numeric revenue
    bigint cancellations
  }
  OPERATOR_PERFORMANCE {
    uuid operator_id
    varchar period
    bigint bookings
    numeric revenue
    numeric avg_occupancy
    bigint cancellations
  }
  ROUTE_DEMAND {
    varchar source
    varchar destination
    varchar period
    bigint search_count
    bigint booking_count
  }
  SUSPICIOUS_BOOKING_PATTERN {
    uuid user_id
    varchar pattern
    timestamptz detected_at
  }
```
