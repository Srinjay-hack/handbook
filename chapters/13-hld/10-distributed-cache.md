# HLD 10 — Distributed Cache (Redis-like)

**Interview question Q273 of 278.**

[Chapter 13 overview](README.md) · [Complete handbook](../../README.md)

## Functional and non-functional requirements

**Functional.** GET/SET with TTL, atomic compare-and-set, eviction, replication, partition reassignment, hot-key mitigation and observability.

**SLOs / nonfunctional requirements.** p99 GET <10ms within region; explicit durability mode; 99.9% cache availability; cache failure must not corrupt source-of-truth. Confirm read/write mix, tolerance for stale reads, tenant isolation and cross-region scope with the interviewer.

### Back-of-envelope capacity plan (explicit assumptions)

Assume 500,000 daily active clients × 100 primary operations/day → **50,000,000 operations/day** or **578.7 average ops/s**. Model 9× peak → **5208.3 peak writes/operations per second**. Assume payload 2,048 bytes → **95.37 GiB/day ingress**, **1.43 TB raw for 14-day retention**. If reads outnumber writes by 5:1, provision to model **26041.7 peak reads/s**. These are interview examples, not measured facts. Raw calculations exclude compression, indexes, replication, backups, binary blobs and tiering; revise if logs/objects have different sizes.

## Domain-specific component architecture

```mermaid
flowchart LR
  Apps --> Router[Consistent-hash slot router]
  Router --> A[Slots 0-499] --> PA[(Primary A)] --> RA[(Replica A)]
  Router --> B[Slots 500-999] --> PB[(Primary B)] --> RB[(Replica B)]
  Control[Membership and epoch controller] --> Router
  Control --> PA
  Control --> PB
  Router --> Loader[Miss loader] --> SQL[(Authoritative DB)]
```

**Design walkthrough.** Shard slots, replica promotions, TTL and epoch fencing explain a real cache architecture; a generic SQL + Kafka diagram is misleading here.

### Detailed end-to-end request sequence

```mermaid
sequenceDiagram
  participant C as Client
  participant R as Router
  participant P as Primary
  participant F as Follower
  participant D as Source DB
  C->>R: GET key
  R->>P: Route by hash slot
  alt Cache hit
    P-->>C: Value and version
  else Miss
    P->>D: Load key
    D-->>P: Latest version
    P->>F: Replicate set and TTL
    P-->>C: Value
  end
  C->>R: CAS expected version 3
  R->>P: Conditional write
  P-->>C: Success or conflict
```

### Data relationship diagram

```mermaid
erDiagram
  CLUSTER ||--|{ SHARD : contains
  SHARD ||--|{ SLOT_ASSIGNMENT : owns
  SHARD ||--o{ CACHE_ENTRY : stores
  SHARD {
    string shard_id PK
    int leader_epoch
  }
  SLOT_ASSIGNMENT {
    int slot_id PK
    string primary_id
  }
  CACHE_ENTRY {
    string cache_key PK
    int version
    datetime expires_at
  }
```

**Interpretation:** Model data ownership, keys and version fields before optimizing caches and traffic distribution.

## APIs and contracts

- `GET /v1/cache/{key} → value or miss`
- `PUT /v1/cache/{key} {value,ttlSeconds,expectedVersion?} → 200/409`
- `DELETE /v1/cache/{key} → 204`

APIs are illustrative contracts, not a deployed OpenAPI spec. Validate payload size, typed errors and versioning; use rate limits and stable request IDs. Avoid a 200 'completed' response when only async admission has succeeded. Bound pagination with cursors and immutable ordering keys.

## Data model, query patterns and indexing

- `cache_entry(key PK,value_bytes,version,expires_at,weight)`
- `shard_assignment(slot,primary,replicas,epoch)`
- `eviction_stats(shard,reason,count)`

Choose composite indexes matching tenant/partition key and query order, unique keys for business invariants, and retention partitions/TTL for historic data. Derive shard counts from per-shard memory, throughput and hot-key skew, not simply `hash(key)%N` with fixed N.

## Consistency and ACID boundaries

Each key is owned by one primary at an epoch; CAS/TTL mutation is serialized per key; replica promotion needs fencing of stale primary.

A local Spring `@Transactional` covers a participating database transaction, **not** a remote HTTP call, Redis write, Kafka offset commit or file upload. For DB-to-broker dual writes, store an outbox record atomically and use deduplication at sinks. For truly distributed invariants, state the consensus/quorum/lease or single-writer authority; be explicit about stale read budgets.

