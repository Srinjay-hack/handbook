# HLD 15 — Design a Kafka-like Distributed Messaging Broker

**Interview question Q278 of 278.**

[Chapter 13 overview](README.md) · [Complete handbook](../../README.md)

## Functional and non-functional requirements

**Functional.** Publish to partitioned logs, replicate data, consumer groups, offsets, retention/compaction, partition leadership and replay.

**SLOs / nonfunctional requirements.** Durable write acknowledgements based on replica quorum; p99 produce <50ms same region; tolerate broker loss without acknowledged-data loss under configured assumptions. Confirm read/write mix, tolerance for stale reads, tenant isolation and cross-region scope with the interviewer.

### Back-of-envelope capacity plan (explicit assumptions)

Assume 200,000 daily active clients × 1000 primary operations/day → **200,000,000 operations/day** or **2314.8 average ops/s**. Model 8× peak → **18518.5 peak writes/operations per second**. Assume payload 850 bytes → **158.32 GiB/day ingress**, **1.19 TB raw for 7-day retention**. If reads outnumber writes by 2:1, provision to model **37037.0 peak reads/s**. These are interview examples, not measured facts. Raw calculations exclude compression, indexes, replication, backups, binary blobs and tiering; revise if logs/objects have different sizes.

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

**Domain-specific components:** Producer clients → Broker partition leaders → Follower replicas → Controller quorum / metadata service → Consumer group coordinator → Offset commit store → Tiered log segment storage. The diagram is a conceptual reference, not a recommendation to run every box even for a small MVP.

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

- `POST /topics/{topic}/records {key,payload} → {partition,offset} (illustrative HTTP admin/demo; production binary protocol)`
- `GET /topics/{topic}/partitions/{p}/records?offset=x&max=n`
- `POST /groups/{group}/offsets {topic,partition,nextOffset}`
- `PUT /admin/topics/{topic} {partitionCount,retentionMs}`

APIs are illustrative contracts, not a deployed OpenAPI spec. Validate payload size, typed errors and versioning; use rate limits and stable request IDs. Avoid a 200 'completed' response when only async admission has succeeded. Bound pagination with cursors and immutable ordering keys.

## Data model, query patterns and indexing

- `topic(id,partition_count,retention_policy)`
- `partition_log(topic,partition,segment_base_offset,records_checksum)`
- `partition_metadata(topic,partition,leader_epoch,replicas,isr)`
- `group_offset(group,topic,partition,next_offset)`

Choose composite indexes matching tenant/partition key and query order, unique keys for business invariants, and retention partitions/TTL for historic data. Derive shard counts from per-shard memory, throughput and hot-key skew, not simply `hash(key)%N` with fixed N.

## Consistency and ACID boundaries

Leader appends ordered records per partition, replicates to in-sync replicas; acknowledgment policy defines durability; truncate uncommitted tail after leader changes using epochs.

A local Spring `@Transactional` covers a participating database transaction, **not** a remote HTTP call, Redis write, Kafka offset commit or file upload. For DB-to-broker dual writes, store an outbox record atomically and use deduplication at sinks. For truly distributed invariants, state the consensus/quorum/lease or single-writer authority; be explicit about stale read budgets.

## Load balancing, caching and sharding

**Load balancing.** Multi-AZ L7 routing to healthy stateless replicas with timeouts, bounded queues, readiness and safe retry behavior. Distinguish edge, application workers, backend store and broker replication capacities.

**Partitioning / hotspots.** Key-to-partition hash, partition assigned to leader/replica set; reassignment balances broker disk and network; changing partition count may move same key.

**Caching.** OS page cache accelerates sequential read; consumer fetch batches; no arbitrary cache replaces durable log.

## Availability, disaster recovery and fault tolerance

**Failure behavior.** Broker leader fails → elect eligible in-sync replica, update leader epoch, producers retry with idempotent sequence; group rebalance replays uncommitted offsets.

Propose and test example **RTO ≤ 30 minutes, RPO ≤ 5 minutes** for regional failures *unless* the business requires stronger durability (e.g., acknowledged broker/financial data). These are assumptions and must be validated with failover drills and restore tests; a multi-AZ deployment does not automatically meet every RPO. Track lag, DLQ, retries, timeouts, incident budgets, replication and backlog growth.

## Security and privacy

SASL/mTLS, topic ACLs, encryption at rest, per-tenant quotas, replication isolation, audit administrative mutations. Authenticate service identity (OAuth2/JWT or mTLS) and authorize resource ownership; use KMS-backed secrets, deny-by-default policies, PII redaction, tenant-specific logging and least-privilege IAM. Include abuse/load shedding, retention/deletion, and audit of admin actions.

## SOLID-aligned Spring Boot layering

```text
api/           RestController + validated request/response DTOs
application/   CommandService + QueryService (orchestration)
domain/        Aggregate, invariants, state machine, policies
ports/         RepositoryPort, EventPort, ProviderPort (small interfaces)
adapters/      Jdbc/JpaRepositoryAdapter, RedisAdapter, KafkaOrJmsAdapter
config/        SecurityFilterChain, typed settings, Micrometer, health
```

BrokerService → PartitionLogPort + ReplicaTransportPort + MetadataPort; GroupCoordinator → AssignmentStrategy + OffsetStorePort. **SRP:** no controller with SQL/Redis/broker logic. **DIP:** application service depends on ports rather than provider implementations. **OCP/LSP:** interchangeable adapters honor same error/idempotency guarantees. **ISP:** dedicated small capability interfaces. Add contract and fault-injection tests for each adapter.

## Scaling decisions and architecture trade-offs

Acks=all and min ISR improve durability but reduce write availability under replica loss; log compaction preserves latest key not all history; partition order is not global.

**Evolution:** start with simplest durable single-region authority; add read models/caches for measured hot reads; queue slow asynchronous steps; use replicas and sharding when demonstrated limits demand them. Scale broker partitions with ordering/hot-key implications, and keep durable storage restoration tested.

## Failure-injection exercise

Simulate a database commit before broker ACK, late provider success after timeout, a failed cache node, one AZ outage, and a retry storm. Record which operation may duplicate, which keys enforce correctness, what is lost or delayed, and how recovery proceeds. Observe p99, pool waits, lag, replica health and domain invariant failures.

## SDE II interviewer follow-ups

1. How do leader epochs prevent stale leader writes?
2. What is the exact boundary of Kafka exactly-once semantics?
3. What breaks first at 10× peak load, and what measurement justifies a partitioning change?
4. Which data require strong consistency and which can be eventually consistent?

## Official references

- [Kafka design and delivery semantics](https://kafka.apache.org/design/)
- [PostgreSQL concurrency and MVCC](https://www.postgresql.org/docs/current/mvcc.html)
- [Spring transactions and proxy boundaries](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative.html)
- [AWS Well-Architected reliability](https://docs.aws.amazon.com/wellarchitected/latest/framework/reliability.html)
