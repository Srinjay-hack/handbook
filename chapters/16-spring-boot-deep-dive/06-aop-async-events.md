# 06 — AOP, Async Execution, Scheduling, Caching and Events

[Chapter 16 overview](README.md) · [Executable Boot 3.5 lab](../../examples/ch16-spring-boot-deep-dive/README.md) · [Spring/Hibernate foundations](../09-transactions-jpa-sql.md)

**Topics:** Q469–Q474. Version-specific notes identify differences in Spring Boot 3.5 vs 4.0; examples use Boot 3.5.0 and Java 17.

## Architecture / execution model

```mermaid
flowchart LR
 Client["InvoiceController"] --> Proxy["Spring AOP proxy"]
 Proxy --> Tx["@Transactional interceptor"]
 Tx --> Service["InvoiceApplicationService"]
 Service --> DB["DB transaction"]
 Service --> Event["ApplicationEventPublisher"]
 Event --> Listener["@EventListener local callback"]
 Event --> Async["@Async bounded executor"]
 Async --> Pitfall["Failure / queue saturation"]
 DB -. no atomic delivery .-> Kafka["Kafka / outbox relay"]
```

## Deep interview questions and answers

### Q469. How do Spring AOP proxies work: JDK dynamic proxy vs CGLIB?

**Answer with internals:** Spring AOP commonly intercepts method execution on Spring-managed objects via proxies. JDK dynamic proxies implement interfaces; class-based proxies generate subclasses and have limits with final classes/methods and inaccessible/private methods. Calls that never pass through the proxy, including typical self-invocation, do not trigger its advice. Spring's exact default proxy strategy depends on configuration and version. AspectJ weaving is different from proxy-based AOP.

**Order/Invoice project illustration:** @Transactional, caching and method-security concerns often share proxy interception and can interact in nonobvious order.

**Production caveat:** Application framework features do not eliminate the need for correct transaction boundaries, authorization, data integrity, bounded resources, tests and observability. Be precise about guarantees and which component actually enforces them.

**Follow-up challenge:** How can @Transactional and @Async order change when the transaction starts?

**Hands-on verification:** Adapt the [Chapter 16 Spring Boot lab](../../examples/ch16-spring-boot-deep-dive/README.md). Build a failing-case test and explain the result, not just the annotation name.

---

### Q470. What is @Async and why does it not make blocking code non-blocking?

**Answer with internals:** @Async submits an eligible method invocation through a Spring proxy to an Executor; it moves work to another thread but the underlying JDBC or HTTP operation can still block that worker. Choose a bounded executor with rejection policy and monitoring; avoid default unlimited queues. ThreadLocal request/security/transaction contexts do not automatically cross threads. Expose Future/CompletableFuture or handle uncaught void-method failures explicitly.

**Order/Invoice project illustration:** Use @Async for bounded report generation rather than spawning arbitrary threads for every incoming request.

**Production caveat:** Application framework features do not eliminate the need for correct transaction boundaries, authorization, data integrity, bounded resources, tests and observability. Be precise about guarantees and which component actually enforces them.

**Follow-up challenge:** Why is returning CompletableFuture from @Async not sufficient for resilience?

**Hands-on verification:** Adapt the [Chapter 16 Spring Boot lab](../../examples/ch16-spring-boot-deep-dive/README.md). Build a failing-case test and explain the result, not just the annotation name.

---

### Q471. Compare @Scheduled fixedRate, fixedDelay and cron, including clustered deployments.

**Answer with internals:** fixedRate is measured between scheduled start times, fixedDelay after completion, and cron follows a calendared expression/time zone. Execution overlap depends on the scheduler and configuration; neither @Scheduled nor a cron expression establishes one global execution across replicas. Use durable job records and leader election/lease with fencing where singleton cluster semantics are required.

**Order/Invoice project illustration:** An invoice reconciliation cron on 5 pods must not process the same provider request without locking or idempotency.

**Production caveat:** Application framework features do not eliminate the need for correct transaction boundaries, authorization, data integrity, bounded resources, tests and observability. Be precise about guarantees and which component actually enforces them.

