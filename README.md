# Java Interview Questions and Answers — SDE 2 / Java DSA, Backend and System Design Handbook

[**Track your learning progress**](https://srinjay-hack.github.io/handbook/study-progress/) — mark Q001–Q486 **Not Started / In Progress / Completed**, follow a live progress bar, and **resume from the last question** without rereading the handbook from the beginning. Progress is stored in your browser by default; optional authenticated cross-device sync requires [site-owner configuration](site/AUTH_SETUP.md).

**486 Java, DSA, Spring Boot and system design interview questions with detailed answers, architecture diagrams and practical labs** for software engineers with **3–5 years of experience** preparing for **SDE 2 / SDE II, Java backend developer, and senior software engineer interviews**.

Covering **Core Java 8–25, OOP, Collections, Streams, multithreading, JVM/GC, Spring Boot, Spring transactions, Hibernate/JPA, SQL, Kafka, ActiveMQ, microservices, low-level design (LLD), high-level design (HLD), and Java design patterns with SOLID**.

[**Explore all 486 interview questions**](QUESTIONS.md) · [**Follow the 8-week preparation roadmap**](ROADMAP.md) · [**Browse detailed chapters**](#java-interview-topics-and-chapters) · [**Run Java projects and JUnit tests**](#hands-on-java-spring-boot-projects) · [**View CI results**](https://github.com/Srinjay-hack/handbook/actions/workflows/maven-ci.yml)

> **Status:** 486/486 interview answers and coding exercises are authored across 16 chapters (263 original Java/LLD + 15 HLD + 120 DSA + 40 design-pattern Q&A + 48 Spring Boot deep-dive Q&A). Runnable Maven projects cover Chapters 08–16; [GitHub Actions](.github/workflows/maven-ci.yml) checks sample builds on Java 17, 21, and 25. The handbook's standalone Markdown snippets and distributed integration scenarios are not all compiled or production-tested.

## Documentation website

The handbook includes a **searchable documentation website** built with Material for MkDocs and deployed through GitHub Pages. It features full-text search, mobile navigation, light/dark themes, Java syntax highlighting, and rendered Mermaid diagrams for the 15 HLD systems.

- [Website setup and local preview instructions](site/README.md)
- [GitHub Pages publishing workflow](.github/workflows/publish-site.yml)
- [Check publishing status](https://github.com/Srinjay-hack/handbook/actions/workflows/publish-site.yml)

**Expected site URL after GitHub Pages is enabled and the deploy job succeeds:** `https://srinjay-hack.github.io/handbook/`. The presence of this configuration does not by itself prove the public URL is live. The owner may need to select **Settings → Pages → Build and deployment → GitHub Actions** once.

## Who should use this Java interview handbook?

This is a structured learning resource for developers preparing for **Java developer interviews (3–5 years experience)**, **Spring Boot microservices interviews**, or **SDE 2 backend interviews**. Each chapter emphasizes *why the feature exists*, *how it works internally*, *what breaks in production*, and *how to explain trade-offs in an interview*.

**What you'll find:** 486 organized prompts, detailed explanations, interview traps and follow-ups, Java code/output walkthroughs, **120 DSA coding exercises and 40 design-pattern Q&A**, real-world invoice/order-processing scenarios, HLD and LLD diagrams, Maven/JUnit examples and a practical study plan.

## Java interview topics and chapters

| Chapter | Interview topics | Questions | Deep-dive answers |
| --- | --- | --- | --- |
| 01 | [Java OOP, polymorphism, overriding and overloading](chapters/01-oop-polymorphism.md) | Q001–Q015 | 15 |
| 02 | [Core Java: objects, String, exceptions and generics](chapters/02-core-java-object-model-strings-exceptions-generics.md) | Q016–Q035 | 20 |
| 03 | [Java Collections interview questions: HashMap, ArrayList and internals](chapters/03-java-collections-internals.md) | Q036–Q059 | 24 |
| 04 | [Java 8 Streams, lambda expressions and functional programming](chapters/04-java-functional-programming-streams.md) | Q060–Q079 | 20 |
| 05 | [Java multithreading, concurrency and memory model (JMM)](chapters/05-java-concurrency-memory-model.md) | Q080–Q114 | 35 |
| 06 | [JVM internals, garbage collection and performance tuning](chapters/06-jvm-gc-performance.md) | Q115–Q134 | 20 |
| 07 | [Modern Java interview questions: Java 9–25 features](chapters/07-modern-java-9-to-25.md) | Q135–Q158 | 24 |
| 08 | [Spring Core and Spring Boot interview questions](chapters/08-spring-core-spring-boot.md) | Q159–Q187 | 29 |
| 09 | [Spring @Transactional, Hibernate/JPA, SQL and database locks](chapters/09-transactions-jpa-sql.md) | Q188–Q208 | 21 |
| 10 | [Kafka, ActiveMQ, distributed systems, OAuth2 and JWT](chapters/10-messaging-distributed-security.md) | Q209–Q228 | 20 |
| 11 | [Java coding interview questions and output-based exercises](chapters/11-java-coding-output-drills.md) | Q229–Q248 | 20 |
| 12 | [Low-level design (LLD) and system design interview questions](chapters/12-low-level-system-design.md) | Q249–Q263 | 15 |
| 13 | [High-Level Design (HLD) — 15 scalable distributed systems](chapters/13-hld/README.md) | Q264–Q278 | 15 |
| 14 | [Data Structures & Algorithms in Java — 120 curated problems](chapters/14-dsa/README.md) | Q279–Q398 | 120 |
| 15 | [Java Design Patterns and SOLID — 17 patterns, 40 Q&A](chapters/15-design-patterns/README.md) | Q399–Q438 | 40 |
| 16 | [Spring Boot Deep Dive — annotations, internals and production](chapters/16-spring-boot-deep-dive/README.md) | Q439–Q486 | 48 |

**HLD visual learning:** Chapter 13 now contains **60 domain-specific Mermaid diagrams** (four per design): system component architecture, end-to-end request sequence, entity relationships, and failures/recovery. [See how to read them](chapters/13-hld/README.md#how-to-read-the-expanded-diagrams).

## Project architecture: SOLID and ACID

The sample applications are **split into controllers, services, domain models, ports/adapters, repository interfaces, and focused JPA entities** rather than putting every concern into one large Java file. Chapter 13 adds a [Spring Boot Order/Invoice SOLID example](examples/ch13-hld-order-invoice/README.md) with ACID tests. See the [SOLID + ACID architecture guide](SOLID_ACID_ARCHITECTURE.md) for the package trees, dependency boundaries, and a transactional invoice/outbox example that demonstrates atomic commit/rollback. Note that in-memory exercises are not ACID databases.

## How to prepare for Java SDE 2 interviews

1. **Start with fundamentals:** Java OOP, collections, strings, exceptions, streams and JVM execution (Chapters 01–04 and 06).
2. **Build backend depth:** concurrency, Spring Boot, transactions, SQL, Kafka, distributed resilience and security (Chapters 05 and 08–10).
3. **Practice coding and design:** solve output-based questions, implement data structures and explain LLD invariants and HLD trade-offs (Chapters 11–14).
4. **Test your knowledge:** use the [486-question checklist](QUESTIONS.md), [8-week roadmap](ROADMAP.md), and runnable labs below.
5. **Prepare interview explanations:** for each problem, state what/why/how, time-space complexity, failure cases, production relevance and trade-offs.

## Hands-on Java / Spring Boot projects

| Project | Skills tested | Run |
| --- | --- | --- |
| [Spring Boot REST API + validation](examples/ch08-spring-boot/README.md) | Constructor injection, MVC, validation, error handling | `mvn -f examples/ch08-spring-boot/pom.xml test` |
| [Spring Transactions + Hibernate/JPA](examples/ch09-transactions-jpa/README.md) | Rollback, dirty checking, optimistic locking, constraints | `mvn -f examples/ch09-transactions-jpa/pom.xml test` |
| [Messaging reliability lab](examples/ch10-reliability-lab/README.md) | Idempotency, retry classification, bulkheads | `mvn -f examples/ch10-reliability-lab/pom.xml test` |
| [Java coding + JUnit](examples/ch11-java-coding/README.md) | Data structures, streams, concurrency, Java output | `mvn -f examples/ch11-java-coding/pom.xml test` |
| [LLD and system design lab](examples/ch12-system-design/README.md) | Booking, inventory, scheduler, caching, rate limits | `mvn -f examples/ch12-system-design/pom.xml test` |
| [HLD Order/Invoice SOLID architecture lab](examples/ch13-hld-order-invoice/README.md) | Ports/adapters, API, JPA, transactional order+invoice+outbox, uniqueness | `mvn -f examples/ch13-hld-order-invoice/pom.xml test` |
| [120-problem Java DSA lab](examples/ch14-dsa/README.md) | 15 topics, brute-force alternatives, Java 17 methods and JUnit tests | `mvn -f examples/ch14-dsa/pom.xml verify` |
| [Design Patterns and SOLID lab](examples/ch15-design-patterns/README.md) | 17 pattern implementations, 17 JUnit classes, pattern-specific UML | `mvn -f examples/ch15-design-patterns/pom.xml verify` |
| [Spring Boot Deep Dive lab](examples/ch16-spring-boot-deep-dive/README.md) | Spring Boot 3.5, MVC, validation, JPA/H2, properties, transactions, slice and integration tests | `mvn -f examples/ch16-spring-boot-deep-dive/pom.xml verify` |

Projects target Java 17 source compatibility and are checked by a [Java 17 / 21 / 25 GitHub Actions matrix](.github/workflows/maven-ci.yml). Some chapter-only Java 21–25 language feature snippets require newer JDKs. The local reliability and system design examples do **not** replace production PostgreSQL/Kafka/Artemis integration tests.

## Frequently asked questions

### Is this Java interview preparation guide suitable for 3–5 years of experience?
Yes. It prioritizes Java internals, Spring Boot services, transactions, concurrency, microservices, production incidents, design patterns and SDE II interview follow-ups. It can also help developers with other experience levels.

### Does it include Java 8 and modern Java 17, 21 and 25?
Yes. The chapters discuss Java 8–25 concepts, but **individual snippets have different minimum versions**. Chapter 07 marks version-specific features, including Java 25 preview APIs.

### Does the handbook include deep Spring Boot annotation and internal questions?

Yes — [Chapter 16](chapters/16-spring-boot-deep-dive/README.md) adds **48 detailed interview answers**, from `@SpringBootApplication`/IoC through conditional auto-configuration, bean lifecycle, configuration properties, Spring MVC/validation, JPA/transactions, AOP/async/events, Spring Security and observability. The independent [Spring Boot Maven lab](examples/ch16-spring-boot-deep-dive/README.md) demonstrates MVC, typed configuration, JPA/H2 and slice/integration testing. The lab uses Spring Boot 3.5.0; version differences for Boot 4 are called out in the chapter.

### Does the handbook include Java design patterns?

Yes — [Chapter 15](chapters/15-design-patterns/README.md) adds 40 SDE II questions across 17 creational, structural and behavioral patterns, each with Mermaid UML and sequence diagrams, original Java 17 source, focused JUnit tests, Spring Boot/Invoice/Order/Payment examples, SOLID mapping and trade-offs. Runnable examples demonstrate in-memory behavior and do not claim production distributed guarantees.

### Does the handbook include Java DSA coding interview problems?
Yes — [Chapter 14](chapters/14-dsa/README.md) adds **120 solutions** across 15 core patterns, each with an explained baseline, an optimized or carefully characterized implementation, dry runs, asymptotic complexity, follow-ups and Java 17/JUnit coverage. The coding lab is separate from backend architecture projects.

### Does the handbook include HLD interview questions?
Yes. [Chapter 13](chapters/13-hld/README.md) covers 15 end-to-end high-level system designs with sizing assumptions, architecture and sequence diagrams, APIs, data schemas, caching, load balancing, sharding, failure recovery, security and interview follow-ups. The original 263 questions remain in order; HLD adds Q264–Q278.

### Does the handbook include Spring Boot and Kafka interview questions?
Yes. See [Spring Boot Q159–Q187](chapters/08-spring-core-spring-boot.md), [transactions and JPA Q188–Q208](chapters/09-transactions-jpa-sql.md), and [Kafka, ActiveMQ and security Q209–Q228](chapters/10-messaging-distributed-security.md).

### Are the interview questions from specific companies?
The questions are an interview-preparation synthesis based on engineering concepts, candidate reports and standard Java/backend practice. **They are not a verified list of exact questions asked by Google, Amazon, Microsoft or another company.**

## Repository navigation and maintenance

- [486-question bank](QUESTIONS.md) · [Study roadmap](ROADMAP.md) · [SOLID and ACID architecture](SOLID_ACID_ARCHITECTURE.md) · [GitHub Actions CI](.github/workflows/maven-ci.yml) · [CI guide](CI.md)
- [Discoverability and SEO maintenance](DISCOVERABILITY.md) — repository metadata, search-friendly titles and measurement.
- **Contributions:** suggest corrected explanations, additional tests or interview follow-up cases through GitHub issues and pull requests. Keep code and guarantees version-specific and testable.

## Technical references

- [Java Language Specification](https://docs.oracle.com/javase/specs/jls/se25/html/index.html)
- [Spring Framework documentation](https://docs.spring.io/spring-framework/reference/)
- [Apache Kafka documentation](https://kafka.apache.org/documentation/)
- [PostgreSQL manual](https://www.postgresql.org/docs/current/)
