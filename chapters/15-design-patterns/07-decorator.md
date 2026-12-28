# Pattern 07 — Decorator

[Chapter 15](README.md) · [Java implementation](../../examples/ch15-design-patterns/src/main/java/dev/handbook/patterns/structural/DecoratorPattern.java) · [JUnit tests](../../examples/ch15-design-patterns/src/test/java/dev/handbook/patterns/structural/DecoratorPatternTest.java)

**Category:** structural. **Intent:** attach optional behavior to an object without modifying its interface. **Project use case:** wrapping invoice delivery with audit recording and metrics.

## Design problem and solution

If each Sender implementation contains its own audit logic, extending behavior duplicates code and violates SRP.

**How this implementation addresses it:** AuditedSender implements the same Sender interface and delegates to BasicSender before writing the audit entry. Different decorators can be composed without subclassing every sender.

**SOLID relationship:** OCP/SRP: cross-cutting functionality is layered, while the original Sender stays small.

### Class diagram

```mermaid
classDiagram
 class Sender {
  <<interface>>
  +send(id) String
 }
 class BasicSender
 class AuditedSender {
  -delegate Sender
  +send(id) String
 }
 Sender <|.. BasicSender
 Sender <|.. AuditedSender
 AuditedSender o--> Sender : wraps
```

### Interaction sequence

```mermaid
sequenceDiagram
 participant S as InvoiceService
 participant A as AuditedSender
 participant D as BasicSender
 participant L as AuditList
 S->>A: send(INV1)
 A->>D: send(INV1)
 D-->>A: sent:INV1
 A->>L: append(INV1)
 A-->>S: sent:INV1
```

## Interview questions and worked answers

### Q417. How is Decorator different from inheritance?

Decorator relies on composition and implements the same interface as the wrapped component. It allows behavior to be stacked at runtime, unlike a fixed subclass hierarchy. The wrapper must preserve the interface's error and return-value contracts.

**Apply it to a project:** wrapping invoice delivery with audit recording and metrics. In your explanation, identify the interface, the component responsible for choosing an implementation, the failure point and how to test it with a mock/fake.

**Follow-up challenge:** Could the same behavior be expressed with plain functions? What is the smallest design that still meets the extension and test requirements?

### Q418. Decorator vs Proxy and Spring AOP?

Decorator adds optional behavior, while Proxy controls access or lifecycle and Spring AOP typically uses proxies to intercept eligible calls. The runtime structure can look similar; explain the intent, ordering of wrappers, and Spring proxy self-invocation limitations.

**Apply it to a project:** wrapping invoice delivery with audit recording and metrics. In your explanation, identify the interface, the component responsible for choosing an implementation, the failure point and how to test it with a mock/fake.

**Follow-up challenge:** Could the same behavior be expressed with plain functions? What is the smallest design that still meets the extension and test requirements?

## Trade-offs, comparisons and Java practice

**Where the pattern helps:** AuditedSender implements the same Sender interface and delegates to BasicSender before writing the audit entry. Different decorators can be composed without subclassing every sender.

**Limitations:** An in-memory audit entry after remote delivery is not durable or atomic. A failed audit must not be silently treated as successful compliance recording.

**Alternative:** Spring AOP/Proxy may be preferable for container-wide cross-cutting behavior; a decorator makes wrapping explicit and works without Spring.

**Implementation and tests:** Read [`DecoratorPattern.java`](../../examples/ch15-design-patterns/src/main/java/dev/handbook/patterns/structural/DecoratorPattern.java) and [the JUnit tests](../../examples/ch15-design-patterns/src/test/java/dev/handbook/patterns/structural/DecoratorPatternTest.java), then write a new implementation without changing the application-facing interface.

**Boundary of the educational example:** Local Java behavior is not equivalent to a real Spring proxy, real provider call, ACID distributed transaction or Kafka delivery guarantee. Add appropriate integration tests before asserting those properties.
