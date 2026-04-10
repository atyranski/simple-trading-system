# Simple Trading System (Demo)

A simple trading system backend built for demo purposes. Implements production-grade features built with Java, Spring Boot and Amazon DynamoDB.

---

## Project Structure

```
src/main/java/com/atyranski/trading/
├── domain/                          # POJO's, exceptions, utilities
│   ├── exception/
│   ├── model/
│   └── util/
├── application/                     # Use cases, port interfaces, services, jobs
│   ├── config/
│   ├── job/simulation/
│   ├── mapper/
│   ├── port/
│   │   ├── input/                   # Use-case interfaces (AssetService, OrderService, PortfolioService)
│   │   └── output/                  # Persistence interfaces (AssetPort, OrderPort, PortfolioPort)
│   └── service/
└── infrastructure/
    ├── input/web/                   # REST controllers, security, rate limiting, interceptors
    │   ├── config/
    │   ├── controller/v1/
    │   ├── exception/
    │   ├── interceptor/
    │   ├── property/
    │   ├── security/api/
    │   └── service/
    └── output/dynamodb/             # DynamoDB adapters, entities, mappers, config
        ├── adapter/
        ├── config/
        ├── entity/
        └── mapper/
```

---

## Technical Stack

| Area | Technology |
|------|-----------|
| Language | Java 21 |
| Build | Maven 3.x |
| Framework | Spring Boot 4.0.5 |
| Database | Amazon DynamoDB (local or AWS) |
| AWS integration | Spring Cloud AWS 4.0.0 / AWS SDK v2 |
| Security | Spring Security — API key + HTTP Basic (Actuator/Swagger) |
| Rate limiting | Bucket4j 8.17.0 |
| API docs | SpringDoc OpenAPI 3 (Swagger UI) |
| Monitoring | Micrometer + Prometheus |
| Cache | Caffeine |
| Test coverage | JaCoCo 0.8.13 (80 % line & branch coverage threshold) |
| Utilities | Lombok |

---

## Architecture

The system follows **Hexagonal Architecture** with three layers:

```
REST Controllers (input adapters)
        │
        ▼
Application Services  ◄──  Input Ports (use-case interfaces)
        │
        ▼
Output Ports (persistence/repository interfaces)
        │
        ▼
DynamoDB Adapters (output adapters)
```

- **Domain layer** — pure Java models (`Asset`, `Order`, `OrderItem`, `Portfolio`), domain exceptions, no framework dependencies.
- **Application layer** — use-case interfaces (`AssetService`, `OrderService`, `PortfolioService`), service implementations and simulation cron job.
- **Infrastructure layer** — REST controllers, Spring Security chains and AWS DynamoDB adapters.

---

## Design Decisions

### DynamoDB Single-Table Design

Accordingly to AWS best practices for search performance, DynamoDB table follows the single-table approach (`TradingTable`) with composite keys:

| Entity     | PK                | SK                                  |
|------------|-------------------|-------------------------------------|
| Asset      | `ASSET`           | `SYMBOL#{symbol}`                   |
| Order      | `USER#{userId}`   | `ORDER#{orderId}`                   |
| OrderItem  | `USER#{userId}`   | `ORDER_ITEM#{orderId}#{symbol}`     |

By utilizing DynamoDB's Global Secondary Index (`PortfolioIndex`) with partition key `USER#{userId}` and sort key `STATUS#{status}` portfolo queries omitts the full table scan.

### Order Write Strategy

When an order is placed, the `OrderEntity` and each `OrderItemEntity` are persisted via individual `DynamoDbTemplate.save()` calls. Each item is stored as a separate record, as required.

> See **System Design Tradeoffs** below for the known limitation around atomicity and the 300-item constraint.

### Price Snapshot

The asset price at the time of order placement is captured from `AssetPort.getAsset(symbol)` and stored inside each `OrderItemEntity`. Subsequent price changes do not affect historical records.

### Asset Price Simulation

A `@Scheduled` job (`AssetPriceUpdaterJob`) runs every 10 seconds (local profile only) and applies a random ±0.5 delta to each asset price. Prices are persisted to DynamoDB so all instances see consistent values.

### Authentication

All `/api/**` endpoints require an `X-API-Key` header for authentication. Actuator and Swagger UI use HTTP Basic auth with separate credentials defined in application properties. This provides a minimalistic backend-side security setup for a production application.

### In-Process Asset Cache

`DynamoDbAssetAdapter` maintains a Caffeine `LoadingCache` to avoid too many calls to DynamoDB assets read on order placement request. Cache entries are refreshed on every `getAvailableAssets()` call and on each `updateAssets()` write.

### Rate Limiting

A Bucket4j token-bucket limits all API calls. Capacity is 1 000 tokens refilled every minute. On exhaustion the server responds with `429 Too Many Requests` and an `X-Rate-Limit-Retry-After-Seconds` header. The bucket is in-memory and **not shared across instances for simplicity**. Provides a simply protection for API service to not be overwhelmed by requests.

### Versioned REST endpoints

Each of the controllers contains a `/v1` prefix for API versioning. Ehnance application maintainability and backward compatibility in a case of breaking changes. 

### Cloud-native endpoint support

All web endpoints of the application have `/trading` context path prefix, which enables application to be configured behind a cloud Load Balancer that supports URL path routing.

---

## System Design Tradeoffs

### Atomicity vs 300 Item Order Requirement

The current implementation writes each `OrderEntity` and `OrderItemEntity` individually via separate `DynamoDbTemplate.save()` calls. This means a partial failure (e.g. network timeout mid-write) can leave an order record without all of its items — there is no rollback.

