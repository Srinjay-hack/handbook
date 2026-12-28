# HLD 13 — E-Commerce Marketplace

**Interview question Q276 of 278.**

[Chapter 13 overview](README.md) · [Complete handbook](../../README.md)

## Functional and non-functional requirements

**Functional.** Browse products, search, cart, checkout, inventory reservation, payment, shipment tracking and returns.

**SLOs / nonfunctional requirements.** Product browse p95 <150ms; checkout 99.95% acceptance; no overselling; eventual search and inventory projection consistency. Confirm read/write mix, tolerance for stale reads, tenant isolation and cross-region scope with the interviewer.

### Back-of-envelope capacity plan (explicit assumptions)

Assume 5,000,000 daily active clients × 6 primary operations/day → **30,000,000 operations/day** or **347.2 average ops/s**. Model 16× peak → **5555.6 peak writes/operations per second**. Assume payload 1,500 bytes → **41.91 GiB/day ingress**, **82.13 TB raw for 1825-day retention**. If reads outnumber writes by 30:1, provision to model **166666.7 peak reads/s**. These are interview examples, not measured facts. Raw calculations exclude compression, indexes, replication, backups, binary blobs and tiering; revise if logs/objects have different sizes.

## Domain-specific component architecture

```mermaid
flowchart LR
  Shopper --> CDN[CDN catalog]
  CDN --> Search[Catalog/search service]
  Shopper --> Cart[Cart service] --> Redis[(Redis cart)]
  Shopper --> Checkout[Checkout orchestration]
  Checkout --> Inventory[Inventory reservation service]
  Inventory --> Stock[(Authoritative stock SQL)]
  Checkout --> Orders[(Order DB and outbox)]
  Orders --> Kafka[(Order state events)]
  Kafka --> Pay[Payment worker]
  Pay --> PSP[Payment provider]
  Kafka --> Ship[Shipping worker]
  Kafka --> SearchProjection[Catalog / stock projection]
  SearchProjection --> Search
```

**Design walkthrough.** Product discovery may be eventually consistent and aggressively cached, but the final inventory reservation is an authoritative conditional write. Payment and shipment are separate Saga steps.

### Detailed end-to-end request sequence

```mermaid
sequenceDiagram
  participant U as Buyer
  participant C as Checkout service
  participant I as Inventory DB
  participant O as Order DB
  participant P as Payment provider
  U->>C: Checkout cart with idempotency key
  C->>C: Validate price snapshot and cart version
  C->>I: Conditional stock reservation
  alt Available
    I-->>C: Reservation ID
    C->>O: Create order PENDING and outbox
    O-->>U: 202 order pending payment
    C->>P: Authorize payment via saga worker
    alt Payment success
      P-->>C: Authorized
      C->>O: Mark paid and start shipping
    else Payment fails
      C->>I: Compensate release reservation
    end
  else Sold out
    I-->>C: Conflict
    C-->>U: 409 unavailable
  end
```

### Data relationship diagram

```mermaid
erDiagram
  CUSTOMER ||--o{ CART : owns
  CUSTOMER ||--o{ CUSTOMER_ORDER : places
  CUSTOMER_ORDER ||--|{ ORDER_LINE : contains
  PRODUCT ||--o{ INVENTORY : stocked_as
  CUSTOMER_ORDER ||--o{ INVENTORY_RESERVATION : reserves
  CUSTOMER_ORDER {
    string order_id PK
    string customer_id FK
    string payment_state
  }
  INVENTORY {
    string sku PK
    string warehouse_id
    int available
  }
  INVENTORY_RESERVATION {
    string reservation_id PK
    string order_id FK
    string state
  }
```

**Interpretation:** These are the actual domain records, ownership relationships and consistency keys; compare them with the schema below.

## APIs and contracts

- `GET /v1/catalog?query&cursor → results`
- `PUT /v1/cart/items {sku,qty} → cart snapshot`
- `POST /v1/checkouts {cartId,idempotencyKey} → 202 {orderId}`
- `GET /v1/orders/{id} → state`

APIs are illustrative contracts, not a deployed OpenAPI spec. Validate payload size, typed errors and versioning; use rate limits and stable request IDs. Avoid a 200 'completed' response when only async admission has succeeded. Bound pagination with cursors and immutable ordering keys.

## Data model, query patterns and indexing

- `product(sku PK,seller_id,title,price_minor,version)`
- `cart(user_id,cart_id,version,items_json)`
- `order(order_id PK,user_id,status,price_snapshot)`
- `inventory(sku,warehouse,available,reserved,version,PK(sku,warehouse))`
- `outbox(event_id PK,type,order_id)`

Choose composite indexes matching tenant/partition key and query order, unique keys for business invariants, and retention partitions/TTL for historic data. Derive shard counts from per-shard memory, throughput and hot-key skew, not simply `hash(key)%N` with fixed N.

## Consistency and ACID boundaries

Checkout validates price snapshot and conditionally reserves inventory, commits order+outbox; payment and fulfillment are Saga steps with compensation.

