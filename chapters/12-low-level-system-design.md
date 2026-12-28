# Chapter 12 — Low-Level Design & System Design (SDE II)

**Q249–Q263 · 15 deep interview answers · Mermaid architecture + class diagrams · Java 17 / JUnit lab**

[Handbook README](../README.md) · [263-question index](../QUESTIONS.md) · [Chapter 11](11-java-coding-output-drills.md) · [Java/JUnit DesignLab](../examples/ch12-system-design/README.md)

## Scope and engineering honesty

This is the **final chapter of the original 263-question Java/LLD track**. For the 15 additional high-level system designs, see [Chapter 13](13-hld/README.md). Each design includes requirements, invariants, a Mermaid architecture diagram and class diagram, Java reference implementation pointers, scaling/concurrency/failure analysis, follow-up and test cases. The diagrams show illustrative **conceptual** interfaces; the exact runnable signatures and classes are defined in [topic-specific Java packages](../examples/ch12-system-design/src/main/java/dev/handbook/design).

The sample is deliberately **single-JVM**. Synchronized maps, semaphores and in-memory logs do **not** provide database durability, global inventory consistency, broker replay guarantees, distributed lease fencing or exactly-once external payment. Production implementations require transactions and constraints, durable outbox/inbox, distributed quotas and failure-injection integration tests. Java source and JUnit tests are authored but **not yet run in this environment**.

## Interview approach in 45 minutes

1. **0–5 min — Clarify:** functional requirements, scale assumptions, read/write ratio, latency goal, single node vs multiple replicas.
2. **5–10 min — Define invariants:** who may mutate state, double-booking, idempotency, monotonic versions, deadline and consistency guarantees.
3. **10–20 min — Design APIs/model:** interfaces, aggregate boundaries, DB tables, state transitions, extensibility patterns.
4. **20–30 min — Implement core logic:** a small runnable happy path plus invalid-input and concurrency tests.
5. **30–40 min — Scale and recover:** partitions, contention, transaction boundaries, retries, failover, backpressure and observability.
6. **40–45 min — Trade-offs:** explicit constraints, alternatives, bottlenecks and deployment plan.

## Question index

- Q249. Design a payment strategy registry supporting multiple payment providers.
- Q250. Design a parking lot with extensible allocation and pricing.
- Q251. Design a workflow engine with sequential and parallel task execution.
- Q252. Design a snapshot-aware key-value store with historical reads.
- Q253. Design a job scheduler with timeout and eviction.
- Q254. Design a database-backed service with a strict concurrent-read quota.
- Q255. Design a ticket booking service that prevents double booking.
- Q256. Design a multi-store food ordering system with consistent stock reservations.
- Q257. Design a notification service with retry and channel adapters.
- Q258. Design a music player with shuffle without repeats and playback history.
- Q259. Design a distributed pub-sub service with subscription and delivery semantics.
- Q260. Design an invoice submission pipeline with audit history and deduplication.
- Q261. Design a rate limiter and explain local versus distributed state.
- Q262. Design an LRU/TTL cache and explain synchronization choices.
- Q263. For each design, identify invariants, interfaces, data model, concurrency hazards, failure recovery and test cases.

## Q249. Design a payment strategy registry supporting multiple payment providers.

### Functional requirements and API
Use a provider interface, immutable map and orchestrator. External SDK adapter owns network semantics; business service supplies stable idempotency key.

### Non-functional requirements
Correct under concurrent access, observable failures, explicit timeouts/admission control, versioned contract, and a documented recovery path. Production SLIs: p95/p99, error rate, throughput, queue depth and data consistency violations.

### Core invariant
Provider registered and request validated before a charge; no implicit fallback on unknown provider.

### Design patterns
Strategy, Registry, Adapter.

### Architecture diagram
```mermaid
flowchart LR
  Client[Client or upstream] --> API[PaymentRegistry API]
  API --> Core[PaymentRegistry core]
  Core --> State[(State or repository)]
  Core --> Dependency[External adapter or worker]
```

### Class diagram
```mermaid
classDiagram
  class PaymentRegistry {
    +execute()
    +validate()
  }
  class Repository {
    +load()
    +save()
  }
  class Adapter {
    +invoke()
  }
  PaymentRegistry --> Repository
  PaymentRegistry --> Adapter
```

### Data model and implementation

**Runnable model:** [PaymentDesign.java](../examples/ch12-system-design/src/main/java/dev/handbook/design/payment/PaymentDesign.java); [JUnit test](../examples/ch12-system-design/src/test/java/dev/handbook/design/Q249Test.java).

The [topic-specific Java packages](../examples/ch12-system-design/src/main/java/dev/handbook/design) contains the Java 17 **PaymentRegistry** reference implementation, with matching [Q-numbered JUnit tests](../examples/ch12-system-design/src/test/java/dev/handbook/design). This version models one JVM; use the production design notes before deploying.

```java
// Focused Java 17 API sketch
// Reference model: PaymentDesign.PaymentRegistry
// Use a provider interface, immutable map and orchestrator. External SDK adapter owns network semantics; business service supplies stable idempotency key.
```

### Concurrency and consistency boundary
An in-memory registry is safe to share, but exactly-once charges require provider idempotency and durable reconciliation.

### Complexity, scaling and trade-offs
Hash lookup O(1) expected; external latency dominates. Config changes should be versioned.

### Failure recovery and production example
Provider timeout after successful charge creates ambiguous outcome; reconcile with provider reference. Retry only with clear idempotency and deadline rules; preserve audit/metrics and have a rollback/reconciliation path.

### Interview traps
A class diagram or successful local thread test does not establish distributed correctness; identify the database or broker guarantee explicitly. Prefer a simple reliable state machine before choosing complex patterns.

### Interview follow-up
How would you add tenant routing, credential rotation and a circuit breaker?

### Test cases
Happy path; invalid input; state transition and duplicate ID; concurrent requests to same resource; failure during dependency call; retry; process restart or persistence recovery (requires real infrastructure).


