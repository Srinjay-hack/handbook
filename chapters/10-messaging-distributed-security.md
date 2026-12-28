# Chapter 10 — Kafka, ActiveMQ, Distributed Systems & Security

**SDE II · Q209–Q228 · 20 detailed answers · Java / Spring Boot concepts**

**Scope caveat:** Spring snippets are illustrative, not independently runnable. Kafka exactly-once guarantees apply to a defined Kafka transaction boundary, not arbitrary database/HTTP effects. JMS subscription queues, Kafka topic partitions, JWT authentication and tenant authorization have distinct contracts. See the standalone [reliability test lab](../examples/ch10-reliability-lab/README.md), which does not require a broker or model database durability.

[Handbook README](../README.md) · [Question bank](../QUESTIONS.md) · [Chapter 09](09-transactions-jpa-sql.md)

## Learning targets

Explain offset/rebalance failure windows; write idempotent state changes with UNIQUE database keys; design outbox/Saga/resilience; investigate Artemis large-message stalls and Kafka lag; authenticate and authorize OAuth2 workloads with JWT issuer/audience and tenant checks.

## Question index

- Q209. Compare a queue and a topic in JMS.

- Q210. How do Kafka topics, partitions, offsets and consumer groups interact?

- Q211. What ordering guarantees exist within and across partitions?

- Q212. How do rebalances affect consumer processing?

- Q213. What happens if processing succeeds but offset commit fails?

- Q214. How do at-most-once, at-least-once and exactly-once semantics differ?

- Q215. What can Kafka transactions guarantee and what external effects remain outside them?

- Q216. How do retries, exponential backoff, jitter and DLQs interact?

- Q217. How do you design an idempotent payment or invoice consumer?

- Q218. How does the transactional outbox prevent dual-write inconsistency?

- Q219. Compare choreography and orchestration in Saga.

- Q220. How do timeouts, circuit breakers and bulkheads prevent cascading failure?

- Q221. How do you diagnose rising Kafka consumer lag?

- Q222. How would you investigate an ActiveMQ consumer blocked on a large file?

- Q223. What are cache-aside, write-through and cache invalidation trade-offs?

- Q224. How do you prevent a cache stampede?

- Q225. How do API gateway rate limits differ from application concurrency limits?

- Q226. Compare authentication and authorization.

- Q227. How do OAuth2 client credentials, scopes and JWT validation work?

- Q228. How do you handle key rotation and token expiry?

## Q209. Compare a queue and a topic in JMS.

### What?

JMS queues distribute each message to one competing consumer, while topics distribute a copy to each subscription.

### Why?

Choose work sharing for command processing and fan-out for audit or notifications.

### How it works internally

Artemis uses anycast queues and multicast subscription queues; delivery count, acknowledgments, durable subscriptions and broker routing govern replay.

### Java / Spring Boot example

Focused illustrative snippet: requires surrounding classes/imports and configured broker/dependencies as appropriate. See companion lab for independently executable tests.

```java

@JmsListener(destination="invoice.commands") void receive(String body) { process(body); }

```

### Architecture and performance trade-offs

Queues scale workers; durable topics retain offline subscriber work at additional storage cost.

### Production failure scenario

One command queue for invoice workers; separate audit/analytics topic subscriptions.

### Interview traps

A JMS topic is not a Kafka partitioned topic; topic subscribers are distinct from consumer groups.

### Follow-up interview question

How does a durable subscription recover after disconnect?

### Interview-ready answer

JMS queues distribute each message to one competing consumer, while topics distribute a copy to each subscription. Choose work sharing for command processing and fan-out for audit or notifications.

---

## Q210. How do Kafka topics, partitions, offsets and consumer groups interact?

### What?

Kafka topics are partitioned append logs; offsets identify positions within partitions, and consumer groups assign partitions to group members.

### Why?

Partitioning improves throughput and separate consumer groups independently consume retained data.

### How it works internally

A producer key normally determines partition, group coordinator manages assignments, and committed offsets track the next position for recovery.

### Java / Spring Boot example

Focused illustrative snippet: requires surrounding classes/imports and configured broker/dependencies as appropriate. See companion lab for independently executable tests.

```java

@KafkaListener(topics="invoice-events", groupId="processor") void on(ConsumerRecord<String,String> r) { process(r.key(),r.value()); }

```

