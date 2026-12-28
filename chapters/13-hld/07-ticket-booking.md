# HLD 07 — High-Concurrency Ticket Booking

**Interview question Q270 of 278.**

[Chapter 13 overview](README.md) · [Complete handbook](../../README.md)

## Interview scope and assumptions

**Functional requirements.** Browse events, choose seats, hold with TTL, checkout, confirm, cancel/refund, prevent double booking.

**Non-functional requirements and SLOs.** Seat availability read p95 <100 ms; exactly one confirmed owner per show/seat; sellout bursts handled with admission control. Unless indicated, latency goals apply to API admission/read endpoints, not eventual external processing.

**Explicit illustrative sizing — not observed traffic:** 800,000 daily active clients × 20 *writes or primary actions per client per day* = **16,000,000 actions/day**. Mean ingress = 185.2 writes/s; peak multiplier 30× gives **5555.6 peak writes/s**. Assumed per-record payload = 240 bytes → **3.58 GiB/day raw ingress**, **2.80 TB raw over 730 days** before replication, indexes, protocol overhead, compression, backups and deletion. Illustrative read-to-write ratio 100:1 → **555555.6 peak reads/s** if traffic spikes together. Recalculate all assumptions with interviewer; storage numbers for file/document cases must distinguish objects from metadata and event payloads.

## Domain-specific component architecture

```mermaid
flowchart LR
  Fans --> Waiting[Waiting room and bot protection]
  Waiting --> API[Seat hold API]
  API --> DB[(Authoritative seat inventory)]
  API --> Holds[(Hold + expiry records)]
  DB --> Projection[Availability event]
  Projection --> Redis[(Redis seat map projection)]
  Fans --> Redis
  API --> Payment[Payment orchestration]
  Payment --> PSP[Provider]
  Payment --> Booking[(Confirmed bookings)]
  Expiry[Hold expiry workers] --> DB
```

**Responsibility map.** CDN cached show pages → Queue-it admission / gateway → Booking service → Seat inventory SQL primary → Redis availability read projection → Payment adapter → Kafka expiry/reconciliation jobs. The diagram is a baseline pattern; the responsibility map and decisions below define the domain-specific deployment. Not every box is necessary at the initial scale.

### Detailed end-to-end request sequence

```mermaid
sequenceDiagram
  participant A as Buyer A
  participant B as Buyer B
  participant H as Hold service
  participant D as Seat DB
  participant P as Payment service
  A->>H: Hold show1 seatA1
  B->>H: Hold show1 seatA1
  H->>D: Conditional update FREE -> HELD
  D-->>H: 1 row updated for A
  H-->>A: Hold token and expiry
  H->>D: Competing update for B
  D-->>H: 0 rows updated
  H-->>B: 409 seat unavailable
  A->>P: Pay with hold token
  P->>D: Confirm unexpired hold and booking
  D-->>A: Confirmed booking
```

### API design, validation and versioning

- `GET /v1/shows/{id}/seats → snapshot+version`
- `POST /v1/holds {showId,seatIds,idempotencyKey} → 201 {holdId,expiresAt}`
- `POST /v1/holds/{id}/confirm {paymentRef} → 202`
- `GET /v1/bookings/{id} → state`

Use tenant-scoped identity, stable `Idempotency-Key` on mutating requests, a correlation ID, API versioning, bounded payload sizes, and an explicit 400/401/403/404/409/429/5xx error contract. Return **202 Accepted** only after durable acceptance when processing is asynchronous; a 202 does not mean the downstream task completed.

### Data relationship diagram

```mermaid
erDiagram
  SHOW ||--|{ SEAT : contains
  SHOW ||--o{ HOLD : admits
  HOLD ||--o| BOOKING : confirms
  SEAT ||--o{ HOLD_SEAT : references
  HOLD ||--|{ HOLD_SEAT : reserves
  SHOW {
    string show_id PK
  }
  HOLD {
    string hold_id PK
    datetime expires_at
    string state
  }
  BOOKING {
    string booking_id PK
    string hold_id FK
    string payment_reference
  }
```

**Interpretation:** The authoritative records and their relationships are shown separately from the component architecture; define uniqueness and retention on the chosen storage engine.

### Data model and indexing

- `seat(show_id,seat_id,status,hold_id,hold_expires_at,version,PK(show_id,seat_id))`
- `hold(id PK,show_id,user_id,status,expires_at)`
- `booking(id PK,hold_id UNIQUE,payment_reference UNIQUE,state)`

For the chosen SQL database, add indexes for `(tenant_id, created_at DESC, id)` where pagination is common, status-and-retry indexes for workers, and explicit UNIQUE constraints for business identifiers. A schema is conceptual until reviewed against selected PostgreSQL/MySQL/Oracle dialect, isolation and volume.

## Write consistency and business invariants

Conditional UPDATE locks free/expired seat rows in one transaction; confirm uses hold ID+expiry and payment idempotency, with exact unique DB booking invariant.

**ACID scope:** A local `@Transactional` method protects only participating database resources; it does **not** atomically commit Kafka offsets, object-store bytes or remote APIs. Commit the authoritative state and an outbox row in the same local transaction, publish later, dedupe at consumer, and reconcile ambiguous external outcomes. In PostgreSQL, use constraints and conditional updates under the appropriate isolation level; serialization errors require retrying the whole operation.

