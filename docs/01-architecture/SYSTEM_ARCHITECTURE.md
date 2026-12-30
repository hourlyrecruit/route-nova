# Route Nova – System Architecture

## 1. Style
Microservices. Monorepo. Backend-first.

## 2. Components
- Web app (React + TS + Redux Toolkit).
- Mobile app (React Native + TS + Redux Toolkit).
- API Gateway (Spring Cloud Gateway).
- 8 core business microservices.
- Module 09 Admin Analytics (Dev 3) with its own database analytics_db.
- Module 10 AI Recommendations (Dev 5); AI storage database remains an open decision (no ai_db yet).
- PostgreSQL (one container, separate DBs and credentials).
- Redis (locks, cache, sessions).
- Kafka (async events).
- WebSocket (real-time).
- Object storage (tickets, images).
- External: Razorpay, FCM, email, SMS, WhatsApp, Google Maps.

## 3. Communication
- REST for sync.
- Kafka for async.
- WebSocket for real-time.

## 4. Data ownership
Each service owns its DB. No cross-service DB access. No cross-service FKs.

## 5. Deployment
Docker Compose initially. Internal DNS names. Health checks. Persistent volumes.

## 6. Security
Gateway + service level. JWT RSA. JWKS. OAuth 2.0. RBAC.

## 7. Observability
Structured logs, correlation IDs, tracing, metrics.

## 8. Diagram (Mermaid)

```mermaid
flowchart LR
  Web[Web App] --> GW[API Gateway]
  Mobile[Mobile App] --> GW
  GW --> US[User Service]
  GW --> SS[Search Service]
  GW --> OS[Operator Service]
  GW --> SeS[Seat Service]
  GW --> BS[Booking Service]
  GW --> PS[Payment Service]
  GW --> TS[Tracking Service]
  GW --> NS[Notification Service]
  GW --> AN[Admin Analytics]
  OS -->|events| Kafka
  SS -->|events| Kafka
  SeS -->|events| Kafka
  BS -->|events| Kafka
  PS -->|events| Kafka
  TS -->|events| Kafka
  NS -->|events| Kafka
  AN -->|events| Kafka
  SeS --> Redis
  US --> UDB[(user_db)]
  SS --> SDB[(search_db)]
  OS --> ODB[(operator_db)]
  AN --> ADB[(analytics_db)]
  SeS --> SeDB[(seat_db)]
  BS --> BDB[(booking_db)]
  PS --> PDB[(payment_db)]
  TS --> TDB[(tracking_db)]
  NS --> NDB[(notification_db)]
  NS --> WS[WebSocket]
  SeS --> WS
  TS --> WS
  PS --> RP[Razorpay]
  NS --> FCM[FCM]
  NS --> Email[Email]
  NS --> SMS[SMS]
  NS --> WA[WhatsApp]
  TS --> GM[Google Maps]
  BS --> OBJ[Object Storage]
  OS --> OBJ
```
