# 08 — Testing, Actuator, Observability and Production Debugging

[Chapter 16 overview](README.md) · [Executable Boot 3.5 lab](../../examples/ch16-spring-boot-deep-dive/README.md) · [Spring/Hibernate foundations](../09-transactions-jpa-sql.md)

**Topics:** Q481–Q486. Version-specific notes identify differences in Spring Boot 3.5 vs 4.0; examples use Boot 3.5.0 and Java 17.

## Architecture / execution model

```mermaid
flowchart TD
 Unit["Plain JUnit / Mockito unit tests"] --> Slice["@WebMvcTest + @MockitoBean"]
 Slice --> Jpa["@DataJpaTest + H2"]
 Jpa --> Full["@SpringBootTest + MockMvc"]
 Full --> Containers["Testcontainers: PostgreSQL + Kafka"]
 Containers --> Runtime["Production: Actuator/Micrometer/traces"]
 Runtime --> Debug["Thread dumps, JFR, DB pool, consumer lag"]
```

## Deep interview questions and answers

### Q481. Compare @SpringBootTest, @WebMvcTest, @DataJpaTest and plain Mockito tests.

**Answer with internals:** Plain unit tests do not load the Spring context and isolate Java logic. @WebMvcTest loads MVC slices with controller/advice/conversion and mocked collaborators (modern @MockitoBean vs deprecated @MockBean in 3.5). @DataJpaTest loads a persistence slice, usually transactionally rolling back test changes. @SpringBootTest loads broader Boot context and can use MockMvc or real ports. Test slices are not miniature production replicas; pick based on what behavior you intend to verify.

**Order/Invoice project illustration:** The lab has all three test layers: MockMvc full context, @WebMvcTest controller, and @DataJpaTest repository.

**Production caveat:** Application framework features do not eliminate the need for correct transaction boundaries, authorization, data integrity, bounded resources, tests and observability. Be precise about guarantees and which component actually enforces them.

**Follow-up challenge:** Why can a controller test pass while transaction commit fails against PostgreSQL?

**Hands-on verification:** Adapt the [Chapter 16 Spring Boot lab](../../examples/ch16-spring-boot-deep-dive/README.md). Build a failing-case test and explain the result, not just the annotation name.

---

### Q482. How do @MockitoBean, @MockBean, @Mock, @InjectMocks and @MockMvc relate?

**Answer with internals:** Mockito @Mock creates a mock in plain Java tests; @InjectMocks tries to inject mocks into a test-created target, not a Spring context. Spring's @MockitoBean overrides/creates a bean in an ApplicationContext for slice/integration tests and is the supported choice in recent Framework 6.2/Boot 3.5. Boot @MockBean is deprecated in that generation and removed in Boot 4; don't combine the annotations casually. MockMvc executes MVC dispatch in-process without a real network server.

**Order/Invoice project illustration:** InvoiceControllerSliceTest uses @MockitoBean for InvoiceApplicationService so MVC mapping/validation is tested independently.

**Production caveat:** Application framework features do not eliminate the need for correct transaction boundaries, authorization, data integrity, bounded resources, tests and observability. Be precise about guarantees and which component actually enforces them.

**Follow-up challenge:** How does @MockitoBean affect Spring's test context cache?

**Hands-on verification:** Adapt the [Chapter 16 Spring Boot lab](../../examples/ch16-spring-boot-deep-dive/README.md). Build a failing-case test and explain the result, not just the annotation name.

---

### Q483. Why are Testcontainers and database migration tests important?

**Answer with internals:** In-memory H2 is fast, but dialect differences, isolation behavior, row locks, index plans, JSON types and constraint violations can differ from PostgreSQL/Oracle. Testcontainers provisions an actual supported database for integration tests, while migration tests apply Flyway/Liquibase scripts from empty and previous schema versions. Container tests require a container runtime and should check concurrency, retries and rollback, not only CRUD.

**Order/Invoice project illustration:** A production-grade invoice lab should add PostgreSQL Testcontainers tests for duplicate business keys and optimistic locking.

**Production caveat:** Application framework features do not eliminate the need for correct transaction boundaries, authorization, data integrity, bounded resources, tests and observability. Be precise about guarantees and which component actually enforces them.

