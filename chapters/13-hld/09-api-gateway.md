# HLD 09 — API Gateway and Authentication Edge

**Interview question Q272 of 278.**

[Chapter 13 overview](README.md) · [Complete handbook](../../README.md)

## Functional and non-functional requirements

**Functional.** Route versioned HTTP APIs; validate OAuth2 tokens; authorize route scopes; apply rate limits, retries, request IDs and circuit breaking.

**SLOs / nonfunctional requirements.** Gateway overhead <15ms p99 excluding upstream; 99.99% edge availability; no accidental privilege escalation. Confirm read/write mix, tolerance for stale reads, tenant isolation and cross-region scope with the interviewer.

### Back-of-envelope capacity plan (explicit assumptions)

Assume 2,500,000 daily active clients × 80 primary operations/day → **200,000,000 operations/day** or **2314.8 average ops/s**. Model 12× peak → **27777.8 peak writes/operations per second**. Assume payload 900 bytes → **167.64 GiB/day ingress**, **5.40 TB raw for 30-day retention**. If reads outnumber writes by 1:1, provision to model **27777.8 peak reads/s**. These are interview examples, not measured facts. Raw calculations exclude compression, indexes, replication, backups, binary blobs and tiering; revise if logs/objects have different sizes.

## Domain-specific component architecture

```mermaid
flowchart LR
  Users --> DNS[Global DNS] --> WAF[WAF and TLS] --> Gateway[Gateway replicas]
  Gateway --> JWT[Trusted JWT and JWKS verifier]
  JWT --> Policy[Route scopes and limits]
  Policy --> Discovery[Service discovery]
  Discovery --> Orders[Order service]
  Discovery --> Invoice[Invoice service]
  Discovery --> Profile[Profile service]
  IdP[Identity issuer] --> JWKS[(JWKS cache)] --> JWT
  PolicyDB[(Versioned route policy)] --> Policy
```

**Design walkthrough.** Gateway authentication is separate from domain authorization. Do not trust an arbitrary JWKS URL from the token header; use the configured issuer.

### Detailed end-to-end request sequence

```mermaid
sequenceDiagram
  participant C as Client
  participant G as Gateway
  participant J as JWKS cache
  participant Q as Quota
  participant S as Invoice API
  C->>G: POST invoice with JWT
  G->>J: Validate signature issuer audience expiry
  alt Invalid token
    G-->>C: 401
  else Valid token
    G->>Q: Check tenant and route quota
    alt Quota denied
      G-->>C: 429 Retry After
    else Quota allowed
      G->>S: Forward scoped token and trace ID
      S->>S: Authorize invoice tenant
      S-->>C: 202 or 403
    end
  end
```

### Data relationship diagram

```mermaid
erDiagram
  SERVICE ||--o{ ROUTE_POLICY : exposes
  TENANT ||--o{ TENANT_QUOTA : owns
  ROUTE_POLICY ||--o{ ACCESS_AUDIT : records
  ROUTE_POLICY {
    string route_id PK
    string required_scope
    int version
  }
  TENANT_QUOTA {
    string tenant_id PK
    int rate_limit
  }
```

**Interpretation:** Model data ownership, keys and version fields before optimizing caches and traffic distribution.

## APIs and contracts

- `GET /health/live → 200 (restricted operation)`
- `POST /auth/token → handled by IdP not gateway`
- `ANY /api/v1/{resource} → upstream service according to route/version`

APIs are illustrative contracts, not a deployed OpenAPI spec. Validate payload size, typed errors and versioning; use rate limits and stable request IDs. Avoid a 200 'completed' response when only async admission has succeeded. Bound pagination with cursors and immutable ordering keys.

## Data model, query patterns and indexing

- `route_policy(route_id PK,upstream,allowed_methods,scope,version)`
- `tenant_quota(tenant_id,route_id,rate,burst)`
- `audit_event(id PK,principal,route,decision,time)`

Choose composite indexes matching tenant/partition key and query order, unique keys for business invariants, and retention partitions/TTL for historic data. Derive shard counts from per-shard memory, throughput and hot-key skew, not simply `hash(key)%N` with fixed N.

## Consistency and ACID boundaries

Gateway config updates are versioned and published as signed snapshot; per-request auth checks validate token claims and resource-server audience.

A local Spring `@Transactional` covers a participating database transaction, **not** a remote HTTP call, Redis write, Kafka offset commit or file upload. For DB-to-broker dual writes, store an outbox record atomically and use deduplication at sinks. For truly distributed invariants, state the consensus/quorum/lease or single-writer authority; be explicit about stale read budgets.

