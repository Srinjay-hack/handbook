# Pattern 11 — Strategy

[Chapter 15](README.md) · [Java implementation](../../examples/ch15-design-patterns/src/main/java/dev/handbook/patterns/behavioral/StrategyPattern.java) · [JUnit tests](../../examples/ch15-design-patterns/src/test/java/dev/handbook/patterns/behavioral/StrategyPatternTest.java)

**Category:** behavioral. **Intent:** select interchangeable business behavior at runtime using a stable interface. **Project use case:** processing card and UPI payments without a switch inside the payment use case.

## Design problem and solution

Branching on payment type for every new provider makes domain code hard to test and extend.

**How this implementation addresses it:** PaymentStrategy declares pay(Payment), Card and Upi implement it, and PaymentService injects an immutable map of named implementations and rejects unsupported values.

**SOLID relationship:** OCP/DIP: orchestration depends on PaymentStrategy rather than concrete payment SDKs.

### Class diagram

```mermaid
classDiagram
 class PaymentStrategy {
  <<interface>>
  +pay(payment) String
 }
 class Card
 class Upi
 class PaymentService {
  -strategies Map
  +process(type,payment) String
 }
 PaymentStrategy <|.. Card
 PaymentStrategy <|.. Upi
 PaymentService --> PaymentStrategy : selects
```

### Interaction sequence

```mermaid
sequenceDiagram
 participant C as PaymentController
 participant S as PaymentService
 participant M as StrategyMap
 participant U as Upi
 C->>S: process(upi,Payment)
 S->>M: get(upi)
 M-->>S: Upi instance
 S->>U: pay(Payment)
 U-->>C: UPI reference
```

## Interview questions and worked answers

### Q425. Strategy vs State: why do both use polymorphism?

Strategy selects an algorithm or provider based on client/application configuration and does not necessarily own the transition rules. State models behavior changes according to an object's lifecycle, including allowed transitions. Both prefer composition over conditionals but solve different problems.

**Apply it to a project:** processing card and UPI payments without a switch inside the payment use case. In your explanation, identify the interface, the component responsible for choosing an implementation, the failure point and how to test it with a mock/fake.

**Follow-up challenge:** Could the same behavior be expressed with plain functions? What is the smallest design that still meets the extension and test requirements?

### Q426. How do you implement Strategy selection in Spring Boot?

Declare a small payment port, supply @Component implementations with stable qualifiers and constructor-inject a Map<String,PaymentStrategy> or explicit registry. Validate unknown types and avoid exposing Spring's component names as an unversioned public contract.

**Apply it to a project:** processing card and UPI payments without a switch inside the payment use case. In your explanation, identify the interface, the component responsible for choosing an implementation, the failure point and how to test it with a mock/fake.

**Follow-up challenge:** Could the same behavior be expressed with plain functions? What is the smallest design that still meets the extension and test requirements?

## Trade-offs, comparisons and Java practice

**Where the pattern helps:** PaymentStrategy declares pay(Payment), Card and Upi implement it, and PaymentService injects an immutable map of named implementations and rejects unsupported values.

**Limitations:** The example returns illustrative receipts only; real payment strategies need remote idempotency, risk controls, provider-specific error classification and reconciliation.

**Alternative:** Use a simple function for a truly one-off calculation; Strategy is useful when independent algorithms have distinct dependencies or lifecycle.

**Implementation and tests:** Read [`StrategyPattern.java`](../../examples/ch15-design-patterns/src/main/java/dev/handbook/patterns/behavioral/StrategyPattern.java) and [the JUnit tests](../../examples/ch15-design-patterns/src/test/java/dev/handbook/patterns/behavioral/StrategyPatternTest.java), then write a new implementation without changing the application-facing interface.

**Boundary of the educational example:** Local Java behavior is not equivalent to a real Spring proxy, real provider call, ACID distributed transaction or Kafka delivery guarantee. Add appropriate integration tests before asserting those properties.