---

## Q250. Design a parking lot with extensible allocation and pricing.

### Functional requirements and API
Choose the smallest compatible spot; allocation and occupancy update occur atomically per lot. Compute the injected price **before** removing occupancy, so a pricing exception does not lose the active ticket.

### Non-functional requirements
Correct under concurrent access, observable failures, explicit timeouts/admission control, versioned contract, and a documented recovery path. Production SLIs: p95/p99, error rate, throughput, queue depth and data consistency violations.

### Core invariant
Each spot is linked to at most one active ticket, and exit cannot be billed twice.

### Design patterns
Strategy, Aggregate, Repository.

### Architecture diagram
```mermaid
flowchart LR
  Client[Client or upstream] --> API[ParkingLot API]
  API --> Core[ParkingLot core]
  Core --> State[(State or repository)]
  Core --> Dependency[External adapter or worker]
```

### Class diagram
```mermaid
classDiagram
  class ParkingLot {
    +execute()
    +validate()
  }
  class Repository {
    +load()
    +save()
  }
  class Adapter {
    +invoke()
  }
  ParkingLot --> Repository
  ParkingLot --> Adapter
```

### Data model and implementation

**Runnable model:** [ParkingDesign.java](../examples/ch12-system-design/src/main/java/dev/handbook/design/parking/ParkingDesign.java); [JUnit test](../examples/ch12-system-design/src/test/java/dev/handbook/design/Q250Test.java).

The [topic-specific Java packages](../examples/ch12-system-design/src/main/java/dev/handbook/design) contains the Java 17 **ParkingLot** reference implementation, with matching [Q-numbered JUnit tests](../examples/ch12-system-design/src/test/java/dev/handbook/design). This version models one JVM; use the production design notes before deploying.

```java
// Focused Java 17 API sketch
// Reference model: ParkingDesign.ParkingLot
// Choose smallest compatible spot; allocation and occupancy update occur atomically per lot. Pricing is injected.
```

### Concurrency and consistency boundary
Local synchronized state cannot coordinate gates on different pods; use database occupancy constraints.

### Complexity, scaling and trade-offs
Scan O(S), ticket retrieval O(1); indexed free-spot sets improve large garages.

### Failure recovery and production example
Two entrance gates race for last fitting spot; one must fail. Retry only with clear idempotency and deadline rules; preserve audit/metrics and have a rollback/reconciliation path.

### Interview traps
A class diagram or successful local thread test does not establish distributed correctness; identify the database or broker guarantee explicitly. Prefer a simple reliable state machine before choosing complex patterns.

### Interview follow-up
How would you implement accessible spots and time-based demand pricing?

### Test cases
Happy path; invalid input; state transition and duplicate ID; concurrent requests to same resource; failure during dependency call; retry; process restart or persistence recovery (requires real infrastructure).


---

## Q251. Design a workflow engine with sequential and parallel task execution.

### Functional requirements and API
Validate graph, build dependency futures, then schedule each task when all prerequisites complete. Persist attempts and output in real engine.

### Non-functional requirements
Correct under concurrent access, observable failures, explicit timeouts/admission control, versioned contract, and a documented recovery path. Production SLIs: p95/p99, error rate, throughput, queue depth and data consistency violations.

### Core invariant
Tasks must run only after dependencies, and dependency graph must be acyclic.

### Design patterns
DAG, Composite, Executor, State machine.

### Architecture diagram
```mermaid
flowchart LR
  Client[Client or upstream] --> API[Workflow API]
  API --> Core[Workflow core]
  Core --> State[(State or repository)]
  Core --> Dependency[External adapter or worker]
```

### Class diagram
```mermaid
classDiagram
  class Workflow {
    +execute()
    +validate()
  }
  class Repository {
    +load()
    +save()
  }
  class Adapter {
    +invoke()
  }
  Workflow --> Repository
  Workflow --> Adapter
```

### Data model and implementation

**Runnable model:** [WorkflowDesign.java](../examples/ch12-system-design/src/main/java/dev/handbook/design/workflow/WorkflowDesign.java); [JUnit test](../examples/ch12-system-design/src/test/java/dev/handbook/design/Q251Test.java).

The [topic-specific Java packages](../examples/ch12-system-design/src/main/java/dev/handbook/design) contains the Java 17 **Workflow** reference implementation, with matching [Q-numbered JUnit tests](../examples/ch12-system-design/src/test/java/dev/handbook/design). This version models one JVM; use the production design notes before deploying.

```java
// Focused Java 17 API sketch
// Reference model: WorkflowDesign.Workflow
// Validate graph, build dependency futures, then schedule each task when all prerequisites complete. Persist attempts and output in real engine.
```

### Concurrency and consistency boundary
Validate the complete DAG before running any tasks. Once execution starts, side effects are not rolled back on sibling failure; add compensation and idempotency.

### Complexity, scaling and trade-offs
Critical-path latency bounds runtime; fan-out must be bounded to protect downstream services.

### Failure recovery and production example
Deploy only after configuration generation and both parallel validations complete. Retry only with clear idempotency and deadline rules; preserve audit/metrics and have a rollback/reconciliation path.

### Interview traps
A class diagram or successful local thread test does not establish distributed correctness; identify the database or broker guarantee explicitly. Prefer a simple reliable state machine before choosing complex patterns.

### Interview follow-up
How would you resume a partially finished workflow after coordinator crash?

### Test cases
Happy path; invalid input; state transition and duplicate ID; concurrent requests to same resource; failure during dependency call; retry; process restart or persistence recovery (requires real infrastructure).


---

## Q252. Design a snapshot-aware key-value store with historical reads.

### Functional requirements and API
Maintain revisioned per-key NavigableMap and floorEntry; serialize revision assignment.

### Non-functional requirements
Correct under concurrent access, observable failures, explicit timeouts/admission control, versioned contract, and a documented recovery path. Production SLIs: p95/p99, error rate, throughput, queue depth and data consistency violations.

