# Chapter 09 — Spring Transactions, JPA/Hibernate, SQL & Database Concurrency

**SDE II · Q188–Q208 · 21 detailed answers · PostgreSQL-oriented SQL and Spring Boot 3 / Hibernate 6 concepts**

> **Important:** Database isolation, lock behavior, DDL, UPSERT syntax, savepoint support and execution plans vary by engine. Specific SQL is identified as **PostgreSQL**, not portable ANSI SQL. Code fragments in each answer are illustrative; for a runnable, testable Java example see [Chapter 09 companion](../examples/ch09-transactions-jpa/README.md). The companion uses **H2 only for fast ORM/transaction tests**; PostgreSQL locking and production behavior must be confirmed with integration tests against real PostgreSQL. No CI run is claimed here.

[Handbook README](../README.md) · [263 questions](../QUESTIONS.md) · [Chapter 08](08-spring-core-spring-boot.md)

## Learning objectives
- Separate ACID guarantees, isolation phenomena and DB-vendor-specific behavior.
- Trace Spring transaction proxy entry/exit and distinguish REQUIRED, REQUIRES_NEW and NESTED.
- Diagnose unexpected commits, rollback-only state, transaction self-invocation and network calls held inside DB transactions.
- Explain JPA persistence context, dirty checking, entity states, flush, lazy loading and fetch-plan selection.
- Design indexes, examine execution plans, apply stable keyset pagination, and enforce idempotency with database uniqueness.
- Diagnose TIM-driven ActiveOrders row-lock waits with database evidence rather than only Java thread dumps.

## Question index
- Q188. What are ACID properties and which failures do they address?
- Q189. Compare dirty reads, non-repeatable reads and phantom reads.
- Q190. How do isolation levels differ across database engines?
- Q191. How do REQUIRED, REQUIRES_NEW and NESTED propagation differ?
- Q192. When does Spring roll back checked and unchecked exceptions?
- Q193. Why can @Transactional on self-invocation fail?
- Q194. What happens if a transactional method catches an exception?
- Q195. Why should external network calls usually not hold a DB transaction open?
- Q196. How do optimistic and pessimistic locks differ?
- Q197. How do you detect and resolve database row-lock contention?
- Q198. How does JPA dirty checking work?
- Q199. What are transient, managed, detached and removed entity states?
- Q200. How do flush and commit differ?
- Q201. How does lazy loading cause N+1 queries?
- Q202. Compare fetch joins, entity graphs and batch fetching.
- Q203. How do cascade and orphanRemoval differ?
- Q204. How do composite indexes and leftmost-prefix rules work?
- Q205. How would you read an execution plan for a slow query?
- Q206. Compare offset and keyset pagination.
- Q207. Write SQL for the second distinct highest salary, including ties.
- Q208. How do unique constraints support idempotent inserts?

## Q188. What are ACID properties and which failures do they address?

