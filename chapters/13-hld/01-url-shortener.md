# HLD 01 — URL Shortener

**Interview question Q264 of 278.**

[Chapter 13 overview](README.md) · [Complete handbook](../../README.md)

## Interview scope and assumptions

**Functional requirements.** Create short link with optional custom alias/expiry, resolve with 301/302, disable malicious URLs, collect click events asynchronously.

**Non-functional requirements and SLOs.** p99 redirect below 80 ms at edge; 99.95% read availability; durable aliases; eventual analytics; multi-AZ. Unless indicated, latency goals apply to API admission/read endpoints, not eventual external processing.

**Explicit illustrative sizing — not observed traffic:** 2,000,000 daily active clients × 5 *writes or primary actions per client per day* = **10,000,000 actions/day**. Mean ingress = 115.7 writes/s; peak multiplier 8× gives **925.9 peak writes/s**. Assumed per-record payload = 180 bytes → **1.68 GiB/day raw ingress**, **6.57 TB raw over 3650 days** before replication, indexes, protocol overhead, compression, backups and deletion. Illustrative read-to-write ratio 20:1 → **18518.5 peak reads/s** if traffic spikes together. Recalculate all assumptions with interviewer; storage numbers for file/document cases must distinguish objects from metadata and event payloads.

## Domain-specific component architecture

```mermaid
flowchart LR
  Creator[Link creator] --> Create[Create link API]
  Create --> Gen[Base62 code generator]
  Gen --> DB[(Unique code index)]
  Visitor[Redirect visitor] --> CDN[Edge]
  CDN --> Resolve[Redirect service]
  Resolve --> Cache[(Redis code cache)]
  Cache -. miss .-> DB
  Resolve --> Click[Click event]
  Click --> Kafka[(Kafka)]
  Kafka --> Analytics[Analytics workers]
```

**Responsibility map.** Edge CDN / WAF → Redirect Spring Boot service → Redis read cache → Primary SQL or key-value DB → Kafka click stream → Analytics warehouse. The diagram is a baseline pattern; the responsibility map and decisions below define the domain-specific deployment. Not every box is necessary at the initial scale.

### Detailed end-to-end request sequence

```mermaid
sequenceDiagram
  participant V as Visitor
  participant R as Resolver
  participant C as Redis
  participant D as Link DB
  participant K as Click topic
  V->>R: GET /aB7
  R->>C: Read URL and status
  alt Cache hit
    C-->>R: Active URL
  else Cache miss
    R->>D: Read current link
    D-->>R: URL expiry status
    R->>C: Cache until expiry
  end
  alt Active
    R-->>V: 302 Location
    R-->>K: Async click event
  else Disabled or expired
    R-->>V: 404 or 410
  end
```

### API design, validation and versioning

- `POST /v1/links {destination,alias?,ttlSeconds?} → 201 {code,url}`
- `GET /{code} → 302 Location or 404/410`
- `DELETE /v1/links/{code} → 204 (owner only)`

Use tenant-scoped identity, stable `Idempotency-Key` on mutating requests, a correlation ID, API versioning, bounded payload sizes, and an explicit 400/401/403/404/409/429/5xx error contract. Return **202 Accepted** only after durable acceptance when processing is asynchronous; a 202 does not mean the downstream task completed.

### Data relationship diagram

```mermaid
erDiagram
  ACCOUNT ||--o{ SHORT_LINK : owns
  SHORT_LINK ||--o{ CLICK_EVENT : receives
  SHORT_LINK {
    string code PK
    string destination_url
    string status
    datetime expires_at
  }
  CLICK_EVENT {
    string event_id PK
    string code FK
  }
```

**Interpretation:** The authoritative record and its child records have explicit relationships; enforce unique business keys with the database, not only application checks.

### Data model and indexing

- `links(code PK,destination_url,owner_id,created_at,expires_at,status,version)`
- `click_events(event_id PK,code,occurred_at,ip_hash,device)`

For the chosen SQL database, add indexes for `(tenant_id, created_at DESC, id)` where pagination is common, status-and-retry indexes for workers, and explicit UNIQUE constraints for business identifiers. A schema is conceptual until reviewed against selected PostgreSQL/MySQL/Oracle dialect, isolation and volume.

## Write consistency and business invariants

URL creation reserves a unique code/alias with DB uniqueness; a collision retries generation; optional namespace per tenant.

**ACID scope:** A local `@Transactional` method protects only participating database resources; it does **not** atomically commit Kafka offsets, object-store bytes or remote APIs. Commit the authoritative state and an outbox row in the same local transaction, publish later, dedupe at consumer, and reconcile ambiguous external outcomes. In PostgreSQL, use constraints and conditional updates under the appropriate isolation level; serialization errors require retrying the whole operation.

## Load balancing, data partitioning and caching

**Load balancing / routing.** External L7 load balancer sends traffic to stateless Spring Boot replicas across at least two failure domains. Apply health and readiness checks, enforce max concurrency and timeouts; do not assume the database scales merely because API replicas scale.

