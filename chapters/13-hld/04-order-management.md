# HLD 04 — B2B Order Management System

**Interview question Q267 of 278.**

[Chapter 13 overview](README.md) · [Complete handbook](../../README.md)

## Interview scope and assumptions

**Functional requirements.** Create purchase orders, amendments/POC, acknowledgment/POR, workflow approval, supplier integration, status history and audit.

**Non-functional requirements and SLOs.** 99.95% order acceptance; <300 ms p99 for command admission (not downstream settlement); no duplicate order mutation. Unless indicated, latency goals apply to API admission/read endpoints, not eventual external processing.

**Explicit illustrative sizing — not observed traffic:** 200,000 daily active clients × 35 *writes or primary actions per client per day* = **7,000,000 actions/day**. Mean ingress = 81.0 writes/s; peak multiplier 8× gives **648.1 peak writes/s**. Assumed per-record payload = 2,500 bytes → **16.30 GiB/day raw ingress**, **44.71 TB raw over 2555 days** before replication, indexes, protocol overhead, compression, backups and deletion. Illustrative read-to-write ratio 6:1 → **3888.9 peak reads/s** if traffic spikes together. Recalculate all assumptions with interviewer; storage numbers for file/document cases must distinguish objects from metadata and event payloads.

## Domain-specific component architecture

```mermaid
flowchart LR
  Buyer --> Gateway --> Order[Order command service]
  Order --> Approval[Approval and version policy]
  Order --> SQL[(PO and lines SQL)]
  SQL --> Outbox[(Outbox)]
  Outbox --> Relay --> Kafka[(Order events keyed orderId)]
  Kafka --> Adapter[Supplier adapter]
  Adapter --> Artemis[(Artemis supplier queue)]
  Artemis --> Supplier[Supplier connector]
  Supplier --> POR[POR or POC acknowledgment]
  POR --> Order
  Kafka --> Projection[Search projection]
```

**Responsibility map.** WAF/API Gateway → Order Spring Boot command service → SQL primary + read replicas → Outbox relay → Kafka order.events keyed orderId → Supplier adapter/ActiveMQ integration → Search projection + audit store. The diagram is a baseline pattern; the responsibility map and decisions below define the domain-specific deployment. Not every box is necessary at the initial scale.

### Detailed end-to-end request sequence

```mermaid
sequenceDiagram
  participant B as Buyer
  participant O as Order API
  participant D as Orders DB
  participant K as Kafka
  participant S as Supplier
  B->>O: Create PO with key
  O->>D: TX order lines event outbox
  D-->>O: Commit version 1
  O-->>B: 202 pending supplier
  D-->>K: Outbox relay
  K->>S: Keyed order event
  alt Partner ACK
    S-->>O: POR with correlation
    O->>D: Idempotent ACK transition
  else Timeout
    S-->>O: Retry or reconcile
  end
```

### API design, validation and versioning

- `POST /v1/orders {buyerId,supplierId,lines,idempotencyKey} → 202 {orderId,status}`
- `PATCH /v1/orders/{id} If-Match:version → 200 {version}`
- `POST /v1/orders/{id}/acknowledgments → 202`
- `GET /v1/orders/{id}/history → paginated events`

Use tenant-scoped identity, stable `Idempotency-Key` on mutating requests, a correlation ID, API versioning, bounded payload sizes, and an explicit 400/401/403/404/409/429/5xx error contract. Return **202 Accepted** only after durable acceptance when processing is asynchronous; a 202 does not mean the downstream task completed.

### Data relationship diagram

```mermaid
erDiagram
  TENANT ||--o{ PURCHASE_ORDER : owns
  PURCHASE_ORDER ||--|{ ORDER_LINE : contains
  PURCHASE_ORDER ||--o{ ORDER_EVENT : records
  PURCHASE_ORDER ||--o{ SUPPLIER_ACK : receives
  PURCHASE_ORDER {
    string order_id PK
    int version
    string status
  }
  ORDER_LINE {
    string order_id FK
    int line_no PK
    int quantity
  }
```

**Interpretation:** The authoritative record and its child records have explicit relationships; enforce unique business keys with the database, not only application checks.

### Data model and indexing

- `orders(tenant_id,order_id PK,buyer_id,supplier_id,status,version,created_at)`
- `order_line(order_id,line_no,sku,qty,unit_price,PK(order_id,line_no))`
- `order_event(event_id PK,order_id,type,version,payload_ref,created_at)`
- `outbox(event_id PK,aggregate_id,payload,status)`

For the chosen SQL database, add indexes for `(tenant_id, created_at DESC, id)` where pagination is common, status-and-retry indexes for workers, and explicit UNIQUE constraints for business identifiers. A schema is conceptual until reviewed against selected PostgreSQL/MySQL/Oracle dialect, isolation and volume.

## Write consistency and business invariants

One transaction validates version and writes order lines+event+outbox; supplier ACK is separate idempotent transaction; Saga for inventory/payment.

**ACID scope:** A local `@Transactional` method protects only participating database resources; it does **not** atomically commit Kafka offsets, object-store bytes or remote APIs. Commit the authoritative state and an outbox row in the same local transaction, publish later, dedupe at consumer, and reconcile ambiguous external outcomes. In PostgreSQL, use constraints and conditional updates under the appropriate isolation level; serialization errors require retrying the whole operation.