A local Spring `@Transactional` covers a participating database transaction, **not** a remote HTTP call, Redis write, Kafka offset commit or file upload. For DB-to-broker dual writes, store an outbox record atomically and use deduplication at sinks. For truly distributed invariants, state the consensus/quorum/lease or single-writer authority; be explicit about stale read budgets.

## Load balancing, caching and sharding

**Load balancing.** Multi-AZ L7 routing to healthy stateless replicas with timeouts, bounded queues, readiness and safe retry behavior. Distinguish edge, application workers, backend store and broker replication capacities.

**Partitioning / hotspots.** Catalog search distributed by product index; order and cart partition by buyer/order; inventory hottest SKU isolated per warehouse.

**Caching.** CDN products and Redis cart; never treat cached stock as authoritative at checkout, invalidate price changes.

### Failure handling and state evolution

```mermaid
stateDiagram-v2
  [*] --> CART_VALIDATED
  CART_VALIDATED --> STOCK_RESERVED: conditional inventory update
  CART_VALIDATED --> REJECTED: out of stock
  STOCK_RESERVED --> PAYMENT_PENDING: order committed
  PAYMENT_PENDING --> PAID: authorization success
  PAYMENT_PENDING --> PAYMENT_UNKNOWN: provider timeout
  PAYMENT_UNKNOWN --> PAID: reconcile accepted
  PAYMENT_UNKNOWN --> CANCELLED: reconcile declined
  PAYMENT_PENDING --> CANCELLED: definitive failure
  CANCELLED --> STOCK_RELEASED: compensate reservation
  PAID --> FULFILLMENT: shipment planned
```

**Recovery walkthrough:** Product discovery may be eventually consistent and aggressively cached, but the final inventory reservation is an authoritative conditional write. Payment and shipment are separate Saga steps.

## Availability, disaster recovery and fault tolerance

**Failure behavior.** Payment timeout → reconciliation; warehouse reservation succeeds then payment declines → idempotent release; search outage must not block existing order tracking.

Propose and test example **RTO ≤ 30 minutes, RPO ≤ 5 minutes** for regional failures *unless* the business requires stronger durability (e.g., acknowledged broker/financial data). These are assumptions and must be validated with failover drills and restore tests; a multi-AZ deployment does not automatically meet every RPO. Track lag, DLQ, retries, timeouts, incident budgets, replication and backlog growth.

## Security and privacy

Tenant seller/buyer roles, fraud and bot protection, PCI tokenized provider integration, PII encryption and shipping-address access controls. Authenticate service identity (OAuth2/JWT or mTLS) and authorize resource ownership; use KMS-backed secrets, deny-by-default policies, PII redaction, tenant-specific logging and least-privilege IAM. Include abuse/load shedding, retention/deletion, and audit of admin actions.

## SOLID-aligned Spring Boot layering

```text
api/           RestController + validated request/response DTOs
application/   CommandService + QueryService (orchestration)
domain/        Aggregate, invariants, state machine, policies
ports/         RepositoryPort, EventPort, ProviderPort (small interfaces)
adapters/      Jdbc/JpaRepositoryAdapter, RedisAdapter, KafkaOrJmsAdapter
config/        SecurityFilterChain, typed settings, Micrometer, health
```

CheckoutApplicationService → PricingPolicy, InventoryReservationPort, PaymentPort, OrderRepository, OutboxPort. **SRP:** no controller with SQL/Redis/broker logic. **DIP:** application service depends on ports rather than provider implementations. **OCP/LSP:** interchangeable adapters honor same error/idempotency guarantees. **ISP:** dedicated small capability interfaces. Add contract and fault-injection tests for each adapter.

## Scaling decisions and architecture trade-offs

Eventual catalog/search improves scale but may show outdated price/stock; commit path requires authoritative revalidation.

**Evolution:** start with simplest durable single-region authority; add read models/caches for measured hot reads; queue slow asynchronous steps; use replicas and sharding when demonstrated limits demand them. Scale broker partitions with ordering/hot-key implications, and keep durable storage restoration tested.

## Failure-injection exercise

Simulate a database commit before broker ACK, late provider success after timeout, a failed cache node, one AZ outage, and a retry storm. Record which operation may duplicate, which keys enforce correctness, what is lost or delayed, and how recovery proceeds. Observe p99, pool waits, lag, replica health and domain invariant failures.

## SDE II interviewer follow-ups

1. How do you design flash sales without overselling?
2. Which write must be atomic across order and outbox?
3. What breaks first at 10× peak load, and what measurement justifies a partitioning change?
4. Which data require strong consistency and which can be eventually consistent?

## Official references

- [Kafka design and delivery semantics](https://kafka.apache.org/design/)
- [PostgreSQL concurrency and MVCC](https://www.postgresql.org/docs/current/mvcc.html)
- [Spring transactions and proxy boundaries](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative.html)
- [AWS Well-Architected reliability](https://docs.aws.amazon.com/wellarchitected/latest/framework/reliability.html)
