An eight-week preparation plan for Java backend / SDE II interviews. Aim for 2 hours on weekdays and 3 hours on weekend days (16 hours/week). This is a suggested schedule, not a deadline. Focus on explaining internals, writing correct code, discussing trade-offs and connecting concepts to production experience.

**Priority:** P0 = essential; P1 = important; P2 = awareness. Spend roughly 70% of study time on P0, 25% on P1 and 5% on P2. Use Java 17 or 21 for most practice, Java 8-compatible solutions when asked, and JDK 25 for modern feature experiments.

# Eight-week roadmap

| Week | Focus | Deliverable | |
| - | - | - | - |
| 1 | P0 OOP, strings, exceptions, generics | Payment strategy and 10 coding problems | |
| 2 | P0 Collections, Java 8 streams | LRU cache, stream exercises, 10 problems | |
| 3 | P0 Concurrency, JVM | Thread-safe service, thread dump exercise, 8 problems | |
| 4 | P0 Spring Core and Boot | REST API with validation and tests, 8 problems | |
| 5 | P0 Persistence, transactions, messaging | Reliable invoice workflow, 8 problems | |
| 6 | P0 LLD, SOLID, patterns | Two timed designs, 8 problems | |
| 7 | P1 Modern Java 9–25, performance | Feature comparison lab, 8 problems | |
| 8 | Revision, LLD/HLD and mock interviews | Four mocks including two HLD designs, 10 problems, error-log revision | |

Daily routine: 40 minutes theory and verbal recall; 60 minutes coding; 20 minutes reviewing mistakes. On weekends, add a design exercise or mock interview. Revisit weak topics after 1, 3 and 7 days.

# 1. Core Java and OOP (P0)

Study encapsulation, abstraction, inheritance, composition, polymorphism, interfaces vs abstract classes, constructors, access modifiers, static/final, immutable objects, String pool, equals/hashCode, checked vs unchecked exceptions, try-with-resources, generics and PECS. Explain why composition is often preferable to inheritance.

## Method overriding with and without @Override

```java
class Payment {
    void processPayment() {
        System.out.println("Generic payment");
    }
}
class CardPayment extends Payment {
    @Override
    void processPayment() {
        System.out.println("Card payment");
    }
}
class UpiPayment extends Payment {
    // No annotation, but still overrides.
    void processPayment() {
        System.out.println("UPI payment");
    }
}
class Demo {
    public static void main(String[] args) {
        Payment p = new CardPayment();
        p.processPayment(); // Card payment
        p = new UpiPayment();
        p.processPayment(); // UPI payment
    }
}
```

Both subclasses override the inherited instance method. @Override is optional and provides compile-time verification; it does not enable runtime polymorphism. The reference type determines accessible members and overload resolution; the actual object determines which overridden instance method runs. Static methods are hidden, private methods are not overridden, and final methods cannot be overridden. An override cannot reduce visibility or broaden checked exceptions; covariant reference return types are allowed.

Exercise: change UpiPayment to processPayment(int amount). Without @Override this is an overload, not an override; the inherited no-argument method executes. Add @Override and observe the compiler error. Then refactor into a PaymentStrategy interface and inject implementations.

Mock questions: Can we override without @Override? Why does overloading resolve at compile time? Can static, private or final methods be overridden? What happens when a superclass reference points to a subclass? Explain Liskov substitution using a payment example. Why must equal objects have equal hash codes?

# 2. Java 8 through Java 25

Learn features by release and distinguish finalized features from previews/incubators. Do not memorize every JEP; prioritize features used in backend development.

