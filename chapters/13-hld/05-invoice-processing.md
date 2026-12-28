# HLD 05 — Large-Scale Invoice Submission and Government API Integration

**Interview question Q268 of 278.**

[Chapter 13 overview](README.md) · [Complete handbook](../../README.md)

## Interview scope and assumptions

**Functional requirements.** Accept structured invoices/files, validate schema, deduplicate, submit to country-specific government API, track results, retries/DLQ, audit.

**Non-functional requirements and SLOs.** 99.95% intake; 202 within 300 ms excluding upload; no lost accepted invoice; bounded retries; 7-year retention policy subject to jurisdiction. Unless indicated, latency goals apply to API admission/read endpoints, not eventual external processing.

**Explicit illustrative sizing — not observed traffic:** 80,000 daily active clients × 40 *writes or primary actions per client per day* = **3,200,000 actions/day**. Mean ingress = 37.0 writes/s; peak multiplier 10× gives **370.4 peak writes/s**. Assumed per-record payload = 524,288 bytes → **1562.50 GiB/day raw ingress**, **4286.58 TB raw over 2555 days** before replication, indexes, protocol overhead, compression, backups and deletion. Illustrative read-to-write ratio 3:1 → **1111.1 peak reads/s** if traffic spikes together. Recalculate all assumptions with interviewer; storage numbers for file/document cases must distinguish objects from metadata and event payloads.

## Domain-specific component architecture

```mermaid
flowchart LR
  Uploader --> Signed[Signed upload] --> Blob[(Encrypted object store)]
  Uploader --> Intake[Spring intake API]
  Intake --> Verify[Hash and schema validation]
  Verify --> DB[(Invoice inbox outbox SQL)]
  DB --> Relay --> Kafka[(Invoice events)]
  Kafka --> Worker[Country worker pool]
  Worker --> Adapter[Country gateway adapter] --> Gov[Government API]
  Worker --> Retry[(Retry and DLQ)]
  Legacy[Legacy partner] --> Artemis[(Artemis JMS)]
  Artemis --> Bridge[JMS adapter] --> Intake
  Gov --> Reconcile[Status lookup] --> DB
```

**Responsibility map.** WAF/API + signed upload → Object storage for 5 MB payloads → Spring Boot validation service → PostgreSQL + ACID inbox/outbox → Kafka invoice events → ActiveMQ Artemis large-message adapter → Country gateway worker pool → DLQ + reconciliation UI. The diagram is a baseline pattern; the responsibility map and decisions below define the domain-specific deployment. Not every box is necessary at the initial scale.

### Detailed end-to-end request sequence

```mermaid
sequenceDiagram
  participant C as Client
  participant S as Object store
  participant I as Intake
  participant D as Invoice DB
  participant K as Kafka
  participant W as Worker
  participant G as Government
  C->>S: Upload file with checksum
  C->>I: Submit immutable file reference
  I->>S: Verify hash and size
  I->>D: TX unique key pending outbox
  I-->>C: 202 pending
  D-->>K: Relay event
  K->>W: Replayable invoice event
  W->>D: Inbox claim
  W->>G: Submit with provider idempotency ID
  alt Confirmed
    G-->>W: Government reference
    W->>D: Save accepted and audit
  else Timeout
    W->>D: Mark UNKNOWN
    W->>G: Query prior status
  end
```

### API design, validation and versioning

- `POST /v1/invoices {idempotencyKey,documentRef,metadata} → 202 {submissionId,state=PENDING}`
- `GET /v1/invoices/{id}/status → {state,govReference?,version}`
- `POST /v1/invoices/{id}/reconcile → 202 (admin scope)`

Use tenant-scoped identity, stable `Idempotency-Key` on mutating requests, a correlation ID, API versioning, bounded payload sizes, and an explicit 400/401/403/404/409/429/5xx error contract. Return **202 Accepted** only after durable acceptance when processing is asynchronous; a 202 does not mean the downstream task completed.

### Data relationship diagram

```mermaid
erDiagram
  TENANT ||--o{ INVOICE : owns
  INVOICE ||--o{ SUBMISSION_ATTEMPT : retries
  INVOICE ||--o{ INVOICE_AUDIT : tracks
  INVOICE ||--o{ OUTBOX_EVENT : emits
  INVOICE {
    string invoice_id PK
    string document_uri
    string hash
    string state
  }
  SUBMISSION_ATTEMPT {
    string attempt_id PK
    string provider
    string outcome
  }
```

**Interpretation:** The authoritative record and its child records have explicit relationships; enforce unique business keys with the database, not only application checks.

### Data model and indexing

- `invoice(tenant_id,invoice_id PK,content_hash,document_uri,status,version,gov_reference)`
- `submission_attempt(attempt_id PK,invoice_id,provider,code,next_retry_at)`
- `inbox(source,event_id,hash,PK(source,event_id))`
- `outbox(event_id PK,invoice_id,type,payload_ref,state)`
- `audit(id PK,invoice_id,transition,time,actor)`

For the chosen SQL database, add indexes for `(tenant_id, created_at DESC, id)` where pagination is common, status-and-retry indexes for workers, and explicit UNIQUE constraints for business identifiers. A schema is conceptual until reviewed against selected PostgreSQL/MySQL/Oracle dialect, isolation and volume.

## Write consistency and business invariants

Accept invoice metadata and outbox atomically with unique tenant+idempotency key; store large immutable bytes separately and verify checksum before accepting.

**ACID scope:** A local `@Transactional` method protects only participating database resources; it does **not** atomically commit Kafka offsets, object-store bytes or remote APIs. Commit the authoritative state and an outbox row in the same local transaction, publish later, dedupe at consumer, and reconcile ambiguous external outcomes. In PostgreSQL, use constraints and conditional updates under the appropriate isolation level; serialization errors require retrying the whole operation.