**Follow-up challenge:** Why might a @DataJpaTest roll back changes that a real API transaction commits?

**Hands-on verification:** Adapt the [Chapter 16 Spring Boot lab](../../examples/ch16-spring-boot-deep-dive/README.md). Build a failing-case test and explain the result, not just the annotation name.

---

### Q484. Which Actuator endpoints and Micrometer metrics matter for Spring Boot health?

**Answer with internals:** Actuator health, info, metrics and readiness/liveness endpoints expose useful operational signals, with security/exposure carefully limited. Micrometer instruments counters, timers, gauges and tags; keep metric cardinality bounded—never tag invoiceId, userId or raw error messages. OpenTelemetry/tracing helps connect HTTP requests, database spans and Kafka messages; propagate trusted correlation IDs and avoid logging payload secrets.

**Order/Invoice project illustration:** Monitor request latency percentiles, Hikari pool saturation, 5xx rate, Kafka consumer lag and retries/DLQ volume.

**Production caveat:** Application framework features do not eliminate the need for correct transaction boundaries, authorization, data integrity, bounded resources, tests and observability. Be precise about guarantees and which component actually enforces them.

**Follow-up challenge:** Why is 'health: UP' insufficient to prove that invoices are processing successfully?

**Hands-on verification:** Adapt the [Chapter 16 Spring Boot lab](../../examples/ch16-spring-boot-deep-dive/README.md). Build a failing-case test and explain the result, not just the annotation name.

---

### Q485. How do you debug high CPU, thread contention, memory pressure and slow HTTP in production?

**Answer with internals:** Reproduce or capture evidence before tuning: thread dumps (blocked/waiting threads), JFR recordings (CPU, allocations and locks), GC logs, Hikari pool usage, SQL slow-query plans, request traces and broker lag. Separate CPU-bound bottlenecks from waiting on DB/external I/O; adding threads can worsen lock contention or pool exhaustion. Establish baseline p95/p99 and load profile, change one factor and verify correctness after improvements.

**Order/Invoice project illustration:** When events overwhelm an invoice service, inspect row-lock contention, thread pool queues and consumer partitioning before increasing replicas.

**Production caveat:** Application framework features do not eliminate the need for correct transaction boundaries, authorization, data integrity, bounded resources, tests and observability. Be precise about guarantees and which component actually enforces them.

**Follow-up challenge:** Why can scaling Kafka consumers beyond partition count fail to increase throughput?

**Hands-on verification:** Adapt the [Chapter 16 Spring Boot lab](../../examples/ch16-spring-boot-deep-dive/README.md). Build a failing-case test and explain the result, not just the annotation name.

---

### Q486. What belongs in a production-ready Spring Boot deployment checklist?

**Answer with internals:** Define health/readiness/liveness probes separately, request/connection timeouts, bounded executors, graceful shutdown, externalized secrets, resource limits, structured logging with trace IDs, DB migration gate, backward-compatible API/schema deployments, HPA scaling criteria and rollback strategy. Provide alerts tied to SLOs and runbooks. Unit tests and an actuator endpoint alone cannot establish production readiness or incident recovery.

**Order/Invoice project illustration:** A new invoice integration needs progressive rollout, dashboards for external provider failure, and a safe reconciliation procedure.

**Production caveat:** Application framework features do not eliminate the need for correct transaction boundaries, authorization, data integrity, bounded resources, tests and observability. Be precise about guarantees and which component actually enforces them.

**Follow-up challenge:** What happens to in-flight Kafka messages and an open DB transaction during SIGTERM?

**Hands-on verification:** Adapt the [Chapter 16 Spring Boot lab](../../examples/ch16-spring-boot-deep-dive/README.md). Build a failing-case test and explain the result, not just the annotation name.

---

## Practice checklist

Explain the diagram from HTTP entry to DB/broker/provider boundary, identify failure paths and stateful dependencies, and answer all six questions without notes. Use `mvn -B -ntp -f examples/ch16-spring-boot-deep-dive/pom.xml verify`. Tests cover selected behavior in the example, not every point above.

**Primary documentation:** [Spring Boot reference](https://docs.spring.io/spring-boot/reference/) · [Spring Framework reference](https://docs.spring.io/spring-framework/reference/) · [Spring Security reference](https://docs.spring.io/spring-security/reference/).
