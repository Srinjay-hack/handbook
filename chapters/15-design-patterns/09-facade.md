# Pattern 09 — Facade

[Chapter 15](README.md) · [Java implementation](../../examples/ch15-design-patterns/src/main/java/dev/handbook/patterns/structural/FacadePattern.java) · [JUnit tests](../../examples/ch15-design-patterns/src/test/java/dev/handbook/patterns/structural/FacadePatternTest.java)

**Category:** structural. **Intent:** provide one application-facing method over several coordinated subsystems. **Project use case:** checkout combining stock reservation, payment authorization and order confirmation.

## Design problem and solution

Controllers should not orchestrate several provider calls and compensations directly.

**How this implementation addresses it:** CheckoutFacade coordinates Inventory, Payments, Orders and Releases ports. A definite payment decline releases reserved stock; successful payment leads to order confirmation.

**SOLID relationship:** SRP/DIP for orchestration depending on independent domain ports.

### Class diagram

```mermaid
classDiagram
 class CheckoutFacade {
  +checkout(orderId,sku) boolean
 }
 class Inventory {
  <<interface>>
  +reserve(sku) boolean
 }
 class Payments {
  <<interface>>
  +authorize(orderId) boolean
 }
 class Orders {
  <<interface>>
  +confirm(orderId)
 }
 CheckoutFacade --> Inventory
 CheckoutFacade --> Payments
 CheckoutFacade --> Orders
```

### Interaction sequence

```mermaid
sequenceDiagram
 participant C as CheckoutController
 participant F as CheckoutFacade
 participant I as Inventory
 participant P as Payments
 participant O as Orders
 C->>F: checkout(O1,SKU)
 F->>I: reserve(SKU)
 I-->>F: true
 F->>P: authorize(O1)
 alt Accepted
  P-->>F: true
  F->>O: confirm(O1)
  F-->>C: success
 else Definite decline
  P-->>F: false
  F->>I: release(SKU)
  F-->>C: decline
 end
```

## Interview questions and worked answers

### Q421. Why is Facade useful for Spring Boot controllers?

It gives the controller one coarse-grained application operation and keeps orchestration, failure mapping and step ordering in a testable service. It does not imply that all coordinated steps share one transaction.

**Apply it to a project:** checkout combining stock reservation, payment authorization and order confirmation. In your explanation, identify the interface, the component responsible for choosing an implementation, the failure point and how to test it with a mock/fake.

**Follow-up challenge:** Could the same behavior be expressed with plain functions? What is the smallest design that still meets the extension and test requirements?

### Q422. How does a Facade differ from a distributed Saga orchestrator?

A facade is an interface simplification and may run synchronously in memory. A Saga persists multi-step process state, compensations, retries and ambiguous outcomes across services; it is needed when a failure can occur after a remote side effect.

**Apply it to a project:** checkout combining stock reservation, payment authorization and order confirmation. In your explanation, identify the interface, the component responsible for choosing an implementation, the failure point and how to test it with a mock/fake.

**Follow-up challenge:** Could the same behavior be expressed with plain functions? What is the smallest design that still meets the extension and test requirements?

## Trade-offs, comparisons and Java practice

**Where the pattern helps:** CheckoutFacade coordinates Inventory, Payments, Orders and Releases ports. A definite payment decline releases reserved stock; successful payment leads to order confirmation.

**Limitations:** The sample explicitly does not release stock after an ambiguous payment/confirmation exception, because blindly compensating may create double charges or inconsistent reservations. Real checkout requires a durable Saga, reconciliation and idempotent steps.

**Alternative:** For complex long-running processes, a persistent workflow/Saga orchestrator is more appropriate than an in-process facade.

**Implementation and tests:** Read [`FacadePattern.java`](../../examples/ch15-design-patterns/src/main/java/dev/handbook/patterns/structural/FacadePattern.java) and [the JUnit tests](../../examples/ch15-design-patterns/src/test/java/dev/handbook/patterns/structural/FacadePatternTest.java), then write a new implementation without changing the application-facing interface.

**Boundary of the educational example:** Local Java behavior is not equivalent to a real Spring proxy, real provider call, ACID distributed transaction or Kafka delivery guarantee. Add appropriate integration tests before asserting those properties.
