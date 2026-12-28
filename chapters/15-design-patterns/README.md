# Chapter 15 — Java Design Patterns and SOLID Interview Preparation

**40 complete interview Q&A · Q399–Q438 · 17 patterns · 34 Mermaid diagrams · 17 runnable Java classes · 17 JUnit test classes**

[Handbook home](../../README.md) · [All 438 questions](../../QUESTIONS.md) · [Maven project](../../examples/ch15-design-patterns/README.md) · [SOLID and ACID architecture](../../SOLID_ACID_ARCHITECTURE.md)

## Why design patterns matter at SDE II

A pattern is a reusable *design decision*, not a library to memorize. Start by describing the problem, competing options, then draw the collaboration and explain ownership, failure paths, testing and trade-offs. **Avoid using a pattern when an ordinary function or simple constructor is clearer.** Code examples are Java 17, intentionally lightweight and independent of any Spring Boot runtime; Spring-specific application scenarios are explained in the Q&A.

## Pattern directory

| # | Pattern | Family | Questions | Production-flavored case |
| --- | --- | --- | --- | --- |
| 01 | [Singleton](01-singleton.md) | Creational | Q399–Q401 | JVM lifecycle vs Spring bean scopes |
| 02 | [Factory Method](02-factory-method.md) | Creational | Q402–Q404 | Overridden product creation for exporters |
| 03 | [Builder](03-builder.md) | Creational | Q405–Q407 | Immutable invoice assembly and validation |
| 04 | [Abstract Factory](04-abstract-factory.md) | Creational | Q408–Q410 | Country validator and gateway families |
| 05 | [Prototype](05-prototype.md) | Creational | Q411–Q413 | Independent onboarding template copies |
| 06 | [Adapter](06-adapter.md) | Structural | Q414–Q416 | Legacy government API boundary |
| 07 | [Decorator](07-decorator.md) | Structural | Q417–Q418 | Auditing around invoice sender |
| 08 | [Proxy](08-proxy.md) | Structural | Q419–Q420 | Authorization before repository reads |
| 09 | [Facade](09-facade.md) | Structural | Q421–Q422 | Checkout orchestration |
| 10 | [Composite](10-composite.md) | Structural | Q423–Q424 | Nested document folders |
| 11 | [Strategy](11-strategy.md) | Behavioral | Q425–Q426 | Payment provider selection |
| 12 | [Observer](12-observer.md) | Behavioral | Q427–Q428 | Local event listeners vs Kafka |
| 13 | [State](13-state.md) | Behavioral | Q429–Q430 | Invoice lifecycle rules |
| 14 | [Command](14-command.md) | Behavioral | Q431–Q432 | Encapsulated async job intent |
| 15 | [Template Method](15-template-method.md) | Behavioral | Q433–Q434 | Import workflow with parsing hooks |
| 16 | [Chain of Responsibility](16-chain-of-responsibility.md) | Behavioral | Q435–Q436 | Authentication/tenant filter pipeline |
| 17 | [Iterator](17-iterator.md) | Behavioral | Q437–Q438 | Invoice batch traversal |

## End-to-end Spring Boot project walkthrough

[**Apply the patterns in an Order → Invoice → Government API architecture**](spring-boot-walkthrough.md). This includes a domain-specific architecture diagram, Kafka/Artemis reconciliation sequence, sample Java/Spring interfaces, a local SQL `@Transactional`/outbox boundary, a Spring Security proxy example and a realistic integration-test checklist. The snippets are illustrative: the separate Java 17 pattern lab is the runnable code.

## Common interview comparisons

| Pair | What changes? | When to choose |
| --- | --- | --- |
| Factory Method vs Abstract Factory | One product choice via overriding vs coordinated family of compatible products | Exporter specialization vs country-specific validator+gateway |
| Factory vs Builder | Select implementation vs incrementally assemble validated data | Payment strategy construction vs complex Invoice snapshot |
| Strategy vs State | Choose replaceable algorithm vs govern a changing object's lifecycle | Card/UPI payment vs draft/submitted/accepted invoice |
| Adapter vs Decorator vs Proxy | Translate interface vs attach behavior vs mediate access | Legacy gateway vs audit wrapper vs authorization boundary |
| Observer vs Kafka / ActiveMQ | Local callbacks vs durable (broker-defined) distribution/replay | UI/listener events vs cross-service invoice submission |
| Template Method vs Strategy | Base-class hook via inheritance vs injected composable policy | Fixed import steps vs selected parser object |
| Command vs Observer | Explicit requested action vs notification of something that occurred | SubmitInvoice job vs OrderCreated event |
| Singleton vs Spring singleton | JVM enum constant per classloader vs Spring-managed bean per context | AtomicLong local sequence vs DI-managed application service |
| Composite vs Iterator | Uniform nested structure vs traversal abstraction | Folder/document hierarchy vs invoice collection cursor |
| Facade vs Saga | Simplified orchestration interface vs durable distributed process and compensations | Local checkout method vs payment/inventory recovery |

