# Chapter 13 — High-Level System Design (HLD) Interview Handbook

**15 new HLD interview problems · Q264–Q278 · Java/Spring Boot, Kafka, ActiveMQ, distributed data and production reliability**

[Return to handbook](../../README.md) · [All 438 interview prompts](../../QUESTIONS.md) · [LLD Chapter 12](../12-low-level-system-design.md) · [SOLID Order/Invoice Spring Boot project](../../examples/ch13-hld-order-invoice/README.md)

> **Chapter status:** All 15 HLD case studies are authored. Figures are **explicit interview assumptions**, not real traffic/capacity measurements. Mermaid diagrams and code boundaries are conceptual until implemented and load-tested. The Spring Boot sample implements a small local SQL transaction and does **not** claim a deployed Kafka/Artemis/outbox relay or cross-system ACID transaction. The 263-question original core handbook is unchanged in numbering; these 15 extend it as **Q264–Q278**.

## How to read the expanded diagrams

Every HLD case study now contains **four distinct Mermaid diagrams**, with domain-specific services, data, state transitions and failure modes rather than an identical API → DB → broker picture.

| Diagram | What to look for | Interview explanation |
| --- | --- | --- |
| **1. Component architecture** | Actual actors, load balancers, caches, storage, brokers, worker pools, provider-specific services and control planes. | Which component owns each responsibility, where scaling happens, and what can fail independently. |
| **2. Request/sequence flow** | Who calls whom, ordering of durable commits, ACK/202 boundaries, optimistic conflicts, alternative branches and retries. | Walk one real request end-to-end, including the timeout path and whether an action can repeat. |
| **3. Data relationship / ER diagram** | Entities, child records, IDs, uniqueness, cursors, ledger entries, versions or leases. | Which consistency invariants the source-of-truth storage must enforce. |
| **4. Failure/state diagram** | Retry and DLQ, timeout ambiguity, stale leaders, booking expiration, provider reconciliation, recovery and terminal states. | What the system does when a process crashes *after* a durable side effect but *before* ACK/response. |

### Quick visual study route

Start with [Invoice Processing](05-invoice-processing.md) for the separation of object storage, SQL, Kafka, Artemis, government integration and reconciliation. Compare it with [Order Management](04-order-management.md), where supplier acknowledgements and amendment ordering dominate. Then study [Ticket Booking](07-ticket-booking.md) to see a conditional seat claim and hold expiry; [Payment](06-payment-platform.md) for ledger versus PSP side effects; and [Kafka-like Broker](15-kafka-like-broker.md) for leader/replica/ISR architecture that **does not** belong inside a generic Spring service topology.

**Diagram notation:** Rectangles represent processes/services, cylinders indicate authoritative or derived stores, solid arrows show control/data flow, dashed arrows indicate miss/fallback where drawn. A conceptual relationship line in an ER diagram does not automatically define a foreign-key constraint; the associated schema and constraints must be implemented explicitly. Architecture sketches are illustrative designs, not screenshots of deployed production systems.

### Five-step HLD explanation practice

1. Point to the **source of truth** and name the consistency invariant.
2. Trace the **success path** through every network and persistence boundary.
3. Mark the **durable ACK point**, then crash the caller or worker immediately after that point.
4. Trace the **retry/recovery path** and show how idempotency, fencing or reconciliation makes duplicates safe.
5. Recompute peak RPS/storage from the assumptions and explain which component or shard becomes hot first.

## HLD interview questions and design walkthroughs