### Architecture and performance trade-offs

More partitions allow more group parallelism but add metadata and split ordering.

### Production failure scenario

Key events by invoice ID so updates follow the same partition.

### Interview traps

Offsets are not acknowledgments of successful remote HTTP work.

### Follow-up interview question

What happens when a group has more members than partitions?

### Interview-ready answer

Kafka topics are partitioned append logs; offsets identify positions within partitions, and consumer groups assign partitions to group members. Partitioning improves throughput and separate consumer groups independently consume retained data.

---

## Q211. What ordering guarantees exist within and across partitions?

### What?

Kafka log ordering is guaranteed per partition, not across different partitions.

### Why?

State transitions require stable ordering for the same entity.

### How it works internally

Stable entity keys map to partitions; parallel user code can still finish tasks out of order; partition-count changes can alter mapping.

### Java / Spring Boot example

Focused illustrative snippet: requires surrounding classes/imports and configured broker/dependencies as appropriate. See companion lab for independently executable tests.

```java

new ProducerRecord<String,String>("invoice-events", "INV-1", json);

```

### Architecture and performance trade-offs

One partition serializes work; key-partitioning balances independent entities.

### Production failure scenario

Use an invoice ID key and enforce increasing sequence numbers in DB.

### Interview traps

Kafka does not offer a globally ordered multi-partition stream.

### Follow-up interview question

How would you handle replayed older status versions?

### Interview-ready answer

Kafka log ordering is guaranteed per partition, not across different partitions. State transitions require stable ordering for the same entity.

---

## Q212. How do rebalances affect consumer processing?

### What?

Rebalances revoke/reassign partitions when membership or subscriptions change.

### Why?

Long message handling can cause repeated redelivery and consumer lag.

### How it works internally

Poll interval, heartbeats, session timeout and group assignment strategy determine when revocations occur. Commit completed records before partition loss when safe.

### Java / Spring Boot example

Focused illustrative snippet: requires surrounding classes/imports and configured broker/dependencies as appropriate. See companion lab for independently executable tests.

```java

@KafkaListener(topics="invoice-events") void receive(ConsumerRecord<String,String> r, Acknowledgment ack) { persistIdempotently(r); ack.acknowledge(); }

```

### Architecture and performance trade-offs

Large batches or blocking API calls can exceed max.poll.interval.ms.

### Production failure scenario

A 5-MB payload blocks an invoice consumer; another pod receives its partition.

### Interview traps

Increasing session timeout alone will not fix max.poll.interval.ms.

### Follow-up interview question

How do cooperative rebalances differ from eager rebalances?

### Interview-ready answer

Rebalances revoke/reassign partitions when membership or subscriptions change. Long message handling can cause repeated redelivery and consumer lag.

---

## Q213. What happens if processing succeeds but offset commit fails?

### What?

A DB operation may commit while the subsequent Kafka offset commit fails, causing record replay.

### Why?

Correctness requires duplicate-safe effects, not trust in offset progress.

### How it works internally

The DB and Kafka offset commits are separate, so a crash creates a dual-write window. Store an event ID in a UNIQUE DB table in the same transaction as business updates.

### Java / Spring Boot example

Focused illustrative snippet: requires surrounding classes/imports and configured broker/dependencies as appropriate. See companion lab for independently executable tests.

```java

@Transactional void consume(Event e) { if(inbox.insertIfAbsent(e.id())) invoiceRepo.apply(e); }

```

### Architecture and performance trade-offs

Dedup adds DB writes but removes duplicate side effects under replay.

### Production failure scenario

Invoice persisted, pod dies before ACK, event redelivered.

### Interview traps

Auto-commit offset does not prove business processing succeeded.

### Follow-up interview question

What if the same event ID has different payload bytes?

### Interview-ready answer

A DB operation may commit while the subsequent Kafka offset commit fails, causing record replay. Correctness requires duplicate-safe effects, not trust in offset progress.

---

## Q214. How do at-most-once, at-least-once and exactly-once semantics differ?

### What?

At-most-once may lose work, at-least-once may replay, and exactly-once applies only to an explicitly defined transactional boundary.

### Why?

A payment cannot be charged twice merely because a broker retries.

### How it works internally

Commit progress before processing for at-most-once, after processing for at-least-once. Kafka EOS combines produced records and offsets, not arbitrary DB/HTTP effects.

