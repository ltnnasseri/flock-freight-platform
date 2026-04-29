# Flock Freight Platform — Shared Truckload Optimization

A full-stack platform that mirrors Flock Freight's core value proposition: combining 2–3 shipments from multiple shippers into a single shared truckload using an AI-powered pooling engine.

---

## Table of Contents

1. [Project Overview](#project-overview)
2. [Architecture](#architecture)
3. [Development Phases](#development-phases)
4. [Technology Stack](#technology-stack)
5. [Design Patterns](#design-patterns)
6. [Quality Parameters](#quality-parameters)
7. [Prerequisites](#prerequisites)
8. [Running the Application](#running-the-application)
9. [Running Tests](#running-tests)
10. [API Reference](#api-reference)
11. [Manual Test Guide](#manual-test-guide)
12. [Project Structure](#project-structure)

---

## Project Overview

The platform enables:
- **Shippers** to submit freight requests with origin, destination, weight, and pickup/delivery windows
- An **AI pooling engine** to automatically match 2–3 compatible shipments based on geographic lanes, weight capacity, and time windows
- **Carriers** to be assigned to confirmed pools
- **Real-time status tracking** through the full shipment lifecycle

### Key Business Metrics Targeted
- 20%+ cost savings vs. underutilized truckload (through STL)
- 70% transit time reduction vs. LTL
- 99%+ on-time pickup performance

---

## Architecture

See [docs/architecture.md](./docs/architecture.md) for the full ASCII architecture diagram and data flow.

**Summary:**
```
React SPA → Nginx → Spring Boot REST API → PostgreSQL
                              ↕
                    gRPC (internal services)
```

---

## Development Phases

### Phase 1 — Core Domain & Infrastructure ✅
- PostgreSQL schema with Flyway migrations
- Domain entities: `Shipment`, `ShipmentPool`, `Shipper`, `Carrier`, `Location`
- Gradle build with Spring Boot 3.2, protobuf plugin
- Docker Compose for local environment

### Phase 2 — Backend Services ✅
- `ShipmentService` — CRUD, status machine, event publishing
- `PoolingService` — scheduled pooling cycle orchestration
- Strategy implementations: `GeographicPoolingAlgorithm`, `WeightOptimizedPoolingAlgorithm`
- `PoolingAlgorithmFactory` — runtime algorithm selection
- Observer pattern: `ShipmentStatusChangedEvent` → async audit trail

### Phase 3 — REST API & gRPC ✅
- `ShipmentController` — POST, GET, PATCH, DELETE with RFC 7807 error responses
- `PoolController` — pool management + manual cycle trigger
- `GlobalExceptionHandler` — centralised error mapping
- `PoolingGrpcService` — gRPC endpoints (EvaluatePoolFit, RunPoolingCycle, WatchPool)
- Proto definition: `src/main/proto/pooling.proto`

### Phase 4 — React Frontend ✅
- Dashboard with real-time pool/shipment statistics
- Shipment submission form (React Hook Form + Zod validation)
- Shipment list with status filtering
- Pool dashboard with efficiency metrics and cycle trigger
- TanStack Query for server state management

### Phase 5 — Testing ✅
- Unit tests: `GeographicPoolingAlgorithmTest`, `ShipmentServiceTest`
- Controller tests: `ShipmentControllerTest` (`@WebMvcTest`)
- Integration tests: `ShipmentIntegrationTest` (H2 in-memory, full Spring context)
- Frontend tests: React Testing Library + Vitest

### Phase 6 — Documentation & DevOps ✅
- Architecture diagram (`docs/architecture.md`)
- Multi-stage Dockerfiles for both services
- Docker Compose orchestration
- This README

---

## Technology Stack

| Layer | Technology | Version |
|---|---|---|
| Backend Framework | Spring Boot | 3.2.4 |
| Language (BE) | Java | 17 |
| ORM | Spring Data JPA / Hibernate | 6.x |
| Database | PostgreSQL | 16 |
| Migrations | Flyway | 10.x |
| API (external) | REST / JSON | — |
| API (internal) | gRPC + Protocol Buffers | 1.62 / 3.25 |
| Mapping | MapStruct | 1.5 |
| Observability | Micrometer + Prometheus | — |
| Frontend Framework | React | 18.2 |
| Language (FE) | TypeScript | 5.4 |
| Build Tool (FE) | Vite | 5.2 |
| State Management | TanStack Query | 5.x |
| Forms | React Hook Form + Zod | 7.x / 3.x |
| Styling | Tailwind CSS | 3.4 |
| HTTP Client | Axios | 1.6 |
| Build Tool (BE) | Gradle | 8.x |
| Containerisation | Docker + Docker Compose | — |
| Test (BE unit) | JUnit 5 + Mockito | — |
| Test (BE integration) | Spring Boot Test + H2 | — |
| Test (FE) | Vitest + React Testing Library | — |

---

## Design Patterns

### Strategy — Pooling Algorithms
```
PoolingAlgorithm (interface)
├── GeographicPoolingAlgorithm   → groups by lane + geo proximity
└── WeightOptimizedPoolingAlgorithm → bin-packing by weight
```
Allows adding new algorithms (e.g., `TimeSensitivePoolingAlgorithm`) without modifying `PoolingService`.

### Factory — Algorithm Selection
```java
PoolingAlgorithmFactory.getAlgorithm(PoolingStrategy.GEOGRAPHIC)
```
Injects all `PoolingAlgorithm` beans via Spring and maps them by strategy enum.

### Observer — Status Change Events
```
ShipmentService publishes ShipmentStatusChangedEvent
        ↓
ShipmentStatusChangedListener (async) writes audit trail
```
Decouples business logic from cross-cutting concerns.

### Builder — Domain Objects
Lombok `@Builder` provides fluent, readable, null-safe object construction throughout.

### Value Object — Location
`Location` is an `@Embeddable` with a `distanceMilesTo()` method — behaviour lives with the data.

### State Machine — ShipmentStatus
```java
shipmentStatus.canTransitionTo(newStatus) // validates transition
shipment.transitionTo(newStatus)          // enforces at the aggregate
```

---

## Quality Parameters

### RESTful Best Practices
- Versioned URL prefix (`/api/v1/`)
- HTTP semantics: POST=create, GET=read, PATCH=partial update, DELETE=cancel
- RFC 7807 Problem Details for all error responses
- Pagination on list endpoints via `PagedResponse<T>`
- Filter parameters on GET list (`?status=PENDING&shipperId=...`)

### gRPC Best Practices
- Proto-first design (`pooling.proto`) — schema is the contract
- Server-streaming for pool status updates (`WatchPool`)
- Separate gRPC port (9090) from REST port (8080)
- Generated stubs from Gradle protobuf plugin

### High Performance
- HikariCP connection pool (max 20 connections)
- JPA batch inserts/updates (`batch_size=50`)
- `JOIN FETCH` in critical queries to avoid N+1
- Indexed columns: `status`, `pickup_window_start`, `origin_zip`, `dest_zip`
- Async event listener keeps audit writes off the critical path

### Scalability
- Stateless REST service → scale horizontally behind load balancer
- Scheduled pooling runs can be moved to dedicated worker pod
- gRPC binary protocol for inter-service efficiency

### Maintainability
- Strict layered architecture (Controller → Service → Repository)
- MapStruct compile-time mappers (no runtime reflection)
- Flyway versioned migrations (repeatable, team-friendly)
- Centralised exception handling (`GlobalExceptionHandler`)
- `@Transactional(readOnly = true)` on service class, `@Transactional` only on write methods

---

## Prerequisites

- Java 17+
- Node.js 20+
- Docker Desktop
- (Optional) PostgreSQL 16 for local non-Docker run

---

## Running the Application

### Option A — Docker Compose (recommended)

```bash
# From project root
docker-compose up --build
```

Services:
- Frontend: http://localhost:3000
- Backend REST API: http://localhost:8080
- Backend health: http://localhost:8080/actuator/health
- Prometheus metrics: http://localhost:8080/actuator/prometheus
- gRPC: localhost:9090

### Option B — Local Development

**1. Start PostgreSQL:**
```bash
docker-compose up postgres -d
```

**2. Backend:**
```bash
cd backend
./gradlew bootRun
# Starts on :8080 (REST) and :9090 (gRPC)
```

**3. Frontend:**
```bash
cd frontend
npm install
npm run dev
# Starts on :3000, proxies /api → localhost:8080
```

### Environment Variables (Backend)

| Variable | Default | Description |
|---|---|---|
| `DB_HOST` | `localhost` | PostgreSQL host |
| `DB_PORT` | `5432` | PostgreSQL port |
| `DB_NAME` | `flockfreight` | Database name |
| `DB_USER` | `flockfreight` | Database user |
| `DB_PASS` | `flockfreight` | Database password |

---

## Running Tests

### Backend Unit & Integration Tests

```bash
cd backend

# All tests
./gradlew test

# Unit tests only (fast)
./gradlew test --tests "*.service.*" --tests "*.controller.*"

# Integration tests only
./gradlew test --tests "*.integration.*"

# With coverage report (generated at build/reports/jacoco/test/html/index.html)
./gradlew test jacocoTestReport
```

### Frontend Tests

```bash
cd frontend

# All tests (once)
npm test

# Watch mode
npm run test:watch

# With coverage
npm run test:coverage
```

### Generate gRPC Sources

```bash
cd backend
./gradlew generateProto
# Generated files appear in build/generated/source/proto/
```

---

## API Reference

### Shipments

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/v1/shipments` | Create a new shipment |
| `GET` | `/api/v1/shipments` | List shipments (filterable by status, shipperId) |
| `GET` | `/api/v1/shipments/{id}` | Get shipment by ID |
| `GET` | `/api/v1/shipments/reference/{ref}` | Get shipment by reference number |
| `PATCH` | `/api/v1/shipments/{id}/status?status=POOLING` | Update shipment status |
| `DELETE` | `/api/v1/shipments/{id}` | Cancel shipment |

**Create Shipment Example:**
```json
POST /api/v1/shipments
{
  "shipperId": "a0000000-0000-0000-0000-000000000001",
  "referenceNumber": "PO-2024-0042",
  "originAddress": "100 Wilshire Blvd",
  "originCity": "Los Angeles",
  "originState": "CA",
  "originZip": "90001",
  "originLat": 34.0522,
  "originLon": -118.2437,
  "destAddress": "200 N Central Ave",
  "destCity": "Phoenix",
  "destState": "AZ",
  "destZip": "85001",
  "destLat": 33.4484,
  "destLon": -112.0740,
  "weightLbs": 18000,
  "linearFeet": 24,
  "palletCount": 12,
  "commodityType": "Consumer Goods",
  "pickupWindowStart": "2026-05-01T08:00:00Z",
  "pickupWindowEnd": "2026-05-01T14:00:00Z",
  "deliveryWindowStart": "2026-05-02T08:00:00Z",
  "deliveryWindowEnd": "2026-05-02T17:00:00Z"
}
```

### Pools

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/v1/pools` | List all pools |
| `GET` | `/api/v1/pools/{id}` | Get pool by ID |
| `POST` | `/api/v1/pools/cycle?strategy=GEOGRAPHIC` | Trigger a pooling cycle |
| `POST` | `/api/v1/pools/{id}/confirm` | Confirm a forming pool |
| `POST` | `/api/v1/pools/{id}/dissolve` | Dissolve a pool (returns shipments to PENDING) |

---

## Manual Test Guide

### Step 1 — Verify Seed Data
```bash
curl http://localhost:8080/actuator/health
# Expected: {"status":"UP"}
```

### Step 2 — Create Two Compatible Shipments (same lane, overlapping pickup)
```bash
# Shipment 1: LA → Phoenix, 18,000 lbs
curl -X POST http://localhost:8080/api/v1/shipments \
  -H "Content-Type: application/json" \
  -d '{
    "shipperId": "a0000000-0000-0000-0000-000000000001",
    "referenceNumber": "MANUAL-001",
    "originAddress": "100 Main St", "originCity": "Los Angeles",
    "originState": "CA", "originZip": "90001",
    "originLat": 34.0522, "originLon": -118.2437,
    "destAddress": "200 Oak Ave", "destCity": "Phoenix",
    "destState": "AZ", "destZip": "85001",
    "destLat": 33.4484, "destLon": -112.0740,
    "weightLbs": 18000, "linearFeet": 24,
    "pickupWindowStart": "2026-05-01T08:00:00Z",
    "pickupWindowEnd": "2026-05-01T14:00:00Z",
    "deliveryWindowStart": "2026-05-02T08:00:00Z",
    "deliveryWindowEnd": "2026-05-02T17:00:00Z"
  }'

# Shipment 2: same lane, different shipper
curl -X POST http://localhost:8080/api/v1/shipments \
  -H "Content-Type: application/json" \
  -d '{
    "shipperId": "a0000000-0000-0000-0000-000000000002",
    "referenceNumber": "MANUAL-002",
    "originAddress": "500 Sunset Blvd", "originCity": "Los Angeles",
    "originState": "CA", "originZip": "90028",
    "originLat": 34.098, "originLon": -118.325,
    "destAddress": "400 Central Ave", "destCity": "Phoenix",
    "destState": "AZ", "destZip": "85004",
    "destLat": 33.451, "destLon": -112.067,
    "weightLbs": 15000, "linearFeet": 20,
    "pickupWindowStart": "2026-05-01T09:00:00Z",
    "pickupWindowEnd": "2026-05-01T15:00:00Z",
    "deliveryWindowStart": "2026-05-02T09:00:00Z",
    "deliveryWindowEnd": "2026-05-02T18:00:00Z"
  }'
```

### Step 3 — Trigger Pooling Cycle
```bash
curl -X POST "http://localhost:8080/api/v1/pools/cycle?strategy=GEOGRAPHIC"
# Expected: {"poolsCreated":1,"shipmentsPooled":2,"shipmentsUnmatched":0,"averageEfficiency":0.85}
```

### Step 4 — Verify Shipments Are Pooled
```bash
curl "http://localhost:8080/api/v1/shipments?status=POOLED"
# Both shipments should appear with status=POOLED
```

### Step 5 — View Pool
```bash
curl http://localhost:8080/api/v1/pools
# Pool with 2 shipments, efficiency score, total weight
```

### Step 6 — Confirm the Pool
```bash
# Replace {poolId} with actual UUID from previous response
curl -X POST http://localhost:8080/api/v1/pools/{poolId}/confirm
```

### Step 7 — Test Validation (expect 400)
```bash
curl -X POST http://localhost:8080/api/v1/shipments \
  -H "Content-Type: application/json" \
  -d '{"referenceNumber": "BAD-REQUEST"}'
# Expected: 400 with fieldErrors
```

### Step 8 — Test Duplicate Reference (expect 422)
```bash
# Submit MANUAL-001 again
# Expected: 422 Unprocessable Entity with errorCode=DUPLICATE_REFERENCE
```

### Step 9 — UI Walkthrough
1. Open http://localhost:3000
2. Click **Shipments** → **New Shipment** → fill form → Submit
3. Click **Pools** → **Run Pooling Cycle**
4. Verify pool appears with efficiency score

---

## Project Structure

```
flock-freight-platform/
├── backend/
│   ├── src/main/java/com/flockfreight/platform/
│   │   ├── FlockFreightApplication.java
│   │   ├── config/
│   │   ├── controller/          # REST controllers
│   │   │   ├── ShipmentController.java
│   │   │   └── PoolController.java
│   │   ├── domain/              # JPA entities + value objects
│   │   │   ├── Shipment.java
│   │   │   ├── ShipmentPool.java
│   │   │   ├── Shipper.java
│   │   │   ├── Carrier.java
│   │   │   ├── Location.java    # Embeddable value object
│   │   │   └── enums/
│   │   ├── dto/                 # Request/response DTOs
│   │   ├── event/               # Observer pattern
│   │   ├── exception/           # Domain exceptions + RFC 7807 handler
│   │   ├── grpc/                # gRPC service implementation
│   │   ├── mapper/              # MapStruct mappers
│   │   ├── repository/          # Spring Data JPA repos
│   │   └── service/
│   │       ├── ShipmentService.java
│   │       ├── PoolingService.java
│   │       └── pooling/         # Strategy pattern
│   │           ├── PoolingAlgorithm.java       (interface)
│   │           ├── GeographicPoolingAlgorithm.java
│   │           ├── WeightOptimizedPoolingAlgorithm.java
│   │           └── PoolingAlgorithmFactory.java
│   ├── src/main/proto/
│   │   └── pooling.proto        # gRPC service definitions
│   ├── src/main/resources/
│   │   ├── application.yml
│   │   ├── application-test.yml
│   │   └── db/migration/        # Flyway SQL migrations
│   ├── src/test/                # Unit + integration tests
│   ├── build.gradle
│   └── Dockerfile
├── frontend/
│   ├── src/
│   │   ├── App.tsx              # Root with routing + layout
│   │   ├── components/
│   │   │   ├── common/          # StatusBadge, LoadingSpinner
│   │   │   ├── pool/            # PoolDashboard
│   │   │   └── shipment/        # ShipmentForm, ShipmentList
│   │   ├── hooks/               # useShipments, usePools (React Query)
│   │   ├── pages/               # DashboardPage, ShipmentsPage, PoolsPage
│   │   ├── services/api.ts      # Axios client + typed API calls
│   │   ├── test/                # Vitest + RTL tests
│   │   └── types/index.ts       # Shared TypeScript types
│   ├── package.json
│   └── Dockerfile
├── docs/
│   └── architecture.md          # Architecture diagram + quality notes
├── docker-compose.yml
└── README.md
```
