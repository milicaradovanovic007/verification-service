# Verification Service

Backend service for verifying companies using two third-party providers (FREE and PREMIUM)
with fallback logic and persistent verification storage.

------------------------------------------------------------

## APIs

### 1. FREE Third Party
GET /free-third-party?query=XYZ

- Returns companies whose CIN contains the query
- Data from free_service_companies.json
- snake_case response
- 40% of requests return HTTP 503

------------------------------------------------------------

### 2. PREMIUM Third Party
GET /premium-third-party?query=XYZ

- Returns companies whose identification number contains the query
- Data from premium_service_companies.json
- camelCase response
- 10% of requests return HTTP 503

------------------------------------------------------------

### 3. Backend Service
GET /backend-service

Query parameters:
- verificationId (UUID)
- query (string)

Flow:
1. Call FREE
2. If FREE returns active companies → use FREE
3. If FREE returns empty or 503 → call PREMIUM
4. If PREMIUM returns active companies → use PREMIUM
5. If both return 503 → THIRD_PARTIES_DOWN

Inactive companies are ignored.

------------------------------------------------------------

## Backend Response

```
{
"verificationId": "...",
"query": "ABC",
"result": {
"status": "FOUND | NO_RESULTS | THIRD_PARTIES_DOWN",
"company": { ... },
"otherResults": [ ... ]
}
```


`otherResults` is present only when more than one active company exists.

------------------------------------------------------------

## Storing Verifications

Each backend request is persisted with:
- verificationId
- query
- timestamp
- result snapshot
- source (FREE, PREMIUM, NONE)

Stored via JPA in the database.

------------------------------------------------------------

## Testing

The project includes:
- Controller tests (@WebMvcTest)
- Service unit tests (Mockito)
- Integration tests (SpringBootTest + H2)

------------------------------------------------------------

## Run

```
./mvnw spring-boot:run
```

## Docker Postgres (optional)

Run Postgres locally via Docker:

```
docker compose up -d
```