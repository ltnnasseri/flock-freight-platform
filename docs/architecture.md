# Architecture Diagram — Flock Freight Platform

## System Overview

```
┌──────────────────────────────────────────────────────────────────────┐
│                         CLIENT LAYER                                 │
│                                                                      │
│   ┌─────────────────────────────────────────────────────────────┐   │
│   │   React + TypeScript SPA  (port 3000)                       │   │
│   │                                                             │   │
│   │   ┌─────────────┐  ┌─────────────┐  ┌──────────────────┐  │   │
│   │   │  Dashboard  │  │  Shipments  │  │   Pools / STL    │  │   │
│   │   │    Page     │  │    Page     │  │    Dashboard     │  │   │
│   │   └──────┬──────┘  └──────┬──────┘  └────────┬─────────┘  │   │
│   │          │                │                   │            │   │
│   │   React Query + Axios HTTP Client (api.ts)    │            │   │
│   └──────────┼────────────────┼───────────────────┼────────────┘   │
└──────────────┼────────────────┼───────────────────┼────────────────┘
               │   REST / JSON  │                   │
               ▼                ▼                   ▼
┌──────────────────────────────────────────────────────────────────────┐
│                       API GATEWAY / NGINX                            │
│                    (proxy /api → backend:8080)                       │
└──────────────────────────────┬───────────────────────────────────────┘
                               │
               ┌───────────────▼──────────────────┐
               │     Spring Boot Backend  :8080    │
               │                                  │
               │  ┌──────────────────────────────┐│
               │  │   REST Controllers            ││
               │  │  /api/v1/shipments            ││
               │  │  /api/v1/pools                ││
               │  └──────────┬───────────────────┘│
               │             │                    │
               │  ┌──────────▼───────────────────┐│
               │  │   Service Layer               ││
               │  │  ┌─────────────────────────┐ ││
               │  │  │  ShipmentService         │ ││
               │  │  │  PoolingService           │ ││  ◄── Observer Pattern
               │  │  │  (Scheduled every 15 min)│ ││       (ApplicationEvent)
               │  │  └─────────────────────────┘ ││
               │  │  ┌─────────────────────────┐ ││
               │  │  │  Pooling Algorithms      │ ││  ◄── Strategy Pattern
               │  │  │  ├── Geographic          │ ││
               │  │  │  └── WeightOptimized     │ ││
               │  │  │                          │ ││
               │  │  │  PoolingAlgorithmFactory │ ││  ◄── Factory Pattern
               │  │  └─────────────────────────┘ ││
               │  └──────────┬───────────────────┘│
               │             │                    │
               │  ┌──────────▼───────────────────┐│
               │  │   Repository Layer (JPA)      ││
               │  │  ShipmentRepository           ││
               │  │  ShipmentPoolRepository       ││
               │  │  ShipperRepository            ││
               │  │  CarrierRepository            ││
               │  └──────────┬───────────────────┘│
               │             │  HikariCP (pool=20) │
               └─────────────┼────────────────────┘
                             │
               ┌─────────────▼──────────────┐
               │   gRPC Service  :9090       │
               │  PoolingGrpcService         │
               │  (internal microservices)   │
               └────────────────────────────┘
                             │
               ┌─────────────▼──────────────┐
               │   PostgreSQL 16  :5432      │
               │                            │
               │  Tables:                   │
               │  ├── shippers              │
               │  ├── carriers              │
               │  ├── shipments             │
               │  ├── shipment_pools        │
               │  ├── pool_shipments        │
               │  └── shipment_status_history│
               └────────────────────────────┘
```

---

## Component Responsibilities

| Component | Responsibility |
|---|---|
| **React SPA** | Shipper-facing UI: submit shipments, view pools, track status |
| **ShipmentController** | REST API for shipment CRUD, status transitions |
| **PoolController** | REST API for pool management, manual cycle trigger |
| **ShipmentService** | Business logic, status machine, event publishing |
| **PoolingService** | Orchestrates pooling cycles, scheduled runs |
| **GeographicPoolingAlgorithm** | Strategy: groups by lane, time window, geography |
| **WeightOptimizedPoolingAlgorithm** | Strategy: maximises weight utilization |
| **PoolingAlgorithmFactory** | Factory: selects algorithm from PoolingStrategy enum |
| **PoolingGrpcService** | gRPC endpoint for internal pool-fit evaluation |
| **ShipmentStatusChangedListener** | Observer: async audit trail on status changes |

---

## Data Flow: Shipment Lifecycle

```
Shipper submits
shipment via UI
      │
      ▼
POST /api/v1/shipments
      │
      ▼
ShipmentService.create()
  - validates shipper exists
  - persists with status=PENDING
      │
      ▼
PoolingService (every 15 min)
  - queries PENDING shipments in pickup window
  - runs GeographicPoolingAlgorithm.pool()
  - groups into ShipmentPools (2-3 shipments)
  - updates shipment status → POOLED
  - publishes ShipmentStatusChangedEvent
      │
      ▼
ShipmentStatusChangedListener
  - async audit log write
      │
      ▼
Pool status: FORMING → CONFIRMED → ASSIGNED → IN_TRANSIT → COMPLETED
Shipment status: POOLED → ASSIGNED → PICKED_UP → IN_TRANSIT → DELIVERED
```

---

## Design Patterns Applied

| Pattern | Location | Purpose |
|---|---|---|
| **Strategy** | `PoolingAlgorithm` interface + implementations | Swap pooling algorithm without changing orchestrator |
| **Factory** | `PoolingAlgorithmFactory` | Select algorithm at runtime based on `PoolingStrategy` enum |
| **Observer** | `ShipmentStatusChangedEvent` + `ShipmentStatusChangedListener` | Decouple status changes from side effects (audit, notifications) |
| **Builder** | Lombok `@Builder` on all domain entities and DTOs | Safe construction of complex objects |
| **Repository** | Spring Data JPA repositories | Decouple data access from business logic |
| **Value Object** | `Location` (`@Embeddable`) | Encapsulate address + geo coords with domain behaviour |
| **State Machine** | `ShipmentStatus.canTransitionTo()` | Enforce valid lifecycle transitions |

---

## Quality Attributes

### Performance
- HikariCP connection pool (max 20) prevents connection starvation
- Batch insert/update via `hibernate.jdbc.batch_size=50`
- Targeted indexes on `shipments(status)`, `shipments(pickup_window_start)`, `shipments(origin_zip)`
- Fetch strategies: `JOIN FETCH` in critical queries to prevent N+1
- Spring Cache on read-heavy endpoints

### Scalability
- Stateless REST service → horizontal scaling behind a load balancer
- gRPC binary protocol for inter-service communication (10× lower overhead than JSON)
- Database connection pooling + read replicas can be added without code changes

### Maintainability
- Layered architecture: Controller → Service → Repository (strict separation)
- MapStruct generates mapper code at compile time (no reflection at runtime)
- Flyway migrations keep schema changes versioned and reproducible
- RFC 7807 Problem Details for consistent error responses

### Observability
- Actuator `/actuator/health`, `/actuator/metrics`, `/actuator/prometheus`
- Structured logging with context (shipment ID, pool code)
- Jaeger/Zipkin compatible (add `spring-cloud-sleuth` for distributed tracing)