### Java / Spring Boot example

Focused illustrative snippet: requires surrounding classes/imports and configured broker/dependencies as appropriate. See companion lab for independently executable tests.

```java

// Durable inbox with UNIQUE(consumer,eventId), then business update in one DB transaction.

```

### Architecture and performance trade-offs

At-least-once plus idempotency is often a practical cross-system strategy.

### Production failure scenario

Redelivered invoice event produces only one durable status transition.

### Interview traps

Kafka exactly-once does not imply exactly-once money movement.

### Follow-up interview question

What is the boundary of Kafka transactions?

### Interview-ready answer

At-most-once may lose work, at-least-once may replay, and exactly-once applies only to an explicitly defined transactional boundary. A payment cannot be charged twice merely because a broker retries.

---

## Q215. What can Kafka transactions guarantee and what external effects remain outside them?

### What?

Kafka transactions atomically commit Kafka-produced records and consumed offsets for Kafka-to-Kafka processing.

### Why?

Prevents partial Kafka output but does not atomically commit SQL or government APIs.

### How it works internally

Use transactional.id, beginTransaction, send records, sendOffsetsToTransaction and commitTransaction. Consumers with read_committed avoid aborted output. Producer fencing prevents zombie instances from committing.

### Java / Spring Boot example

Focused illustrative snippet: requires surrounding classes/imports and configured broker/dependencies as appropriate. See companion lab for independently executable tests.

```java

// producer.beginTransaction(); producer.send(record); producer.sendOffsetsToTransaction(offsets, groupMetadata); producer.commitTransaction();

```

### Architecture and performance trade-offs

Adds coordination and transaction timeout considerations; keep broker transactions short.

### Production failure scenario

Transform invoice topic into approved-invoice topic without duplicating output across restart.

### Interview traps

DB save inside a Kafka transaction remains an independent transaction.

### Follow-up interview question

How does transactional.id fencing work?

### Interview-ready answer

Kafka transactions atomically commit Kafka-produced records and consumed offsets for Kafka-to-Kafka processing. Prevents partial Kafka output but does not atomically commit SQL or government APIs.

---

## Q216. How do retries, exponential backoff, jitter and DLQs interact?

### What?

Retries reattempt recoverable failures with bounded exponential backoff and jitter; dead-letter handling isolates exhausted or permanent failures.

### Why?

Blind retry storms exacerbate outages and can block ordered partitions.

### How it works internally

Classify 5xx/timeouts versus permanent validation errors; preserve safe correlation metadata, cap attempts and age, and define replay process. Artemis redelivery policy differs from Spring Kafka error handlers.

### Java / Spring Boot example

Focused illustrative snippet: requires surrounding classes/imports and configured broker/dependencies as appropriate. See companion lab for independently executable tests.

```java

// Spring Kafka: DefaultErrorHandler + DeadLetterPublishingRecoverer + bounded BackOff.

```

### Architecture and performance trade-offs

Blocking retries preserve local ordering but stall progress; retry topics trade order for throughput.

### Production failure scenario

Gateway 503 gets limited retries; invalid schema goes to DLQ.

### Interview traps

A DLQ is not a substitute for ownership, monitoring or payload privacy.

### Follow-up interview question

How do you preserve original topic/partition/offset metadata in a Kafka DLQ?

### Interview-ready answer

Retries reattempt recoverable failures with bounded exponential backoff and jitter; dead-letter handling isolates exhausted or permanent failures. Blind retry storms exacerbate outages and can block ordered partitions.

---

## Q217. How do you design an idempotent payment or invoice consumer?

### What?

An idempotent consumer makes repeated delivery yield one durable business effect.

### Why?

Rebalance and crash replay are normal, even after successful processing.

### How it works internally

Write a DB-enforced UNIQUE event key with the invoice update in one local transaction; compare payload hash for key reuse, and make external API idempotent or reconcile ambiguous responses.

### Java / Spring Boot example

Focused illustrative snippet: requires surrounding classes/imports and configured broker/dependencies as appropriate. See companion lab for independently executable tests.

```java

@Transactional void process(Event e) { if (inbox.tryInsert(e.id(),e.hash())) invoiceRepo.apply(e); }

```

### Architecture and performance trade-offs

Extra DB transaction/index cost is necessary for robust replay under multi-pod concurrency.