## One coherent Order → Invoice → Government API design

```mermaid
flowchart LR
    HTTP[Order / Invoice REST controller] --> Facade[Facade: OrderInvoiceUseCase]
    Facade --> Builder[Builder: immutable Invoice]
    Facade --> State[State: lifecycle transition policy]
    Facade --> Strategy[Strategy: select country]
    Strategy --> Factory[Abstract Factory: country integration family]
    Factory --> Adapter[Adapter: government API SDK]
    Facade --> Outbox[(Transactional invoice + outbox DB)]
    Outbox --> Kafka[(Kafka events)]
    Kafka --> Command[Command: retry-safe worker intent]
    Facade --> Proxy[Proxy: tenant authorization]
    Facade --> Decorator[Decorator: audited sender]
```

**Boundary:** A local SQL transaction covers participating database writes only. An adapter or decorator does not magically make a government API atomic with your DB or provide exactly-once Kafka delivery. Use a durable outbox, consumer deduplication, request keys and reconciliation; real deployments must implement those separately.

## Applying SOLID principles

- **S — Single Responsibility:** controllers handle HTTP; strategies implement one provider behavior; persistence adapters own SQL; validators own their rule.
- **O — Open/Closed:** register a new payment/country implementation without editing core orchestration; verify extension tests.
- **L — Liskov Substitution:** alternatives honor method contracts, including errors, idempotency and null/empty behavior. Passing an interface type alone does not prove LSP.
- **I — Interface Segregation:** separate narrow validation, gateway, storage and sender ports rather than one huge integration interface.
- **D — Dependency Inversion:** application services depend on ports, with Spring wiring the concrete adapters in a deployment.

## Spring-specific questions to practice

1. Why is a **Spring singleton** not a distributed singleton across pods?
2. Why does **self-invocation** bypass advice in common Spring AOP proxy configurations?
3. How does **Spring SecurityFilterChain** relate to Chain of Responsibility and ordered filters?
4. How would you inject a `Map<String,PaymentStrategy>` and avoid relying on accidental bean names?
5. Which **Decorator/Proxy** behavior should be explicit in Java vs implemented by an AOP interceptor?
6. Where should the `@Transactional` **application-service boundary** be located when a Strategy calls an external API?
7. Why must an **Observer** that calls Kafka use an outbox for reliable DB-to-broker handoff?
8. What tests would prove a copy made by **Prototype/Builder** does not share mutable tenant state?

## Practice order and quality bar

**P0:** Strategy, Factory Method, Singleton, Builder, Adapter, Proxy, Chain of Responsibility and Observer. **P1:** Abstract Factory, Decorator, Facade, State, Template Method and Command. **P2:** Composite, Prototype and Iterator. This is a suggested preparation priority, not a verified ranking of employer interview frequencies.

Answer each question aloud. Draw the pattern-specific UML diagram from memory; implement its Java interface and two implementations; run focused unit tests; compare with a simpler alternative; identify at least one concurrency/failure limitation. Use the [Maven lab](../../examples/ch15-design-patterns/README.md):

```bash
mvn -B -ntp -f examples/ch15-design-patterns/pom.xml verify
```

## Official reference material

- [Java language specification](https://docs.oracle.com/javase/specs/jls/se25/html/index.html)
- [Spring bean scopes](https://docs.spring.io/spring-framework/reference/core/beans/factory-scopes.html)
- [Spring proxy-based AOP](https://docs.spring.io/spring-framework/reference/core/aop/proxying.html)
- [Spring Security servlet filters](https://docs.spring.io/spring-security/reference/servlet/architecture.html)
- [Spring declarative transactions](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative.html)

The original GoF patterns are a well-established taxonomy; these examples are original educational implementations. They do not claim to reproduce exact questions from any named employer.