## Load balancing, data partitioning and caching

**Load balancing / routing.** External L7 load balancer sends traffic to stateless Spring Boot replicas across at least two failure domains. Apply health and readiness checks, enforce max concurrency and timeouts; do not assume the database scales merely because API replicas scale.

**Partition / shard key.** Assign showId to logical partition/leader for highly contested onsales; hot-show isolation rather than naive tenant hashing. Use stable routing and a migration plan for re-sharding; inspect hot keys, cross-shard queries, tenant isolation and replication lag before adding shards.

**Cache behavior.** Read availability from versioned Redis projection, but actual hold success must be checked against DB authoritative seat row. Track hit rate, staleness budget, negative caching and stampede protection. Cache state is never a replacement for a DB uniqueness invariant.

### Failure and recovery diagram

```mermaid
stateDiagram-v2
  [*] --> AVAILABLE
  AVAILABLE --> HELD: atomic claim
  HELD --> CONFIRMED: payment and valid hold
  HELD --> EXPIRED: TTL reached
  EXPIRED --> AVAILABLE: release
  CONFIRMED --> CANCELLED: cancellation
  CANCELLED --> AVAILABLE: release per policy
  HELD --> RELEASED: explicit cancel
  RELEASED --> AVAILABLE: return seat
```

**Recovery walkthrough:** Availability caches are advisory; the conditional DB update decides who gets a seat. Late payment confirmation after a hold expires requires explicit refund or reallocation policy.

## Availability, fault tolerance and disaster recovery

**Failure path.** Payment succeeds after hold expiry → automatic refund or compensating allocation governed by policy; checkout replay uses idempotency key.

Set preliminary **RTO 30 minutes and RPO 5 minutes** for regional disaster recovery *unless financial/contractual rules require tighter objectives*. These are planning assumptions, not demonstrated guarantees. For financial and audit-critical committed data, prefer a lower RPO and test the replication/failover strategy. Multi-AZ replicas, backups with restore drills, idempotent consumer replay, DLQs with redacted metadata, and bounded retries are separate protections; configure them explicitly.

**Observability:** request p50/p95/p99, saturation, error rate, cache hits, SQL latency/lock waits, DB pool acquisition, broker lag, failed retries, DLQ depth, consumer rebalance and business invariant violations. SLO burn-rate alerts should map to customer impact.

## Security and privacy

Bot protection, per-user/IP rate limiting, identity at hold creation, tamper-proof price quote, fraud signals. Validate OAuth2/JWT issuer, audience, expiry and scopes; also check resource ownership/tenant authorization at service and query level. Prefer mTLS for internal or regulated integrations, KMS-managed secrets, audit trails and deliberate data retention.

## SOLID-aligned Java / Spring Boot boundaries

```text
api/          High-ConcurrencyTicketBookingController + request/response records
application/  CommandService + QueryService (business orchestration)
domain/       Aggregate + StateTransitionPolicy + invariant guards
ports/        RepositoryPort, EventPublisherPort, ExternalGatewayPort
adapters/     JpaRepositoryAdapter, KafkaOrArtemisPublisher, HttpGatewayAdapter
config/       Typed @ConfigurationProperties, security, Micrometer metrics
```

**Example seams:** SeatHoldService → SeatRepository conditional update, HoldClock, BookingPolicy; PaymentGatewayPort and RefundSaga separately. Controllers have no SQL or broker implementation code; application services depend on ports (DIP); channel/provider variants implement strategies (OCP/LSP); keep ports small (ISP). Put `@Transactional` on an injected application-service method, not a self-invoked private helper.

## Design alternatives and trade-offs

Queueing hot events limits DB contention at cost of waiting room latency; distributed locks alone are weaker than DB constraints on seat ownership.

**Scale evolution:** Start with a stateless Spring Boot service and well-indexed transactional database; add read replicas and Redis after measuring misses, then asynchronous event handlers when external latency dominates, and shard only when an identified single-writer/storage limit requires it. Keep infra complexity proportional to measured requirements, not diagram size.

## Production failure drill

Inject a database restart after response timeout, a worker crash after DB commit but before broker acknowledgement, and an external API timeout after a possible remote success. For each, identify the authoritative record, deduplication key, recovery step and user-visible status. Use a fault-injection runbook; don't claim exactly-once external effects without provider support and reconciliation.

## SDE II interviewer follow-ups

1. Can two buyers both see a free seat and still remain correct?
2. How would you handle 100× demand for a 20,000-seat release?
3. If read load doubles while write load stays flat, which bottleneck or consistency choice changes first?
4. What events and metrics would convince you a retry policy is harming rather than improving reliability?

## References

- [Spring declarative transactions](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative.html)
- [Apache Kafka design and delivery semantics](https://kafka.apache.org/design/)
- [PostgreSQL concurrency and MVCC](https://www.postgresql.org/docs/current/mvcc.html)
- [AWS Well-Architected reliability principles](https://docs.aws.amazon.com/wellarchitected/latest/framework/reliability.html)
