# HLD 12 — Centralized Logging and Observability Pipeline

**Interview question Q275 of 278.**

[Chapter 13 overview](README.md) · [Complete handbook](../../README.md)

## Functional and non-functional requirements

**Functional.** Collect structured logs/metrics/traces, index searchable fields, query by traceId/time, enforce retention and alerts.

**SLOs / nonfunctional requirements.** Ingestion loss budget explicit per severity; p95 searchable within 30 s; query isolation; 99.9% ingest acceptance. Confirm read/write mix, tolerance for stale reads, tenant isolation and cross-region scope with the interviewer.

### Back-of-envelope capacity plan (explicit assumptions)

Assume 150,000 daily active clients × 10000 primary operations/day → **1,500,000,000 operations/day** or **17361.1 average ops/s**. Model 20× peak → **347222.2 peak writes/operations per second**. Assume payload 700 bytes → **977.89 GiB/day ingress**, **31.50 TB raw for 30-day retention**. If reads outnumber writes by 0.05:1, provision to model **17361.1 peak reads/s**. These are interview examples, not measured facts. Raw calculations exclude compression, indexes, replication, backups, binary blobs and tiering; revise if logs/objects have different sizes.

## Domain-specific component architecture

```mermaid
flowchart LR
  Apps[Spring Boot and other services] --> Agent[OpenTelemetry agents]
  Agent --> Collect[Regional collectors]
  Collect --> Ingest[Ingest gateway with quotas]
  Ingest --> Kafka[(Buffered log partitions)]
  Kafka --> Redact[PII redaction and parsing]
  Redact --> Hot[(Search index hot tier)]
  Redact --> Cold[(Object storage cold archive)]
  Users[Oncall engineers] --> Query[Query API]
  Query --> Hot
  Query --> Cold
  Hot --> Alerts[Alert evaluation]
  Alerts --> Pager[Incident management]
```

**Design walkthrough.** Log ingestion and log querying have different availability requirements. Search outages should not stop the application, while redaction must happen before data becomes broadly queryable.

### Detailed end-to-end request sequence

```mermaid
sequenceDiagram
  participant A as App agent
  participant I as Ingest service
  participant K as Kafka log buffer
  participant R as Redaction workers
  participant S as Search index
  participant Q as On-call query UI
  A->>I: Batch JSON logs with trace IDs
  I->>I: Tenant quotas and schema validation
  I->>K: Persist batch before success ACK
  I-->>A: 202 batch accepted
  K->>R: Consume partition
  R->>R: Redact secrets and normalize fields
  R->>S: Index searchable fields by time
  Q->>S: Search traceId and time range
  S-->>Q: Paginated correlated events
```

### Data relationship diagram

```mermaid
erDiagram
  TENANT ||--o{ LOG_EVENT : produces
  LOG_EVENT }o--|| INDEX_SEGMENT : indexed_in
  TENANT ||--o{ RETENTION_POLICY : defines
  LOG_EVENT {
    string event_id PK
    string trace_id
    datetime timestamp
    string object_uri
  }
  INDEX_SEGMENT {
    string segment_id PK
    string service
    datetime bucket_start
  }
  RETENTION_POLICY {
    string tenant_id FK
    int retention_days
  }
```

**Interpretation:** These are the actual domain records, ownership relationships and consistency keys; compare them with the schema below.

## APIs and contracts

- `POST /v1/ingest/logs {batch} → 202`
- `GET /v1/logs?service&from&to&traceId&cursor → results`
- `POST /v1/alerts {rule,threshold,window} → 201`

APIs are illustrative contracts, not a deployed OpenAPI spec. Validate payload size, typed errors and versioning; use rate limits and stable request IDs. Avoid a 200 'completed' response when only async admission has succeeded. Bound pagination with cursors and immutable ordering keys.

## Data model, query patterns and indexing

- `log_event(event_id,service,tenant,trace_id,time,severity,body_ref)`
- `index_segment(tenant,time_bucket,service,object_uri)`
- `retention_policy(tenant,tier,days)`

Choose composite indexes matching tenant/partition key and query order, unique keys for business invariants, and retention partitions/TTL for historic data. Derive shard counts from per-shard memory, throughput and hot-key skew, not simply `hash(key)%N` with fixed N.

## Consistency and ACID boundaries

At-least-once ingestion with event IDs; redact before storing; separate metrics/traces pipelines as warranted; do not guarantee zero loss without durable source agents.

A local Spring `@Transactional` covers a participating database transaction, **not** a remote HTTP call, Redis write, Kafka offset commit or file upload. For DB-to-broker dual writes, store an outbox record atomically and use deduplication at sinks. For truly distributed invariants, state the consensus/quorum/lease or single-writer authority; be explicit about stale read budgets.