| Question | System design problem | Primary interview challenge |
| --- | --- | --- |
| Q264 | [URL Shortener](01-url-shortener.md) | ID generation, redirect hot keys, caching |
| Q265 | [Distributed Rate Limiter](02-distributed-rate-limiter.md) | Token buckets and exact global limits |
| Q266 | [Notification Platform](03-notification-platform.md) | Fan-out, retry policy and provider adapters |
| Q267 | [B2B Order Management](04-order-management.md) | PO/POR/POC workflows, buyer/supplier, transactional outbox |
| Q268 | [Invoice Processing / Government APIs](05-invoice-processing.md) | 5 MB invoices, government API, Kafka/Artemis and DLQs |
| Q269 | [Payment Platform and Ledger](06-payment-platform.md) | Ledger correctness, provider reconciliation and financial idempotency |
| Q270 | [High-Concurrency Ticket Booking](07-ticket-booking.md) | Seat reservation, expiry, payment Sagas, hot events |
| Q271 | [Distributed File Upload](08-distributed-file-upload.md) | Multipart upload, object storage, scanning and lifecycle |
| Q272 | [API Gateway and Authentication](09-api-gateway.md) | JWT/OAuth2, WAF, routing, multi-AZ edge |
| Q273 | [Distributed Cache](10-distributed-cache.md) | Cache sharding, leader epochs, TTL and eviction |
| Q274 | [Real-Time Chat and Presence](11-realtime-chat.md) | WebSockets, per-chat ordering and offline replay |
| Q275 | [Logging and Observability Pipeline](12-logging-observability.md) | High-throughput logs, cost-effective indexing and retention |
| Q276 | [E-Commerce Marketplace](13-ecommerce-marketplace.md) | Cart/checkout, inventory and eventual projections |
| Q277 | [Distributed Job Scheduler](14-distributed-job-scheduler.md) | Leases, fencing, worker retries and cancellation |
| Q278 | [Kafka-like Distributed Messaging Broker](15-kafka-like-broker.md) | Partition logs, ISR, consumer groups and broker failover |

## HLD vs LLD — how to approach

**HLD** begins with workloads, SLOs, traffic shape, fault domains, consistency model, data ownership, infrastructure, storage decisions, and trade-offs. It asks *which services/databases/queues, how they interact, where failure happens, and why each is needed*.

**LLD** drills into a bounded component: class/interface diagrams, state machine, API methods, synchronization, implementation details, test seams, and SOLID. The Chapter 13 documents include a *minimal* LLD layering section so that HLD translates to code without collapsing everything into a single source file.

### HLD 45-minute interview script

1. **Minutes 0–5 — Requirements:** name top 3 user journeys, must-have API semantics, assumptions, out-of-scope features, RPO/RTO.
2. **Minutes 5–10 — Back-of-envelope:** DAU, requests per user, average/peak RPS, read/write ratio, payload size, raw storage, data replication/index/backups.
3. **Minutes 10–20 — Core architecture:** edge/LB → stateless service → source-of-truth DB → cache and asynchronous messaging, drawn as Mermaid.
4. **Minutes 20–30 — Deep dive:** transactional boundary, idempotency, data model, shard key, hot-key behavior, multi-AZ replica topology.
5. **Minutes 30–40 — Failure design:** broker replay, crash-after-commit, poison messages, connection pool exhaustion, AZ failover, cache stale reads.
6. **Minutes 40–45 — Alternatives:** cost, complexity, latency, availability vs consistency, observability and phased deployment.

## Shared capacity-estimation framework

The 15 documents use the same **editable assumptions** to avoid invented usage numbers:

```text
daily writes = daily active clients × write actions / client / day
average write RPS = daily writes / 86,400
peak write RPS = average write RPS × burst multiplier
peak read RPS = peak write RPS × read:write ratio
raw bytes/day = daily writes × assumed payload bytes
raw retention bytes = raw bytes/day × retention days
```

**Never treat raw bytes as final provisioned storage.** Add compaction, indexes, WAL, broker retention, replica copies, backup/PITR, object-storage overhead and query history. Also distinguish traffic from logical writes (one request may fan out into several events and database operations). For a financial or regulated system, assess backup restore testing, legal retention and a business-specific RPO; the illustrative defaults in the case studies are not guarantees.

## Architecture decision matrix