### Core invariant
Historical snapshot sees last value whose revision <= requested revision.

### Design patterns
MVCC, Version log.

### Architecture diagram
```mermaid
flowchart LR
  Client[Client or upstream] --> API[SnapshotStore API]
  API --> Core[SnapshotStore core]
  Core --> State[(State or repository)]
  Core --> Dependency[External adapter or worker]
```

### Class diagram
```mermaid
classDiagram
  class SnapshotStore {
    +execute()
    +validate()
  }
  class Repository {
    +load()
    +save()
  }
  class Adapter {
    +invoke()
  }
  SnapshotStore --> Repository
  SnapshotStore --> Adapter
```

### Data model and implementation

**Runnable model:** [SnapshotDesign.java](../examples/ch12-system-design/src/main/java/dev/handbook/design/snapshot/SnapshotDesign.java); [JUnit test](../examples/ch12-system-design/src/test/java/dev/handbook/design/Q252Test.java).

The [topic-specific Java packages](../examples/ch12-system-design/src/main/java/dev/handbook/design) contains the Java 17 **SnapshotStore** reference implementation, with matching [Q-numbered JUnit tests](../examples/ch12-system-design/src/test/java/dev/handbook/design). This version models one JVM; use the production design notes before deploying.

```java
// Focused Java 17 API sketch
// Reference model: SnapshotDesign.SnapshotStore
// Maintain revisioned per-key NavigableMap and floorEntry; serialize revision assignment.
```

### Concurrency and consistency boundary
In-process lock gives consistent revision point; cross-node snapshots require transactional coordination.

### Complexity, scaling and trade-offs
Per-write/read O(log V) for versions per key; unbounded history needs retention.

### Failure recovery and production example
Admin updates JSON config while an onboarding request reads its original snapshot. Retry only with clear idempotency and deadline rules; preserve audit/metrics and have a rollback/reconciliation path.

### Interview traps
A class diagram or successful local thread test does not establish distributed correctness; identify the database or broker guarantee explicitly. Prefer a simple reliable state machine before choosing complex patterns.

### Interview follow-up
How do you garbage collect old versions without violating active snapshots?

### Test cases
Happy path; invalid input; state transition and duplicate ID; concurrent requests to same resource; failure during dependency call; retry; process restart or persistence recovery (requires real infrastructure).


---

## Q253. Design a job scheduler with timeout and eviction.

### Functional requirements and API
Register the job ID before zero-delay dispatch, run work outside the scheduler timer thread, request timeout cancellation, and release the ID only when work returns.

### Non-functional requirements
Correct under concurrent access, observable failures, explicit timeouts/admission control, versioned contract, and a documented recovery path. Production SLIs: p95/p99, error rate, throughput, queue depth and data consistency violations.

### Core invariant
A job ID remains reserved while its task is actually running; timeout requests cooperative cancellation. Java cannot forcibly stop code that ignores interrupts.

### Design patterns
Priority queue, Executor, Leases.

### Architecture diagram
```mermaid
flowchart LR
  Client[Client or upstream] --> API[JobScheduler API]
  API --> Core[JobScheduler core]
  Core --> State[(State or repository)]
  Core --> Dependency[External adapter or worker]
```

### Class diagram
```mermaid
classDiagram
  class JobScheduler {
    +execute()
    +validate()
  }
  class Repository {
    +load()
    +save()
  }
  class Adapter {
    +invoke()
  }
  JobScheduler --> Repository
  JobScheduler --> Adapter
```

### Data model and implementation

**Runnable model:** [SchedulerDesign.java](../examples/ch12-system-design/src/main/java/dev/handbook/design/scheduler/SchedulerDesign.java); [JUnit test](../examples/ch12-system-design/src/test/java/dev/handbook/design/Q253Test.java).

The [topic-specific Java packages](../examples/ch12-system-design/src/main/java/dev/handbook/design) contains the Java 17 **JobScheduler** reference implementation, with matching [Q-numbered JUnit tests](../examples/ch12-system-design/src/test/java/dev/handbook/design). This version models one JVM; use the production design notes before deploying.

```java
// Focused Java 17 API sketch
// Reference model: SchedulerDesign.JobScheduler
// Schedule due job, execute in worker, enforce timeout via Future.cancel and remove completion state.
```

### Concurrency and consistency boundary
Cancellation is cooperative; production requires persistent schedule, lease/fencing and retry state.

### Complexity, scaling and trade-offs
Queue O(log N), runtime proportional to work; isolated worker pools prevent timer starvation.

### Failure recovery and production example
Invoice retry times out; interrupted task ignores cancellation and must be fenced. Retry only with clear idempotency and deadline rules; preserve audit/metrics and have a rollback/reconciliation path.

### Interview traps
A class diagram or successful local thread test does not establish distributed correctness; identify the database or broker guarantee explicitly. Prefer a simple reliable state machine before choosing complex patterns.

### Interview follow-up
How do you avoid duplicate execution across replicas on lease expiry?

### Test cases
Happy path; invalid input; state transition and duplicate ID; concurrent requests to same resource; failure during dependency call; retry; process restart or persistence recovery (requires real infrastructure).


---

## Q254. Design a database-backed service with a strict concurrent-read quota.

### Functional requirements and API
Semaphore.tryAcquire, query, finally release; reject overload explicitly.

### Non-functional requirements
Correct under concurrent access, observable failures, explicit timeouts/admission control, versioned contract, and a documented recovery path. Production SLIs: p95/p99, error rate, throughput, queue depth and data consistency violations.

### Core invariant
At most N cooperating local reads in flight; permit always released.

### Design patterns
Semaphore Bulkhead, Repository.

### Architecture diagram
```mermaid
flowchart LR
  Client[Client or upstream] --> API[ReadQuota API]
  API --> Core[ReadQuota core]
  Core --> State[(State or repository)]
  Core --> Dependency[External adapter or worker]
```

