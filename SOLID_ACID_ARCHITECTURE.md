# SOLID architecture and ACID transaction design for the Java interview projects

The handbook's coding exercises and small projects are now organized into **focused packages and Java classes**, rather than a single file per entire application. Each project still intentionally stays small enough to study in an interview.

## What SOLID means here

| Principle | Implemented example | Why |
| --- | --- | --- |
| **S**ingle Responsibility | Chapter 08 `InvoiceController` handles HTTP; `InvoiceService` handles business decisions; `InMemoryInvoiceRepository` handles storage. Chapter 10 splits inbox, retry and bulkhead. | A change to JSON, policy or storage no longer changes a single giant class. |
| **O**pen/Closed | Chapter 12 `PaymentDesign.PaymentStrategy` and Chapter 08 repository abstraction can receive new adapters without rewriting the consumer. | Extend functionality through implementations. |
| **L**iskov Substitution | A `PaymentStrategy` implementation must honor contract semantics (valid receipt or documented failure); a replacement invoice repository must maintain `saveIfAbsent` uniqueness. | Substituted components must preserve expected behavior, not just compile. |
| **I**nterface Segregation | `InvoiceRepository` exposes just `saveIfAbsent` and `find`; payment adapters expose `charge` rather than a giant omnipotent gateway. | Callers shouldn't depend on unused features. |
| **D**ependency Inversion | Spring's constructor-injected `InvoiceService` depends on `InvoiceRepository`, not directly on `ConcurrentHashMap`. | Business decisions can be tested independently of I/O adapters. |

Not every introductory algorithm needs dependency injection or a separate interface. For Chapters 11–12, **one problem or design per file** is preferable to forcing every tiny helper into multiple interfaces. A pattern is justified by a concrete change/concurrency requirement.

## Chapter 08 — Spring REST API structure

```text
examples/ch08-spring-boot/src/main/java/dev/handbook/invoice/
  InvoiceApplication.java          # bootstrap only
  api/
    CreateInvoice.java             # validated input DTO
    InvoiceResponse.java           # output DTO
    InvoiceController.java         # HTTP mapping
    ApiExceptionHandler.java       # ProblemDetail / HTTP 409
  service/
    InvoiceService.java            # business logic + constructor injection
  domain/
    DuplicateInvoiceException.java
  repository/
    InvoiceRepository.java         # small abstraction
    InMemoryInvoiceRepository.java # demo adapter only
  config/
    InvoiceSettings.java
    ReadyLogger.java
```

**Flow:** HTTP → controller → business service → repository interface → in-memory adapter. The adapter is not durable or cluster-wide, and this chapter does **not** claim ACID.

## Chapter 09 — JPA entities, repositories, service transaction boundaries

```text
examples/ch09-transactions-jpa/src/main/java/dev/handbook/jpa/
  JpaLabApplication.java
  entity/
    Invoice.java                   # @Entity + @Version
    IdempotencyRecord.java         # DB unique tenant + request key
    OutboxEvent.java               # persisted event
  repository/
    InvoiceRepository.java
    IdempotencyRepository.java
    OutboxRepository.java
  service/
    InvoiceWriter.java             # rollback, checked exception, dirty checking
    InvoiceSubmissionService.java  # invoice + outbox in one local @Transactional unit
```

### ACID properties in the example

- **Atomicity:** `InvoiceSubmissionService.accept` creates both invoice and outbox record within one `@Transactional` boundary; an injected exception after flushing rolls back **both**. The `AcidTransactionTest` exercises success and rollback.
- **Consistency:** `@Id`, `@Version`, non-null constraints and the `UNIQUE(tenant_id,request_key)` key prevent some invalid states. Any additional domain constraints must be explicitly enforced.
- **Isolation:** Database isolation is determined by the transaction manager, isolation setting, SQL access and the actual DB. H2 tests do **not** prove PostgreSQL/Oracle row locking or serializability. Use Testcontainers with real target database for concurrency phenomena and write skew.
- **Durability:** A transaction commit is managed by the DB, but **in-memory H2 is not a durability test across process restart**. Test durability against persistent PostgreSQL/Oracle storage and intended synchronous commit settings.

