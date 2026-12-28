# Chapter 12 — Low-Level Design & System Design lab

**Java 17 · Maven · JUnit 5** companion to [Chapter 12](../../chapters/12-low-level-system-design.md). Fourteen local reference designs live in independent **topic packages** (`payment/`, `parking/`, `workflow/`, `snapshot/`, `scheduler/`, `quota/`, `booking/`, `inventory/`, `notification/`, `music/`, `pubsub/`, `invoice/`, `ratelimit/`, `cache/`). They are covered by **15 separate Q-numbered JUnit test classes** under `src/test/java/dev/handbook/design/`.

```bash
cd examples/ch12-system-design
mvn test
```

**What the tests illustrate:** strategy registry, allocation and pricing, workflow DAG ordering/cycles, MVCC-style snapshots, scheduled job dispatch, read quota, seat booking race, multi-store stock reservation, notification retry, shuffle uniqueness, subscriber cursors, invoice audit and dedupe, fixed-window rate limiting, synchronized LRU+TTL cache, and edge-case invariant checks.

**Important production boundary:** This lab is **single-JVM and in-memory**, not production-grade distributed infrastructure. It cannot prove correctness across nodes, databases, external payment APIs or process crashes. Q253 cancellation is cooperative and schedule state is not durable; Q259 pub-sub is a memory-only append log with cursor ACKs; Q260 invoice audit is not durable; Q255 booking does not implement payment holds or expirations. A real deployment needs DB unique constraints, transactions, leases/fencing, a broker, retries/idempotency and integration tests. The source is authored but has **not** been compiled or executed here; passing tests are not claimed.

Recommended next integration tests: PostgreSQL + Testcontainers for duplicate seat booking and stock, Kafka/Artemis for delivery/replay, WireMock for payment/notification failures, fake clocks for TTL and scheduling, and crash-injection tests at DB/outbox/ACK boundaries.