### Class diagram
```mermaid
classDiagram
  class ReadQuota {
    +execute()
    +validate()
  }
  class Repository {
    +load()
    +save()
  }
  class Adapter {
    +invoke()
  }
  ReadQuota --> Repository
  ReadQuota --> Adapter
```

### Data model and implementation

**Runnable model:** [ReadQuotaDesign.java](../examples/ch12-system-design/src/main/java/dev/handbook/design/quota/ReadQuotaDesign.java); [JUnit test](../examples/ch12-system-design/src/test/java/dev/handbook/design/Q254Test.java).

The [topic-specific Java packages](../examples/ch12-system-design/src/main/java/dev/handbook/design) contains the Java 17 **ReadQuota** reference implementation, with matching [Q-numbered JUnit tests](../examples/ch12-system-design/src/test/java/dev/handbook/design). This version models one JVM; use the production design notes before deploying.

```java
// Focused Java 17 API sketch
// Reference model: ReadQuotaDesign.ReadQuota
// Semaphore.tryAcquire, query, finally release; reject overload explicitly.
```

### Concurrency and consistency boundary
Per-instance permit count does not enforce global quota; central coordination or partitioned budgets needed.

### Complexity, scaling and trade-offs
Acquisition O(1) nominal, but queues/reads contend; quota below DB pool size reserves capacity for writes.

### Failure recovery and production example
Read-heavy dashboard competes with invoice submission JDBC connections. Retry only with clear idempotency and deadline rules; preserve audit/metrics and have a rollback/reconciliation path.

### Interview traps
A class diagram or successful local thread test does not establish distributed correctness; identify the database or broker guarantee explicitly. Prefer a simple reliable state machine before choosing complex patterns.

### Interview follow-up
How can you guarantee exactly 10 global reads when the coordinator is partitioned?

### Test cases
Happy path; invalid input; state transition and duplicate ID; concurrent requests to same resource; failure during dependency call; retry; process restart or persistence recovery (requires real infrastructure).


---

## Q255. Design a ticket booking service that prevents double booking.

### Functional requirements and API
Use a typed `(showId, seatId)` composite key in the synchronized single-JVM demo. Production requires a conditional UPDATE or UNIQUE active-hold constraint, expiry token and payment Saga.

### Non-functional requirements
Correct under concurrent access, observable failures, explicit timeouts/admission control, versioned contract, and a documented recovery path. Production SLIs: p95/p99, error rate, throughput, queue depth and data consistency violations.

### Core invariant
One active owner per seat/show; confirm only unexpired hold.

### Design patterns
Aggregate, Conditional Update, State machine.

### Architecture diagram
```mermaid
flowchart LR
  Client[Client or upstream] --> API[TicketBooking API]
  API --> Core[TicketBooking core]
  Core --> State[(State or repository)]
  Core --> Dependency[External adapter or worker]
```

### Class diagram
```mermaid
classDiagram
  class TicketBooking {
    +execute()
    +validate()
  }
  class Repository {
    +load()
    +save()
  }
  class Adapter {
    +invoke()
  }
  TicketBooking --> Repository
  TicketBooking --> Adapter
```

### Data model and implementation

**Runnable model:** [BookingDesign.java](../examples/ch12-system-design/src/main/java/dev/handbook/design/booking/BookingDesign.java); [JUnit test](../examples/ch12-system-design/src/test/java/dev/handbook/design/Q255Test.java).

The [topic-specific Java packages](../examples/ch12-system-design/src/main/java/dev/handbook/design) contains the Java 17 **TicketBooking** reference implementation, with matching [Q-numbered JUnit tests](../examples/ch12-system-design/src/test/java/dev/handbook/design). This version models one JVM; use the production design notes before deploying.

```java
// Focused Java 17 API sketch
// Reference model: BookingDesign.TicketBooking
// Use synchronized local map for demo; production enforce conditional UPDATE or UNIQUE active hold, expiry token and payment Saga.
```

### Concurrency and consistency boundary
Two payment authorizations may race with expiry; commit seat ownership before charging or reconcile refunds.

### Complexity, scaling and trade-offs
O(1) local lookup; hot-seat conflicts limited by one authoritative row.

### Failure recovery and production example
Two users click A1 simultaneously; one gets a hold; other receives conflict. Retry only with clear idempotency and deadline rules; preserve audit/metrics and have a rollback/reconciliation path.

### Interview traps
A class diagram or successful local thread test does not establish distributed correctness; identify the database or broker guarantee explicitly. Prefer a simple reliable state machine before choosing complex patterns.

### Interview follow-up
What happens if payment succeeds after hold expiry?

### Test cases
Happy path; invalid input; state transition and duplicate ID; concurrent requests to same resource; failure during dependency call; retry; process restart or persistence recovery (requires real infrastructure).


---

## Q256. Design a multi-store food ordering system with consistent stock reservations.

### Functional requirements and API
Validate all requested quantities before subtracting; DB conditional updates and transaction per store.

### Non-functional requirements
Correct under concurrent access, observable failures, explicit timeouts/admission control, versioned contract, and a documented recovery path. Production SLIs: p95/p99, error rate, throughput, queue depth and data consistency violations.

### Core invariant
No negative stock; multi-item reservation all-or-nothing inside defined store consistency boundary.

### Design patterns
Aggregate, Reservation, Saga.

### Architecture diagram
```mermaid
flowchart LR
  Client[Client or upstream] --> API[FoodInventory API]
  API --> Core[FoodInventory core]
  Core --> State[(State or repository)]
  Core --> Dependency[External adapter or worker]
```

### Class diagram
```mermaid
classDiagram
  class FoodInventory {
    +execute()
    +validate()
  }
  class Repository {
    +load()
    +save()
  }
  class Adapter {
    +invoke()
  }
  FoodInventory --> Repository
  FoodInventory --> Adapter
```

### Data model and implementation

**Runnable model:** [InventoryDesign.java](../examples/ch12-system-design/src/main/java/dev/handbook/design/inventory/InventoryDesign.java); [JUnit test](../examples/ch12-system-design/src/test/java/dev/handbook/design/Q256Test.java).