### Production failure scenario

Two pods race to process the same invoice event; only one passes uniqueness.

### Interview traps

A ConcurrentHashMap cannot protect idempotency across pods or restarts.

### Follow-up interview question

How do you deduplicate after a crash before offset ACK?

### Interview-ready answer

An idempotent consumer makes repeated delivery yield one durable business effect. Rebalance and crash replay are normal, even after successful processing.

---

## Q218. How does the transactional outbox prevent dual-write inconsistency?

### What?

Transactional outbox inserts business state and an event-to-publish record in one DB transaction.

### Why?

Eliminates commit-DB-then-publish failure gap.

### How it works internally

Outbox relay polls or consumes CDC and publishes events; relay checkpoint after publish can fail, so downstream must dedupe.

### Java / Spring Boot example

Focused illustrative snippet: requires surrounding classes/imports and configured broker/dependencies as appropriate. See companion lab for independently executable tests.

```java

@Transactional void create(Invoice i) { invoiceRepo.save(i); outboxRepo.save(Outbox.created(i.id())); }

```

### Architecture and performance trade-offs

Adds relay lag and storage; CDC or polling has operational tradeoffs.

### Production failure scenario

Commit invoice PENDING and outbox SUBMIT_REQUESTED together.

### Interview traps

Outbox does not guarantee exactly-once publishing to downstream HTTP systems.

### Follow-up interview question

What if relay crashes after publishing but before marking sent?

### Interview-ready answer

Transactional outbox inserts business state and an event-to-publish record in one DB transaction. Eliminates commit-DB-then-publish failure gap.

---

## Q219. Compare choreography and orchestration in Saga.

### What?

Saga coordinates local transactions with compensating actions. Choreography uses events; orchestration uses a stateful coordinator.

### Why?

Distributed services cannot generally share a simple local ACID transaction.

### How it works internally

Persist each step and command/event ID, retry safely, and trigger idempotent compensation after failure. Compensating action is a new transaction, not rollback of prior effects.

### Java / Spring Boot example

Focused illustrative snippet: requires surrounding classes/imports and configured broker/dependencies as appropriate. See companion lab for independently executable tests.

```java

enum SagaState { NEW, RESERVED, CHARGED, INVOICED, COMPENSATING, FAILED }

```

### Architecture and performance trade-offs

Choreography reduces central coupling but can obscure flows; orchestration improves visibility but adds coordinator responsibility.

### Production failure scenario

Reserve stock, charge payment, create invoice; refund if later step fails.

### Interview traps

Compensation can fail and may not perfectly undo irreversible effects.

### Follow-up interview question

How would you make a refund compensation idempotent?

### Interview-ready answer

Saga coordinates local transactions with compensating actions. Choreography uses events; orchestration uses a stateful coordinator. Distributed services cannot generally share a simple local ACID transaction.

---

## Q220. How do timeouts, circuit breakers and bulkheads prevent cascading failure?

### What?

Timeouts bound waits, circuit breakers short-circuit unhealthy dependencies, and bulkheads isolate scarce concurrency.

### Why?

Without them a slow downstream can occupy every request worker and cascade failures.

### How it works internally

Breaker tracks recent failure/slow-call outcomes and switches closed/open/half-open; bulkheads use semaphores or executor limits; end-to-end deadline constrains retries.

### Java / Spring Boot example

Focused illustrative snippet: requires surrounding classes/imports and configured broker/dependencies as appropriate. See companion lab for independently executable tests.

```java

Semaphore slots = new Semaphore(10); if(slots.tryAcquire()) try { callGateway(); } finally { slots.release(); }

```

### Architecture and performance trade-offs

Tight limits can shed good traffic; too-generous limits overwhelm dependencies. Tune with latency and error metrics.

### Production failure scenario

Tax API outage should not take invoice query endpoints down.

### Interview traps

Circuit breakers do not replace HTTP timeouts or idempotent retries.

### Follow-up interview question

What is the difference between a semaphore bulkhead and thread-pool bulkhead?

### Interview-ready answer

Timeouts bound waits, circuit breakers short-circuit unhealthy dependencies, and bulkheads isolate scarce concurrency. Without them a slow downstream can occupy every request worker and cascade failures.

---

## Q221. How do you diagnose rising Kafka consumer lag?

### What?

Kafka lag rises when production outpaces consumed-and-committed progress.

