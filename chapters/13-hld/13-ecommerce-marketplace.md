# HLD 13 — E-Commerce Marketplace

**Interview question Q276 of 278.**

[Chapter 13 overview](README.md) · [Complete handbook](../../README.md)

## Functional and non-functional requirements

**Functional.** Browse products, search, cart, checkout, inventory reservation, payment, shipment tracking and returns.

**SLOs / nonfunctional requirements.** Product browse p95 <150ms; checkout 99.95% acceptance; no overselling; eventual search and inventory projection consistency. Confirm read/write mix, tolerance for stale reads, tenant isolation and cross-region scope with the interviewer.

### Back-of-envelope capacity plan (explicit assumptions)

Assume 5,000,000 daily active clients × 6 primary operations/day → **30,000,000 operations/day** or **347.2 average ops/s**. Model 16× peak → **5555.6 peak writes/operations per second**. Assume payload 1,500 bytes → **41.91 GiB/day ingress**, **82.13 TB raw for 1825-day retention**. If reads outnumber writes by 30:1, provision to model **166666.7 peak reads/s**. These are interview examples, not measured facts. Raw calculations exclude compression, indexes, replication, backups, binary blobs and tiering; revise if logs/objects have different sizes.

## High-level architecture diagram

```mermaid
flowchart LR
  Clients[Clients / agents] --> Edge[WAF + Global / L7 load balancer]
  Edge --> Api[Stateless Spring Boot services]
  Api --> Cache[(Distributed cache / read model)]
  Api --> DB[(Authoritative database)]
  DB --> Relay[Outbox relay / CDC]
  Relay --> Queue[(Kafka / ActiveMQ or queue)]
  Queue --> Worker[Bounded worker group]
  Worker --> External[Downstream adapter / storage]
  Worker --> DB
  DB --> Backup[(Replicas, PITR backups)]
```

**Domain-specific components:** CDN / WAF → Catalog/search service → Redis cart cache → Order and inventory services → Transactional SQL → Kafka order state → Payment/shipping adapters. The diagram is a conceptual reference, not a recommendation to run every box even for a small MVP.

### Core command flow

```mermaid
sequenceDiagram
 participant C as Client
 participant A as Spring API
 participant DB as Source of truth
 participant K as Message broker
 participant W as Worker
 C->>A: Authenticated command + idempotency key
 A->>DB: Atomic state/constraint + outbox
 DB-->>A: Commit or conflict
 A-->>C: 2xx/409 with stable resource ID
 DB-->>K: Outbox relay event (may duplicate)
 K->>W: At least once delivery
 W->>DB: Dedup + conditional state transition
 W-->>K: Ack only after durable processing
```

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
