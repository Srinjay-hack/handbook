# Java SDE II Interview Handbook

A practical Java backend interview preparation repository for developers with about **3–5 years of experience**, targeting SDE II roles.

**Scope:** Java 8–25, OOP, polymorphism, collections internals, generics, streams, concurrency, JVM/GC, Spring and Spring Boot, transactions, JPA/SQL, Kafka, distributed systems, coding and low-level design.

> **Progress:** 263 of 263 questions have authored answers (Chapters 1–12). All 12 chapter drafts are complete. Examples are educational; automated compilation and end-to-end integration tests have not yet been verified.

## Start here

1. [Eight-week study roadmap](ROADMAP.md) — weekly priorities, practice exercises, mock interviews and a study checklist.
2. [Complete 263-question bank](QUESTIONS.md) — each question has an unchecked tracking box.
3. [Chapter 01: OOP, overriding and runtime polymorphism — Q001–Q015](chapters/01-oop-polymorphism.md) — detailed explanations and examples.
4. [Chapter 02: Object model, strings, exceptions and generics — Q016–Q035](chapters/02-core-java-object-model-strings-exceptions-generics.md) — what, why, internal execution, runnable code, production scenarios and interview follow-ups.
5. [Chapter 03: Java Collections internals — Q036–Q059](chapters/03-java-collections-internals.md) — hashing, collision trees, iterator semantics, concurrent maps, LRU and complexity trade-offs.
6. [Chapter 04: Java Functional Programming & Streams — Q060–Q079](chapters/04-java-functional-programming-streams.md) — lambdas, pipeline internals, collectors, reductions and parallel stream traps.
7. [Chapter 05: Multithreading, concurrency and JMM — Q080–Q114](chapters/05-java-concurrency-memory-model.md) — happens-before, locks, atomic classes, thread pools, CompletableFuture and virtual threads.
8. [Chapter 06: JVM Internals, Garbage Collection and Performance — Q115–Q134](chapters/06-jvm-gc-performance.md) — heap, metaspace, class loading, JIT, collectors, JFR, thread dumps and production diagnostics.
9. [Chapter 07: Modern Java 9–25 — Q135–Q158](chapters/07-modern-java-9-to-25.md) — modules, records, sealed types, virtual threads, Java 25 features and safe migrations.
10. [Chapter 08: Spring Core & Spring Boot — Q159–Q187](chapters/08-spring-core-spring-boot.md) — IoC, bean lifecycle, AOP, auto-configuration, MVC, validation, testing and performance.
11. [Chapter 08 runnable Spring Boot sample](examples/ch08-spring-boot/README.md) — Java 17 / Boot 3.5 Maven app with tests.
12. [Chapter 09: Spring Transactions, JPA & SQL — Q188–Q208](chapters/09-transactions-jpa-sql.md) — transaction isolation, locking, Hibernate, indexing, pagination and idempotency.
13. [Chapter 09 practical JPA test lab](examples/ch09-transactions-jpa/README.md) — Maven tests and PostgreSQL SQL reference.
14. [Chapter 10: Kafka, ActiveMQ, Distributed Systems & Security — Q209–Q228](chapters/10-messaging-distributed-security.md) — delivery guarantees, outbox, Sagas, resilience, caching, OAuth2 and JWT.
15. [Chapter 10 Java reliability test lab](examples/ch10-reliability-lab/README.md) — Maven tests for idempotency, retries and bulkheads.
16. [Chapter 11: Java coding and output drills — Q229–Q248](chapters/11-java-coding-output-drills.md) — output traces, data structures, concurrency, streams and coding solutions.
17. [Chapter 11 Java/JUnit coding lab](examples/ch11-java-coding/README.md) — executable Java implementations and focused tests; Spring REST tests are in Chapter 08.
18. [Chapter 12: Low-Level Design & System Design — Q249–Q263](chapters/12-low-level-system-design.md) — 15 designs with diagrams, invariants, concurrency and failure recovery.
19. [Chapter 12 runnable Java/JUnit design lab](examples/ch12-system-design/README.md) — single-JVM reference implementations and 15 focused JUnit tests.
20. [GitHub Actions Maven CI](.github/workflows/maven-ci.yml) — 5 projects × Java 17/21/25, Maven verify and downloadable JUnit reports. [CI guide](CI.md).

## Chapter roadmap

| Chapter | Topic | Questions | Answers |
| --- | --- | --- | ---: |
| 01 | OOP and dispatch | Q001–Q015 | 15/15 |
| 02 | [Object model, strings, exceptions, generics](chapters/02-core-java-object-model-strings-exceptions-generics.md) | Q016–Q035 | 20/20 |
| 03 | [Collections internals](chapters/03-java-collections-internals.md) | Q036–Q059 | 24/24 |
| 04 | [Java 8 functional programming & streams](chapters/04-java-functional-programming-streams.md) | Q060–Q079 | 20/20 |
| 05 | [Concurrency and Java Memory Model](chapters/05-java-concurrency-memory-model.md) | Q080–Q114 | 35/35 |
| 06 | [JVM and GC performance](chapters/06-jvm-gc-performance.md) | Q115–Q134 | 20/20 |
| 07 | [Modern Java 9–25](chapters/07-modern-java-9-to-25.md) | Q135–Q158 | 24/24 |
| 08 | [Spring Core and Spring Boot](chapters/08-spring-core-spring-boot.md) | Q159–Q187 | 29/29 |
| 09 | [Transactions, SQL and persistence](chapters/09-transactions-jpa-sql.md) | Q188–Q208 | 21/21 |
| 10 | [Messaging, distributed systems and security](chapters/10-messaging-distributed-security.md) | Q209–Q228 | 20/20 |
| 11 | [Code-output and hands-on drills](chapters/11-java-coding-output-drills.md) | Q229–Q248 | 20/20 |
| 12 | [LLD and system design](chapters/12-low-level-system-design.md) | Q249–Q263 | 15/15 |

## Answer format

Each completed answer covers **what and how**, **why it matters**, **a Java snippet**, **interview traps**, **a follow-up prompt** and **an interview-ready summary**. Future chapters should additionally trace internals and give operational trade-offs, testing approaches and production failure scenarios where applicable.

## Recommended study method

For every question: explain the idea aloud in under 2 minutes; draw or trace its mechanism; predict the code output before running it; implement a practical variation; answer a follow-up; then mark the item in `QUESTIONS.md` after genuine recall.

The question bank is synthesized from candidate reports, standard Java specifications and backend engineering practice, **not** a verbatim record of questions asked by every company.

## Sources and live study material

- [Existing ChatGPT Study Roadmap and question bank](https://chatgpt.com/space/page_00cb7ed983788191a58706f26ff7e1d0)
- [ChatGPT deep-answer handbook](https://chatgpt.com/space/page_062c56b0670c8191a5e2fc43d60f324c)
- [Java Language Specification](https://docs.oracle.com/javase/specs/jls/se25/html/index.html)
- [Spring Framework reference](https://docs.spring.io/spring-framework/reference/)

Code samples are educational snippets. They have **not** yet been validated by a compiled automated test suite.
