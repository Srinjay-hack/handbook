# HLD 11 — Real-Time Chat and Presence

**Interview question Q274 of 278.**

[Chapter 13 overview](README.md) · [Complete handbook](../../README.md)

## Functional and non-functional requirements

**Functional.** 1:1/group chat, acknowledgements, offline delivery, edit/delete, ordered conversation history, presence and push notifications.

**SLOs / nonfunctional requirements.** p99 online delivery <300ms same region; durable messages; eventual presence; multi-device sync; 99.95% message intake. Confirm read/write mix, tolerance for stale reads, tenant isolation and cross-region scope with the interviewer.

### Back-of-envelope capacity plan (explicit assumptions)

Assume 3,000,000 daily active clients × 60 primary operations/day → **180,000,000 operations/day** or **2083.3 average ops/s**. Model 15× peak → **31250.0 peak writes/operations per second**. Assume payload 1,200 bytes → **201.17 GiB/day ingress**, **78.84 TB raw for 365-day retention**. If reads outnumber writes by 3:1, provision to model **93750.0 peak reads/s**. These are interview examples, not measured facts. Raw calculations exclude compression, indexes, replication, backups, binary blobs and tiering; revise if logs/objects have different sizes.

## Domain-specific component architecture

```mermaid
flowchart LR
  Mobile[Mobile and web clients] --> WS[WebSocket gateways]
  WS --> Auth[Conversation membership check]
  Auth --> Conv[Conversation service]
  Conv --> Store[(Partitioned message store by conversationId)]
  Store --> Kafka[(Conversation event stream)]
  Kafka --> Fanout[Online fanout workers]
  Fanout --> WS
  Fanout --> Push[Offline push adapter]
  Heartbeat[Client heartbeats] --> Presence[(Redis presence TTL)]
  WS --> Presence
  Store --> Cursors[(Read and ACK cursors)]
```

**Design walkthrough.** The WebSocket layer owns connections, but the conversation partition owns message ordering. Offline replay is based on durable per-device or per-user cursors, not whether the sender happened to see an ACK.

### Detailed end-to-end request sequence

```mermaid
sequenceDiagram
  participant A as Sender device
  participant W as WS gateway
  participant M as Message service
  participant D as Message store
  participant K as Conversation events
  participant B as Recipient device
  A->>W: SEND conversation C clientMsgId X
  W->>M: Authenticated conversation command
  M->>M: Validate membership
  M->>D: Dedupe clientMsgId and allocate seq 42
  D-->>M: Durable message seq 42
  M-->>A: ACK seq 42
  D-->>K: Publish message event
  K-->>B: Fanout event seq 42
  B->>W: ACK lastReadSeq 42
  W->>D: Update delivery cursor
  Note over B,D: On reconnect fetch seq after last cursor
```

### Data relationship diagram

```mermaid
erDiagram
  USER ||--o{ MEMBERSHIP : joins
  CONVERSATION ||--o{ MEMBERSHIP : has
  CONVERSATION ||--|{ MESSAGE : orders
  USER ||--o{ READ_CURSOR : owns
  CONVERSATION ||--o{ READ_CURSOR : tracked_by
  CONVERSATION {
    string conversation_id PK
  }
  MESSAGE {
    string conversation_id FK
    int sequence_no PK
    string client_message_id
  }
  READ_CURSOR {
    string user_id FK
    string conversation_id FK
    int last_read_seq
  }
```

**Interpretation:** These are the actual domain records, ownership relationships and consistency keys; compare them with the schema below.

## APIs and contracts

- `POST /v1/conversations/{id}/messages {clientMessageId,body} → 201 {messageId,seq}`
- `GET /v1/conversations/{id}/messages?beforeSeq=x → paginated`
- `WS /v1/connect → authenticated bidirectional events`
- `POST /v1/conversations/{id}/read {lastReadSeq}`

APIs are illustrative contracts, not a deployed OpenAPI spec. Validate payload size, typed errors and versioning; use rate limits and stable request IDs. Avoid a 200 'completed' response when only async admission has succeeded. Bound pagination with cursors and immutable ordering keys.

## Data model, query patterns and indexing

- `conversation(id PK,tenant_id,created_at)`
- `membership(conversation_id,user_id,role,PK(conversation_id,user_id))`
- `message(conversation_id,seq,message_id UNIQUE,sender,body_ref,created_at,PK(conversation_id,seq))`
- `delivery_cursor(user_id,conversation_id,last_ack_seq)`

Choose composite indexes matching tenant/partition key and query order, unique keys for business invariants, and retention partitions/TTL for historic data. Derive shard counts from per-shard memory, throughput and hot-key skew, not simply `hash(key)%N` with fixed N.

## Consistency and ACID boundaries

Assign monotonic sequence per conversation at the authoritative partition, dedupe clientMessageId; persist before success ACK and fanout asynchronously.

