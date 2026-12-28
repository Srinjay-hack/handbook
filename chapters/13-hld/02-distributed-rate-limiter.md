# HLD 02 — Distributed API Rate Limiter

**Interview question Q265 of 278.**

[Chapter 13 overview](README.md) · [Complete handbook](../../README.md)

## Interview scope and assumptions

**Functional requirements.** Enforce token/tenant/route quotas, distinguish RPS from in-flight concurrency, return 429 Retry-After, support overrides.

**Non-functional requirements and SLOs.** <5 ms median budget for decision; fail-open/closed policy per route; 99.99% decision availability; avoid unfair tenant starvation. Unless indicated, latency goals apply to API admission/read endpoints, not eventual external processing.

**Explicit illustrative sizing — not observed traffic:** 100,000 daily active clients × 400 *writes or primary actions per client per day* = **40,000,000 actions/day**. Mean ingress = 463.0 writes/s; peak multiplier 10× gives **4629.6 peak writes/s**. Assumed per-record payload = 60 bytes → **2.24 GiB/day raw ingress**, **0.02 TB raw over 7 days** before replication, indexes, protocol overhead, compression, backups and deletion. Illustrative read-to-write ratio 1:1 → **4629.6 peak reads/s** if traffic spikes together. Recalculate all assumptions with interviewer; storage numbers for file/document cases must distinguish objects from metadata and event payloads.

## Domain-specific component architecture

```mermaid
flowchart LR
  Clients --> Gateway[Gateway replicas]
  Gateway --> Auth[Verified tenant identity]
  Auth --> Filter[Limiter filter]
  Filter --> Policy[(Versioned quota policy cache)]
  Filter --> Lua[Atomic Redis Lua token bucket]
  Lua --> Redis[(Redis slots)]
  Filter -->|Allowed| Backend[Spring APIs]
  Filter -->|Denied| Deny[429 and Retry After]
  Admin --> PolicyDB[(Policy database)]
  PolicyDB --> Policy
```

**Responsibility map.** Edge/WAF → Spring Cloud Gateway filter → Local policy cache → Redis atomic Lua bucket → Configuration DB → Metrics/alerting. The diagram is a baseline pattern; the responsibility map and decisions below define the domain-specific deployment. Not every box is necessary at the initial scale.

### Detailed end-to-end request sequence

```mermaid
sequenceDiagram
  participant C as Client
  participant G as Gateway
  participant P as Policy cache
  participant R as Redis Lua
  participant A as API
  C->>G: Authenticated request
  G->>P: Get tenant route policy
  P-->>G: Capacity and refill rate
  G->>R: Refill and consume token atomically
  alt Allowed
    R-->>G: Remaining tokens
    G->>A: Forward
    A-->>C: Result
  else Exhausted
    R-->>G: Retry delay
    G-->>C: 429 Retry After
  end
```

### API design, validation and versioning

- `POST /internal/limits/check {tenant,route,cost} → {allowed,remaining,retryAfterMs}`
- `PUT /admin/limits/{tenant}/{route} → 204`
- `GET /internal/limits/metrics → counts (authorized)`

Use tenant-scoped identity, stable `Idempotency-Key` on mutating requests, a correlation ID, API versioning, bounded payload sizes, and an explicit 400/401/403/404/409/429/5xx error contract. Return **202 Accepted** only after durable acceptance when processing is asynchronous; a 202 does not mean the downstream task completed.

### Data relationship diagram

```mermaid
erDiagram
  TENANT ||--o{ RATE_POLICY : owns
  RATE_POLICY ||--o{ BUCKET_STATE : enforces
  RATE_POLICY {
    string tenant_id PK
    string route
    int capacity
    int refill_rate
  }
  BUCKET_STATE {
    string key PK
    int tokens
    datetime last_refill
  }
```

**Interpretation:** The authoritative record and its child records have explicit relationships; enforce unique business keys with the database, not only application checks.

### Data model and indexing

- `limit_policy(tenant_id,route,capacity,refill_rate,version)`
- `bucket_state(tenant_route_key PK,tokens,last_refill_at)`

For the chosen SQL database, add indexes for `(tenant_id, created_at DESC, id)` where pagination is common, status-and-retry indexes for workers, and explicit UNIQUE constraints for business identifiers. A schema is conceptual until reviewed against selected PostgreSQL/MySQL/Oracle dialect, isolation and volume.

## Write consistency and business invariants

Redis Lua performs refill+decrement atomically per key; TTL removes idle buckets; cap time drift by trusted clock semantics.

**ACID scope:** A local `@Transactional` method protects only participating database resources; it does **not** atomically commit Kafka offsets, object-store bytes or remote APIs. Commit the authoritative state and an outbox row in the same local transaction, publish later, dedupe at consumer, and reconcile ambiguous external outcomes. In PostgreSQL, use constraints and conditional updates under the appropriate isolation level; serialization errors require retrying the whole operation.

## Load balancing, data partitioning and caching