To solve this we could use **DynamoDB `TransactWriteItems`**, which groups multiple puts into a single atomic operation. However, `TransactWriteItems` has a limit of **100 items per transaction**. With 1 `OrderEntity` + up to 300 `OrderItemEntity` records, the transaction write request exceeds the maximum allowed size.

To fully satisfy the 300-item requirement with atomicity guarantees, one of the following approaches would be needed:

| Approach | Summary | Complexity |
|----------|---------|------------|
| **SAGA pattern** | Implement compensation mechanism that rollbacks already applied changes. | High — requires an orchestrator or choreography mechanism (failures can occurr on compensation phase too). |
| **Two-Phase Commit (2PC)** | Write items with `PENDING` state first, then commit atomically by flipping a flag. | Medium — requires an extra status field and a recovery/timeout process, but still can fail on flag-flipping phase. |
| **Reduce the limit** | Cap order size at 99 items to stay within a single DynamoDB transaction | Low — violates the business requirement, but provides most reliable solution. |

For the scope of this demo, individual saves are used. Any production system requiring strict atomicity at 300 items would need the SAGA or 2PC approach.

### In-Memory Rate Limiting

The Bucket4j token bucket is per-instance. In a horizontally scaled deployment, each instance maintains its own bucket, so the effective limit per user is `N × 1 000` requests per minute across `N` instances.

---

## Local Setup Guide

### Prerequisites

- Java 21+
- Maven 3.x (or use `./mvnw`)
- Docker + Docker Compose

### 1. Using local docker-compose

Repository contains a `docker-compose.yaml` file that defines minimum working setup. It provides AWS DynamoDB local instance, Admin UI, DynamoDB initialization and the contenerized trading application.

To run the application using only docker-compose, run:

```bash
docker-compose -f local/docker-compose.yml up -d
```

This starts:
- `amazon/dynamodb-local` on port `8000`
- DynamoDB Admin UI on port `8001` (`http://localhost:8001`)
- An init container that creates the `TradingTable` with the required GSI
- Trading Application on port `8080` (`http://localhost:8080`)

### 2. Using Maven

To run only trading application, use maven command to run Spring Boot application with specified profile:

```bash
mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

This method expects at least following env variables to be exported:

```env
APPLICATION_API_KEY=<API key>
AWS_HOST_ENDPOINT=<AWS DynamoDB endpoint>
AWS_ACCESS_KEY_ID=<AWS Access Key>
AWS_SECRET_KEY=<AWS Secret Key>
ACTUATOR_USERNAME=<username>
ACTUATOR_PASSWORD=<password>
SWAGGER_USERNAME=<username>
ACTUATOR_PASSWORD=<password>
```

---

## Running Tests

### Unit tests only

```bash
mvn test
```

### Unit tests + JaCoCo coverage enforcement

```bash
mvn verify
```

The HTML coverage report is generated at `target/site/jacoco/index.html`.  
`domain/model/**` classes are excluded from the coverage thresholds.

---

## API Overview

| Resource | URL |
|----------|-----|
| Swagger UI | http://localhost:8080/trading/docs/swagger-ui/index.html |
| Health check | http://localhost:8080/trading/actuator/health |
| Prometheus metrics | http://localhost:8080/trading/actuator/prometheus |

All endpoints require `X-Api-Key` header.  
Base URL: `http://localhost:8080/trading`

### List Available Assets

```bash
curl GET http://localhost:8080/trading/api/v1/assets \
  -H "X-Api-Key: <api-key>"
  
```

Response:
```json
[
  { "symbol": "AAPL", "name": "Apple Inc.", "price": 189.12 },
  { "symbol": "MSFT", "name": "Microsoft",  "price": 402.33 }
]
```

### Get Asset by symbol

```bash
curl GET http://localhost:8080/trading/api/v1/assets/AAPL \
  -H "X-Api-Key: <api-key>"
  
```

Response:
```json
{ "symbol": "AAPL", "name": "Apple Inc.", "price": 189.12 }
```

### Place Assets Buy Order

```bash
curl -X POST http://localhost:8080/trading/api/v1/orders \
  -H "Content-Type: application/json" \
  -H "X-Api-Key: <api-key>" \
  -d '{
    "userId": "user-123",
    "assets": [
      { "symbol": "AAPL", "quantity": 5 },
      { "symbol": "MSFT", "quantity": 2 }
    ]
  }'
```

Response:
```json
{
  "orderId": "550e8400-e29b-41d4-a716-446655440000",
  "status": "ACCEPTED",
  "itemsReceived": 2
}
```

### View Portfolio

```bash
curl GET  http://localhost:8080/trading/api/v1/portfolio/user-123 \
  -H "X-Api-Key: <api-key>"
 
```

Response:
```json
[
  { "symbol": "AAPL", "totalQuantity": 10, "averagePrice": 185.50 }
]
```

Returns only positions from **COMPLETED** orders. Average price is the weighted average across all completed purchases.

### Update Order Status

```bash
curl -X PUT http://localhost:8080/trading/api/v1/orders \
  -H "Content-Type: application/json" \
  -H "X-Api-Key: <api-key>" \
  -d '{
    "orderId": "550e8400-e29b-41d4-a716-446655440000",
    "userId": "user-123",
    "status": "COMPLETED"
  }'
```

Allowed target statuses: `COMPLETED`, `REJECTED`. Cannot revert to `ACCEPTED`.

---

## HTTP Error Contract

| Status | Trigger |
|--------|---------|
| `400 Bad Request` | Validation failure (missing fields, duplicate symbols, unknown symbol, non-positive quantity) |
| `401 Unauthorized` | Missing or invalid `X-Api-Key` |
| `404 Not Found` | Symbol or order does not exist |
| `429 Too Many Requests` | Rate limit exceeded — includes `X-Rate-Limit-Retry-After-Seconds` header |
| `500 Internal Server Error` | Unexpected server error |

---