A local Spring `@Transactional` covers a participating database transaction, **not** a remote HTTP call, Redis write, Kafka offset commit or file upload. For DB-to-broker dual writes, store an outbox record atomically and use deduplication at sinks. For truly distributed invariants, state the consensus/quorum/lease or single-writer authority; be explicit about stale read budgets.

## Load balancing, caching and sharding

**Load balancing.** Multi-AZ L7 routing to healthy stateless replicas with timeouts, bounded queues, readiness and safe retry behavior. Distinguish edge, application workers, backend store and broker replication capacities.

**Partitioning / hotspots.** Partition by conversationId to preserve per-chat order; celebrity group hot keys require fanout optimization and bounded sender rate.

**Caching.** Presence via expiring Redis heartbeat and user lastSeen; recent chat messages cached with version/seq; presence can be stale.

### Failure handling and state evolution

```mermaid
flowchart TD
  Send[Client SEND] --> Persist{Message durably saved?}
  Persist -->|No| Retry[Client retry same message ID]
  Retry --> Send
  Persist -->|Yes| Ack[ACK durable sequence]
  Ack --> Online{Recipient online?}
  Online -->|Yes| WS[WebSocket fanout; dedupe]
  Online -->|No| Push[Store cursor; optional push]
  WS --> Reconnect{Connection dropped?}
  Reconnect -->|Yes| Replay[Fetch seq greater than cursor]
  Reconnect -->|No| Read[Persist last read seq]
  Replay --> Read
```

**Recovery walkthrough:** The WebSocket layer owns connections, but the conversation partition owns message ordering. Offline replay is based on durable per-device or per-user cursors, not whether the sender happened to see an ACK.

## Availability, disaster recovery and fault tolerance

**Failure behavior.** WS reconnect resumes after last committed cursor; fanout may duplicate so client dedupes message ID; broker downtime buffers durable events.

Propose and test example **RTO ≤ 30 minutes, RPO ≤ 5 minutes** for regional failures *unless* the business requires stronger durability (e.g., acknowledged broker/financial data). These are assumptions and must be validated with failover drills and restore tests; a multi-AZ deployment does not automatically meet every RPO. Track lag, DLQ, retries, timeouts, incident budgets, replication and backlog growth.

## Security and privacy

Authorize membership per conversation; E2EE optional with key management; abuse moderation, attachment scanning and secure push payloads. Authenticate service identity (OAuth2/JWT or mTLS) and authorize resource ownership; use KMS-backed secrets, deny-by-default policies, PII redaction, tenant-specific logging and least-privilege IAM. Include abuse/load shedding, retention/deletion, and audit of admin actions.

## SOLID-aligned Spring Boot layering

```text
api/           RestController + validated request/response DTOs
application/   CommandService + QueryService (orchestration)
domain/        Aggregate, invariants, state machine, policies
ports/         RepositoryPort, EventPort, ProviderPort (small interfaces)
adapters/      Jdbc/JpaRepositoryAdapter, RedisAdapter, KafkaOrJmsAdapter
config/        SecurityFilterChain, typed settings, Micrometer, health
```

MessageCommandService → ConversationAuthorizationPort + MessageStorePort + EventPort; WebSocketSessionGateway; PresencePort. **SRP:** no controller with SQL/Redis/broker logic. **DIP:** application service depends on ports rather than provider implementations. **OCP/LSP:** interchangeable adapters honor same error/idempotency guarantees. **ISP:** dedicated small capability interfaces. Add contract and fault-injection tests for each adapter.

## Scaling decisions and architecture trade-offs

Global total order not needed—per conversation sequence suffices; strong presence accuracy costs coordination with little benefit.

**Evolution:** start with simplest durable single-region authority; add read models/caches for measured hot reads; queue slow asynchronous steps; use replicas and sharding when demonstrated limits demand them. Scale broker partitions with ordering/hot-key implications, and keep durable storage restoration tested.

## Failure-injection exercise

Simulate a database commit before broker ACK, late provider success after timeout, a failed cache node, one AZ outage, and a retry storm. Record which operation may duplicate, which keys enforce correctness, what is lost or delayed, and how recovery proceeds. Observe p99, pool waits, lag, replica health and domain invariant failures.

## SDE II interviewer follow-ups

1. What happens when a user reconnects on a different WebSocket node?
2. How do you shard a million-member group without blocking senders?
3. What breaks first at 10× peak load, and what measurement justifies a partitioning change?
4. Which data require strong consistency and which can be eventually consistent?

## Official references

- [Kafka design and delivery semantics](https://kafka.apache.org/design/)
- [PostgreSQL concurrency and MVCC](https://www.postgresql.org/docs/current/mvcc.html)
- [Spring transactions and proxy boundaries](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative.html)
- [AWS Well-Architected reliability](https://docs.aws.amazon.com/wellarchitected/latest/framework/reliability.html)