### Why?

Lag is a symptom: root causes include partition skew, downstream DB contention and rebalances.

### How it works internally

Compare per-partition log end/current offsets, assignment, poll and processing durations, broker fetch, queue wait, DB pool and commit failures.

### Java / Spring Boot example

Focused illustrative snippet: requires surrounding classes/imports and configured broker/dependencies as appropriate. See companion lab for independently executable tests.

```java

// kafka-consumer-groups.sh --bootstrap-server broker:9092 --describe --group invoice-processor

```

### Architecture and performance trade-offs

More consumer pods only help until partition count or DB concurrency ceiling.

### Production failure scenario

TIM burst increases invoice lag while all workers wait on a hot database row.

### Interview traps

High lag during a bounded burst need not mean data loss.

### Follow-up interview question

How would you distinguish partition skew from repeated offset-commit failure?

### Interview-ready answer

Kafka lag rises when production outpaces consumed-and-committed progress. Lag is a symptom: root causes include partition skew, downstream DB contention and rebalances.

---

## Q222. How would you investigate an ActiveMQ consumer blocked on a large file?

### What?

Artemis large-message stalls may arise from handler blocking, disk paging, credit flow, large-message streaming, unacked delivery or downstream DB lock waits.

### Why?

Restarting consumers can hide symptoms and replay work without fixing the bottleneck.

### How it works internally

Inspect Artemis delivering/queued counts, address paging, broker log, large-message path, consumer thread dumps, payload size, Hikari pool and DB blockers.

### Java / Spring Boot example

Focused illustrative snippet: requires surrounding classes/imports and configured broker/dependencies as appropriate. See companion lab for independently executable tests.

```java

@JmsListener(destination="invoice.large") void process(String payload) { measuredIdempotentProcessing(payload); }

```

### Architecture and performance trade-offs

Move large binary payloads to object storage when appropriate; send bounded references and stream work.

### Production failure scenario

ActiveOrders handler blocks on external file conversion while retaining unacked 5-MB JMS payloads.

### Interview traps

JMS consumer BLOCKED on Java monitor is not the same as DB row-lock wait; ack policy matters.

### Follow-up interview question

What measurements differentiate broker flow-control from handler thread starvation?

### Interview-ready answer

Artemis large-message stalls may arise from handler blocking, disk paging, credit flow, large-message streaming, unacked delivery or downstream DB lock waits. Restarting consumers can hide symptoms and replay work without fixing the bottleneck.

---

## Q223. What are cache-aside, write-through and cache invalidation trade-offs?

### What?

Cache-aside loads and populates on miss; write-through synchronously updates cache and store; write-behind persists asynchronously.

### Why?

Caching improves reads but introduces staleness and concurrent update races.

### How it works internally

For cache-aside, read cache then DB then fill; DB write plus invalidate can race with older fills. Use versioned values, TTL and distributed invalidation where necessary.

### Java / Spring Boot example

Focused illustrative snippet: requires surrounding classes/imports and configured broker/dependencies as appropriate. See companion lab for independently executable tests.

```java

Invoice cached = cache.getIfPresent(id); return cached != null ? cached : cache.get(id, repo::load);

```

### Architecture and performance trade-offs

TTL improves safety with more DB reads; write-through has extra latency; write-behind can lose pending writes on failure.

### Production failure scenario

Invoice reference metadata can be cached; payment authorization should consult authoritative state.

### Interview traps

Cache delete following commit is not fully atomic with concurrent cache miss fills.

### Follow-up interview question

How do you prevent a stale fill from overwriting a newer value?

### Interview-ready answer

Cache-aside loads and populates on miss; write-through synchronously updates cache and store; write-behind persists asynchronously. Caching improves reads but introduces staleness and concurrent update races.

---

## Q224. How do you prevent a cache stampede?

### What?

Cache stampede occurs when many requests simultaneously miss an expired hot key and all load from DB.

### Why?

A synchronized expiration event can saturate database connections.

### How it works internally

Single-flight coalescing allows one in-flight load per key; add TTL jitter, bounded loader capacity and stale-while-revalidate only when semantics allow.

### Java / Spring Boot example

Focused illustrative snippet: requires surrounding classes/imports and configured broker/dependencies as appropriate. See companion lab for independently executable tests.