| Concern | Simple baseline | When to introduce extra complexity |
| --- | --- | --- |
| Read traffic | SQL + indexes | Add Redis/CDN after measuring hot keys and required staleness |
| Slow external work | Synchronous HTTP with timeout | Persist accepted state + outbox + broker worker when acceptance latency must be isolated |
| Duplicate business events | UNIQUE key + local transaction | Durable inbox/outbox and provider reconciliation for replay across brokers/API |
| Data growth | One primary + replicas | Shard after observing a primary throughput/storage/hot-tenant ceiling |
| Multi-AZ | Stateless replicas + managed DB failover | Multi-region only with clear RPO/RTO and conflict strategy |
| Work prioritization | One bounded queue | Dedicated high-priority topics, worker pools and admission control |
| Security | OAuth2 JWT validation + tenant auth | mTLS, field security, stronger key isolation, audited controls as needed |

## Java / Spring Boot / SOLID executable reference

[**Order + Invoice sample project**](../../examples/ch13-hld-order-invoice/README.md) implements:

```text
api/ OrderController + records
  → application/ OrderApplicationService (@Transactional)
    → port/ OrderPersistencePort
      → persistence/ JpaOrderPersistenceAdapter
        → OrderRow + InvoiceRow + OutboxRow and Spring Data repositories
```

Run `mvn -f examples/ch13-hld-order-invoice/pom.xml verify`. The tests exercise atomic commit, rollback and database uniqueness with H2; **do not claim PostgreSQL isolation or government-API atomicity** from those tests. The handbook's GitHub Actions matrix checks this project on Java 17, 21 and 25.

**SOLID principles:** controller owns HTTP semantics (SRP), application service uses a small persistence contract (DIP/ISP), adapter can be replaced under the same semantics (LSP/OCP), and independently versioned payment/supplier/notification integrations should implement separate ports. No huge all-in-one service.

## Order and invoice architectures — deeper interview priorities

**Order Management:** buyers/suppliers, purchase orders, change orders, acknowledgments, approval rules, inventory and invoice linkages. Use an orderId-keyed Kafka stream for per-order event order, DB optimistic version for edits, and a durable outbox for supplier notifications. Isolate ActiveMQ Artemis JMS integration behind an adapter when suppliers need a queue/topic rather than Kafka partition semantics.

**Invoice Management:** validate 5-MB documents, separate object bytes from metadata, country-specific gateway adapters using OAuth2 client credentials/mTLS, short local DB transactions, retries with jitter and DLQ after bounded exhaustion. A government API timeout can mean the remote side **accepted** the invoice; reconcile by stable idempotency/government reference, not an unbounded blind resend. During TIM/ActiveOrders event bursts, measure DB row blockers, Hikari wait, consumer lag and Artemis large-message flow control separately.

## Practice questions (SDE II)

- Explain how your HLD changes when writes rise 10× but tenant count stays constant.
- Walk through **DB commit succeeds, Kafka offset commit fails** and show exactly where idempotency lives.
- Show the difference between **consumer group offsets**, **JMS durable subscriptions** and SQL transactional commit.
- Calculate raw object/event retention for 5-MB invoices with your assumed daily volumes; propose object-store reference messages.
- Defend why cached availability or invoice status cannot replace an authoritative conditional write.
- Define failure domains and restore evidence needed before claiming 99.99% availability or RPO=0.

## Primary references

- [Spring transaction model](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative.html)
- [Kafka design and semantics](https://kafka.apache.org/design/)
- [PostgreSQL concurrency control](https://www.postgresql.org/docs/current/mvcc.html)
- [ActiveMQ Artemis documentation](https://activemq.apache.org/components/artemis/documentation/latest/)
- [AWS Well-Architected — Reliability](https://docs.aws.amazon.com/wellarchitected/latest/framework/reliability.html)

**Chapter 13 progress:** All 15 HLD case studies are authored (Q264–Q278). The full handbook now contains 438 questions across 15 chapters, including DSA and design patterns. Authored content is distinct from fully compiled Markdown snippets, passing CI across all versions, or real distributed integration tests.
