# 05 — JPA, Hibernate, Transaction Boundaries and Concurrency

[Chapter 16 overview](README.md) · [Executable Boot 3.5 lab](../../examples/ch16-spring-boot-deep-dive/README.md) · [Spring/Hibernate foundations](../09-transactions-jpa-sql.md)

**Topics:** Q463–Q468. Version-specific notes identify differences in Spring Boot 3.5 vs 4.0; examples use Boot 3.5.0 and Java 17.

## Architecture / execution model

```mermaid
sequenceDiagram
 participant HTTP as HTTP Controller
 participant Proxy as Transaction Proxy
 participant Service as InvoiceApplicationService
 participant Repo as JpaRepository
 participant DB as SQL database
 HTTP->>Proxy: create(request)
 Proxy->>DB: begin local transaction
 Proxy->>Service: create
 Service->>Repo: existsById then saveAndFlush
 Repo->>DB: SELECT / INSERT / version
 DB-->>Repo: invoice row
 Repo-->>Service: entity
 Service-->>Proxy: DTO
 Proxy->>DB: commit or rollback
 Proxy-->>HTTP: response
```

## Deep interview questions and answers

### Q463. What does @Transactional do internally, and why do self-invocation and exceptions matter?

**Answer with internals:** Spring's usual declarative transaction mode uses AOP proxies around eligible calls to a managed bean. An external invocation through the proxy starts/joins a transaction using a PlatformTransactionManager; it commits on normal return and rolls back by default for RuntimeException and Error, not every checked exception. An internal this.someAnnotatedMethod() call bypasses proxy interception. The transaction only governs resources participating in the selected transaction manager.

**Order/Invoice project illustration:** InvoiceApplicationService.create is a public @Transactional method invoked from an injected controller, not directly from the same service instance.

**Production caveat:** Application framework features do not eliminate the need for correct transaction boundaries, authorization, data integrity, bounded resources, tests and observability. Be precise about guarantees and which component actually enforces them.

**Follow-up challenge:** How would you demonstrate self-invocation with a failing integration test?

**Hands-on verification:** Adapt the [Chapter 16 Spring Boot lab](../../examples/ch16-spring-boot-deep-dive/README.md). Build a failing-case test and explain the result, not just the annotation name.

---

### Q464. What is propagation REQUIRED, REQUIRES_NEW, NESTED and what can go wrong?

**Answer with internals:** REQUIRED joins an existing transaction or opens one; REQUIRES_NEW suspends an existing transaction and uses an independent physical transaction, possibly consuming another DB connection; NESTED uses savepoints if the transaction manager supports them. Incorrect use can exhaust connection pools, surprise callers with UnexpectedRollbackException, or commit audit rows even if business work later rolls back. Spring's exact behavior depends on transaction manager and proxy boundaries.

**Order/Invoice project illustration:** Keep invoice and outbox writes in one REQUIRED transaction; use REQUIRES_NEW for a deliberately independent local audit only after evaluating its consistency implications.

**Production caveat:** Application framework features do not eliminate the need for correct transaction boundaries, authorization, data integrity, bounded resources, tests and observability. Be precise about guarantees and which component actually enforces them.

**Follow-up challenge:** How can REQUIRES_NEW deadlock when the pool has as many connections as busy threads?

**Hands-on verification:** Adapt the [Chapter 16 Spring Boot lab](../../examples/ch16-spring-boot-deep-dive/README.md). Build a failing-case test and explain the result, not just the annotation name.

---

### Q465. Explain isolation, optimistic locking @Version and lost updates.

**Answer with internals:** Isolation belongs to the database transaction and engine; READ_COMMITTED, REPEATABLE_READ and SERIALIZABLE differ in visibility/anomalies, with vendor-specific implementation. @Version adds a version predicate to optimistic updates and detects concurrent modification, generally raising an optimistic-lock exception. It does not protect an unrelated external API call. Unique constraints remain necessary for duplicate business keys.

**Order/Invoice project illustration:** InvoiceEntity includes @Version but the lab has no concurrent update endpoint; database primary keys prevent identical invoice identifiers.

**Production caveat:** Application framework features do not eliminate the need for correct transaction boundaries, authorization, data integrity, bounded resources, tests and observability. Be precise about guarantees and which component actually enforces them.

