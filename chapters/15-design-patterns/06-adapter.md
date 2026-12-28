# Pattern 06 — Adapter

[Chapter 15](README.md) · [Java implementation](../../examples/ch15-design-patterns/src/main/java/dev/handbook/patterns/structural/AdapterPattern.java) · [JUnit tests](../../examples/ch15-design-patterns/src/test/java/dev/handbook/patterns/structural/AdapterPatternTest.java)

**Category:** structural. **Intent:** translate an incompatible existing API into the business application's required interface. **Project use case:** integrating a legacy government HTTP client with the stable InvoiceSubmission use case.

## Design problem and solution

The legacy API exposes pushDocument(id,countryCode), but the application should depend on GovernmentGateway.submit(id).

**How this implementation addresses it:** IndiaGatewayAdapter implements GovernmentGateway and delegates to LegacyGovernmentClient, supplying country code 91 and validating the invoice identifier. The adapter is the only class coupled to the legacy signature.

**SOLID relationship:** DIP and ISP: narrow GovernmentGateway rather than leaking vendor types through domain services.

### Class diagram

```mermaid
classDiagram
 class GovernmentGateway {
  <<interface>>
  +submit(invoiceId) String
 }
 class IndiaGatewayAdapter
 class LegacyGovernmentClient {
  +pushDocument(id,countryCode) String
 }
 GovernmentGateway <|.. IndiaGatewayAdapter
 IndiaGatewayAdapter --> LegacyGovernmentClient : translates
```

### Interaction sequence

```mermaid
sequenceDiagram
 participant I as InvoiceService
 participant A as IndiaGatewayAdapter
 participant L as LegacyGovernmentClient
 I->>A: submit(INV1)
 A->>L: pushDocument(INV1,91)
 L-->>A: legacy reference
 A-->>I: submission reference
```

## Interview questions and worked answers

### Q414. What problem does Adapter solve in Java integration code?

It makes an incompatible external interface usable behind a stable application-facing port. The adapter translates inputs, outputs and error classifications while preventing vendor libraries from infecting the core. In this project it maps submit(invoiceId) into pushDocument(invoiceId,91).

**Apply it to a project:** integrating a legacy government HTTP client with the stable InvoiceSubmission use case. In your explanation, identify the interface, the component responsible for choosing an implementation, the failure point and how to test it with a mock/fake.

**Follow-up challenge:** Could the same behavior be expressed with plain functions? What is the smallest design that still meets the extension and test requirements?

### Q415. Adapter vs Facade: which changes an interface?

Adapter converts an interface expected by one client into a compatible form; Facade simplifies use of multiple subsystems behind a higher-level entry point. A facade may itself use several adapters, but the intent is different.

**Apply it to a project:** integrating a legacy government HTTP client with the stable InvoiceSubmission use case. In your explanation, identify the interface, the component responsible for choosing an implementation, the failure point and how to test it with a mock/fake.

**Follow-up challenge:** Could the same behavior be expressed with plain functions? What is the smallest design that still meets the extension and test requirements?

### Q416. How should Adapter handle external API timeout and idempotency?

A timeout can be ambiguous: the provider may have accepted the request. Preserve a stable provider request key, record attempt state, query status before blind retry, and keep the adapter's transport concerns separate from an application transaction.

**Apply it to a project:** integrating a legacy government HTTP client with the stable InvoiceSubmission use case. In your explanation, identify the interface, the component responsible for choosing an implementation, the failure point and how to test it with a mock/fake.

**Follow-up challenge:** Could the same behavior be expressed with plain functions? What is the smallest design that still meets the extension and test requirements?

## Trade-offs, comparisons and Java practice

**Where the pattern helps:** IndiaGatewayAdapter implements GovernmentGateway and delegates to LegacyGovernmentClient, supplying country code 91 and validating the invoice identifier. The adapter is the only class coupled to the legacy signature.

**Limitations:** Adapter does not make remote submission idempotent, transactional or resilient. Add explicit status inquiry, credentials, backoff, and external failure interpretation.

**Alternative:** Use a translation function for one-off pure conversions; an adapter class is useful when you need an injected integration boundary.

**Implementation and tests:** Read [`AdapterPattern.java`](../../examples/ch15-design-patterns/src/main/java/dev/handbook/patterns/structural/AdapterPattern.java) and [the JUnit tests](../../examples/ch15-design-patterns/src/test/java/dev/handbook/patterns/structural/AdapterPatternTest.java), then write a new implementation without changing the application-facing interface.

**Boundary of the educational example:** Local Java behavior is not equivalent to a real Spring proxy, real provider call, ACID distributed transaction or Kafka delivery guarantee. Add appropriate integration tests before asserting those properties.
