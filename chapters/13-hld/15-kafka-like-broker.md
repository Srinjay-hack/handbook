# HLD 15 — Design a Kafka-like Distributed Messaging Broker

**Interview question Q278 of 278.**

[Chapter 13 overview](README.md) · [Complete handbook](../../README.md)

## Functional and non-functional requirements

**Functional.** Publish to partitioned logs, replicate data, consumer groups, offsets, retention/compaction, partition leadership and replay.

**SLOs / nonfunctional requirements.** Durable write acknowledgements based on replica quorum; p99 produce <50ms same region; tolerate broker loss without acknowledged-data loss under configured assumptions. Confirm read/write mix, tolerance for stale reads, tenant isolation and cross-region scope with the interviewer.

### Back-of-envelope capacity plan (explicit assumptions)

Assume 200,000 daily active clients × 1000 primary operations/day → **200,000,000 operations/day** or **2314.8 average ops/s**. Model 8× peak → **18518.5 peak writes/operations per second**. Assume payload 850 bytes → **158.32 GiB/day ingress**, **1.19 TB raw for 7-day retention**. If reads outnumber writes by 2:1, provision to model **37037.0 peak reads/s**. These are interview examples, not measured facts. Raw calculations exclude compression, indexes, replication, backups, binary blobs and tiering; revise if logs/objects have different sizes.

## Domain-specific component architecture

```mermaid
flowchart LR
  Producer --> Metadata[Metadata / controller quorum]
  Producer --> Leader[Partition P0 leader broker A]
  Leader --> Segment[(Append-only log segments)]
  Leader --> FollowerB[(ISR follower broker B)]
  Leader --> FollowerC[(ISR follower broker C)]
  Controller[Controller quorum] --> Leader
  Controller --> Metadata
  Consumer1[Consumer group member 1] --> Leader
  Consumer2[Consumer group member 2] --> Other[Partition P1 leader broker C]
  Group[Group coordinator and offset store] --> Consumer1
  Group --> Consumer2
  Segment --> Tiered[(Tiered segment storage)]
```

**Design walkthrough.** This is a broker partition/replica/control-plane design, not a Spring application with a SQL outbox. Distinguish acknowledged leader append, ISR replication and group offset commit; offsets may replay after a consumer crash.

### Detailed end-to-end request sequence

```mermaid
sequenceDiagram
  participant P as Idempotent producer
  participant L as Partition leader
  participant F as In sync replicas
  participant C as Consumer
  participant O as Offset coordinator
  P->>L: Append keyed record sequence 9
  L->>L: Assign offset 430
  L->>F: Replicate log record
  F-->>L: ISR acknowledgement
  L-->>P: Ack offset 430 per acks policy
  C->>L: Fetch starting offset 430
  L-->>C: Record batch
  C->>C: Process and commit durable effect
  C->>O: Commit next offset 431
  Note over C,O: Crash before offset commit causes replay
```

### Data relationship diagram

```mermaid
erDiagram
  TOPIC ||--|{ PARTITION : splits_into
  PARTITION ||--|{ LOG_SEGMENT : stores
  PARTITION ||--o{ REPLICA_ASSIGNMENT : replicates_to
  CONSUMER_GROUP ||--o{ GROUP_OFFSET : checkpoints
  PARTITION ||--o{ GROUP_OFFSET : tracked_by
  PARTITION {
    string topic_id FK
    int partition_id PK
    int leader_epoch
  }
  LOG_SEGMENT {
    int base_offset PK
    string checksum
  }
  GROUP_OFFSET {
    string group_id FK
    int next_offset
  }
```

**Interpretation:** These are the actual domain records, ownership relationships and consistency keys; compare them with the schema below.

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

### Failure handling and state evolution

```mermaid
flowchart TD
  Leader[Broker A leader epoch 12] --> Die{Leader fails?}
  Die -->|No| Continue[Append and replicate]
  Die -->|Yes| ISR{Eligible ISR follower?}
  ISR -->|Yes| Promote[Elect B leader epoch 13]
  Promote --> Fence[Fence stale producer and old leader]
  Fence --> Retry[Producer retry with sequence]
  Retry --> Dedup[Discard duplicate sequence]
  Dedup --> Ack[ACK only after configured replication]
  ISR -->|No| Unavailable[Partition unavailable under safe election]
  Unavailable --> Recover[Wait for replica recovery]
```

**Recovery walkthrough:** This is a broker partition/replica/control-plane design, not a Spring application with a SQL outbox. Distinguish acknowledged leader append, ISR replication and group offset commit; offsets may replay after a consumer crash.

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