```java

// Use a bounded loading cache (for example Caffeine) with per-key load coalescing and failure eviction.

```

### Architecture and performance trade-offs

Single-flight reduces duplicate load but readers wait on same failing call; choose timeout and evict failed futures.

### Production failure scenario

Tenant report cache expires across every pod at midnight.

### Interview traps

Local single-flight doesn't coordinate all replicas; never permanently cache a failed future.

### Follow-up interview question

How would you implement cross-replica stampede protection?

### Interview-ready answer

Cache stampede occurs when many requests simultaneously miss an expired hot key and all load from DB. A synchronized expiration event can saturate database connections.

---

## Q225. How do API gateway rate limits differ from application concurrency limits?

### What?

Rate limiting bounds arrivals per time window; concurrency limiting bounds simultaneous in-flight work.

### Why?

100 requests/second can still overwhelm a DB pool of 10 if each request takes seconds.

### How it works internally

Gateway uses token bucket/sliding window; services use semaphores, pool size, admission queues. Cluster-wide limits require shared accounting or quotas.

### Java / Spring Boot example

Focused illustrative snippet: requires surrounding classes/imports and configured broker/dependencies as appropriate. See companion lab for independently executable tests.

```java

if(!databaseSlots.tryAcquire()) throw new OverloadedException(); try { query(); } finally { databaseSlots.release(); }

```

### Architecture and performance trade-offs

Strong distributed limits cost coordination; local bulkheads protect each process. Return 429/503 consistently.

### Production failure scenario

Cap invoice API RPS at gateway and tax API concurrent calls within worker.

### Interview traps

A per-pod semaphore does not enforce a cross-cluster concurrency maximum.

### Follow-up interview question

How do you choose safe concurrency using arrival rate and latency?

### Interview-ready answer

Rate limiting bounds arrivals per time window; concurrency limiting bounds simultaneous in-flight work. 100 requests/second can still overwhelm a DB pool of 10 if each request takes seconds.

---

## Q226. Compare authentication and authorization.

### What?

Authentication verifies who or what is calling; authorization determines permitted actions and resources.

### Why?

A correctly signed token can still request another tenant's invoice.

### How it works internally

Authenticate token using trusted issuer/signature/time; authorize scope plus row-level tenant ownership and resource policy. Apply least privilege and default deny.

### Java / Spring Boot example

Focused illustrative snippet: requires surrounding classes/imports and configured broker/dependencies as appropriate. See companion lab for independently executable tests.

```java

@PreAuthorize("hasAuthority('SCOPE_invoice.write')") public void submit(String tenant, Invoice i) { ownership.assertAllowed(tenant); }

```

### Architecture and performance trade-offs

JWT validation is fast locally but revocation latency is governed by lifetime; privileged checks require audited data access.

### Production failure scenario

invoice.write does not permit reading a different tenant's invoice.

### Interview traps

Scopes alone do not prevent IDOR; valid JWT does not mean global access.

### Follow-up interview question

Where would you enforce tenant scoping in a Spring service and SQL?

### Interview-ready answer

Authentication verifies who or what is calling; authorization determines permitted actions and resources. A correctly signed token can still request another tenant's invoice.

---

## Q227. How do OAuth2 client credentials, scopes and JWT validation work?

### What?

OAuth2 client credentials lets a workload obtain an access token using client authentication, without a human user. JWT validation can verify local signature, issuer, audience, expiry and authorities; tokens may also be opaque.

### Why?

Service-to-service credentials should be short-lived and scoped.

### How it works internally

Resource server loads trusted issuer JWKS, enforces allowed algorithms, validates signature and claims, maps scopes into authorities and checks tenant policy. Configure audience explicitly: Spring defaults are configuration-dependent.

### Java / Spring Boot example

Focused illustrative snippet: requires surrounding classes/imports and configured broker/dependencies as appropriate. See companion lab for independently executable tests.

```java

// Spring Security: .oauth2ResourceServer(o -> o.jwt(Customizer.withDefaults())); // issuer-uri plus explicit audience validator.

```

### Architecture and performance trade-offs

JWT avoids per-request introspection but revocation may lag until expiry. Token acquisition needs bounded caching and refresh.

### Production failure scenario

Invoice worker requests invoice.submit scope to call government API; inbound API validates audience invoice-service.

### Interview traps