## Load balancing, caching and sharding

**Load balancing.** Multi-AZ L7 routing to healthy stateless replicas with timeouts, bounded queues, readiness and safe retry behavior. Distinguish edge, application workers, backend store and broker replication capacities.

**Partitioning / hotspots.** Route by tenant/shard metadata only after verifying identity; pool edges per region, maintain sticky routing only if backend is stateful by design.

**Caching.** Cache JWKS against trusted issuer with bounded refresh and key-rotation overlap; cache route policies by version. Never cache authorization decisions without tenant/resource scope.

### Failure and recovery diagram

```mermaid
flowchart TD
  Request --> Valid{JWT verified?}
  Valid -->|No| Unauthorized[401]
  Valid -->|Yes| Scope{Scope allowed?}
  Scope -->|No| Forbidden[403]
  Scope -->|Yes| Quota{Tokens left?}
  Quota -->|No| TooMany[429]
  Quota -->|Yes| Healthy{Healthy upstream?}
  Healthy -->|No| Unavailable[503]
  Healthy -->|Yes| Domain[Forward; downstream checks resource ACL]
```

**Recovery walkthrough:** Gateway authentication is separate from domain authorization. Do not trust an arbitrary JWKS URL from the token header; use the configured issuer.

## Availability, disaster recovery and fault tolerance

**Failure behavior.** IdP offline: already-valid JWTs can verify locally until expiry; JWKS refresh issues require bounded grace under security policy; unhealthy upstream yields 503 without infinite retries.

Propose and test example **RTO ≤ 30 minutes, RPO ≤ 5 minutes** for regional failures *unless* the business requires stronger durability (e.g., acknowledged broker/financial data). These are assumptions and must be validated with failover drills and restore tests; a multi-AZ deployment does not automatically meet every RPO. Track lag, DLQ, retries, timeouts, incident budgets, replication and backlog growth.

## Security and privacy

JWT issuer/audience/expiry/alg allowlists, mTLS inside network, sensitive header removal, request smuggling protection, IP allowlists for admin. Authenticate service identity (OAuth2/JWT or mTLS) and authorize resource ownership; use KMS-backed secrets, deny-by-default policies, PII redaction, tenant-specific logging and least-privilege IAM. Include abuse/load shedding, retention/deletion, and audit of admin actions.

## SOLID-aligned Spring Boot layering

```text
api/           RestController + validated request/response DTOs
application/   CommandService + QueryService (orchestration)
domain/        Aggregate, invariants, state machine, policies
ports/         RepositoryPort, EventPort, ProviderPort (small interfaces)
adapters/      Jdbc/JpaRepositoryAdapter, RedisAdapter, KafkaOrJmsAdapter
config/        SecurityFilterChain, typed settings, Micrometer, health
```

GatewayFilter → AuthenticationPort + RoutePolicyPort + RateLimitPort; downstream service remains responsible for resource-level authorization. **SRP:** no controller with SQL/Redis/broker logic. **DIP:** application service depends on ports rather than provider implementations. **OCP/LSP:** interchangeable adapters honor same error/idempotency guarantees. **ISP:** dedicated small capability interfaces. Add contract and fault-injection tests for each adapter.

## Scaling decisions and architecture trade-offs

Central gateway simplifies policy but becomes shared failure domain and hop; keep domain-specific authorization in each service.

**Evolution:** start with simplest durable single-region authority; add read models/caches for measured hot reads; queue slow asynchronous steps; use replicas and sharding when demonstrated limits demand them. Scale broker partitions with ordering/hot-key implications, and keep durable storage restoration tested.

## Failure-injection exercise

Simulate a database commit before broker ACK, late provider success after timeout, a failed cache node, one AZ outage, and a retry storm. Record which operation may duplicate, which keys enforce correctness, what is lost or delayed, and how recovery proceeds. Observe p99, pool waits, lag, replica health and domain invariant failures.

## SDE II interviewer follow-ups

1. What happens if two scopes conflict across service and gateway policies?
2. How do you migrate API versions without breaking mobile clients?
3. What breaks first at 10× peak load, and what measurement justifies a partitioning change?
4. Which data require strong consistency and which can be eventually consistent?

## Official references

- [Kafka design and delivery semantics](https://kafka.apache.org/design/)
- [PostgreSQL concurrency and MVCC](https://www.postgresql.org/docs/current/mvcc.html)
- [Spring transactions and proxy boundaries](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative.html)
- [AWS Well-Architected reliability](https://docs.aws.amazon.com/wellarchitected/latest/framework/reliability.html)