The [topic-specific Java packages](../examples/ch12-system-design/src/main/java/dev/handbook/design) contains the Java 17 **FoodInventory** reference implementation, with matching [Q-numbered JUnit tests](../examples/ch12-system-design/src/test/java/dev/handbook/design). This version models one JVM; use the production design notes before deploying.

```java
// Focused Java 17 API sketch
// Reference model: InventoryDesign.FoodInventory
// Validate all requested quantities before subtracting; DB conditional updates and transaction per store.
```

### Concurrency and consistency boundary
Cross-store ordering has no single local transaction; use Saga with idempotent releases.

### Complexity, scaling and trade-offs
O(K) per cart with local lock, contention from hot SKU; proper indexed SQL scales.

### Failure recovery and production example
A two-store order fails second reservation; compensate first without negative stock. Retry only with clear idempotency and deadline rules; preserve audit/metrics and have a rollback/reconciliation path.

### Interview traps
A class diagram or successful local thread test does not establish distributed correctness; identify the database or broker guarantee explicitly. Prefer a simple reliable state machine before choosing complex patterns.

### Interview follow-up
How do you prevent overselling with multiple service replicas?

### Test cases
Happy path; invalid input; state transition and duplicate ID; concurrent requests to same resource; failure during dependency call; retry; process restart or persistence recovery (requires real infrastructure).


---

## Q257. Design a notification service with retry and channel adapters.

### Functional requirements and API
Channel map routes to email/SMS/push; classify exceptions, backoff with jitter, retain durable attempt state.

### Non-functional requirements
Correct under concurrent access, observable failures, explicit timeouts/admission control, versioned contract, and a documented recovery path. Production SLIs: p95/p99, error rate, throughput, queue depth and data consistency violations.

### Core invariant
Every delivery attempt has ID; only transient errors retry; bounded attempts.

### Design patterns
Adapter, Strategy, Retry, DLQ.

### Architecture diagram
```mermaid
flowchart LR
  Client[Client or upstream] --> API[Notifications API]
  API --> Core[Notifications core]
  Core --> State[(State or repository)]
  Core --> Dependency[External adapter or worker]
```

### Class diagram
```mermaid
classDiagram
  class Notifications {
    +execute()
    +validate()
  }
  class Repository {
    +load()
    +save()
  }
  class Adapter {
    +invoke()
  }
  Notifications --> Repository
  Notifications --> Adapter
```

### Data model and implementation

**Runnable model:** [NotificationDesign.java](../examples/ch12-system-design/src/main/java/dev/handbook/design/notification/NotificationDesign.java); [JUnit test](../examples/ch12-system-design/src/test/java/dev/handbook/design/Q257Test.java).

The [topic-specific Java packages](../examples/ch12-system-design/src/main/java/dev/handbook/design) contains the Java 17 **Notifications** reference implementation, with matching [Q-numbered JUnit tests](../examples/ch12-system-design/src/test/java/dev/handbook/design). This version models one JVM; use the production design notes before deploying.

```java
// Focused Java 17 API sketch
// Reference model: NotificationDesign.Notifications
// Channel map routes to email/SMS/push; classify exceptions, backoff with jitter, retain durable attempt state.
```

### Concurrency and consistency boundary
Provider may have accepted message before timeout; use provider dedupe keys and reconciliation.

### Complexity, scaling and trade-offs
Network latency dominates; retry storm can exhaust provider quota and worker pool.

### Failure recovery and production example
SMS 503 retries then succeeds; invalid destination fails permanently. Retry only with clear idempotency and deadline rules; preserve audit/metrics and have a rollback/reconciliation path.

### Interview traps
A class diagram or successful local thread test does not establish distributed correctness; identify the database or broker guarantee explicitly. Prefer a simple reliable state machine before choosing complex patterns.

### Interview follow-up
How would you prevent duplicate SMS after queue replay?

### Test cases
Happy path; invalid input; state transition and duplicate ID; concurrent requests to same resource; failure during dependency call; retry; process restart or persistence recovery (requires real infrastructure).


---

## Q258. Design a music player with shuffle without repeats and playback history.

### Functional requirements and API
Randomly shuffle a permutation and iterate; record history, define next-after-previous semantics.

### Non-functional requirements
Correct under concurrent access, observable failures, explicit timeouts/admission control, versioned contract, and a documented recovery path. Production SLIs: p95/p99, error rate, throughput, queue depth and data consistency violations.

### Core invariant
No repeat within a shuffle cycle; previous returns playback history.

### Design patterns
Fisher-Yates, State machine.

### Architecture diagram
```mermaid
flowchart LR
  Client[Client or upstream] --> API[MusicPlayer API]
  API --> Core[MusicPlayer core]
  Core --> State[(State or repository)]
  Core --> Dependency[External adapter or worker]
```

### Class diagram
```mermaid
classDiagram
  class MusicPlayer {
    +execute()
    +validate()
  }
  class Repository {
    +load()
    +save()
  }
  class Adapter {
    +invoke()
  }
  MusicPlayer --> Repository
  MusicPlayer --> Adapter
```

### Data model and implementation

**Runnable model:** [MusicDesign.java](../examples/ch12-system-design/src/main/java/dev/handbook/design/music/MusicDesign.java); [JUnit test](../examples/ch12-system-design/src/test/java/dev/handbook/design/Q258Test.java).

The [topic-specific Java packages](../examples/ch12-system-design/src/main/java/dev/handbook/design) contains the Java 17 **MusicPlayer** reference implementation, with matching [Q-numbered JUnit tests](../examples/ch12-system-design/src/test/java/dev/handbook/design). This version models one JVM; use the production design notes before deploying.

```java
// Focused Java 17 API sketch
// Reference model: MusicDesign.MusicPlayer
// Randomly shuffle a permutation and iterate; record history, define next-after-previous semantics.
```

### Concurrency and consistency boundary
No concurrency required if per-session; persist session state across devices as needed.

