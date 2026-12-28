# Pattern 01 — Singleton

[Chapter 15 overview](README.md) · [Java 17 implementation](../../examples/ch15-design-patterns/src/main/java/dev/handbook/patterns/creational/SingletonPattern.java) · [JUnit tests](../../examples/ch15-design-patterns/src/test/java/dev/handbook/patterns/creational/SingletonPatternTest.java)

**Category:** creational. **Intent:** one shared instance per JVM class loader. **Typical Java/Spring Boot use case:** an immutable application configuration or process-local monotonic ID counter.

## Problem and design rationale

Java singleton construction is subtly affected by reflection, serialization, class loaders and concurrency. **Pattern implementation:** An enum constant provides JVM-managed instance creation and serialization identity. The example uses AtomicLong to make operations thread-safe, not merely construction.

**SOLID mapping:** SRP and controlled lifetime; do not use a global instance as a service locator.

### UML: class and responsibility diagram

```mermaid
classDiagram
 class Sequence {
  <<enumeration>>
  INSTANCE
  +next() long
 }
 class AtomicLong {
  +incrementAndGet() long
 }
 Sequence --> AtomicLong : holds
```

### Request / object interaction

```mermaid
sequenceDiagram
 participant A as Worker A
 participant B as Worker B
 participant S as Sequence.INSTANCE
 A->>S: next()
 S-->>A: 1
 B->>S: next()
 S-->>B: 2
```

## Runnable Java implementation

The linked [`SingletonPattern.java`](../../examples/ch15-design-patterns/src/main/java/dev/handbook/patterns/creational/SingletonPattern.java) is compiled and exercised by [`SingletonPatternTest.java`](../../examples/ch15-design-patterns/src/test/java/dev/handbook/patterns/creational/SingletonPatternTest.java) on Java 17, 21 and 25 in the Maven CI matrix. Read the actual code, then reimplement the same abstraction without looking at it.

## Interview questions and answers

### Q399. How does an enum Singleton remain safe under concurrent initialization?

**Answer:** The JVM initializes an enum constant once per enum class initialization under its class-loading rules. The object construction is safe; thread safety of mutable methods is separate, so the example uses AtomicLong. Contrast with an unsynchronized lazy static field that can race.

**Example to explain:** an immutable application configuration or process-local monotonic ID counter. Trace the UML arrows and the sequence diagram, and explain which class owns the variation and which depends on an interface rather than a concrete dependency.

**Interviewer follow-up:** What failure mode or overengineering risk appears if this pattern is used for every class? What unit test would reveal that risk?

### Q400. Is a Spring @Scope("singleton") bean the same as the GoF Singleton?

**Answer:** No. Spring singleton scope is per ApplicationContext and bean identity. Multiple contexts, test contexts, application pods and class loaders can create distinct instances. Constructor injection is preferable to global static access.

**Example to explain:** an immutable application configuration or process-local monotonic ID counter. Trace the UML arrows and the sequence diagram, and explain which class owns the variation and which depends on an interface rather than a concrete dependency.

**Interviewer follow-up:** What failure mode or overengineering risk appears if this pattern is used for every class? What unit test would reveal that risk?

### Q401. When should you avoid Singleton?

**Answer:** Avoid it for mutable request state, per-tenant state, distributed locks, externally coordinated IDs and test fixtures requiring independent instances. It couples call sites to global state and can make tests order-dependent.

**Example to explain:** an immutable application configuration or process-local monotonic ID counter. Trace the UML arrows and the sequence diagram, and explain which class owns the variation and which depends on an interface rather than a concrete dependency.

**Interviewer follow-up:** What failure mode or overengineering risk appears if this pattern is used for every class? What unit test would reveal that risk?

## Trade-offs and failure boundaries

**When it works:** An enum constant provides JVM-managed instance creation and serialization identity. The example uses AtomicLong to make operations thread-safe, not merely construction.

**Costs and caveats:** Spring singleton bean scope means one bean per Spring container/bean definition, not one JVM-global object or cluster-wide leader. Process-local sequences are not valid global invoice identifiers.

**Alternatives:** Prefer constructor-injected services when the class has dependencies; for global IDs use database sequences, a coordinated ID service or ULID/UUID according to requirements.

**Practice challenge:** Add a third implementation or variation without editing the existing business use case. Write a JUnit test for both normal execution and the most relevant invalid input, and describe whether it remains correct under concurrent requests.

**Production note:** These Java-only examples are not distributed services. They do not establish ACID across systems, Kafka delivery guarantees, real authorization of remote traffic, regulatory compliance or production readiness.