| JDK | Key study topics | Priority |
|---|---|---|
| 8 (LTS) | Lambdas, streams, Optional, default methods, java.time, CompletableFuture | P0 |
| 9 | Modules, JShell, List.of/Set.of/Map.of | P1 |
| 10 | Local variable type inference (var) | P1 |
| 11 (LTS) | HTTP Client, String methods, var in lambda parameters | P1 |
| 12 | Switch expressions (preview), Collectors.teeing | P2 |
| 13 | Text blocks (preview), switch yield (preview) | P2 |
| 14 | Switch expressions final, records preview, helpful NPEs | P1 |
| 15 | Text blocks final, sealed classes preview | P1 |
| 16 | Records, instanceof pattern matching, Stream.toList() | P1 |
| 17 (LTS) | Sealed classes, strong encapsulation of JDK internals | P0 |
| 18 | UTF-8 default charset, simple web server | P2 |
| 19 | Virtual threads and record patterns (preview) | P2 |
| 20 | Scoped values (incubator), virtual threads (second preview) | P2 |
| 21 (LTS) | Virtual threads, record patterns, pattern switch, sequenced collections | P0 |
| 22 | Foreign Function & Memory API, unnamed variables and patterns | P2 |
| 23 | Markdown documentation comments, stream gatherers (second preview) | P2 |
| 24 | Stream gatherers final, Class-File API, virtual-thread synchronization improvements | P1 |
| 25 (LTS) | Scoped values final, compact source files and instance main methods, flexible constructor bodies, module import declarations; structured concurrency remains preview | P1 |

Lab: model an invoice as a Java 17 record; use sealed payment result types and Java 21 pattern switch; compare fixed thread pools and virtual threads for blocking I/O; try a custom stream gatherer on JDK 25. Explain why virtual threads improve blocking-task scalability but do not speed up CPU-bound work. Review migration risks: removed APIs, dependencies, reflection, GC behavior and framework compatibility.