## Load balancing, data partitioning and caching

**Load balancing / routing.** External L7 load balancer sends traffic to stateless Spring Boot replicas across at least two failure domains. Apply health and readiness checks, enforce max concurrency and timeouts; do not assume the database scales merely because API replicas scale.

**Partition / shard key.** Partition broker by orderId for per-order ordering; tenantId+orderId hashing for DB distribution after single primary saturates; watch hot buyers. Use stable routing and a migration plan for re-sharding; inspect hot keys, cross-shard queries, tenant isolation and replication lag before adding shards.

**Cache behavior.** Cache supplier catalog and read-model summaries; orders with mutable financial status read authoritative DB/version, invalidate on events. Track hit rate, staleness budget, negative caching and stampede protection. Cache state is never a replacement for a DB uniqueness invariant.

### Failure handling and state evolution

```mermaid
stateDiagram-v2
  [*] --> DRAFT
  DRAFT --> APPROVAL_PENDING: submit
  APPROVAL_PENDING --> ACCEPTED: approve
  ACCEPTED --> SUPPLIER_PENDING: outbox delivered
  SUPPLIER_PENDING --> ACKNOWLEDGED: POR
  SUPPLIER_PENDING --> RETRY_PENDING: timeout
  RETRY_PENDING --> SUPPLIER_PENDING: replay
  ACKNOWLEDGED --> CHANGE_PENDING: POC
  CHANGE_PENDING --> ACKNOWLEDGED: amendment accepted
```

**Recovery walkthrough:** Kafka preserves per-order ordering within a keyed partition while Artemis supports the partner-specific queue; SQL version checks remain authoritative for concurrent amendments.

## Availability, fault tolerance and disaster recovery

**Failure path.** Duplicate PO/C change via idempotency key; supplier endpoint unavailable → pending integration queue + DLQ; reconcile ACK received after timeout.

Set preliminary **RTO 30 minutes and RPO 5 minutes** for regional disaster recovery *unless financial/contractual rules require tighter objectives*. These are planning assumptions, not demonstrated guarantees. For financial and audit-critical committed data, prefer a lower RPO and test the replication/failover strategy. Multi-AZ replicas, backups with restore drills, idempotent consumer replay, DLQs with redacted metadata, and bounded retries are separate protections; configure them explicitly.

**Observability:** request p50/p95/p99, saturation, error rate, cache hits, SQL latency/lock waits, DB pool acquisition, broker lag, failed retries, DLQ depth, consumer rebalance and business invariant violations. SLO burn-rate alerts should map to customer impact.

## Security and privacy

Buyer-supplier tenant/partner authorization, field-level financial permissions, encrypt documents, immutable signed audit, webhook HMAC/mTLS. Validate OAuth2/JWT issuer, audience, expiry and scopes; also check resource ownership/tenant authorization at service and query level. Prefer mTLS for internal or regulated integrations, KMS-managed secrets, audit trails and deliberate data retention.

## SOLID-aligned Java / Spring Boot boundaries

```text
api/          B2BOrderManagementSystemController + request/response records
application/  CommandService + QueryService (business orchestration)
domain/       Aggregate + StateTransitionPolicy + invariant guards
ports/        RepositoryPort, EventPublisherPort, ExternalGatewayPort
adapters/     JpaRepositoryAdapter, KafkaOrArtemisPublisher, HttpGatewayAdapter
config/       Typed @ConfigurationProperties, security, Micrometer metrics
```

**Example seams:** OrderController → OrderApplicationService → OrderRepository + OutboxRepository; ApprovalPolicy interface; SupplierGatewayPort → ActiveMq/Kafka/HTTP adapters. Controllers have no SQL or broker implementation code; application services depend on ports (DIP); channel/provider variants implement strategies (OCP/LSP); keep ports small (ISP). Put `@Transactional` on an injected application-service method, not a self-invoked private helper.

## Design alternatives and trade-offs

Synchronous partner validation simplifies UX but makes API tail latency depend on third parties; async acceptance scales and requires state-machine UI.

**Scale evolution:** Start with a stateless Spring Boot service and well-indexed transactional database; add read replicas and Redis after measuring misses, then asynchronous event handlers when external latency dominates, and shard only when an identified single-writer/storage limit requires it. Keep infra complexity proportional to measured requirements, not diagram size.

## Production failure drill

Inject a database restart after response timeout, a worker crash after DB commit but before broker acknowledgement, and an external API timeout after a possible remote success. For each, identify the authoritative record, deduplication key, recovery step and user-visible status. Use a fault-injection runbook; don't claim exactly-once external effects without provider support and reconciliation.

## SDE II interviewer follow-ups

1. How do you order POC and POR events during partition rebalance?
2. What prevents concurrent buyer edits from overwriting each other?
3. If read load doubles while write load stays flat, which bottleneck or consistency choice changes first?
4. What events and metrics would convince you a retry policy is harming rather than improving reliability?

## References

- [Spring declarative transactions](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative.html)
- [Apache Kafka design and delivery semantics](https://kafka.apache.org/design/)
- [PostgreSQL concurrency and MVCC](https://www.postgresql.org/docs/current/mvcc.html)
- [AWS Well-Architected reliability principles](https://docs.aws.amazon.com/wellarchitected/latest/framework/reliability.html)