### What?
ACID means Atomicity (all-or-nothing transaction effects), Consistency (constraints and business invariants across commits), Isolation (concurrent transactions have specified observable behaviors), Durability (committed outcomes survive failures within the database's guarantees).

### Why?
Invoice writes, ledger entries, and idempotency markers should commit together so a crash cannot persist only half the business operation.

### How it works internally
A transactional database logs changes (e.g. PostgreSQL WAL), coordinates commit/rollback and uses locking and/or MVCC to enforce isolation. Consistency is not automatically 'business correctness': application code must encode rules and constraints. Durability depends on configuration, fsync and infrastructure.

### Spring / Java example
The snippet illustrates the relevant implementation. It may require companion entities, repositories, imports and transaction configuration and is **not** an independently runnable `DemoQ188.java`. The [companion test project](../examples/ch09-transactions-jpa/README.md) provides runnable examples for core concepts.

```java
@Transactional
public void record(Invoice invoice) {
  invoiceRepository.save(invoice);
  outboxRepository.save(new OutboxEvent(invoice.getId(), "CREATED"));
  // Both inserts commit or roll back together in the same local DB transaction.
}
```

### SQL and database-level behavior
The SQL below targets **PostgreSQL** when vendor-specific. It is illustrative; tables and fixtures are defined in the companion example or must be created for your own database.

```sql
BEGIN;
INSERT INTO invoice(id, status) VALUES ('INV-1', 'NEW');
INSERT INTO outbox(event_id, invoice_id, type) VALUES (101, 'INV-1', 'CREATED');
COMMIT;
```

### Performance trade-offs
A transaction protects one database's changes, not a remote API or Kafka message automatically. Long transactions hold resources and increase contention.

### Real production scenario
An invoice row and a local outbox event are inserted atomically; a background publisher delivers the event after commit.

### Interview traps
ACID is not the same as distributed exactly-once delivery. Database-level consistency cannot enforce an unencoded business invariant.

### Follow-up interview question
How would you atomically record an invoice plus an event without a two-phase commit?

### Interview-ready answer
ACID means Atomicity (all-or-nothing transaction effects), Consistency (constraints and business invariants across commits), Isolation (concurrent transactions have specified observable behaviors), Durability (committed outcomes survive failures within the database's guarantees). Invoice writes, ledger entries, and idempotency markers should commit together so a crash cannot persist only half the business operation.

---

## Q189. Compare dirty reads, non-repeatable reads and phantom reads.

### What?
A dirty read observes an uncommitted change that later may roll back. A non-repeatable read sees a previously read row change between reads. A phantom read sees the result set of a repeated predicate query change when rows are inserted/deleted or otherwise enter/leave the predicate.

### Why?
Choosing isolation requires knowing which anomaly can break inventory reservation, invoice settlement or reconciliation reports.

### How it works internally
Read uncommitted may permit dirty reads on some DBMSs. Read committed generally prevents dirty reads but allows changed rows or qualifying sets on later statements. Repeatable read and serializable rules vary, particularly under MVCC; snapshots can give stable reads while allowing other anomalies such as write skew.

### Spring / Java example
The snippet illustrates the relevant implementation. It may require companion entities, repositories, imports and transaction configuration and is **not** an independently runnable `DemoQ189.java`. The [companion test project](../examples/ch09-transactions-jpa/README.md) provides runnable examples for core concepts.

```java
// Session A, PostgreSQL READ COMMITTED:
SELECT count(*) FROM invoice WHERE status='PENDING';
-- Session B inserts another PENDING invoice and commits.
SELECT count(*) FROM invoice WHERE status='PENDING';
-- Counts may differ because each statement gets a new snapshot.
```

### SQL and database-level behavior
The SQL below targets **PostgreSQL** when vendor-specific. It is illustrative; tables and fixtures are defined in the companion example or must be created for your own database.

```sql
BEGIN ISOLATION LEVEL READ COMMITTED;
SELECT count(*) FROM invoice WHERE status='PENDING';
-- Another transaction commits an inserted matching row.
SELECT count(*) FROM invoice WHERE status='PENDING';
COMMIT;
```

### Performance trade-offs
Higher isolation can increase blocking, retries or serialization failures. Prefer constraints and atomic SQL statements for critical invariants.

### Real production scenario
Two sessions both query 'outstanding invoices' while one commits a new matching invoice; repeated counts may differ under read committed.

### Interview traps
Phantom terminology and actual behavior vary by engine; PostgreSQL repeatable read uses snapshot isolation, but that is not full serializability.

### Follow-up interview question
Can write skew occur even when the same rows remain unchanged across reads?

### Interview-ready answer
A dirty read observes an uncommitted change that later may roll back. A non-repeatable read sees a previously read row change between reads. A phantom read sees the result set of a repeated predicate query change when rows are inserted/deleted or otherwise enter/leave the predicate. Choosing isolation requires knowing which anomaly can break inventory reservation, invoice settlement or reconciliation reports.

---

## Q190. How do isolation levels differ across database engines?

### What?
The SQL isolation names are standardized, but their real anomaly prevention differs by engine: PostgreSQL read uncommitted behaves like read committed; its repeatable read uses snapshot isolation; serializable adds SSI conflict detection. MySQL InnoDB repeatable read uses consistent snapshots and next-key locking for locking reads, with nuanced behavior.

### Why?
An SDE II should specify DB vendor, engine, read mode and constraints before asserting isolation guarantees.

### How it works internally
MVCC creates versions/snapshots; locking reads can acquire row or range locks. PostgreSQL read committed obtains statement snapshots, repeatable read obtains a transaction snapshot, and serializable may abort transactions with SQLSTATE 40001. MySQL InnoDB's plain consistent reads differ from SELECT FOR UPDATE semantics.

### Spring / Java example
The snippet illustrates the relevant implementation. It may require companion entities, repositories, imports and transaction configuration and is **not** an independently runnable `DemoQ190.java`. The [companion test project](../examples/ch09-transactions-jpa/README.md) provides runnable examples for core concepts.

```java
@Transactional(isolation = Isolation.SERIALIZABLE)
public void reserve(String sku) {
  // Read business predicates and update within one supported local DB transaction.
  // On serialization failure, retry the ENTIRE transaction from outside its proxy.
}
```

### SQL and database-level behavior
The SQL below targets **PostgreSQL** when vendor-specific. It is illustrative; tables and fixtures are defined in the companion example or must be created for your own database.

```sql
-- PostgreSQL:
BEGIN ISOLATION LEVEL SERIALIZABLE;
SELECT count(*) FROM reservations WHERE sku='SKU-1' AND active;
-- Perform invariant-enforcing writes; caller retries the whole txn on SQLSTATE 40001.
COMMIT;
```

### Performance trade-offs
Serializable reduces anomalies but can require whole-transaction retry; lock-range strategies may block inserts. Portability needs explicit integration tests.

### Real production scenario
A booking service passes on H2 but fails under PostgreSQL concurrent reservations; verify target engine under contention.

### Interview traps
Setting @Transactional(isolation=...) does not make external REST calls serializable or force every JDBC transaction manager to support the requested level.

### Follow-up interview question
How would you write an integration test that proves a write-skew anomaly on PostgreSQL repeatable read?

### Interview-ready answer
The SQL isolation names are standardized, but their real anomaly prevention differs by engine: PostgreSQL read uncommitted behaves like read committed; its repeatable read uses snapshot isolation; serializable adds SSI conflict detection. MySQL InnoDB repeatable read uses consistent snapshots and next-key locking for locking reads, with nuanced behavior. An SDE II should specify DB vendor, engine, read mode and constraints before asserting isolation guarantees.

---

## Q191. How do REQUIRED, REQUIRES_NEW and NESTED propagation differ?

### What?
REQUIRED joins an existing transaction or creates one if none exists. REQUIRES_NEW suspends the surrounding transaction and begins an independent physical transaction. NESTED uses a savepoint within the existing physical transaction when supported; otherwise it may be unsupported.

### Why?
Audit and invoice persistence sometimes need distinct rollback semantics; understanding them prevents false assumptions about which rows are durable after failure.

### How it works internally
Spring's transaction interceptor delegates to PlatformTransactionManager. DataSourceTransactionManager can support JDBC savepoints; JpaTransactionManager does not generally offer nested JPA persistence-context transactions by default. REQUIRES_NEW usually needs a second DB connection while the outer transaction stays suspended.

### Spring / Java example
The snippet illustrates the relevant implementation. It may require companion entities, repositories, imports and transaction configuration and is **not** an independently runnable `DemoQ191.java`. The [companion test project](../examples/ch09-transactions-jpa/README.md) provides runnable examples for core concepts.

```java
@Service
class AuditWriter {
  @Transactional(propagation = Propagation.REQUIRES_NEW)
  public void logFailure(String id) { auditRepository.save(new Audit(id)); }
}
@Service
class InvoiceWriter {
  private final AuditWriter audit;
  InvoiceWriter(AuditWriter audit){this.audit=audit;}
  @Transactional public void process(String id) {
    // persistence logic
    audit.logFailure(id); // separate bean => proxy interception
  }
}
```

### SQL and database-level behavior
The SQL below targets **PostgreSQL** when vendor-specific. It is illustrative; tables and fixtures are defined in the companion example or must be created for your own database.

```sql
-- Demonstration of database savepoint semantics, not REQUIRES_NEW:
BEGIN;
SAVEPOINT before_optional;
INSERT INTO audit(event_id) VALUES (1001);
ROLLBACK TO SAVEPOINT before_optional;
COMMIT;
```

### Performance trade-offs
REQUIRES_NEW inside an outer transaction can exhaust small connection pools; NESTED keeps one connection but cannot survive rollback of the outermost transaction.

### Real production scenario
On invoice failure, an audit record might use REQUIRES_NEW so it survives a rollback, but the chosen design must avoid pool deadlock.

### Interview traps
An inner method called via this bypasses proxy propagation, and NESTED is NOT a second autonomous commit.

### Follow-up interview question
What happens if an inner REQUIRED scope marks the shared transaction rollback-only but the outer method returns normally?

### Interview-ready answer
REQUIRED joins an existing transaction or creates one if none exists. REQUIRES_NEW suspends the surrounding transaction and begins an independent physical transaction. NESTED uses a savepoint within the existing physical transaction when supported; otherwise it may be unsupported. Audit and invoice persistence sometimes need distinct rollback semantics; understanding them prevents false assumptions about which rows are durable after failure.

---

## Q192. When does Spring roll back checked and unchecked exceptions?

### What?
By default Spring proxy-based @Transactional rolls back on RuntimeException and Error, but not on checked Exception. Use rollbackFor/noRollbackFor or Spring 6.2 global rollback defaults when policy differs.

### Why?
Payment retry/validation failures must have explicit rollback semantics; checked IOException should not accidentally commit partial writes.

### How it works internally
TransactionInterceptor examines the throwable against TransactionAttribute rollback rules after it escapes the proxied method. Exceptions handled inside the method do not trigger this default rule unless status is explicitly marked rollback-only. JPA/persistence provider failures can already mark the transaction rollback-only.

### Spring / Java example
The snippet illustrates the relevant implementation. It may require companion entities, repositories, imports and transaction configuration and is **not** an independently runnable `DemoQ192.java`. The [companion test project](../examples/ch09-transactions-jpa/README.md) provides runnable examples for core concepts.

```java
@Transactional(rollbackFor = IOException.class)
public void writeInvoice(String id) throws IOException {
  invoiceRepository.save(new Invoice(id));
  throw new IOException("downstream problem");
}
```

### SQL and database-level behavior
The SQL below targets **PostgreSQL** when vendor-specific. It is illustrative; tables and fixtures are defined in the companion example or must be created for your own database.

```sql
-- Query after the transaction: row should be absent when rollback is configured.
SELECT * FROM invoice WHERE id='INV-1';
```

### Performance trade-offs
Broad rollbackFor=Exception.class is simple but can roll back recoverable business outcomes; encode business invariants and keep transactions short.

### Real production scenario
An external SDK throws a checked transport exception after an invoice insert; decide whether insertion should roll back or become a PENDING_RETRY state.

### Interview traps
The Java checked/unchecked distinction does not encode transient vs permanent failures. A checked error may still cause rollback through underlying resource state.

### Follow-up interview question
How does rollbackFor interact with caught exceptions and global default rollback configuration?

### Interview-ready answer
By default Spring proxy-based @Transactional rolls back on RuntimeException and Error, but not on checked Exception. Use rollbackFor/noRollbackFor or Spring 6.2 global rollback defaults when policy differs. Payment retry/validation failures must have explicit rollback semantics; checked IOException should not accidentally commit partial writes.

---

## Q193. Why can @Transactional on self-invocation fail?

### What?
With proxy-based transaction management, a call such as this.save() inside the same target class does not traverse the Spring AOP proxy, so @Transactional on save may not start/modify a transaction.

### Why?
This commonly breaks expectations for new transactions or read-only settings in service orchestrators.

### How it works internally
Spring proxies intercept external calls to eligible methods, creating the transaction before target invocation and completing it afterward. Self-invocation calls target methods directly. AspectJ weaving is a different approach; TransactionTemplate or a separate injected bean is often clearer.

### Spring / Java example
The snippet illustrates the relevant implementation. It may require companion entities, repositories, imports and transaction configuration and is **not** an independently runnable `DemoQ193.java`. The [companion test project](../examples/ch09-transactions-jpa/README.md) provides runnable examples for core concepts.

```java
@Service
class PersistInvoice {
  @Transactional public void save(String id) { invoiceRepository.save(new Invoice(id)); }
}
@Service
class BatchInvoice {
  private final PersistInvoice persistence;
  BatchInvoice(PersistInvoice persistence){this.persistence=persistence;}
  void submit(String id){persistence.save(id);}
}
```

### SQL and database-level behavior
The SQL below targets **PostgreSQL** when vendor-specific. It is illustrative; tables and fixtures are defined in the companion example or must be created for your own database.

```sql
-- Compare rows visible after an injected-service call versus a failed self-invocation test.
```

### Performance trade-offs
Extracting persistence into another service adds a layer but makes transaction boundaries explicit and independently testable.

### Real production scenario
Batch invoice processor calls its own annotated REQUIRES_NEW helper, then discovers all items participated in one outer transaction.

### Interview traps
@Transactional on a private method is not a reliable proxy-intercepted boundary. Self-injection hacks may introduce cyclic dependencies.

### Follow-up interview question
How would you prove whether the inner method has an active transaction using TransactionSynchronizationManager?

### Interview-ready answer
With proxy-based transaction management, a call such as this.save() inside the same target class does not traverse the Spring AOP proxy, so @Transactional on save may not start/modify a transaction. This commonly breaks expectations for new transactions or read-only settings in service orchestrators.

---

## Q194. What happens if a transactional method catches an exception?

### What?
A transaction proxy sees exceptions that escape the annotated method. If code catches an exception and returns, Spring usually sees a normal return and may commit, unless resource state or code has already marked the transaction rollback-only.

### Why?
Swallowing persistence exceptions can create false success responses or UnexpectedRollbackException at outer commit.

### How it works internally
You can rethrow a domain exception that matches rollback rules or call TransactionAspectSupport.currentTransactionStatus().setRollbackOnly() within an active transaction. If an inner participating REQUIRED scope sets rollback-only, the outer commit may throw UnexpectedRollbackException. Persistence context may be unreliable after a database exception.

### Spring / Java example
The snippet illustrates the relevant implementation. It may require companion entities, repositories, imports and transaction configuration and is **not** an independently runnable `DemoQ194.java`. The [companion test project](../examples/ch09-transactions-jpa/README.md) provides runnable examples for core concepts.

```java
@Transactional
public void process(String id) {
  try { repository.saveAndFlush(new Invoice(id)); }
  catch (DataIntegrityViolationException e) {
    TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
    throw e;
  }
}
```

### SQL and database-level behavior
The SQL below targets **PostgreSQL** when vendor-specific. It is illustrative; tables and fixtures are defined in the companion example or must be created for your own database.

```sql
-- PostgreSQL error handling may require ROLLBACK or ROLLBACK TO SAVEPOINT.
BEGIN;
INSERT INTO invoice(id) VALUES ('DUPLICATE');
-- If a statement errors, the transaction can become aborted.
ROLLBACK;
```

### Performance trade-offs
Catching only errors you can fully recover from avoids partly invalid transactions. Logging does not equal recovery.

### Real production scenario
An invoice insert violates uniqueness; catch-and-return can leave the persistence context doomed, so handle idempotency outside or use DB-supported UPSERT.

### Interview traps
A caught exception does not always mean the transaction is healthy. Some SQL errors abort an entire DB transaction (e.g. PostgreSQL).

### Follow-up interview question
When does UnexpectedRollbackException occur, and why is it useful?

### Interview-ready answer
A transaction proxy sees exceptions that escape the annotated method. If code catches an exception and returns, Spring usually sees a normal return and may commit, unless resource state or code has already marked the transaction rollback-only. Swallowing persistence exceptions can create false success responses or UnexpectedRollbackException at outer commit.

---

## Q195. Why should external network calls usually not hold a DB transaction open?

### What?
Holding a DB transaction across slow network I/O keeps a connection and potentially row locks occupied while waiting for a service outside the database.

### Why?
This amplifies contention, pool starvation, deadlocks and p99 latency during external API failures.

### How it works internally
Spring binds transaction resources (often a JDBC connection) to the executing thread. Database locks remain until commit/rollback. A remote call cannot be atomically rolled back using an ordinary local @Transactional boundary.

### Spring / Java example
The snippet illustrates the relevant implementation. It may require companion entities, repositories, imports and transaction configuration and is **not** an independently runnable `DemoQ195.java`. The [companion test project](../examples/ch09-transactions-jpa/README.md) provides runnable examples for core concepts.

```java
public void submit(String id) {
  persistence.markPending(id);  // separate @Transactional bean, commits
  GatewayResult result = gateway.send(id); // no DB transaction held
  persistence.recordOutcome(id, result);  // new short local transaction
}
```

### SQL and database-level behavior
The SQL below targets **PostgreSQL** when vendor-specific. It is illustrative; tables and fixtures are defined in the companion example or must be created for your own database.

```sql
-- State machine approach:
UPDATE invoice SET status='PENDING' WHERE id='INV-1';
-- Outbox publisher sends later, outside the DB transaction.
```

### Performance trade-offs
Split durable state transitions into short local transactions and use an outbox, state machine or Saga compensation for external steps. Design idempotent retries and eventual consistency.

### Real production scenario
Save invoice PENDING, commit; send government API request; commit RECEIVED/FAILED in a new transaction, with correlation and dedupe.

### Interview traps
@Transactional does not wrap external HTTP calls into the same ACID transaction; even network timeouts can leave the remote operation committed.

### Follow-up interview question
How would you handle success at the government API followed by a local DB commit failure?

### Interview-ready answer
Holding a DB transaction across slow network I/O keeps a connection and potentially row locks occupied while waiting for a service outside the database. This amplifies contention, pool starvation, deadlocks and p99 latency during external API failures.

---

## Q196. How do optimistic and pessimistic locks differ?

### What?
Optimistic locking checks that the record has not changed since read, often using a @Version column. Pessimistic locking acquires database locks (e.g., SELECT FOR UPDATE) to serialize conflicting writers.

### Why?
Use optimistic concurrency for rare conflicts and short transactions; use pessimistic locks when conflict rate/invariants justify holding locks.

### How it works internally
Hibernate optimistic update generally includes version in WHERE and increments it; if zero rows affected it raises OptimisticLockException or a Spring-converted exception. PESSIMISTIC_WRITE translates to dialect-specific locking SQL; locks stay until transaction end.

### Spring / Java example
The snippet illustrates the relevant implementation. It may require companion entities, repositories, imports and transaction configuration and is **not** an independently runnable `DemoQ196.java`. The [companion test project](../examples/ch09-transactions-jpa/README.md) provides runnable examples for core concepts.

```java
@Entity
class Invoice {
  @Id String id;
  @Version long version;
  String status;
}
interface InvoiceRepository extends JpaRepository<Invoice,String> {
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select i from Invoice i where i.id = :id")
  Optional<Invoice> lockOne(@Param("id") String id);
}
```

### SQL and database-level behavior
The SQL below targets **PostgreSQL** when vendor-specific. It is illustrative; tables and fixtures are defined in the companion example or must be created for your own database.

```sql
-- Optimistic (illustrative):
UPDATE invoice SET status='SENT',version=version+1
WHERE id='INV-1' AND version=3;
-- 0 rows affected => concurrent change, treat as conflict.
SELECT * FROM invoice WHERE id='INV-1' FOR UPDATE;
```

### Performance trade-offs
Optimistic is high-throughput when conflicts are rare but requires retries/merge semantics. Pessimistic reduces retries under contention but raises blocking/deadlock risk.

### Real production scenario
Two invoice workers update the same status: version protects against last-write-wins; bounded retries handle collisions.

### Interview traps
Optimistic locking does not prevent all predicate write-skew anomalies across different rows; transaction isolation and constraints matter.

### Follow-up interview question
What happens when a stale detached entity is merged after another transaction incremented its version?

### Interview-ready answer
Optimistic locking checks that the record has not changed since read, often using a @Version column. Pessimistic locking acquires database locks (e.g., SELECT FOR UPDATE) to serialize conflicting writers. Use optimistic concurrency for rare conflicts and short transactions; use pessimistic locks when conflict rate/invariants justify holding locks.

---

## Q197. How do you detect and resolve database row-lock contention?

### What?
DB row-lock contention occurs when transactions need incompatible locks on the same rows or ranges; detect it with DB wait events, lock graphs, long-running transactions, blocked-query samples and connection-pool metrics.

### Why?
JVM restart or increasing worker threads does not fix the underlying conflicting SQL; it may worsen contention.

### How it works internally
In PostgreSQL examine pg_stat_activity, pg_locks and pg_blocking_pids(pid); in Oracle inspect v$session, v$lock and blockers with DBA access. Cross-reference transaction IDs, SQL plans, lock duration and application request traces. Fix stable lock order, shorter transactions, fewer hot-row updates, indexes for selectors, dedupe and controlled concurrency.

### Spring / Java example
The snippet illustrates the relevant implementation. It may require companion entities, repositories, imports and transaction configuration and is **not** an independently runnable `DemoQ197.java`. The [companion test project](../examples/ch09-transactions-jpa/README.md) provides runnable examples for core concepts.

```java
// Pseudocode metrics in the handler:
Timer.Sample sample=Timer.start(meterRegistry);
try { service.processEvent(event); }
finally { sample.stop(meterRegistry.timer("invoice.event.duration")); }
```

### SQL and database-level behavior
The SQL below targets **PostgreSQL** when vendor-specific. It is illustrative; tables and fixtures are defined in the companion example or must be created for your own database.

```sql
-- PostgreSQL, requires appropriate monitoring permissions:
SELECT pid, wait_event_type, wait_event, state,
       pg_blocking_pids(pid) AS blocked_by, left(query,120) AS sql
FROM pg_stat_activity
WHERE wait_event_type='Lock';
-- Oracle: inspect v$session.blocking_session and v$lock (privileges required).
```

### Performance trade-offs
Indexing can reduce rows scanned/locked for UPDATE, but lock semantics remain engine-specific. Aggressive retries can create a thundering herd.

### Real production scenario
TIM emits bursts to ActiveOrders; repeated updates to a shared invoice status row cause backend wait storms, pool exhaustion and slow endpoints.

### Interview traps
Java Thread.State.BLOCKED indicates JVM monitor wait, NOT proof of database row lock wait; JDBC socket I/O may show RUNNABLE.

### Follow-up interview question
How would you identify blocker session, query and transaction age without restarting containers?

### Interview-ready answer
DB row-lock contention occurs when transactions need incompatible locks on the same rows or ranges; detect it with DB wait events, lock graphs, long-running transactions, blocked-query samples and connection-pool metrics. JVM restart or increasing worker threads does not fix the underlying conflicting SQL; it may worsen contention.

---

## Q198. How does JPA dirty checking work?

### What?
JPA dirty checking detects modifications to managed entities and flushes SQL updates without requiring an explicit save() call for each field change.

### Why?
It explains why seemingly read-only service logic can write to DB and why update SQL appears at flush/commit.

### How it works internally
The persistence context tracks managed entities and snapshots/enhanced change state. At flush Hibernate compares state, schedules DML and orders actions. Flush timing may be before queries or commit under AUTO mode; bytecode enhancement can optimize dirty tracking.

### Spring / Java example
The snippet illustrates the relevant implementation. It may require companion entities, repositories, imports and transaction configuration and is **not** an independently runnable `DemoQ198.java`. The [companion test project](../examples/ch09-transactions-jpa/README.md) provides runnable examples for core concepts.

```java
@Transactional
public void markSent(String id) {
  Invoice invoice=entityManager.find(Invoice.class,id);
  invoice.setStatus("SENT"); // dirty checking schedules UPDATE at flush
}
```

### SQL and database-level behavior
The SQL below targets **PostgreSQL** when vendor-specific. It is illustrative; tables and fixtures are defined in the companion example or must be created for your own database.

```sql
-- Representative SQL when flush executes:
UPDATE invoice SET status='SENT' WHERE id='INV-1';
```

### Performance trade-offs
Tracking many managed objects consumes heap and flush CPU. Use read-only transactions, pagination, batching and clear/detach when appropriate.

### Real production scenario
An invoice service loads a managed row and changes status; UPDATE occurs on commit even if repository.save is omitted.

### Interview traps
Dirty checking applies to MANAGED instances. A detached entity's changes are not automatically synchronized.

### Follow-up interview question
How does Hibernate bytecode enhancement change dirty tracking compared with snapshot comparisons?

### Interview-ready answer
JPA dirty checking detects modifications to managed entities and flushes SQL updates without requiring an explicit save() call for each field change. It explains why seemingly read-only service logic can write to DB and why update SQL appears at flush/commit.

---

## Q199. What are transient, managed, detached and removed entity states?

### What?
JPA states: transient/new entity is not in persistence context; managed entity is tracked; detached entity has identity but is no longer tracked; removed entity is scheduled for deletion while managed context handles lifecycle.

### Why?
This determines whether changing a Java object affects the DB and why merge doesn't simply reattach the same instance.

### How it works internally
persist transitions new entity to managed. find loads a managed instance. detach/clear or closing EntityManager detaches. merge copies detached state into a managed instance and returns that managed instance; remove marks a managed entity removed. SQL often waits for flush.

### Spring / Java example
The snippet illustrates the relevant implementation. It may require companion entities, repositories, imports and transaction configuration and is **not** an independently runnable `DemoQ199.java`. The [companion test project](../examples/ch09-transactions-jpa/README.md) provides runnable examples for core concepts.

```java
@Transactional
public void update(String id) {
  Invoice managed=entityManager.find(Invoice.class,id);
  entityManager.detach(managed);
  managed.setStatus("SENT"); // not tracked
  Invoice attached=entityManager.merge(managed);
  System.out.println(entityManager.contains(attached)); // true
}
```

### SQL and database-level behavior
The SQL below targets **PostgreSQL** when vendor-specific. It is illustrative; tables and fixtures are defined in the companion example or must be created for your own database.

```sql
-- DB update depends on managed-state differences and flush/commit.
```

### Performance trade-offs
Large contexts cause memory and flush overhead. Merge can issue SELECT/UPDATE work and overwrite concurrent fields without version protections.

### Real production scenario
A Kafka listener receives a DTO detached from an HTTP transaction; it must refetch/update through a new transaction, not assume dirty checking.

### Interview traps
The return value of merge is the managed entity; the original passed instance remains detached.

### Follow-up interview question
What is the outcome of calling persist on a detached entity versus merge?

### Interview-ready answer
JPA states: transient/new entity is not in persistence context; managed entity is tracked; detached entity has identity but is no longer tracked; removed entity is scheduled for deletion while managed context handles lifecycle. This determines whether changing a Java object affects the DB and why merge doesn't simply reattach the same instance.

---

## Q200. How do flush and commit differ?

### What?
flush synchronizes pending persistence-context changes with the database using SQL but does not commit the transaction. commit finalizes the transaction and durability/isolation outcome.

### Why?
Tests that query from another connection after flush may still not see uncommitted changes; constraint violations can occur during flush.

### How it works internally
Hibernate ActionQueue coordinates ordered inserts/updates/deletes. A flush may be triggered by explicit flush(), query execution or transaction commit. The DB may detect unique/FK constraints before commit; some constraints can be deferred. Rollback can undo flushed SQL.

### Spring / Java example
The snippet illustrates the relevant implementation. It may require companion entities, repositories, imports and transaction configuration and is **not** an independently runnable `DemoQ200.java`. The [companion test project](../examples/ch09-transactions-jpa/README.md) provides runnable examples for core concepts.

```java
@Transactional
public void create(String id) {
  entityManager.persist(new Invoice(id));
  entityManager.flush(); // executes SQL; still uncommitted
}
```

### SQL and database-level behavior
The SQL below targets **PostgreSQL** when vendor-specific. It is illustrative; tables and fixtures are defined in the companion example or must be created for your own database.

```sql
BEGIN;
INSERT INTO invoice(id) VALUES ('INV-1');
-- Another transaction normally cannot read this uncommitted row.
ROLLBACK; -- undoes the INSERT.
```

### Performance trade-offs
Excess flush calls increase round trips and prevent batching; explicit flush is useful when a failure must surface before later logic.

### Real production scenario
An invoice import flushes batches to detect constraint violations early, but still rolls back the whole local transaction on failure.

### Interview traps
flush != commit; flush also may not immediately issue all SQL in every provider/dialect edge case.

### Follow-up interview question
Why can a duplicate-key exception occur on flush rather than at repository.save?

### Interview-ready answer
flush synchronizes pending persistence-context changes with the database using SQL but does not commit the transaction. commit finalizes the transaction and durability/isolation outcome. Tests that query from another connection after flush may still not see uncommitted changes; constraint violations can occur during flush.

---

## Q201. How does lazy loading cause N+1 queries?

### What?
N+1 occurs when one query loads N parent entities and access to a lazy association triggers up to N additional queries.

### Why?
A small test passes, but production endpoint latency and DB CPU rise with number of invoices.

### How it works internally
Hibernate proxies or persistent collections initialize lazy associations on first use. Iterating parents and mapping child fields causes extra SELECTs, often after the root query. If session is closed, access may throw LazyInitializationException instead of fetching.

### Spring / Java example
The snippet illustrates the relevant implementation. It may require companion entities, repositories, imports and transaction configuration and is **not** an independently runnable `DemoQ201.java`. The [companion test project](../examples/ch09-transactions-jpa/README.md) provides runnable examples for core concepts.

```java
List<Invoice> invoices=invoiceRepository.findAll();
for (Invoice invoice:invoices) {
  System.out.println(invoice.getBuyer().getName()); // potential N extra SELECTs
}
```

### SQL and database-level behavior
The SQL below targets **PostgreSQL** when vendor-specific. It is illustrative; tables and fixtures are defined in the companion example or must be created for your own database.

```sql
SELECT * FROM invoice LIMIT 50;
-- Potential additional:
SELECT * FROM buyer WHERE id=?; -- repeated per invoice
```

### Performance trade-offs
N+1 adds network round trips; measure Hibernate query count and database traces. Fetch only necessary data, but avoid indiscriminate EAGER relations.

### Real production scenario
GET /invoices?page=... loads 50 invoices then issues 50 buyer SELECTs while serializing DTOs.

### Interview traps
Setting EAGER globally is not a universal fix; it can cause cartesian multiplication or unwanted queries.

### Follow-up interview question
How would you detect N+1 in a Spring integration test with SQL statistics?

### Interview-ready answer
N+1 occurs when one query loads N parent entities and access to a lazy association triggers up to N additional queries. A small test passes, but production endpoint latency and DB CPU rise with number of invoices.

---

## Q202. Compare fetch joins, entity graphs and batch fetching.

### What?
Fetch join asks JPQL to load an association in the query; @EntityGraph declares attribute fetching for a query; batch fetching loads multiple lazy associations using IN lists instead of one at a time.

### Why?
Different associations and page sizes require different strategies; a universal fetch-everything approach can blow up memory or break pagination.

### How it works internally
A to-one fetch join usually preserves one parent row per result; to-many joins can duplicate rows and inflate Cartesian products. Hibernate @BatchSize or hibernate.default_batch_fetch_size clusters association initialization into batches. EntityGraph influences provider loading and should be measured.

### Spring / Java example
The snippet illustrates the relevant implementation. It may require companion entities, repositories, imports and transaction configuration and is **not** an independently runnable `DemoQ202.java`. The [companion test project](../examples/ch09-transactions-jpa/README.md) provides runnable examples for core concepts.

```java
@EntityGraph(attributePaths = "buyer")
@Query("select i from Invoice i where i.status = :status")
List<Invoice> findWithBuyer(@Param("status") String status);
// Alternative: @Query("select i from Invoice i join fetch i.buyer where ...")
```

### SQL and database-level behavior
The SQL below targets **PostgreSQL** when vendor-specific. It is illustrative; tables and fixtures are defined in the companion example or must be created for your own database.

```sql
SELECT i.id,b.id,b.name FROM invoice i
JOIN buyer b ON b.id=i.buyer_id WHERE i.status='PENDING';
```

### Performance trade-offs
Fetch joins reduce round trips but can multiply rows; batch fetching balances query count and result-set size. Pageable collection fetch joins are risky due to in-memory pagination/limitations.

### Real production scenario
Use an entity graph for buyer on invoice summaries; use batch fetching for invoice line lists when paging parent invoices.

### Interview traps
A fetch join over multiple collections can trigger MultipleBagFetchException in Hibernate or severe row explosions.

### Follow-up interview question
What would you do to paginate invoices and still load each invoice's lines efficiently?

### Interview-ready answer
Fetch join asks JPQL to load an association in the query; @EntityGraph declares attribute fetching for a query; batch fetching loads multiple lazy associations using IN lists instead of one at a time. Different associations and page sizes require different strategies; a universal fetch-everything approach can blow up memory or break pagination.

---

## Q203. How do cascade and orphanRemoval differ?

### What?
Cascade controls propagation of entity operations (PERSIST, MERGE, REMOVE, REFRESH, DETACH, ALL) from parent to associated child. orphanRemoval=true deletes a child removed from the managed parent relationship when it is an orphan according to mapping semantics.

### Why?
Confusing them can delete shared business records or fail to remove abandoned child rows.

### How it works internally
For @OneToMany(mappedBy=..., cascade=..., orphanRemoval=true), JPA provider tracks association changes and schedules DELETE for dereferenced child; CascadeType.REMOVE propagates when parent itself is removed. The owning side and FK synchronization remain important.

### Spring / Java example
The snippet illustrates the relevant implementation. It may require companion entities, repositories, imports and transaction configuration and is **not** an independently runnable `DemoQ203.java`. The [companion test project](../examples/ch09-transactions-jpa/README.md) provides runnable examples for core concepts.

```java
@Entity class Invoice {
  @Id String id;
  @OneToMany(mappedBy="invoice", cascade=CascadeType.ALL, orphanRemoval=true)
  List<InvoiceLine> lines=new ArrayList<>();
  void removeLine(InvoiceLine line) {
    lines.remove(line); line.invoice=null;
  }
}
```

### SQL and database-level behavior
The SQL below targets **PostgreSQL** when vendor-specific. It is illustrative; tables and fixtures are defined in the companion example or must be created for your own database.

```sql
-- Typical ORM effect after removing owned child:
DELETE FROM invoice_line WHERE id=?;
```

### Performance trade-offs
Large cascades can trigger many SQL statements and lock rows; bulk SQL operations bypass persistence-context cascades and require careful consistency handling.

### Real production scenario
Delete invoice line items removed from an owned invoice aggregate, but never cascade-delete a shared buyer when deleting an invoice.

### Interview traps
orphanRemoval is intended for privately owned children; reparenting and bidirectional collection maintenance require care.

### Follow-up interview question
How do cascade REMOVE and database ON DELETE CASCADE interact?

### Interview-ready answer
Cascade controls propagation of entity operations (PERSIST, MERGE, REMOVE, REFRESH, DETACH, ALL) from parent to associated child. orphanRemoval=true deletes a child removed from the managed parent relationship when it is an orphan according to mapping semantics. Confusing them can delete shared business records or fail to remove abandoned child rows.

---

## Q204. How do composite indexes and leftmost-prefix rules work?

### What?
A composite B-tree index (tenant_id,status,created_at) orders indexed keys lexicographically. Equality on leading columns followed by a range/order on the next column usually gives an efficient searchable prefix.

### Why?
Indexes must match the actual WHERE, JOIN and ORDER BY patterns; a wrongly ordered index can be unused despite having all queried columns.

### How it works internally
The database traverses B-tree pages to find key ranges. PostgreSQL can exploit some non-leading columns through planner choices including skip-scan in newer versions; MySQL rules also vary. The leftmost-prefix principle is a useful default, not an absolute prohibition on other plans.

### Spring / Java example
The snippet illustrates the relevant implementation. It may require companion entities, repositories, imports and transaction configuration and is **not** an independently runnable `DemoQ204.java`. The [companion test project](../examples/ch09-transactions-jpa/README.md) provides runnable examples for core concepts.

```java
// Spring Data repository:
List<Invoice> findTop50ByTenantIdAndStatusOrderByCreatedAtDesc(
  String tenantId, String status);
```

### SQL and database-level behavior
The SQL below targets **PostgreSQL** when vendor-specific. It is illustrative; tables and fixtures are defined in the companion example or must be created for your own database.

```sql
CREATE INDEX idx_invoice_tenant_status_created
  ON invoice(tenant_id, status, created_at DESC);
EXPLAIN SELECT id FROM invoice
  WHERE tenant_id='T1' AND status='PENDING'
  ORDER BY created_at DESC LIMIT 50;
```

### Performance trade-offs
Indexes improve reads but consume disk, write amplification, cache and vacuum/maintenance work. Covering/index-only behavior depends on visibility/map and engine.

### Real production scenario
Optimize `WHERE tenant_id=? AND status=? ORDER BY created_at DESC LIMIT 50` with a matching index rather than scanning millions of invoices.

### Interview traps
A composite index on (a,b) is not identical to two single-column indexes; no universal 'index every column' rule.

### Follow-up interview question
What index would you choose for `tenant_id=? AND created_at>? ORDER BY created_at` and why?

### Interview-ready answer
A composite B-tree index (tenant_id,status,created_at) orders indexed keys lexicographically. Equality on leading columns followed by a range/order on the next column usually gives an efficient searchable prefix. Indexes must match the actual WHERE, JOIN and ORDER BY patterns; a wrongly ordered index can be unused despite having all queried columns.

---

## Q205. How would you read an execution plan for a slow query?

### What?
A query execution plan shows chosen scans, joins, sorting, estimated vs actual row counts and costs, plus buffering/I/O depending on engine. Compare plan to measured execution, not just estimated cost.

### Why?
Slow SQL may come from incorrect cardinality estimates, missing indexes, lock waiting, large intermediate rows or excessive network transfer.

### How it works internally
PostgreSQL EXPLAIN (ANALYZE, BUFFERS) actually executes query; review sequential/index scans, estimated rows vs actual, loops, nested-loop/hash/merge joins, sort spill and shared reads. For mutating statements, wrap in BEGIN/ROLLBACK if safe; ANALYZE still executes side effects while running.

### Spring / Java example
The snippet illustrates the relevant implementation. It may require companion entities, repositories, imports and transaction configuration and is **not** an independently runnable `DemoQ205.java`. The [companion test project](../examples/ch09-transactions-jpa/README.md) provides runnable examples for core concepts.

```java
// Example query designed for explain analysis:
// SELECT i.id, COUNT(l.id) FROM invoice i
// JOIN invoice_line l ON l.invoice_id=i.id
// WHERE i.tenant_id=?
// GROUP BY i.id;
```

### SQL and database-level behavior
The SQL below targets **PostgreSQL** when vendor-specific. It is illustrative; tables and fixtures are defined in the companion example or must be created for your own database.

```sql
EXPLAIN (ANALYZE, BUFFERS)
SELECT i.id, COUNT(l.id) FROM invoice i
JOIN invoice_line l ON l.invoice_id=i.id
WHERE i.tenant_id='T1'
GROUP BY i.id;
-- For updates: run with careful transaction/rollback and privileges.
```

### Performance trade-offs
An index scan can be slower than sequential scan for low-selectivity queries. Stats updates, batching and query shape often outperform hints.

### Real production scenario
An invoice report joins a high-cardinality history table; nested-loop plan repeats a scan 100K times due to bad estimates.

### Interview traps
EXPLAIN alone gives estimates, not runtime. EXPLAIN ANALYZE on UPDATE/DELETE will execute the operation.

### Follow-up interview question
What does 'actual rows=1 loops=10000' tell you about the nested-loop work?

### Interview-ready answer
A query execution plan shows chosen scans, joins, sorting, estimated vs actual row counts and costs, plus buffering/I/O depending on engine. Compare plan to measured execution, not just estimated cost. Slow SQL may come from incorrect cardinality estimates, missing indexes, lock waiting, large intermediate rows or excessive network transfer.

---

## Q206. Compare offset and keyset pagination.

### What?
Offset pagination uses LIMIT/OFFSET to skip earlier rows. Keyset (seek) pagination adds a predicate after the last seen sort key, often using (created_at,id) for stable deterministic traversal.

### Why?
Deep offsets become costly and concurrent inserts/deletes can move records between pages, causing duplicate or missed items.

### How it works internally
Offset pagination requires DB to scan/sort/skip earlier results. Keyset uses index range seek: WHERE (created_at,id) < (:lastCreated,:lastId) ORDER BY created_at DESC,id DESC LIMIT n. Cursor encodes both fields and filter context; maintain deterministic order and consider snapshot consistency.

### Spring / Java example
The snippet illustrates the relevant implementation. It may require companion entities, repositories, imports and transaction configuration and is **not** an independently runnable `DemoQ206.java`. The [companion test project](../examples/ch09-transactions-jpa/README.md) provides runnable examples for core concepts.

```java
// Example DTO holding a seek cursor:
record InvoiceCursor(Instant createdAt, long id) {}
// Use a stable index and retrieve one page; next cursor is last returned row.
```

### SQL and database-level behavior
The SQL below targets **PostgreSQL** when vendor-specific. It is illustrative; tables and fixtures are defined in the companion example or must be created for your own database.

```sql
SELECT id,created_at,status FROM invoice
WHERE tenant_id='T1'
  AND (created_at,id) < (TIMESTAMP '2026-01-01 00:00:00', 900)
ORDER BY created_at DESC,id DESC LIMIT 50;
-- Index: (tenant_id,created_at DESC,id DESC)
```

### Performance trade-offs
Offset supports arbitrary page numbers but slows with depth. Keyset is efficient for next-page navigation but doesn't jump directly to arbitrary page 500.

### Real production scenario
An audit-event feed with millions of entries should use keyset cursor, while a small admin table may use offset.

### Interview traps
Sorting only by non-unique created_at leads to missing/duplicate results. Nullable sort keys and mixed ASC/DESC need special care.

### Follow-up interview question
What happens to cursor correctness when a row's sort key changes between requests?

### Interview-ready answer
Offset pagination uses LIMIT/OFFSET to skip earlier rows. Keyset (seek) pagination adds a predicate after the last seen sort key, often using (created_at,id) for stable deterministic traversal. Deep offsets become costly and concurrent inserts/deletes can move records between pages, causing duplicate or missed items.

---

## Q207. Write SQL for the second distinct highest salary, including ties.

### What?
Second distinct highest salary means the second-ranked *value* when duplicates are collapsed, not necessarily the second row. DENSE_RANK supports ties; a DISTINCT + ORDER BY + OFFSET solution returns the value or no row if absent.

### Why?
Interviewers test ranking semantics and the difference between ROW_NUMBER, RANK and DENSE_RANK.

### How it works internally
DENSE_RANK() OVER(ORDER BY salary DESC) assigns equal salary values the same rank, with no gaps. Filter rank=2 to include all employees tied on the second distinct salary. NULL salaries require a deliberate exclusion/sort policy.

### Spring / Java example
The snippet illustrates the relevant implementation. It may require companion entities, repositories, imports and transaction configuration and is **not** an independently runnable `DemoQ207.java`. The [companion test project](../examples/ch09-transactions-jpa/README.md) provides runnable examples for core concepts.

```java
// PostgreSQL-compatible SQL; return all employees whose salary is second DISTINCT highest.
// See SQL block below.
```

### SQL and database-level behavior
The SQL below targets **PostgreSQL** when vendor-specific. It is illustrative; tables and fixtures are defined in the companion example or must be created for your own database.

```sql
WITH ranked AS (
  SELECT employee_id, salary,
         DENSE_RANK() OVER (ORDER BY salary DESC) AS salary_rank
  FROM employee
  WHERE salary IS NOT NULL
)
SELECT employee_id, salary FROM ranked WHERE salary_rank=2;
-- Single number only:
SELECT DISTINCT salary FROM employee WHERE salary IS NOT NULL
ORDER BY salary DESC LIMIT 1 OFFSET 1;
```

### Performance trade-offs
Window functions can require sort work; suitable indexes may help on large tables. A simple DISTINCT/LIMIT can be cheaper when only one numeric value is required.

### Real production scenario
Find employees sharing the second-highest compensation band while reporting tied employees together.

### Interview traps
`ORDER BY salary DESC LIMIT 1 OFFSET 1` without DISTINCT may return the highest salary twice; using RANK differs when the first place is tied.

### Follow-up interview question
How do you return exactly one second distinct value and what if there is only one salary?

### Interview-ready answer
Second distinct highest salary means the second-ranked *value* when duplicates are collapsed, not necessarily the second row. DENSE_RANK supports ties; a DISTINCT + ORDER BY + OFFSET solution returns the value or no row if absent. Interviewers test ranking semantics and the difference between ROW_NUMBER, RANK and DENSE_RANK.

---

## Q208. How do unique constraints support idempotent inserts?

### What?
A database UNIQUE constraint enforces an idempotency key atomically across concurrent processes. The application can attempt insert and treat a constraint conflict as an already-recorded request, optionally returning the originally stored result.

### Why?
A 'check then insert' sequence races under concurrent consumers: two processes can see no row, both attempt to create it, and duplicate external submissions may follow.

### How it works internally
Create a UNIQUE(tenant_id,idempotency_key) constraint; insert in a short transaction and use PostgreSQL INSERT ... ON CONFLICT DO NOTHING or equivalent engine-specific UPSERT. Persist request-hash and processing status; for repeats compare payload hash to avoid accepting different requests under the same key. Coordinate side effects through a durable outbox/state machine.

### Spring / Java example
The snippet illustrates the relevant implementation. It may require companion entities, repositories, imports and transaction configuration and is **not** an independently runnable `DemoQ208.java`. The [companion test project](../examples/ch09-transactions-jpa/README.md) provides runnable examples for core concepts.

```java
@Transactional
public Receipt accept(String tenant, String key, String hash) {
  // Use DB UNIQUE(tenant,key); atomically insert or read existing row.
  // Reject existing key with a different request hash.
  // Write outbox entry in SAME transaction before external sending.
  return repository.insertOrFind(tenant,key,hash);
}
```

### SQL and database-level behavior
The SQL below targets **PostgreSQL** when vendor-specific. It is illustrative; tables and fixtures are defined in the companion example or must be created for your own database.

```sql
CREATE UNIQUE INDEX uq_request_key ON idempotency_record(tenant_id,request_key);
INSERT INTO idempotency_record(tenant_id,request_key,request_hash,status)
VALUES ('T1','REQ1','sha256:abc','PENDING')
ON CONFLICT(tenant_id,request_key) DO NOTHING;
SELECT request_hash,status FROM idempotency_record
WHERE tenant_id='T1' AND request_key='REQ1';
```

### Performance trade-offs
Unique enforcement uses indexes and can concentrate contention on hot keys. Conflicts are expected flow only when the API defines them; bound retries and avoid deadlocks.

### Real production scenario
Kafka redelivery of invoice submission with the same tenant and idempotency key should not create two invoice rows, including across multiple pods.

### Interview traps
Database uniqueness prevents duplicate DB rows, not necessarily duplicate HTTP calls if request was sent before recording durable state.

### Follow-up interview question
How do you reconcile a remote API success followed by a timeout before recording success locally?

### Interview-ready answer
A database UNIQUE constraint enforces an idempotency key atomically across concurrent processes. The application can attempt insert and treat a constraint conflict as an already-recorded request, optionally returning the originally stored result. A 'check then insert' sequence races under concurrent consumers: two processes can see no row, both attempt to create it, and duplicate external submissions may follow.


## SDE II incident walkthrough — TIM triggers invoice row-lock contention

1. **Symptom:** backlog rises, API p99 exceeds baseline, Hikari connection wait increases, and ActiveOrders backend threads await JDBC responses.
2. **Confirm where the wait lives:** correlate request/transaction IDs with PostgreSQL `pg_stat_activity` / `pg_blocking_pids` or Oracle `v$session` and the exact SQL. `Thread.State.BLOCKED` is a *Java monitor* state, not direct evidence of DB locks.
3. **Find the blocker:** record session age, open transaction age, blocking query, rows accessed and whether a hot status/sequence row is repeatedly updated.
4. **Limit blast radius:** bound event-consumer concurrency, align lock ordering, shorten DB transactions, avoid slow government HTTP calls while locks are held, and eliminate duplicate work with a UNIQUE idempotency key.
5. **Protect consistency:** handle retries outside rolled-back transactions, preserve outbox + invoice atomicity, and distinguish retryable deadlocks from permanent unique constraint conflicts.
6. **Verify:** replay realistic event volumes; compare p50/p95/p99, DB lock wait, queue lag, Hikari pool wait, error rate, retry rate and duplicate invoice count. Keep a rollback route.

## Runnable JPA integration lab

The [Java 17 + Maven + Spring Boot 3.5 + H2 test project](../examples/ch09-transactions-jpa/README.md) demonstrates:
- `@Version` optimistic locking and stale-update detection.
- Local transaction rollback on unchecked failure and configured checked failure.
- Managed entity dirty checking.
- Unique idempotency key / duplicate insert rejection.
- Commit versus flush behavior from a separate transaction (conceptual in chapter).
- PostgreSQL-specific lock queries and keyset paging as SQL reference scripts.

**Do not infer PostgreSQL lock timing or serializable isolation from H2 tests.** Add Testcontainers + PostgreSQL before using those as evidence for production.

## Practice exercises

1. Draw a timeline of two concurrent transactions for dirty reads, non-repeatable reads and phantom reads, and label PostgreSQL-vs-MySQL differences.
2. Reproduce UnexpectedRollbackException via nested REQUIRED transactions with explicit rollback-only state.
3. Compare REQUIRED, REQUIRES_NEW and NESTED under a real JDBC transaction manager; explain savepoint and pool behavior.
4. Create an optimistic locking conflict between two distinct EntityManagers, then demonstrate retry of the **entire** business operation.
5. Turn on Hibernate statistics and show N+1 query count, then compare fetch join, entity graph and batch fetching.
6. Measure offset vs keyset pagination over a million rows with `EXPLAIN (ANALYZE, BUFFERS)`.
7. Implement an invoice/outbox idempotent insert using PostgreSQL `ON CONFLICT` and UNIQUE constraints; race two consumers using Testcontainers.
8. Explain the incident resolution plan for row-lock contention in a multi-replica document submission service.

## Authoritative references
- [Spring declarative transaction management](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative.html)
- [Spring transaction propagation](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/tx-propagation.html)
- [Spring rolling back a declarative transaction](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/rolling-back.html)
- [Spring proxy mode and self-invocation](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/annotations.html)
- [Hibernate ORM 6.6 user guide](https://docs.jboss.org/hibernate/orm/6.6/userguide/html_single/Hibernate_User_Guide.html)
- [PostgreSQL transaction isolation](https://www.postgresql.org/docs/current/transaction-iso.html)
- [PostgreSQL explicit locking](https://www.postgresql.org/docs/current/explicit-locking.html)
- [PostgreSQL EXPLAIN](https://www.postgresql.org/docs/current/using-explain.html)
- [PostgreSQL monitoring statistics](https://www.postgresql.org/docs/current/monitoring-stats.html)

**Progress policy:** written Q&A is not proof of mastered skill or passing tests. Mark Q188–Q208 complete in QUESTIONS.md only after implementing, running and explaining the associated behavior.