### Complexity, scaling and trade-offs
Shuffle O(N), next O(1), history O(N). Weighted shuffle needs different algorithm.

### Failure recovery and production example
User rewinds and resumes; decide whether to replay history or continue cycle. Retry only with clear idempotency and deadline rules; preserve audit/metrics and have a rollback/reconciliation path.

### Interview traps
A class diagram or successful local thread test does not establish distributed correctness; identify the database or broker guarantee explicitly. Prefer a simple reliable state machine before choosing complex patterns.

### Interview follow-up
How would you update the playlist mid-cycle while preserving no-repeat property?

### Test cases
Happy path; invalid input; state transition and duplicate ID; concurrent requests to same resource; failure during dependency call; retry; process restart or persistence recovery (requires real infrastructure).


---

## Q259. Design a distributed pub-sub service with subscription and delivery semantics.

### Functional requirements and API
Publish to log, poll at cursor, acknowledge next offset; production partitioned replicated log with retention.

### Non-functional requirements
Correct under concurrent access, observable failures, explicit timeouts/admission control, versioned contract, and a documented recovery path. Production SLIs: p95/p99, error rate, throughput, queue depth and data consistency violations.

### Core invariant
Each subscriber has independent committed position; replay may re-deliver until ack.

### Design patterns
Append log, Subscription Cursor.

### Architecture diagram
```mermaid
flowchart LR
  Client[Client or upstream] --> API[PubSub API]
  API --> Core[PubSub core]
  Core --> State[(State or repository)]
  Core --> Dependency[External adapter or worker]
```

### Class diagram
```mermaid
classDiagram
  class PubSub {
    +execute()
    +validate()
  }
  class Repository {
    +load()
    +save()
  }
  class Adapter {
    +invoke()
  }
  PubSub --> Repository
  PubSub --> Adapter
```

### Data model and implementation

**Runnable model:** [PubSubDesign.java](../examples/ch12-system-design/src/main/java/dev/handbook/design/pubsub/PubSubDesign.java); [JUnit test](../examples/ch12-system-design/src/test/java/dev/handbook/design/Q259Test.java).

The [topic-specific Java packages](../examples/ch12-system-design/src/main/java/dev/handbook/design) contains the Java 17 **PubSub** reference implementation, with matching [Q-numbered JUnit tests](../examples/ch12-system-design/src/test/java/dev/handbook/design). This version models one JVM; use the production design notes before deploying.

```java
// Focused Java 17 API sketch
// Reference model: PubSubDesign.PubSub
// Publish to log, poll at cursor, acknowledge next offset; production partitioned replicated log with retention.
```

### Concurrency and consistency boundary
No exactly-once business effects just from cursor; database consumers dedupe and commit offsets after effects.

### Complexity, scaling and trade-offs
Append amortized O(1), poll O(batch); replication and slow subscriber retention dominate.

### Failure recovery and production example
Offline audit subscriber catches up after restart provided retention still covers cursor. Retry only with clear idempotency and deadline rules; preserve audit/metrics and have a rollback/reconciliation path.

### Interview traps
A class diagram or successful local thread test does not establish distributed correctness; identify the database or broker guarantee explicitly. Prefer a simple reliable state machine before choosing complex patterns.

### Interview follow-up
How do you balance availability and durable replay under broker partition?

### Test cases
Happy path; invalid input; state transition and duplicate ID; concurrent requests to same resource; failure during dependency call; retry; process restart or persistence recovery (requires real infrastructure).


---

## Q260. Design an invoice submission pipeline with audit history and deduplication.

### Functional requirements and API
Single-JVM demo uses explicit allowed status transitions and an in-memory audit trail. Production requires DB UNIQUE keys and invoice+outbox+audit in one local transaction.

### Non-functional requirements
Correct under concurrent access, observable failures, explicit timeouts/admission control, versioned contract, and a documented recovery path. Production SLIs: p95/p99, error rate, throughput, queue depth and data consistency violations.

### Core invariant
Request key accepted once, status transitions monotonic, audit appended with change.

### Design patterns
State machine, Inbox/Outbox, Audit.

### Architecture diagram
```mermaid
flowchart LR
  Client[Client or upstream] --> API[InvoicePipeline API]
  API --> Core[InvoicePipeline core]
  Core --> State[(State or repository)]
  Core --> Dependency[External adapter or worker]
```

### Class diagram
```mermaid
classDiagram
  class InvoicePipeline {
    +execute()
    +validate()
  }
  class Repository {
    +load()
    +save()
  }
  class Adapter {
    +invoke()
  }
  InvoicePipeline --> Repository
  InvoicePipeline --> Adapter
```

### Data model and implementation

**Runnable model:** [InvoiceDesign.java](../examples/ch12-system-design/src/main/java/dev/handbook/design/invoice/InvoiceDesign.java); [JUnit test](../examples/ch12-system-design/src/test/java/dev/handbook/design/Q260Test.java).

The [topic-specific Java packages](../examples/ch12-system-design/src/main/java/dev/handbook/design) contains the Java 17 **InvoicePipeline** reference implementation, with matching [Q-numbered JUnit tests](../examples/ch12-system-design/src/test/java/dev/handbook/design). This version models one JVM; use the production design notes before deploying.

```java
// Focused Java 17 API sketch
// Reference model: InvoiceDesign.InvoicePipeline
// Local map + audit reference; production DB UNIQUE key and invoice+outbox+audit in a local transaction.
```

### Concurrency and consistency boundary
Broker ACK after DB commit can fail; replay must be idempotent. Remote success with local timeout needs reconciliation.

### Complexity, scaling and trade-offs
Indexed key lookup O(1) locally; DB, network and audit retention dominate.

### Failure recovery and production example
Government API returns timeout after accepting invoice; do not blindly resubmit. Retry only with clear idempotency and deadline rules; preserve audit/metrics and have a rollback/reconciliation path.