References for release verification: [OpenJDK JEP index](https://openjdk.org/jeps/0), [Java language updates](https://docs.oracle.com/en/java/javase/25/language/).

# 3. Collections and functional programming (P0)

Study ArrayList vs LinkedList; HashMap hashing, collisions, resizing and tree bins; HashSet; LinkedHashMap; TreeMap and comparator ordering; ConcurrentHashMap; PriorityQueue; ArrayDeque; fail-fast iterators (best effort); immutable vs unmodifiable collections; time and space complexity. Streams: lazy intermediate operations, terminal operations, map vs flatMap, reduce, groupingBy, partitioningBy, collectors, primitive streams, parallel stream pitfalls and Optional.

Exercises: group words by length; find first non-repeated character using LinkedHashMap and streams; group invoices by buyer and sum amounts with BigDecimal; sort employees by salary then name; implement O(1) LRU cache using map + doubly linked list; compare with LinkedHashMap. Test empty input, duplicates, null policy and ordering.

Mock questions: How does HashMap.get work? Why are mutable keys dangerous? How does ConcurrentHashMap differ from synchronizedMap? When can parallel streams hurt performance? Is Stream.toList() mutable? How do equals and compareTo affect sorted collections?

# 4. Concurrency and JVM (P0)

Study thread lifecycle, Runnable/Callable, ExecutorService, Future/CompletableFuture, bounded queues, rejection policies, synchronized, volatile, atomic classes, ReentrantLock, read/write locks, deadlock, starvation, happens-before, safe publication, ThreadLocal and virtual threads. JVM: heap, stack, metaspace, class loading, JIT, GC roots, G1/ZGC basics, memory leaks, thread dumps, JFR and profiling.

Exercises: implement a thread-safe inventory reservation using atomic updates or locking; build producer-consumer with BlockingQueue; combine two independent API calls with CompletableFuture and timeouts; deliberately reproduce a deadlock in a local lab and diagnose with jcmd Thread.print. Compare platform and virtual threads with a controlled blocking workload.

Mock questions: Why is volatile count++ not atomic? How do you size a thread pool? How would you diagnose blocked consumers, high CPU or memory leaks? What is the difference between a database row lock and a JVM monitor? How would you prove a performance fix with p95 latency, throughput and error-rate measurements?

# 5. Spring and Spring Boot (P0)

Spring Core: IoC, DI, constructor injection, bean scopes and lifecycle, ApplicationContext, @Component vs @Bean, @Qualifier, AOP and proxy limitations. Boot: starters, auto-configuration, conditional beans, profiles, configuration properties, Actuator, REST controllers, validation, global exception handling, Jackson, filters vs interceptors, testing with JUnit/Mockito, @WebMvcTest and @SpringBootTest. Know Spring Boot 3's Java 17 baseline and Jakarta migration; check compatibility for newer releases.

Persistence: JPA entity lifecycle, lazy/eager loading, N+1, fetch joins, optimistic/pessimistic locking, indexes, pagination, transaction propagation/isolation, rollback rules and self-invocation. Security: OAuth2/JWT, authentication vs authorization, client credentials and scopes. Microservices: Kafka/ActiveMQ, queues vs topics, consumer groups, ordering, retries, DLQ, idempotency, outbox, Saga, timeouts and circuit breakers.

Project: build an order/invoice REST service with create, fetch, status transition and paginated search. Use DTO validation, exception mapping, relational persistence, optimistic locking, idempotency keys and unit/integration tests. Add an outbox event and a consumer that handles duplicates and transient failures. Simulate an external API 500, verify bounded retries and DLQ behavior. Avoid claiming exactly-once external side effects.

Mock questions: How does Boot auto-configuration work? Why constructor injection? Why can @Transactional fail on self-invocation? When does rollback occur? How do you prevent duplicate invoices? How would you investigate database row-lock contention? How do you handle a transaction spanning an external API? What is the difference between Saga and outbox?

# 6. Low-level design (P0)

Study SOLID, composition, cohesion/coupling, UML class relationships, Strategy, Factory, Builder, Observer, Adapter, Decorator, State and Singleton trade-offs. Start each design with requirements, use cases, domain objects, interfaces, invariants, concurrency, failure handling, extensibility and tests. Avoid pattern overuse.

Practice designs: payment gateway (Strategy + Factory); order management (State + inventory reservation); parking lot (allocation strategy); elevator (scheduling strategy); notification service (channel adapters); rate limiter (token bucket); LRU cache; split expense system. Timebox each to 45 minutes.

Mock prompt: design an invoice processing service supporting multiple government API adapters, asynchronous submission, retries, duplicate prevention and audit history. Explain interfaces, state transitions, transaction boundaries and how to add a new country without modifying core logic. Follow-up: two workers process the same invoice concurrently; how do you prevent double submission?

# 7. Coding problem bank

Target 68 problems across eight weeks, including repeat attempts. The following starter bank contains 32 distinct problems; add variants and unseen problems to reach the target. For every solution, explain brute force, optimized approach, time/space complexity, edge cases and tests.

- Arrays/hash maps: Two Sum, Group Anagrams, Product of Array Except Self, Longest Consecutive Sequence.

- Sliding window/two pointers: Longest Substring Without Repeating Characters, Minimum Window Substring, 3Sum, Container With Most Water.

- Stack/queue: Valid Parentheses, Min Stack, Daily Temperatures, Sliding Window Maximum.

- Linked lists: Reverse Linked List, Linked List Cycle, Merge Two Sorted Lists, LRU Cache.

- Binary search/heap: Search in Rotated Sorted Array, Find First and Last Position, Kth Largest Element, Top K Frequent Elements.

- Trees/graphs: Level Order Traversal, Validate BST, Lowest Common Ancestor, Number of Islands, Course Schedule, Clone Graph.

- Dynamic programming/backtracking: Climbing Stairs, Coin Change, Longest Increasing Subsequence, Wildcard Matching, Subsets, Word Search.

Java-specific drills: first non-repeated character, grouping words by length, nested JSON validation that collects every error, comparator chaining, thread-safe counter and producer-consumer. For wildcard matching, practice O(mn) DP and the greedy star-backtracking approach; test empty strings, consecutive stars and full-string matching.

# 8. Mock interview plan

Run four 60-minute mocks: (1) Java/OOP/collections; (2) concurrency/JVM and production debugging; (3) Spring Boot, transactions and messaging; (4) coding + LLD. For each, spend 10 minutes on experience, 35 minutes on the main task, 10 minutes on follow-ups and 5 minutes on feedback. For coding mocks, use a 35-minute problem with no hints initially.

Prepare three truthful STAR stories from backend work: asynchronous invoice integration and retry/DLQ; consumer blocking or database contention diagnosis; configuration automation or modernization. Describe your own contribution, measurements you can substantiate, alternatives, failure modes and lessons. Do not invent metrics.

Score each mock 0–4 in correctness, depth, communication, implementation and testing. Target at least 16/20 with no category below 3; repeat weak areas before scheduling interviews.

```codex-prompt
Act as a Java SDE II interviewer for a developer with four years of experience. Ask one question at a time, starting with OOP and runtime polymorphism, then collections, concurrency, Spring Boot and LLD. Wait for my answer, ask realistic follow-ups, and score correctness, depth and communication. Give a model answer after my attempt.
```

# 9. Preparation checklist

Check a task only when you can explain it without notes, implement a representative example and answer a follow-up. All items start unchecked; update as you complete them.

- [ ] Explain all four OOP pillars and composition vs inheritance.

- [ ] Demonstrate overriding with and without @Override and runtime dispatch.

- [ ] Explain overload resolution, static hiding and override restrictions.

- [ ] Master strings, immutability, exceptions and generics.

- [ ] Explain equals/hashCode and HashMap internals.

- [ ] Compare major collection implementations and complexities.

- [ ] Complete Java 8 stream and Optional exercises.

- [ ] Review Java 9–16 features and preview history.

- [ ] Practice Java 17 records/sealed classes and migration topics.

- [ ] Practice Java 18–21 features including virtual threads.

- [ ] Review Java 22–25 features and preview status.

- [ ] Implement thread-safe counter and producer-consumer.

- [ ] Explain happens-before, locks and CompletableFuture.

- [ ] Diagnose a local deadlock and interpret JVM metrics.

- [ ] Explain Spring DI, bean lifecycle and AOP proxies.

- [ ] Build and test a Spring Boot REST API.

- [ ] Explain JPA, isolation, propagation and rollback.

- [ ] Practice OAuth2/JWT and service authentication.

- [ ] Implement retries, DLQ, idempotency and outbox.

- [ ] Complete payment and order management LLDs.

- [ ] Complete two additional timed LLD exercises.

- [ ] Solve 68 coding problems/attempts and maintain an error log.

- [ ] Prepare three evidence-based production stories.

- [ ] Complete four mock interviews and meet the score target.

## Weekly review log

| Week | Problems completed | Mock score | Weak topics / next action |
|---|---:|---|---|
| 1 | 0/10 | — | — |
| 2 | 0/10 | — | — |
| 3 | 0/8 | — | — |
| 4 | 0/8 | — | — |
| 5 | 0/8 | — | — |
| 6 | 0/8 | — | — |
| 7 | 0/8 | — | — |
| 8 | 0/10 | — | — |

Note: the weekly targets total 70 attempts; the minimum overall target is 68, allowing two missed attempts. Record actual progress, not estimated completion.

# Source context

Based on the recent conversation summaries: Java Interview Handbook (19 Dec 2026), requesting Java 8–25, Spring, Spring Boot and LLD questions for four years of experience; Java OOP Concepts (26 Dec 2026), specifically asking whether overriding and runtime polymorphism work without @Override. Related practice topics include Java streams, wildcard matching, JSON validation and production concurrency. Questions here are representative practice prompts, not independently verified company interview transcripts.


## Chapter 13 HLD extension — optional design practice

The [15 detailed HLD problems](chapters/13-hld/README.md) extend the original 263 questions to **278 authored prompts**. Use the same eight-week study schedule: in Week 6 do Order Management and Ticket Booking; in Week 8 do Invoice Processing and Distributed Job Scheduler as 45-minute mocks. Then rotate the remaining designs based on target roles.

For every mock, derive traffic assumptions, read/write RPS, storage, SLO/RPO/RTO, choose an authoritative data store, state the sharding key, explain cache invalidation, draw a Mermaid architecture, and walk through **crash-after-commit** and **duplicate event** scenarios. Code follow-up: [segregated Spring Boot Order/Invoice sample](examples/ch13-hld-order-invoice/README.md) uses port/adapter layering and transactional outbox intent, with local tests.


## Chapter 14 — 120-Problem Java DSA Track (P0)

[**Full 120-problem study index**](chapters/14-dsa/README.md) · [Runnable Maven/JUnit lab](examples/ch14-dsa/README.md)

Keep the original eight-week Java backend curriculum, but dedicate the bulk of live-coding time to **two new DSA problems on weekdays and a timed mixed set on weekends**. Suggested topic progression: Weeks 1–2 Arrays/Strings/Hashing/Sliding Window/Two Pointers/Binary Search; Weeks 3–4 Stacks/Queues/Linked Lists/Trees/Heaps; Weeks 5–6 Tries/Graphs/DP; Weeks 7–8 Greedy/Backtracking/Bit Manipulation and mocks. Record failures and redo missed problems without looking at solutions. Read Chapter 14's baseline and optimized explanations, then rewrite from a blank file and run edge-case tests.

**Counting:** 278 original Java/LLD/HLD prompts plus 120 newly authored DSA coding problems = **398 interview prompts across 14 chapters**. The 120 listed code methods and JUnit tests are educational references. Their presence is not proof of passing tests until CI completes.


## Chapter 15 — Java Design Patterns and SOLID (P0/P1)

[**17 patterns / 40 interview Q&A**](chapters/15-design-patterns/README.md) · [Runnable Java 17/JUnit patterns lab](examples/ch15-design-patterns/README.md)

**Study sequence:** Week 1–2: Singleton, Factory Method, Builder, Strategy; Week 3–4: Adapter, Proxy, Decorator, Abstract Factory; Week 5–6: Chain of Responsibility, State, Observer, Command; Week 7–8: Template Method, Facade, Composite, Prototype, Iterator, and mock LLD rounds. For each answer draw the UML diagram, explain when *not* to use the pattern, and connect it to an invoice/order/payment scenario. Add Java tests for invalid inputs and concurrency. This expands the handbook from 398 to **438 authored interview prompts across 15 chapters**. The examples model local Java behavior; broker, database and external API guarantees need separate integration testing.


## Chapter 16 — Spring Boot Annotations, Internals and Production Deep Dive (P0)

[**48 deep interview Q&A**](chapters/16-spring-boot-deep-dive/README.md) · [Spring Boot/JPA/MockMvc Maven lab](examples/ch16-spring-boot-deep-dive/README.md)

Study in this sequence over four focused rounds: **(1)** bean registration, IoC, annotation semantics and lifecycle; **(2)** auto-configuration, typed properties, profiles, DispatcherServlet and Bean Validation; **(3)** JPA/Hibernate, rollback, propagation, optimistic locks, Spring AOP proxies, cache/async and events; **(4)** OAuth2/JWT resource server, test slices, Testcontainers, Actuator, metrics and performance incidents. For each annotation identify the infrastructure that interprets it and prove a failure behavior with a test. In a mock interview, trace an Order/Invoice request from servlet filter to database, then simulate a Kafka redelivery and ambiguous government API timeout.

**Coverage count:** 438 previously authored prompts + 48 new Spring Boot interviews = **486 numbered prompts across 16 chapters**. The illustrative lab targets Boot 3.5.0 on Java 17; Bootstrap 4 migration implications are discussed separately and do not imply the lab itself runs Boot 4.