**Follow-up challenge:** What retry policy would you use for OptimisticLockException and when should you not retry?

**Hands-on verification:** Adapt the [Chapter 16 Spring Boot lab](../../examples/ch16-spring-boot-deep-dive/README.md). Build a failing-case test and explain the result, not just the annotation name.

---

### Q466. When do Hibernate flush, commit and lazy-loading occur?

**Answer with internals:** persist/save schedules entity changes; flush synchronizes SQL with the database before or at commit, but does not commit the transaction by itself. saveAndFlush forces SQL execution yet is not a durability guarantee until successful commit. Lazy proxies/collections may issue SQL on access and can fail outside an open persistence context. Disable open-in-view to make service boundaries visible; avoid N+1 via fetch plans and projections.

**Order/Invoice project illustration:** The lab uses saveAndFlush and spring.jpa.open-in-view=false; tests check persisted status, not production SQL performance.

**Production caveat:** Application framework features do not eliminate the need for correct transaction boundaries, authorization, data integrity, bounded resources, tests and observability. Be precise about guarantees and which component actually enforces them.

**Follow-up challenge:** Why does flush not guarantee a Kafka publish or final committed transaction?

**Hands-on verification:** Adapt the [Chapter 16 Spring Boot lab](../../examples/ch16-spring-boot-deep-dive/README.md). Build a failing-case test and explain the result, not just the annotation name.

---

### Q467. What is @Repository, Spring Data JpaRepository and exception translation?

**Answer with internals:** JpaRepository provides common persistence operations through Spring Data repository proxies, often using EntityManager under the hood. @Repository on concrete DAO implementations can enable translation of provider persistence exceptions into Spring's DataAccessException hierarchy; Spring Data repositories receive managed infrastructure without needing every interface annotated. Do not treat every DataIntegrityViolationException as a duplicate-ID conflict.

**Order/Invoice project illustration:** The lab defines InvoiceRepository extends JpaRepository and maps integrity conflicts generically to HTTP 409 as an educational simplification.

**Production caveat:** Application framework features do not eliminate the need for correct transaction boundaries, authorization, data integrity, bounded resources, tests and observability. Be precise about guarantees and which component actually enforces them.

**Follow-up challenge:** How would you distinguish duplicate key, foreign-key violation and invalid schema on PostgreSQL?

**Hands-on verification:** Adapt the [Chapter 16 Spring Boot lab](../../examples/ch16-spring-boot-deep-dive/README.md). Build a failing-case test and explain the result, not just the annotation name.

---

### Q468. How do you implement idempotent invoice intake with SQL and Kafka?

**Answer with internals:** Accept an idempotency key scoped by tenant/caller and business operation, persist a UNIQUE constraint and store the result and transactional outbox together. A prior successful request can replay the saved response; a different payload with the same key should be rejected using a request fingerprint. The broker relay can publish more than once, so the consumer uses a durable inbox/unique key and state transitions. Database ACID cannot atomically include arbitrary government HTTP calls.

**Order/Invoice project illustration:** The lab's existsById is a convenience check; its database primary key is the real race barrier, but full idempotent replay and outbox are out of scope.

**Production caveat:** Application framework features do not eliminate the need for correct transaction boundaries, authorization, data integrity, bounded resources, tests and observability. Be precise about guarantees and which component actually enforces them.

**Follow-up challenge:** How would you handle an API timeout after the government has accepted an invoice?

**Hands-on verification:** Adapt the [Chapter 16 Spring Boot lab](../../examples/ch16-spring-boot-deep-dive/README.md). Build a failing-case test and explain the result, not just the annotation name.

---

## Practice checklist

Explain the diagram from HTTP entry to DB/broker/provider boundary, identify failure paths and stateful dependencies, and answer all six questions without notes. Use `mvn -B -ntp -f examples/ch16-spring-boot-deep-dive/pom.xml verify`. Tests cover selected behavior in the example, not every point above.

**Primary documentation:** [Spring Boot reference](https://docs.spring.io/spring-boot/reference/) · [Spring Framework reference](https://docs.spring.io/spring-framework/reference/) · [Spring Security reference](https://docs.spring.io/spring-security/reference/).