## Load balancing, data partitioning and caching

**Load balancing / routing.** External L7 load balancer sends traffic to stateless Spring Boot replicas across at least two failure domains. Apply health and readiness checks, enforce max concurrency and timeouts; do not assume the database scales merely because API replicas scale.

**Partition / shard key.** Partition Kafka events by invoiceId; isolate countries/providers into bounded worker pools; DB shards by tenantId only when necessary. Use stable routing and a migration plan for re-sharding; inspect hot keys, cross-shard queries, tenant isolation and replication lag before adding shards.

**Cache behavior.** Cache country rules/version and static onboarding JSON; do NOT cache authoritative submission state without version/TTL policy. Track hit rate, staleness budget, negative caching and stampede protection. Cache state is never a replacement for a DB uniqueness invariant.

### Failure handling and state evolution

```mermaid
stateDiagram-v2
  [*] --> UPLOADED
  UPLOADED --> VALIDATED: checksum pass
  UPLOADED --> REJECTED: invalid
  VALIDATED --> PENDING: DB commit
  PENDING --> SUBMITTING: worker claim
  SUBMITTING --> ACCEPTED: provider confirms
  SUBMITTING --> RETRY_WAIT: confirmed transient
  RETRY_WAIT --> SUBMITTING: retry
  SUBMITTING --> UNKNOWN: ambiguous timeout
  UNKNOWN --> ACCEPTED: status confirms
  UNKNOWN --> RECONCILE: unresolved
  RECONCILE --> REJECTED: confirmed rejection
```

**Recovery walkthrough:** The file lives in object storage, transaction metadata in SQL, internal delivery in Kafka and optional legacy integration in Artemis. Unknown government outcomes require reconciliation, not blind retry.

## Availability, fault tolerance and disaster recovery

**Failure path.** Government HTTP 500/timeout: retry bounded with idempotency key; ambiguous outcome → status inquiry/reconciliation, not blind second submission. Artemis consumer stall: inspect DB waits/large message credits.

Set preliminary **RTO 30 minutes and RPO 5 minutes** for regional disaster recovery *unless financial/contractual rules require tighter objectives*. These are planning assumptions, not demonstrated guarantees. For financial and audit-critical committed data, prefer a lower RPO and test the replication/failover strategy. Multi-AZ replicas, backups with restore drills, idempotent consumer replay, DLQs with redacted metadata, and bounded retries are separate protections; configure them explicitly.

**Observability:** request p50/p95/p99, saturation, error rate, cache hits, SQL latency/lock waits, DB pool acquisition, broker lag, failed retries, DLQ depth, consumer rebalance and business invariant violations. SLO burn-rate alerts should map to customer impact.

## Security and privacy

mTLS/OAuth2 client credentials per country provider; envelope encryption/KMS, tenant isolation, redact invoice PII from DLQ, signed audit. Validate OAuth2/JWT issuer, audience, expiry and scopes; also check resource ownership/tenant authorization at service and query level. Prefer mTLS for internal or regulated integrations, KMS-managed secrets, audit trails and deliberate data retention.

## SOLID-aligned Java / Spring Boot boundaries

```text
api/          Large-ScaleInvoiceSubmissionandGovernmentAPIIntegrationController + request/response records
application/  CommandService + QueryService (business orchestration)
domain/       Aggregate + StateTransitionPolicy + invariant guards
ports/        RepositoryPort, EventPublisherPort, ExternalGatewayPort
adapters/     JpaRepositoryAdapter, KafkaOrArtemisPublisher, HttpGatewayAdapter
config/       Typed @ConfigurationProperties, security, Micrometer metrics
```

**Example seams:** InvoiceIntakeService → ValidationPolicyPort + InvoiceRepository + OutboxPort; SubmissionWorker → GovernmentGateway strategy + RetryPolicy + IdempotencyPort. Controllers have no SQL or broker implementation code; application services depend on ports (DIP); channel/provider variants implement strategies (OCP/LSP); keep ports small (ISP). Put `@Transactional` on an injected application-service method, not a self-invoked private helper.

## Design alternatives and trade-offs

Keeping full 5 MB JSON on Kafka/DB magnifies storage and GC; object-store reference lowers broker costs but introduces integrity/lifecycle coordination.

**Scale evolution:** Start with a stateless Spring Boot service and well-indexed transactional database; add read replicas and Redis after measuring misses, then asynchronous event handlers when external latency dominates, and shard only when an identified single-writer/storage limit requires it. Keep infra complexity proportional to measured requirements, not diagram size.

## Production failure drill

Inject a database restart after response timeout, a worker crash after DB commit but before broker acknowledgement, and an external API timeout after a possible remote success. For each, identify the authoritative record, deduplication key, recovery step and user-visible status. Use a fault-injection runbook; don't claim exactly-once external effects without provider support and reconciliation.

## SDE II interviewer follow-ups

1. Why does DB @Transactional not make government API calls atomic?
2. How would you diagnose TIM event bursts causing row-lock contention and consumer lag?
3. If read load doubles while write load stays flat, which bottleneck or consistency choice changes first?
4. What events and metrics would convince you a retry policy is harming rather than improving reliability?

## References

- [Spring declarative transactions](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative.html)
- [Apache Kafka design and delivery semantics](https://kafka.apache.org/design/)
- [PostgreSQL concurrency and MVCC](https://www.postgresql.org/docs/current/mvcc.html)
- [AWS Well-Architected reliability principles](https://docs.aws.amazon.com/wellarchitected/latest/framework/reliability.html)