### Interview traps
A class diagram or successful local thread test does not establish distributed correctness; identify the database or broker guarantee explicitly. Prefer a simple reliable state machine before choosing complex patterns.

### Interview follow-up
How do you safely recover from unknown remote outcome?

### Test cases
Happy path; invalid input; state transition and duplicate ID; concurrent requests to same resource; failure during dependency call; retry; process restart or persistence recovery (requires real infrastructure).


---

## Q261. Design a rate limiter and explain local versus distributed state.

### Functional requirements and API
Track window start and count per tenant; token bucket or Redis Lua script for distributed enforcement.

### Non-functional requirements
Correct under concurrent access, observable failures, explicit timeouts/admission control, versioned contract, and a documented recovery path. Production SLIs: p95/p99, error rate, throughput, queue depth and data consistency violations.

### Core invariant
Count <= limit within bucket for each key; window boundary can allow 2L burst.

### Design patterns
Fixed-window Bucket, Clock.

### Architecture diagram
```mermaid
flowchart LR
  Client[Client or upstream] --> API[RateLimiter API]
  API --> Core[RateLimiter core]
  Core --> State[(State or repository)]
  Core --> Dependency[External adapter or worker]
```

### Class diagram
```mermaid
classDiagram
  class RateLimiter {
    +execute()
    +validate()
  }
  class Repository {
    +load()
    +save()
  }
  class Adapter {
    +invoke()
  }
  RateLimiter --> Repository
  RateLimiter --> Adapter
```

### Data model and implementation

**Runnable model:** [RateLimitDesign.java](../examples/ch12-system-design/src/main/java/dev/handbook/design/ratelimit/RateLimitDesign.java); [JUnit test](../examples/ch12-system-design/src/test/java/dev/handbook/design/Q261Test.java).

The [topic-specific Java packages](../examples/ch12-system-design/src/main/java/dev/handbook/design) contains the Java 17 **RateLimiter** reference implementation, with matching [Q-numbered JUnit tests](../examples/ch12-system-design/src/test/java/dev/handbook/design). This version models one JVM; use the production design notes before deploying.

```java
// Focused Java 17 API sketch
// Reference model: RateLimitDesign.RateLimiter
// Track window start and count per tenant; token bucket or Redis Lua script for distributed enforcement.
```

### Concurrency and consistency boundary
Local map only limits one process; exact global quota needs shared atomic authority.

### Complexity, scaling and trade-offs
O(1) local expected, O(network) distributed; window algorithm controls burst behavior.

### Failure recovery and production example
Tenant API overloads after adding more pods if quota is per-pod. Retry only with clear idempotency and deadline rules; preserve audit/metrics and have a rollback/reconciliation path.

### Interview traps
A class diagram or successful local thread test does not establish distributed correctness; identify the database or broker guarantee explicitly. Prefer a simple reliable state machine before choosing complex patterns.

### Interview follow-up
What is fail-open vs fail-closed when central limiter is unavailable?

### Test cases
Happy path; invalid input; state transition and duplicate ID; concurrent requests to same resource; failure during dependency call; retry; process restart or persistence recovery (requires real infrastructure).


---

## Q262. Design an LRU/TTL cache and explain synchronization choices.

### Functional requirements and API
LinkedHashMap(accessOrder=true) and explicit lock around get/put; lazy TTL check with monotonic clock.

### Non-functional requirements
Correct under concurrent access, observable failures, explicit timeouts/admission control, versioned contract, and a documented recovery path. Production SLIs: p95/p99, error rate, throughput, queue depth and data consistency violations.

### Core invariant
Bounded capacity, no expired return, synchronized access-order mutation.

### Design patterns
LinkedHashMap, Cache-aside, Lock.

### Architecture diagram
```mermaid
flowchart LR
  Client[Client or upstream] --> API[LruTtlCache API]
  API --> Core[LruTtlCache core]
  Core --> State[(State or repository)]
  Core --> Dependency[External adapter or worker]
```

### Class diagram
```mermaid
classDiagram
  class LruTtlCache {
    +execute()
    +validate()
  }
  class Repository {
    +load()
    +save()
  }
  class Adapter {
    +invoke()
  }
  LruTtlCache --> Repository
  LruTtlCache --> Adapter
```

### Data model and implementation

**Runnable model:** [CacheDesign.java](../examples/ch12-system-design/src/main/java/dev/handbook/design/cache/CacheDesign.java); [JUnit test](../examples/ch12-system-design/src/test/java/dev/handbook/design/Q262Test.java).

The [topic-specific Java packages](../examples/ch12-system-design/src/main/java/dev/handbook/design) contains the Java 17 **LruTtlCache** reference implementation, with matching [Q-numbered JUnit tests](../examples/ch12-system-design/src/test/java/dev/handbook/design). This version models one JVM; use the production design notes before deploying.

```java
// Focused Java 17 API sketch
// Reference model: CacheDesign.LruTtlCache
// LinkedHashMap(accessOrder=true) and explicit lock around get/put; lazy TTL check with monotonic clock.
```

### Concurrency and consistency boundary
Global lock simplifies correctness but may bottleneck; production Caffeine for size+expiry+loader coordination.

### Complexity, scaling and trade-offs
Expected O(1) lookup/evict, O(N) cleanup; retained expired entries until touched.

### Failure recovery and production example
A hot tenant key refreshes; cold expired entries can hold memory without scheduled sweep. Retry only with clear idempotency and deadline rules; preserve audit/metrics and have a rollback/reconciliation path.

### Interview traps
A class diagram or successful local thread test does not establish distributed correctness; identify the database or broker guarantee explicitly. Prefer a simple reliable state machine before choosing complex patterns.

### Interview follow-up
Can you implement stampede prevention without executing slow loads under global lock?

### Test cases
Happy path; invalid input; state transition and duplicate ID; concurrent requests to same resource; failure during dependency call; retry; process restart or persistence recovery (requires real infrastructure).


---

## Q263. For each design, identify invariants, interfaces, data model, concurrency hazards, failure recovery and test cases.