A single local database transaction does **not** atomically commit Kafka offsets or a remote government API request. The outbox records the **intent** to publish atomically with the invoice; relay delivery remains at-least-once and consumers must deduplicate.

### Quick run

```bash
mvn -B -ntp -f examples/ch09-transactions-jpa/pom.xml verify
```

## Chapter 10 — Focused reliability components

```text
reliability/
  inbox/Inbox.java                 # process-local duplicate registration
  retry/RetryPolicy.java           # bounded transient retry policy
  retry/TransientFailure.java      # explicit retryable error class
  bulkhead/Bulkhead.java           # semaphore admission control
```

These are distinct reasons to change. They do not pretend to be distributed database/broker solutions.

## Chapter 11 — One algorithm / output drill per class

`src/main/java/dev/handbook/coding/Q*.java` has independently readable examples for Q229–Q246 and Q248. Related string/boxing output cases share one file. Each exercise has a focused `QxxxTest.java` under `src/test`. The HTTP REST implementation for Q247 is in Chapter 08 and its MockMvc tests.

## Chapter 12 — One design package per problem

```text
dev/handbook/design/
  payment/PaymentDesign.java
  parking/ParkingDesign.java
  workflow/WorkflowDesign.java
  snapshot/SnapshotDesign.java
  scheduler/SchedulerDesign.java
  quota/ReadQuotaDesign.java
  booking/BookingDesign.java
  inventory/InventoryDesign.java
  notification/NotificationDesign.java
  music/MusicDesign.java
  pubsub/PubSubDesign.java
  invoice/InvoiceDesign.java
  ratelimit/RateLimitDesign.java
  cache/CacheDesign.java
```

Each has a corresponding `Q249Test`–`Q262Test` and a `Q263Test` for invariant validation. These are intentionally local designs; production booking/inventory, payment and invoice systems require DB constraints, persistent state and distributed coordination.

## Verification and trade-offs

Run all five Maven projects with [GitHub Actions CI](.github/workflows/maven-ci.yml) (Java 17, 21 and 25). Open the **latest** run to establish whether the refactor passes, not an earlier commit's build results.

This organization is an **educational foundation** and not a claim that every exercise has production-grade transactional semantics, security, high availability, or comprehensive integration coverage. Follow up with PostgreSQL Testcontainers, Kafka/Artemis, fault injection, and an explicit architecture decision record for each cross-service consistency choice.


## Chapter 13 — SOLID HLD Order/Invoice example

[Open the runnable Spring Boot project](examples/ch13-hld-order-invoice/README.md) and [HLD chapter](chapters/13-hld/README.md).

```text
api/           OrderController, OrderRequest, OrderReceipt
application/   OrderApplicationService (@Transactional; use-case orchestration)
domain/        OrderAccepted (validated immutable command)
port/          OrderPersistencePort (single atomic persistence capability)
persistence/   JpaOrderPersistenceAdapter, 3 JpaRepository interfaces,
               OrderRow, InvoiceRow, OutboxRow (separate entities)
```

**ACID demonstration:** The database transaction inserts order + invoice + outbox row. JUnit checks atomic commit and injected failure rollback. A composite UNIQUE constraint on tenant/request key enforces idempotency admission, subject to error handling and request hash validation in real services. H2 is only a local integration database and doesn't establish production durability, cross-node correctness or Kafka exactly-once effects. Adapter substitution must preserve the port's all-or-nothing contract.

This is a reference design for HLD04 Order Management and HLD05 Invoice Processing, not an entire production system. A real outbox relay, Kafka/ActiveMQ adapter, country-specific government HTTP integration, and PostgreSQL Testcontainers tests are intentionally not present.


## Chapter 15 — Design patterns and SOLID reference

The [40-question Design Patterns chapter](chapters/15-design-patterns/README.md) explains 17 original Java 17 implementations with UML, sequence diagrams, Spring Boot patterns and trade-offs. The [Maven lab](examples/ch15-design-patterns/README.md) includes separate classes and focused JUnit tests. Use Strategy and Abstract Factory for provider variation, Adapter for legacy government APIs, Proxy for controlled access, Decorator for cross-cutting behavior, State for lifecycle rules, and Facade/Command for orchestrated local work. These abstractions do **not** make remote calls ACID or events exactly once; a database outbox, durable deduplication and reconciliation remain necessary.