**Load balancing / routing.** External L7 load balancer sends traffic to stateless Spring Boot replicas across at least two failure domains. Apply health and readiness checks, enforce max concurrency and timeouts; do not assume the database scales merely because API replicas scale.

**Partition / shard key.** Hash(tenantId,route) across Redis cluster slots; one hot tenant key may need hierarchical local tokens with bounded global overshoot. Use stable routing and a migration plan for re-sharding; inspect hot keys, cross-shard queries, tenant isolation and replication lag before adding shards.

**Cache behavior.** Cache versioned policies for seconds, but bucket state remains atomic at shared authority; local allowance is explicitly approximate. Track hit rate, staleness budget, negative caching and stampede protection. Cache state is never a replacement for a DB uniqueness invariant.

### Failure handling and state evolution

```mermaid
flowchart TD
  Incoming --> R{Redis reachable?}
  R -->|Yes| Tokens{Allowed?}
  Tokens -->|Yes| Admit
  Tokens -->|No| Deny429
  R -->|No| Risk{Financial write?}
  Risk -->|Yes| FailClosed[503 and alert]
  Risk -->|No| Local[Conservative local budget]
  Local --> Admit
```

**Recovery walkthrough:** Policy caching differs from atomic quota accounting. Avoid a generic DB/outbox on the request path; Redis atomically owns quota decisions.

## Availability, fault tolerance and disaster recovery

**Failure path.** Redis unavailable: financial/write endpoints fail-closed or use conservative fallback; browse endpoint may fail-open with alerts. Timeouts avoid gateway thread starvation.

Set preliminary **RTO 30 minutes and RPO 5 minutes** for regional disaster recovery *unless financial/contractual rules require tighter objectives*. These are planning assumptions, not demonstrated guarantees. For financial and audit-critical committed data, prefer a lower RPO and test the replication/failover strategy. Multi-AZ replicas, backups with restore drills, idempotent consumer replay, DLQs with redacted metadata, and bounded retries are separate protections; configure them explicitly.

**Observability:** request p50/p95/p99, saturation, error rate, cache hits, SQL latency/lock waits, DB pool acquisition, broker lag, failed retries, DLQ depth, consumer rebalance and business invariant violations. SLO burn-rate alerts should map to customer impact.

## Security and privacy

Authenticate before tenant key extraction; prevent spoofed forwarded headers; admin RBAC; throttle abuse even when auth server down. Validate OAuth2/JWT issuer, audience, expiry and scopes; also check resource ownership/tenant authorization at service and query level. Prefer mTLS for internal or regulated integrations, KMS-managed secrets, audit trails and deliberate data retention.

## SOLID-aligned Java / Spring Boot boundaries

```text
api/          DistributedAPIRateLimiterController + request/response records
application/  CommandService + QueryService (business orchestration)
domain/       Aggregate + StateTransitionPolicy + invariant guards
ports/        RepositoryPort, EventPublisherPort, ExternalGatewayPort
adapters/     JpaRepositoryAdapter, KafkaOrArtemisPublisher, HttpGatewayAdapter
config/       Typed @ConfigurationProperties, security, Micrometer metrics
```

**Example seams:** RateLimitFilter → RateLimitPolicyPort + BucketStorePort; RedisTokenBucketAdapter owns Lua; MetricsAdapter records denies. Controllers have no SQL or broker implementation code; application services depend on ports (DIP); channel/provider variants implement strategies (OCP/LSP); keep ports small (ISP). Put `@Transactional` on an injected application-service method, not a self-invoked private helper.

## Design alternatives and trade-offs

Fixed windows permit 2× boundary bursts; sliding logs consume memory; token bucket permits configured bursts. Strong global quota costs a network hop.

**Scale evolution:** Start with a stateless Spring Boot service and well-indexed transactional database; add read replicas and Redis after measuring misses, then asynchronous event handlers when external latency dominates, and shard only when an identified single-writer/storage limit requires it. Keep infra complexity proportional to measured requirements, not diagram size.

## Production failure drill

Inject a database restart after response timeout, a worker crash after DB commit but before broker acknowledgement, and an external API timeout after a possible remote success. For each, identify the authoritative record, deduplication key, recovery step and user-visible status. Use a fault-injection runbook; don't claim exactly-once external effects without provider support and reconciliation.

## SDE II interviewer follow-ups

1. How much over-admission occurs with 10 pods using local buckets?
2. How do you limit both 100 RPS and 20 simultaneous DB transactions?
3. If read load doubles while write load stays flat, which bottleneck or consistency choice changes first?
4. What events and metrics would convince you a retry policy is harming rather than improving reliability?

## References

- [Spring declarative transactions](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative.html)
- [Apache Kafka design and delivery semantics](https://kafka.apache.org/design/)
- [PostgreSQL concurrency and MVCC](https://www.postgresql.org/docs/current/mvcc.html)
- [AWS Well-Architected reliability principles](https://docs.aws.amazon.com/wellarchitected/latest/framework/reliability.html)
