# HLD 14 — Distributed Job Scheduler

**Interview question Q277 of 278.**

[Chapter 13 overview](README.md) · [Complete handbook](../../README.md)

## Functional and non-functional requirements

**Functional.** Create cron/one-off jobs, retry failed attempts, track progress, enforce tenant concurrency, pause/cancel jobs and recover orphaned leases.

**SLOs / nonfunctional requirements.** Schedule fire within ±5 s under normal load; 99.95% control plane; at-least-once execution with explicit idempotency. Confirm read/write mix, tolerance for stale reads, tenant isolation and cross-region scope with the interviewer.

### Back-of-envelope capacity plan (explicit assumptions)

Assume 25,000 daily active clients × 30 primary operations/day → **750,000 operations/day** or **8.7 average ops/s**. Model 8× peak → **69.4 peak writes/operations per second**. Assume payload 900 bytes → **0.63 GiB/day ingress**, **0.06 TB raw for 90-day retention**. If reads outnumber writes by 3:1, provision to model **208.3 peak reads/s**. These are interview examples, not measured facts. Raw calculations exclude compression, indexes, replication, backups, binary blobs and tiering; revise if logs/objects have different sizes.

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

**Domain-specific components:** Schedule control plane → PostgreSQL job/run store → Lease scanner / leader election → Kafka or Artemis run queue → Worker replicas → Run status / retry coordinator → Metrics. The diagram is a conceptual reference, not a recommendation to run every box even for a small MVP.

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

- `POST /v1/jobs {schedule,payloadRef,idempotencyKey} → 201 {jobId}`
- `POST /v1/jobs/{id}/pause → 202`
- `GET /v1/jobs/{id}/runs → paginated`
- `POST /v1/jobs/{id}/runs/{runId}/cancel → 202`

APIs are illustrative contracts, not a deployed OpenAPI spec. Validate payload size, typed errors and versioning; use rate limits and stable request IDs. Avoid a 200 'completed' response when only async admission has succeeded. Bound pagination with cursors and immutable ordering keys.

## Data model, query patterns and indexing

- `job(id PK,tenant,cron,time_zone,enabled,version)`
- `job_run(run_id PK,job_id,due_at,state,lease_owner,lease_until,fence_token,attempt)`
- `outbox(event_id PK,run_id,type)`

Choose composite indexes matching tenant/partition key and query order, unique keys for business invariants, and retention partitions/TTL for historic data. Derive shard counts from per-shard memory, throughput and hot-key skew, not simply `hash(key)%N` with fixed N.

## Consistency and ACID boundaries

DB transaction claims due run using conditional lease/SELECT FOR UPDATE SKIP LOCKED, increments fencing token; worker state change requires valid fence token.

A local Spring `@Transactional` covers a participating database transaction, **not** a remote HTTP call, Redis write, Kafka offset commit or file upload. For DB-to-broker dual writes, store an outbox record atomically and use deduplication at sinks. For truly distributed invariants, state the consensus/quorum/lease or single-writer authority; be explicit about stale read budgets.

## Load balancing, caching and sharding

**Load balancing.** Multi-AZ L7 routing to healthy stateless replicas with timeouts, bounded queues, readiness and safe retry behavior. Distinguish edge, application workers, backend store and broker replication capacities.

**Partitioning / hotspots.** Partition job queue by jobId/tenant; tenant quotas prevent one customer's long jobs starving others; recurring instances use unique (job_id,due_at).

**Caching.** Cache immutable job definitions briefly; never use cache lock as sole lease authority; authoritative DB lease wins.

## Availability, disaster recovery and fault tolerance

**Failure behavior.** Worker dies → lease expiry and redelivery; old worker must be fenced; cancellation best-effort and side effects must be idempotent.

Propose and test example **RTO ≤ 30 minutes, RPO ≤ 5 minutes** for regional failures *unless* the business requires stronger durability (e.g., acknowledged broker/financial data). These are assumptions and must be validated with failover drills and restore tests; a multi-AZ deployment does not automatically meet every RPO. Track lag, DLQ, retries, timeouts, incident budgets, replication and backlog growth.

## Security and privacy

Tenant-level job permissions, sandbox untrusted job code, secret references not plaintext payload, outbound network allowlists. Authenticate service identity (OAuth2/JWT or mTLS) and authorize resource ownership; use KMS-backed secrets, deny-by-default policies, PII redaction, tenant-specific logging and least-privilege IAM. Include abuse/load shedding, retention/deletion, and audit of admin actions.

## SOLID-aligned Spring Boot layering

```text
api/           RestController + validated request/response DTOs
application/   CommandService + QueryService (orchestration)
domain/        Aggregate, invariants, state machine, policies
ports/         RepositoryPort, EventPort, ProviderPort (small interfaces)
adapters/      Jdbc/JpaRepositoryAdapter, RedisAdapter, KafkaOrJmsAdapter
config/        SecurityFilterChain, typed settings, Micrometer, health
```

JobCommandService → JobRepository; DueJobClaimer → LeasePort + RunQueuePort; Worker → JobExecutor strategy + FenceTokenVerifier. **SRP:** no controller with SQL/Redis/broker logic. **DIP:** application service depends on ports rather than provider implementations. **OCP/LSP:** interchangeable adapters honor same error/idempotency guarantees. **ISP:** dedicated small capability interfaces. Add contract and fault-injection tests for each adapter.

## Scaling decisions and architecture trade-offs

Leader-only scheduler simplifies due-time assignment but creates failover complexity; shared DB lease scales modestly before dedicated coordinator is justified.

**Evolution:** start with simplest durable single-region authority; add read models/caches for measured hot reads; queue slow asynchronous steps; use replicas and sharding when demonstrated limits demand them. Scale broker partitions with ordering/hot-key implications, and keep durable storage restoration tested.

## Failure-injection exercise

Simulate a database commit before broker ACK, late provider success after timeout, a failed cache node, one AZ outage, and a retry storm. Record which operation may duplicate, which keys enforce correctness, what is lost or delayed, and how recovery proceeds. Observe p99, pool waits, lag, replica health and domain invariant failures.

## SDE II interviewer follow-ups

1. How do you stop a zombie worker after lease expiration?
2. What guarantees can you offer for external jobs that ignore cancellation?
3. What breaks first at 10× peak load, and what measurement justifies a partitioning change?
4. Which data require strong consistency and which can be eventually consistent?

## Official references

- [Kafka design and delivery semantics](https://kafka.apache.org/design/)
- [PostgreSQL concurrency and MVCC](https://www.postgresql.org/docs/current/mvcc.html)
- [Spring transactions and proxy boundaries](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative.html)
- [AWS Well-Architected reliability](https://docs.aws.amazon.com/wellarchitected/latest/framework/reliability.html)