### Functional requirements and API
Write requirements, sketch class and architecture, define failure matrix, enforce critical invariants at the right persistence layer, and test races/crashes.

### Non-functional requirements
Correct under concurrent access, observable failures, explicit timeouts/admission control, versioned contract, and a documented recovery path. Production SLIs: p95/p99, error rate, throughput, queue depth and data consistency violations.

### Core invariant
Every design identifies identity, state changes, capacity and durable consistency boundary.

### Design patterns
Invariants, API, Persistence, Concurrency, Recovery.

### Architecture diagram
```mermaid
flowchart LR
  Client[Client or upstream] --> API[DesignChecklist API]
  API --> Core[DesignChecklist core]
  Core --> State[(State or repository)]
  Core --> Dependency[External adapter or worker]
```

### Class diagram
```mermaid
classDiagram
  class DesignChecklist {
    +execute()
    +validate()
  }
  class Repository {
    +load()
    +save()
  }
  class Adapter {
    +invoke()
  }
  DesignChecklist --> Repository
  DesignChecklist --> Adapter
```

### Data model and implementation
The [topic-specific Java packages](../examples/ch12-system-design/src/main/java/dev/handbook/design) contains the Java 17 **DesignChecklist** reference implementation, with matching [Q-numbered JUnit tests](../examples/ch12-system-design/src/test/java/dev/handbook/design). This version models one JVM; use the production design notes before deploying.

```java
// Focused Java 17 API sketch
// Reference model: DesignLab.DesignChecklist
// Write requirements, sketch class and architecture, define failure matrix, enforce critical invariants at the right persistence layer, and test races/crashes.
```

### Concurrency and consistency boundary
Process-local synchronized and AtomicInteger examples do not prove cluster correctness; DB constraints and leases matter.

### Complexity, scaling and trade-offs
Benchmark throughput and p99 after correctness; quantify memory and operations at scale.

### Failure recovery and production example
Run fault injection: crash after DB commit and before Kafka ACK, retry and verify dedupe. Retry only with clear idempotency and deadline rules; preserve audit/metrics and have a rollback/reconciliation path.

### Interview traps
A class diagram or successful local thread test does not establish distributed correctness; identify the database or broker guarantee explicitly. Prefer a simple reliable state machine before choosing complex patterns.

### Interview follow-up
Which guarantees survive process restarts, network partition or simultaneous replicas?

### Test cases
Happy path; invalid input; state transition and duplicate ID; concurrent requests to same resource; failure during dependency call; retry; process restart or persistence recovery (requires real infrastructure).


## Consolidated invariant checklist (Q263)

| Area | Questions every SDE II design must answer |
| --- | --- |
| Identity | What is unique: request ID, seat/show, provider reference, invoice, event or workflow run? |
| Atomicity | Which changes must commit together? Which invariant is protected by DB UNIQUE / conditional UPDATE? |
| Concurrency | Can two threads/pods reserve the same resource? Who owns locks or leases, and how are they fenced? |
| Recovery | What happens on timeout, crash before ACK, partial commit, replay, expired hold and retry exhaustion? |
| Data model | What gets persisted, indexed, retained or versioned? How is history compacted? |
| API | What are input/output DTOs, validation, error codes, idempotency keys and timeout budgets? |
| Scalability | How do hot keys, skew, queues, connection pools, partitions, memory and storage behave under burst? |
| Observability | Metrics and logs needed to diagnose duplicate work, lock waits, lag, queue depth and p99 latency? |
| Tests | Unit tests, race tests, deterministic clock tests, DB integration, broker replay and crash injection? |

## Key production SQL patterns

```sql
-- Ticket ownership (PostgreSQL): use a row per seat/show.
UPDATE seat_inventory
SET status='HELD', holder_id=:request_id, hold_until=:expiry
WHERE show_id=:show_id AND seat_id=:seat_id
  AND (status='FREE' OR (status='HELD' AND hold_until < now()));
-- Verify exactly 1 row changed; payment flow uses hold token and expiry.

-- Inventory: atomic conditional decrement.
UPDATE inventory SET available=available-:quantity
WHERE store_id=:store_id AND sku=:sku AND available>=:quantity;
-- Multi-item reservations need one transaction and ordered locking.

-- Inbox/outbox/invoice consistency:
BEGIN;
INSERT INTO processed_event(consumer,event_id) VALUES(:consumer,:event_id)
ON CONFLICT DO NOTHING;
-- Apply business changes only if insert affected one row.
INSERT INTO outbox(event_id,payload) VALUES(:new_event,:payload);
COMMIT;
```

The SQL is illustrative PostgreSQL and assumes a defined schema plus transaction. Affected-row conditions and outbox write must be correctly integrated into one transaction.

## Runnable lab and suggested integration tests

The lab provides 15 JUnit methods corresponding to Q249–Q263 and independent local implementations of all 14 designs. Execute `mvn test` under `examples/ch12-system-design`. The lab currently does not use Testcontainers, Kafka or external gateway emulators.

For production realism, add **PostgreSQL + Testcontainers** for unique constraints and stock; **Kafka/Artemis** for pub-sub replay; **WireMock** for payments/notifications; and failure injection between remote API, DB commit and broker ACK. Check no double booking, no negative inventory, duplicate-safe invoice transitions and no leaked semaphore permits.

## Further reading
- [Java concurrency package](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/package-summary.html)
- [Spring transactions and propagation](https://docs.spring.io/spring-framework/reference/data-access/transaction.html)
- [PostgreSQL transaction isolation](https://www.postgresql.org/docs/current/transaction-iso.html)
- [Apache Kafka consumer groups and semantics](https://kafka.apache.org/documentation/)
- [ActiveMQ Artemis concepts](https://activemq.apache.org/components/artemis/documentation/latest/)

**Handbook status:** 278/278 **authored prompts** across 13 chapters (263 original Java/LLD + 15 additional HLD designs). This is not a claim that all code has been compiled, all examples are production-ready, or all questions have been mastered.