**Partition / shard key.** Shard the link keyspace by stable hash(code) with virtual shards, not by sequential creation timestamp. Use stable routing and a migration plan for re-sharding; inspect hot keys, cross-shard queries, tenant isolation and replication lag before adding shards.

**Cache behavior.** CDN/Redis cache hot code→URL with bounded TTL <= expiry. Tombstone/invalidation needed after disablement; bypass cache for abuse enforcement. Track hit rate, staleness budget, negative caching and stampede protection. Cache state is never a replacement for a DB uniqueness invariant.

### Failure handling and state evolution

```mermaid
flowchart TD
  Request[Redirect] --> Cache{Redis reachable?}
  Cache -->|Yes| Valid{Active and unexpired?}
  Cache -->|No| Fallback[DB fallback with load cap]
  Fallback --> Valid
  Valid -->|Yes| Redirect[302]
  Valid -->|No| Gone[404 or 410]
  Fallback -->|DB failure| Shed[503 and alert]
  Disable[Safety takedown] --> Invalidate[Persist disabled then purge caches]
```

**Recovery walkthrough:** Redirect lookup and link creation take different routes; click collection must never block redirects. Disabling unsafe links requires edge/cache invalidation.

## Availability, fault tolerance and disaster recovery

**Failure path.** Cache down → DB fallback with shed load; shard down → failover replicas; publish analytics asynchronously via outbox or best-effort according to loss budget.

Set preliminary **RTO 30 minutes and RPO 5 minutes** for regional disaster recovery *unless financial/contractual rules require tighter objectives*. These are planning assumptions, not demonstrated guarantees. For financial and audit-critical committed data, prefer a lower RPO and test the replication/failover strategy. Multi-AZ replicas, backups with restore drills, idempotent consumer replay, DLQs with redacted metadata, and bounded retries are separate protections; configure them explicitly.

**Observability:** request p50/p95/p99, saturation, error rate, cache hits, SQL latency/lock waits, DB pool acquisition, broker lag, failed retries, DLQ depth, consumer rebalance and business invariant violations. SLO burn-rate alerts should map to customer impact.

## Security and privacy

WAF/rate limits; authenticated create/delete; phishing/malware scanning and takedown; reject unsafe URL schemes and open-redirect abuse. Validate OAuth2/JWT issuer, audience, expiry and scopes; also check resource ownership/tenant authorization at service and query level. Prefer mTLS for internal or regulated integrations, KMS-managed secrets, audit trails and deliberate data retention.

## SOLID-aligned Java / Spring Boot boundaries

```text
api/          URLShortenerController + request/response records
application/  CommandService + QueryService (business orchestration)
domain/       Aggregate + StateTransitionPolicy + invariant guards
ports/        RepositoryPort, EventPublisherPort, ExternalGatewayPort
adapters/     JpaRepositoryAdapter, KafkaOrArtemisPublisher, HttpGatewayAdapter
config/       Typed @ConfigurationProperties, security, Micrometer metrics
```

**Example seams:** LinkCommandService → CodeGenerator + LinkRepository; RedirectQueryService → LinkCache + LinkRepository; ClickPublisher → EventPort. Controllers have no SQL or broker implementation code; application services depend on ports (DIP); channel/provider variants implement strategies (OCP/LSP); keep ports small (ISP). Put `@Transactional` on an injected application-service method, not a self-invoked private helper.

## Design alternatives and trade-offs

Random Base62 IDs reduce predictability but require collision handling; sequential IDs simplify uniqueness but leak volume. 301 is cache-sticky, so prefer 302 while edits are allowed.

**Scale evolution:** Start with a stateless Spring Boot service and well-indexed transactional database; add read replicas and Redis after measuring misses, then asynchronous event handlers when external latency dominates, and shard only when an identified single-writer/storage limit requires it. Keep infra complexity proportional to measured requirements, not diagram size.

## Production failure drill

Inject a database restart after response timeout, a worker crash after DB commit but before broker acknowledgement, and an external API timeout after a possible remote success. For each, identify the authoritative record, deduplication key, recovery step and user-visible status. Use a fault-injection runbook; don't claim exactly-once external effects without provider support and reconciliation.

## SDE II interviewer follow-ups

1. How would you avoid hot-shard overload from one viral short code?
2. What must happen to cached redirects immediately after a safety takedown?
3. If read load doubles while write load stays flat, which bottleneck or consistency choice changes first?
4. What events and metrics would convince you a retry policy is harming rather than improving reliability?

## References

- [Spring declarative transactions](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative.html)
- [Apache Kafka design and delivery semantics](https://kafka.apache.org/design/)
- [PostgreSQL concurrency and MVCC](https://www.postgresql.org/docs/current/mvcc.html)
- [AWS Well-Architected reliability principles](https://docs.aws.amazon.com/wellarchitected/latest/framework/reliability.html)