Decoding base64 JWT claims is not validation. OAuth2 does not require JWT access tokens.

### Follow-up interview question

How do you validate JWKS rotation and audience mismatch?

### Interview-ready answer

OAuth2 client credentials lets a workload obtain an access token using client authentication, without a human user. JWT validation can verify local signature, issuer, audience, expiry and authorities; tokens may also be opaque. Service-to-service credentials should be short-lived and scoped.

---

## Q228. How do you handle key rotation and token expiry?

### What?

Signing key rotation overlaps publication of old/new JWK public keys while old issued JWTs finish their short validity; client tokens need refresh before expiry.

### Why?

Uncoordinated rotation can reject valid calls, while accepting old compromised keys too long is unsafe.

### How it works internally

Publish new JWK before issuing with new kid, cache JWKS with refresh on unknown trusted kid, keep old verify key through max token age + skew, then retire. Reject untrusted URLs/algorithms in token headers.

### Java / Spring Boot example

Focused illustrative snippet: requires surrounding classes/imports and configured broker/dependencies as appropriate. See companion lab for independently executable tests.

```java

// Configure a trusted JWKS issuer, audience validator, token expiry leeway and monitored JWKS refresh.

```

### Architecture and performance trade-offs

Short TTL improves compromise window but increases issuer load; overlap and request coalescing reduce refresh storms.

### Production failure scenario

Rotate government gateway auth keys without disrupting invoice submissions.

### Interview traps

kid is untrusted selection input, not license to fetch arbitrary JWK URLs; never disable expiry or signature checks to 'fix' rollout.

### Follow-up interview question

What happens when issuer and resource server clocks drift?

### Interview-ready answer

Signing key rotation overlaps publication of old/new JWK public keys while old issued JWTs finish their short validity; client tokens need refresh before expiry. Uncoordinated rotation can reject valid calls, while accepting old compromised keys too long is unsafe.

## End-to-end invoice reliability architecture

```text
API gateway + OAuth2 (issuer/audience/scope/tenant checks)
 -> invoice DB transaction (invoice + idempotency key + outbox)
 -> relay / CDC -> Kafka partitioned by invoiceId
 -> durable inbox dedupe + short DB transaction
 -> bounded external API requests / reconciliation
 -> state update, safe audit, retries/DLQ
```

**Crash windows:** DB succeeds but offset commit fails → replay; relay publishes then crashes before marking delivered → duplicate publish; remote API succeeds but client times out → ambiguous result needing idempotency/reconciliation.

## Practical broker + DB test plan

1. In Testcontainers PostgreSQL create UNIQUE event/inbox key; race two consumers and prove one durable invoice update.

2. With EmbeddedKafka or Testcontainers Kafka, crash consumer after DB commit before offset acknowledgement; restart and verify duplicate-safe replay.

3. Kill outbox relay after broker publish before checkpoint; assert downstream dedupe.

4. Use disposable Artemis broker to test competing queue consumers vs durable topic subscriptions, large-message delivery, redelivery, paging and DLQ.

5. Generate JWTs from a trusted test issuer; test expired, wrong issuer/audience, invalid key ID, insufficient scope, cross-tenant ownership and key rotation.

6. Inject 429/503, long-running government API calls and DB lock contention; observe bounded retries, deadlines, lag, DLQ and thread/pool metrics.

**Production diagnosis:** An ActiveOrders TIM event burst can produce row-lock waits that look like blocked processing. Correlate Artemis queue depth and deliveries, JVM thread dumps, JDBC pool acquisition and DB blocker sessions. Java Thread.State.BLOCKED is monitor contention, not directly a DB row lock.

## Sources

- [Apache Kafka documentation](https://kafka.apache.org/documentation/)

- [Spring Kafka reference](https://docs.spring.io/spring-kafka/reference/)

- [ActiveMQ Artemis documentation](https://activemq.apache.org/components/artemis/documentation/latest/)

- [Spring Security JWT Resource Server](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html)

- [OAuth2 Client Credentials RFC 6749](https://www.rfc-editor.org/rfc/rfc6749#section-4.4)

- [JWT RFC 7519](https://www.rfc-editor.org/rfc/rfc7519)

- [OAuth2 Security Best Current Practice RFC 9700](https://www.rfc-editor.org/rfc/rfc9700)

Questions are authored, not marked as personally mastered in QUESTIONS.md.