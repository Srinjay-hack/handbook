# HLD 06 — Payment Platform and Ledger

**Interview question Q269 of 278.**

[Chapter 13 overview](README.md) · [Complete handbook](../../README.md)

## Interview scope and assumptions

**Functional requirements.** Initiate payment, authorize/capture/refund, view status, maintain double-entry ledger, reconcile provider webhooks.

**Non-functional requirements and SLOs.** Very low duplicate-charge tolerance; 99.99% core API availability target; ledger balance invariant and auditable lifecycle. Unless indicated, latency goals apply to API admission/read endpoints, not eventual external processing.

**Explicit illustrative sizing — not observed traffic:** 1,000,000 daily active clients × 3 *writes or primary actions per client per day* = **3,000,000 actions/day**. Mean ingress = 34.7 writes/s; peak multiplier 12× gives **416.7 peak writes/s**. Assumed per-record payload = 650 bytes → **1.82 GiB/day raw ingress**, **4.98 TB raw over 2555 days** before replication, indexes, protocol overhead, compression, backups and deletion. Illustrative read-to-write ratio 6:1 → **2500.0 peak reads/s** if traffic spikes together. Recalculate all assumptions with interviewer; storage numbers for file/document cases must distinguish objects from metadata and event payloads.

## Domain-specific component architecture

```mermaid
flowchart LR
  Merchant --> GW[PCI-aware gateway]
  GW --> Pay[Payment orchestration]
  Pay --> Risk[Fraud and risk service]
  Pay --> Ledger[(Double entry ledger SQL)]
  Pay --> PSP[Tokenized PSP adapter]
  PSP --> Provider[Payment provider]
  Ledger --> Outbox[Settlement outbox]
  Outbox --> Kafka[(Settlement events)]
  Kafka --> Recon[Reconciliation worker]
  Recon --> Provider
  Recon --> Ledger
```

**Responsibility map.** API gateway / auth → Payment orchestrator → PCI-isolated token vault / PSP adapter → Transactional ledger DB → Outbox + Kafka settlement events → Fraud/risk service → Reconciliation worker. The diagram is a baseline pattern; the responsibility map and decisions below define the domain-specific deployment. Not every box is necessary at the initial scale.

### Detailed end-to-end request sequence

```mermaid
sequenceDiagram
  participant M as Merchant
  participant P as Payment API
  participant D as Ledger DB
  participant G as PSP
  participant R as Reconciliation
  M->>P: Authorize amount with idempotency key
  P->>D: Persist PENDING + request key
  P->>G: PSP authorize using stable key
  alt Definitive success
    G-->>P: Provider reference
    P->>D: Post balanced entries + state
    P-->>M: Authorized receipt
  else Timeout with unknown outcome
    P->>D: Mark outcome UNKNOWN
    P-->>M: Pending reconciliation
    R->>G: Query same provider reference
    R->>D: Finalize exactly one ledger posting
  end
```

### API design, validation and versioning

- `POST /v1/payments {amountMinor,currency,merchant,idempotencyKey} → 201/202`
- `POST /v1/payments/{id}/capture {amountMinor} → 202`
- `POST /v1/payments/{id}/refunds {amountMinor,idempotencyKey} → 202`
- `GET /v1/payments/{id} → state,amount,providerRef`

Use tenant-scoped identity, stable `Idempotency-Key` on mutating requests, a correlation ID, API versioning, bounded payload sizes, and an explicit 400/401/403/404/409/429/5xx error contract. Return **202 Accepted** only after durable acceptance when processing is asynchronous; a 202 does not mean the downstream task completed.

### Data relationship diagram

```mermaid
erDiagram
  MERCHANT ||--o{ PAYMENT : initiates
  PAYMENT ||--o{ PAYMENT_ATTEMPT : tries
  PAYMENT ||--o{ LEDGER_ENTRY : posts
  PAYMENT ||--o{ REFUND : reverses
  PAYMENT {
    string payment_id PK
    string merchant_id FK
    string idempotency_key
    string status
  }
  LEDGER_ENTRY {
    string entry_id PK
    string transaction_id
    int debit_minor
    int credit_minor
  }
```

**Interpretation:** The authoritative records and their relationships are shown separately from the component architecture; define uniqueness and retention on the chosen storage engine.

### Data model and indexing

- `payment(id PK,merchant_id,amount_minor,currency,status,version,idempotency_key UNIQUE per merchant)`
- `ledger_entry(id PK,txn_id,account_id,debit_minor,credit_minor)`
- `provider_attempt(id PK,payment_id,provider,request_key,result)`
- `outbox(event_id PK,payment_id,type)`

For the chosen SQL database, add indexes for `(tenant_id, created_at DESC, id)` where pagination is common, status-and-retry indexes for workers, and explicit UNIQUE constraints for business identifiers. A schema is conceptual until reviewed against selected PostgreSQL/MySQL/Oracle dialect, isolation and volume.

## Write consistency and business invariants

Transaction posts balanced debit/credit ledger entries and payment state; enforce sum(debits)=sum(credits) per financial posting at service/DB boundary; provider authorization is separate idempotent step.

**ACID scope:** A local `@Transactional` method protects only participating database resources; it does **not** atomically commit Kafka offsets, object-store bytes or remote APIs. Commit the authoritative state and an outbox row in the same local transaction, publish later, dedupe at consumer, and reconcile ambiguous external outcomes. In PostgreSQL, use constraints and conditional updates under the appropriate isolation level; serialization errors require retrying the whole operation.