## Load balancing, caching and sharding

**Load balancing.** Multi-AZ L7 routing to healthy stateless replicas with timeouts, bounded queues, readiness and safe retry behavior. Distinguish edge, application workers, backend store and broker replication capacities.

**Partitioning / hotspots.** Partition by tenant+time/service in storage and tenant/topic in broker; query fanout bounded by time range and tenant.

**Caching.** Cache dashboard aggregates and query plans; sensitive raw logs should have restricted short cache TTL.

### Failure handling and state evolution

```mermaid
flowchart TD
  Ingest[Ingestion incoming] --> Buffer{Kafka has capacity?}
  Buffer -->|Yes| Store[Durable buffer]
  Buffer -->|No| Priority{Critical severity?}
  Priority -->|Yes| Spill[Durable local spool or backpressure]
  Priority -->|No| Sample[Drop DEBUG with metered counter]
  Store --> Index{Search backend healthy?}
  Index -->|Yes| IndexNow[Index and ACK offset]
  Index -->|No| Retain[Pause index consumers within retention]
  Retain --> Index
  Spill --> Buffer
```

**Recovery walkthrough:** Log ingestion and log querying have different availability requirements. Search outages should not stop the application, while redaction must happen before data becomes broadly queryable.

## Availability, disaster recovery and fault tolerance

**Failure behavior.** Search cluster outage should not take apps down; broker buffers within retention, backpressure/sampling after quotas, drop noisy DEBUG before ERROR by policy.

Propose and test example **RTO ≤ 30 minutes, RPO ≤ 5 minutes** for regional failures *unless* the business requires stronger durability (e.g., acknowledged broker/financial data). These are assumptions and must be validated with failover drills and restore tests; a multi-AZ deployment does not automatically meet every RPO. Track lag, DLQ, retries, timeouts, incident budgets, replication and backlog growth.

## Security and privacy

Tenant RBAC, field-level redaction, encrypt log payload, retention deletion, immutable security audit channel; never ingest bearer tokens. Authenticate service identity (OAuth2/JWT or mTLS) and authorize resource ownership; use KMS-backed secrets, deny-by-default policies, PII redaction, tenant-specific logging and least-privilege IAM. Include abuse/load shedding, retention/deletion, and audit of admin actions.

## SOLID-aligned Spring Boot layering

```text
api/           RestController + validated request/response DTOs
application/   CommandService + QueryService (orchestration)
domain/        Aggregate, invariants, state machine, policies
ports/         RepositoryPort, EventPort, ProviderPort (small interfaces)
adapters/      Jdbc/JpaRepositoryAdapter, RedisAdapter, KafkaOrJmsAdapter
config/        SecurityFilterChain, typed settings, Micrometer, health
```

TelemetryIngestPort → RedactionPipeline + EventBufferPort; SearchQueryService → IndexQueryPort; AlertPolicy interface. **SRP:** no controller with SQL/Redis/broker logic. **DIP:** application service depends on ports rather than provider implementations. **OCP/LSP:** interchangeable adapters honor same error/idempotency guarantees. **ISP:** dedicated small capability interfaces. Add contract and fault-injection tests for each adapter.

## Scaling decisions and architecture trade-offs

Full-text indexing is expensive; tier hot structured fields plus cold object store. Sampling traces saves cost but can miss rare incidents.

**Evolution:** start with simplest durable single-region authority; add read models/caches for measured hot reads; queue slow asynchronous steps; use replicas and sharding when demonstrated limits demand them. Scale broker partitions with ordering/hot-key implications, and keep durable storage restoration tested.

## Failure-injection exercise

Simulate a database commit before broker ACK, late provider success after timeout, a failed cache node, one AZ outage, and a retry storm. Record which operation may duplicate, which keys enforce correctness, what is lost or delayed, and how recovery proceeds. Observe p99, pool waits, lag, replica health and domain invariant failures.

## SDE II interviewer follow-ups

1. How would you keep ingestion alive when the search backend is down?
2. How do you debug a production DB row lock using trace correlation?
3. What breaks first at 10× peak load, and what measurement justifies a partitioning change?
4. Which data require strong consistency and which can be eventually consistent?

## Official references

- [Kafka design and delivery semantics](https://kafka.apache.org/design/)
- [PostgreSQL concurrency and MVCC](https://www.postgresql.org/docs/current/mvcc.html)
- [Spring transactions and proxy boundaries](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative.html)
- [AWS Well-Architected reliability](https://docs.aws.amazon.com/wellarchitected/latest/framework/reliability.html)
