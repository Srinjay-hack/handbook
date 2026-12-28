# Pattern 03 — Builder

[Chapter 15 overview](README.md) · [Java 17 implementation](../../examples/ch15-design-patterns/src/main/java/dev/handbook/patterns/creational/BuilderPattern.java) · [JUnit tests](../../examples/ch15-design-patterns/src/test/java/dev/handbook/patterns/creational/BuilderPatternTest.java)

**Category:** creational. **Intent:** construct a validated object incrementally before exposing an immutable result. **Typical Java/Spring Boot use case:** building an Invoice aggregate with optional currency and a variable list of line amounts.

## Problem and design rationale

Telescoping constructors are error-prone when many optional fields or cross-field constraints exist. **Pattern implementation:** InvoiceBuilder accumulates values and calls an immutable Invoice record constructor. The record copies its line list and validates ID, currency and positive amounts, so changes to the builder cannot mutate a built invoice.

**SOLID mapping:** SRP through separation of mutable construction and immutable domain state.

### UML: class and responsibility diagram

```mermaid
classDiagram
 class InvoiceBuilder {
  +id(v) InvoiceBuilder
  +currency(v) InvoiceBuilder
  +addLine(amount) InvoiceBuilder
  +build() Invoice
 }
 class Invoice {
  <<record>>
  +id String
  +lineAmounts List
  +totalMinor() long
 }
 InvoiceBuilder ..> Invoice : builds
```

### Request / object interaction

```mermaid
sequenceDiagram
 participant User
 participant Builder as InvoiceBuilder
 participant Invoice
 User->>Builder: id(INV-1)
 User->>Builder: addLine(200)
 User->>Builder: addLine(300)
 User->>Builder: build()
 Builder->>Invoice: validate + List.copyOf
 Invoice-->>User: immutable snapshot
```

## Runnable Java implementation

The linked [`BuilderPattern.java`](../../examples/ch15-design-patterns/src/main/java/dev/handbook/patterns/creational/BuilderPattern.java) is compiled and exercised by [`BuilderPatternTest.java`](../../examples/ch15-design-patterns/src/test/java/dev/handbook/patterns/creational/BuilderPatternTest.java) on Java 17, 21 and 25 in the Maven CI matrix. Read the actual code, then reimplement the same abstraction without looking at it.

## Interview questions and answers

### Q405. How do Builder and Factory Method differ?

**Answer:** Builder controls multi-step assembly of one object; Factory Method delegates choice of product implementation to a subclass. Builder optimizes readable construction, while Factory Method primarily varies creation behavior.

**Example to explain:** building an Invoice aggregate with optional currency and a variable list of line amounts. Trace the UML arrows and the sequence diagram, and explain which class owns the variation and which depends on an interface rather than a concrete dependency.

**Interviewer follow-up:** What failure mode or overengineering risk appears if this pattern is used for every class? What unit test would reveal that risk?

### Q406. Does using a record automatically create a deeply immutable object?

**Answer:** No. Records make fields final and provide accessors, but nested lists, arrays and mutable objects can still change unless you make defensive copies. Here List.copyOf protects the line-amount list.

**Example to explain:** building an Invoice aggregate with optional currency and a variable list of line amounts. Trace the UML arrows and the sequence diagram, and explain which class owns the variation and which depends on an interface rather than a concrete dependency.

**Interviewer follow-up:** What failure mode or overengineering risk appears if this pattern is used for every class? What unit test would reveal that risk?

### Q407. Where should validation live: builder or constructed object?

**Answer:** Put critical domain invariants in the constructed object's constructor/factory so every creation path is safe. The builder may also provide early feedback, but must not be the only protection.

**Example to explain:** building an Invoice aggregate with optional currency and a variable list of line amounts. Trace the UML arrows and the sequence diagram, and explain which class owns the variation and which depends on an interface rather than a concrete dependency.

**Interviewer follow-up:** What failure mode or overengineering risk appears if this pattern is used for every class? What unit test would reveal that risk?

## Trade-offs and failure boundaries

**When it works:** InvoiceBuilder accumulates values and calls an immutable Invoice record constructor. The record copies its line list and validates ID, currency and positive amounts, so changes to the builder cannot mutate a built invoice.

**Costs and caveats:** A builder does not automatically guarantee immutability; it must defensively copy mutable values and validate invariants. Long minor-unit totals can overflow and should be checked with Math.addExact.

**Alternatives:** Prefer Java records and direct constructors for small stable DTOs. For truly complex aggregates, use builder only if it improves readability over domain factory methods.

**Practice challenge:** Add a third implementation or variation without editing the existing business use case. Write a JUnit test for both normal execution and the most relevant invalid input, and describe whether it remains correct under concurrent requests.

**Production note:** These Java-only examples are not distributed services. They do not establish ACID across systems, Kafka delivery guarantees, real authorization of remote traffic, regulatory compliance or production readiness.