**Follow-up challenge:** What does a distributed lock fail to protect if a lease expires while an old worker is still running?

**Hands-on verification:** Adapt the [Chapter 16 Spring Boot lab](../../examples/ch16-spring-boot-deep-dive/README.md). Build a failing-case test and explain the result, not just the annotation name.

---

### Q472. How does @Cacheable differ from @CachePut and @CacheEvict?

**Answer with internals:** @Cacheable checks cache before eligible method invocation, @CachePut always runs method and updates cache, @CacheEvict removes entries according to configured condition/beforeInvocation. Cache abstractions are typically proxy-based and can be bypassed by self-invocation. Spring's abstraction alone does not guarantee a distributed cache, atomic cache/database update, or consistency during concurrent misses. Define TTL and key scope explicitly.

**Order/Invoice project illustration:** Caching invoice reads by (tenantId, invoiceId) requires isolation and invalidation after status changes.

**Production caveat:** Application framework features do not eliminate the need for correct transaction boundaries, authorization, data integrity, bounded resources, tests and observability. Be precise about guarantees and which component actually enforces them.

**Follow-up challenge:** Why can a cache key missing tenantId create a data leak?

**Hands-on verification:** Adapt the [Chapter 16 Spring Boot lab](../../examples/ch16-spring-boot-deep-dive/README.md). Build a failing-case test and explain the result, not just the annotation name.

---

### Q473. What is @EventListener vs @TransactionalEventListener and what are its pitfalls?

**Answer with internals:** @EventListener handles in-process Spring events, generally synchronously unless configured otherwise. @TransactionalEventListener is bound to a transaction phase (AFTER_COMMIT by default); if no active transaction exists, events are normally discarded unless fallbackExecution is enabled. AFTER_COMMIT listeners do not make a Kafka publish durable: the process can crash after DB commit before the listener emits the event. Use a transactional outbox for reliable external events.

**Order/Invoice project illustration:** A local event may update metrics; invoice-submitted Kafka event should originate from durable outbox records.

**Production caveat:** Application framework features do not eliminate the need for correct transaction boundaries, authorization, data integrity, bounded resources, tests and observability. Be precise about guarantees and which component actually enforces them.

**Follow-up challenge:** What happens if the JVM crashes between commit and an AFTER_COMMIT callback?

**Hands-on verification:** Adapt the [Chapter 16 Spring Boot lab](../../examples/ch16-spring-boot-deep-dive/README.md). Build a failing-case test and explain the result, not just the annotation name.

---

### Q474. How do @Retryable, circuit breakers and timeouts differ?

**Answer with internals:** A retry repeats an operation after potentially transient failure, a circuit breaker short-circuits calls when failures exceed a policy, and a timeout bounds time spent waiting. These are independent tools, each requiring idempotency, bounded attempts, backoff, concurrency limits and observability. Annotation availability differs by installed library and Spring version: do not assume @Retryable is automatically present in every Boot app. Spring Boot 4 migrations can change retry-library dependency management.

**Order/Invoice project illustration:** Never blindly retry an ambiguous government submission without provider request key or reconciliation.

**Production caveat:** Application framework features do not eliminate the need for correct transaction boundaries, authorization, data integrity, bounded resources, tests and observability. Be precise about guarantees and which component actually enforces them.

**Follow-up challenge:** How would you set the retry budget across HTTP, Kafka worker and government API layers?

**Hands-on verification:** Adapt the [Chapter 16 Spring Boot lab](../../examples/ch16-spring-boot-deep-dive/README.md). Build a failing-case test and explain the result, not just the annotation name.

---

## Practice checklist

Explain the diagram from HTTP entry to DB/broker/provider boundary, identify failure paths and stateful dependencies, and answer all six questions without notes. Use `mvn -B -ntp -f examples/ch16-spring-boot-deep-dive/pom.xml verify`. Tests cover selected behavior in the example, not every point above.

**Primary documentation:** [Spring Boot reference](https://docs.spring.io/spring-boot/reference/) · [Spring Framework reference](https://docs.spring.io/spring-framework/reference/) · [Spring Security reference](https://docs.spring.io/spring-security/reference/).