## Load balancing, caching and sharding

**Load balancing.** Multi-AZ L7 routing to healthy stateless replicas with timeouts, bounded queues, readiness and safe retry behavior. Distinguish edge, application workers, backend store and broker replication capacities.

**Partitioning / hotspots.** Use virtual slots/consistent hash, migrate slots with dual-read fencing and versioned handoff; hash tags can intentionally co-locate multi-key operations.

**Caching.** Cache-aside / read-through and write-through semantics differ; TTL and LRU/LFU eviction cannot guarantee fresh authoritative values without invalidation/version.

### Failure and recovery diagram

```mermaid
flowchart TD
  Write --> Epoch{Leader epoch valid?}
  Epoch -->|No| Refresh[Refresh slot metadata]
  Epoch -->|Yes| Mutate[Write and replicate]
  Mutate --> Crash{Primary crashes?}
  Crash -->|No| Ack[ACK per replication policy]
  Crash -->|Yes| Elect[Promote eligible follower]
  Elect --> Fence[Fence old leader with new epoch]
  Fence --> Retry[Client retries idempotently]
  Retry --> Epoch
```

**Recovery walkthrough:** Shard slots, replica promotions, TTL and epoch fencing explain a real cache architecture; a generic SQL + Kafka diagram is misleading here.

## Availability, disaster recovery and fault tolerance

**Failure behavior.** Node fails → replica promoted using epoch; lost recent writes possible for async replicas; cache stampede prevented via single-flight and jitter.

Propose and test example **RTO ≤ 30 minutes, RPO ≤ 5 minutes** for regional failures *unless* the business requires stronger durability (e.g., acknowledged broker/financial data). These are assumptions and must be validated with failover drills and restore tests; a multi-AZ deployment does not automatically meet every RPO. Track lag, DLQ, retries, timeouts, incident budgets, replication and backlog growth.

## Security and privacy

AUTH/TLS, ACL per application, prevent injection and oversized keys, encrypt sensitive cache values; disable public network exposure. Authenticate service identity (OAuth2/JWT or mTLS) and authorize resource ownership; use KMS-backed secrets, deny-by-default policies, PII redaction, tenant-specific logging and least-privilege IAM. Include abuse/load shedding, retention/deletion, and audit of admin actions.

## SOLID-aligned Spring Boot layering

```text
api/           RestController + validated request/response DTOs
application/   CommandService + QueryService (orchestration)
domain/        Aggregate, invariants, state machine, policies
ports/         RepositoryPort, EventPort, ProviderPort (small interfaces)
adapters/      Jdbc/JpaRepositoryAdapter, RedisAdapter, KafkaOrJmsAdapter
config/        SecurityFilterChain, typed settings, Micrometer, health
```

CacheClientPort → ShardRouter + CacheTransportAdapter; EvictionPolicy strategy; ClusterMembershipPort. **SRP:** no controller with SQL/Redis/broker logic. **DIP:** application service depends on ports rather than provider implementations. **OCP/LSP:** interchangeable adapters honor same error/idempotency guarantees. **ISP:** dedicated small capability interfaces. Add contract and fault-injection tests for each adapter.

## Scaling decisions and architecture trade-offs

Async replicas improve latency but risk stale/lost writes; synchronous replicas sacrifice write availability during faults.

**Evolution:** start with simplest durable single-region authority; add read models/caches for measured hot reads; queue slow asynchronous steps; use replicas and sharding when demonstrated limits demand them. Scale broker partitions with ordering/hot-key implications, and keep durable storage restoration tested.

## Failure-injection exercise

Simulate a database commit before broker ACK, late provider success after timeout, a failed cache node, one AZ outage, and a retry storm. Record which operation may duplicate, which keys enforce correctness, what is lost or delayed, and how recovery proceeds. Observe p99, pool waits, lag, replica health and domain invariant failures.

## SDE II interviewer follow-ups

1. How do you prevent stale primary split-brain writes?
2. How would you handle 1% of keys receiving 80% of traffic?
3. What breaks first at 10× peak load, and what measurement justifies a partitioning change?
4. Which data require strong consistency and which can be eventually consistent?

## Official references

- [Kafka design and delivery semantics](https://kafka.apache.org/design/)
- [PostgreSQL concurrency and MVCC](https://www.postgresql.org/docs/current/mvcc.html)
- [Spring transactions and proxy boundaries](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative.html)
- [AWS Well-Architected reliability](https://docs.aws.amazon.com/wellarchitected/latest/framework/reliability.html)