## Load balancing, data partitioning and caching

**Load balancing / routing.** External L7 load balancer sends traffic to stateless Spring Boot replicas across at least two failure domains. Apply health and readiness checks, enforce max concurrency and timeouts; do not assume the database scales merely because API replicas scale.

**Partition / shard key.** Shard payment commands by merchantId/paymentId with unique idempotency namespace. Ledger consistency may require co-locating posting accounts or explicit cross-shard transaction design. Use stable routing and a migration plan for re-sharding; inspect hot keys, cross-shard queries, tenant isolation and replication lag before adding shards.

**Cache behavior.** Cache non-authoritative merchant settings; balances and payment state must use strongly consistent source or versioned projections. Track hit rate, staleness budget, negative caching and stampede protection. Cache state is never a replacement for a DB uniqueness invariant.

### Failure and recovery diagram

```mermaid
stateDiagram-v2
  [*] --> PENDING
  PENDING --> AUTHORIZING: submit to PSP
  AUTHORIZING --> AUTHORIZED: provider confirms
  AUTHORIZING --> DECLINED: definite decline
  AUTHORIZING --> UNKNOWN: timeout
  UNKNOWN --> AUTHORIZED: reconciliation confirms
  UNKNOWN --> DECLINED: reconciliation confirms decline
  AUTHORIZED --> CAPTURED: capture
  CAPTURED --> PARTIAL_REFUND: partial refund
  PARTIAL_REFUND --> REFUNDED: remainder refunded
  CAPTURED --> REFUNDED: full refund
```

**Recovery walkthrough:** Ledger correctness is a database invariant; external PSP calls cannot join that local transaction. Reconciliation resolves ambiguous outcomes, and webhook replay must deduplicate by provider reference.

## Availability, fault tolerance and disaster recovery

**Failure path.** Capture provider succeeded but local response lost: query provider reference, reconcile and avoid duplicate capture. DLQ financial events require manual-safe workflow.

Set preliminary **RTO 30 minutes and RPO 5 minutes** for regional disaster recovery *unless financial/contractual rules require tighter objectives*. These are planning assumptions, not demonstrated guarantees. For financial and audit-critical committed data, prefer a lower RPO and test the replication/failover strategy. Multi-AZ replicas, backups with restore drills, idempotent consumer replay, DLQs with redacted metadata, and bounded retries are separate protections; configure them explicitly.

**Observability:** request p50/p95/p99, saturation, error rate, cache hits, SQL latency/lock waits, DB pool acquisition, broker lag, failed retries, DLQ depth, consumer rebalance and business invariant violations. SLO burn-rate alerts should map to customer impact.

## Security and privacy

PCI scope reduction, tokenize card data, HSM/KMS, least privilege, tamper-evident audit, SCA where applicable, replay-protected webhooks. Validate OAuth2/JWT issuer, audience, expiry and scopes; also check resource ownership/tenant authorization at service and query level. Prefer mTLS for internal or regulated integrations, KMS-managed secrets, audit trails and deliberate data retention.

## SOLID-aligned Java / Spring Boot boundaries

```text
api/          PaymentPlatformandLedgerController + request/response records
application/  CommandService + QueryService (business orchestration)
domain/       Aggregate + StateTransitionPolicy + invariant guards
ports/        RepositoryPort, EventPublisherPort, ExternalGatewayPort
adapters/     JpaRepositoryAdapter, KafkaOrArtemisPublisher, HttpGatewayAdapter
config/       Typed @ConfigurationProperties, security, Micrometer metrics
```

**Example seams:** PaymentApplicationService → LedgerPort, ProviderPort, IdempotencyPort, FraudPolicy; ProviderPort implementations behind adapters; no pan-provider catch-all exception. Controllers have no SQL or broker implementation code; application services depend on ports (DIP); channel/provider variants implement strategies (OCP/LSP); keep ports small (ISP). Put `@Transactional` on an injected application-service method, not a self-invoked private helper.

## Design alternatives and trade-offs

Two-phase commit between PSP and DB is generally unavailable; Saga+reconciliation adds complexity but accurately models external side effects.

**Scale evolution:** Start with a stateless Spring Boot service and well-indexed transactional database; add read replicas and Redis after measuring misses, then asynchronous event handlers when external latency dominates, and shard only when an identified single-writer/storage limit requires it. Keep infra complexity proportional to measured requirements, not diagram size.

## Production failure drill

Inject a database restart after response timeout, a worker crash after DB commit but before broker acknowledgement, and an external API timeout after a possible remote success. For each, identify the authoritative record, deduplication key, recovery step and user-visible status. Use a fault-injection runbook; don't claim exactly-once external effects without provider support and reconciliation.

## SDE II interviewer follow-ups

1. What exactly enforces double-entry invariants under concurrent requests?
2. How can retries distinguish ambiguous capture from a definite decline?
3. If read load doubles while write load stays flat, which bottleneck or consistency choice changes first?
4. What events and metrics would convince you a retry policy is harming rather than improving reliability?

## References

- [Spring declarative transactions](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative.html)
- [Apache Kafka design and delivery semantics](https://kafka.apache.org/design/)
- [PostgreSQL concurrency and MVCC](https://www.postgresql.org/docs/current/mvcc.html)
- [AWS Well-Architected reliability principles](https://docs.aws.amazon.com/wellarchitected/latest/framework/reliability.html)
