# Route Nova – API Standards

## 1. Base path
All APIs under /api/v1.

## 2. Content type
application/json; charset=utf-8.

## 3. Authentication
Authorization: Bearer <accessToken>.

## 4. Pagination
Query params: page (0-based), size (default 20, max 100), sort (field,asc|desc).
Response envelope:
```json
{ "content": [], "page": 0, "size": 20, "totalElements": 0, "totalPages": 0 }
```

## 5. Filtering
Query params named by field. Date range: from, to (ISO-8601 UTC).

## 6. Success response
Direct resource or envelope. For single resource, return object. For lists, pagination envelope.

## 7. Error response
```json
{ "timestamp": "2026-...", "status": 400, "error": "Bad Request", "code": "VALIDATION_ERROR", "message": "field X is required", "path": "/api/v1/...", "correlationId": "..." }
```

## 8. Idempotency
Mutating endpoints accept Idempotency-Key header where applicable.

## 9. Versioning
URL versioning /api/v1. Breaking changes bump to v2 with deprecation period.

## 10. Naming
Resources plural nouns. kebab-case paths. camelCase JSON fields.
