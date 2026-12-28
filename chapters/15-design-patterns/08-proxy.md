# Pattern 08 — Proxy

[Chapter 15](README.md) · [Java implementation](../../examples/ch15-design-patterns/src/main/java/dev/handbook/patterns/structural/ProxyPattern.java) · [JUnit tests](../../examples/ch15-design-patterns/src/test/java/dev/handbook/patterns/structural/ProxyPatternTest.java)

**Category:** structural. **Intent:** control access to a target while preserving its interface. **Project use case:** tenant authorization before invoice repository reads; Spring @Transactional and method security use AOP proxies.

## Design problem and solution

Calling a data repository before checking tenant permission can expose private invoices.

**How this implementation addresses it:** ProtectedReader implements InvoiceReader, checks TenantPolicy, and invokes the delegate only on authorized access. Unit tests verify forbidden requests never hit the underlying reader.

**SOLID relationship:** DIP and SRP: separate access policy from persistence and business data retrieval.

### Class diagram

```mermaid
classDiagram
 class InvoiceReader {
  <<interface>>
  +find(tenant,id) String
 }
 class ProtectedReader {
  -delegate InvoiceReader
  -policy TenantPolicy
 }
 class TenantPolicy {
  <<interface>>
  +permitted(caller,tenant) boolean
 }
 InvoiceReader <|.. ProtectedReader
 ProtectedReader --> InvoiceReader : on allow
 ProtectedReader --> TenantPolicy : checks
```

### Interaction sequence

```mermaid
sequenceDiagram
 participant U as Caller
 participant P as ProtectedReader
 participant A as TenantPolicy
 participant R as InvoiceRepository
 U->>P: find(B,INV1)
 P->>A: permitted(A,B)
 alt Denied
  A-->>P: false
  P-->>U: SecurityException
 else Allowed
  A-->>P: true
  P->>R: find(B,INV1)
  R-->>U: Invoice
 end
```

## Interview questions and worked answers

### Q419. Why can @Transactional fail on a self-invoked Spring method?

With common Spring proxy-based transaction advice, a call from one method to another method on the same target instance bypasses the proxy, so the second method's advice is not applied. Move the transactional boundary to an injected service or use supported transaction orchestration.

**Apply it to a project:** tenant authorization before invoice repository reads; Spring @Transactional and method security use AOP proxies. In your explanation, identify the interface, the component responsible for choosing an implementation, the failure point and how to test it with a mock/fake.

**Follow-up challenge:** Could the same behavior be expressed with plain functions? What is the smallest design that still meets the extension and test requirements?

### Q420. Proxy vs Adapter vs Decorator?

Proxy maintains the same contract but mediates access, lazy initialization or network location; Adapter changes the external interface; Decorator layers additional behavior. The class diagrams may all show delegation, so describe the reason for delegation.

**Apply it to a project:** tenant authorization before invoice repository reads; Spring @Transactional and method security use AOP proxies. In your explanation, identify the interface, the component responsible for choosing an implementation, the failure point and how to test it with a mock/fake.

**Follow-up challenge:** Could the same behavior be expressed with plain functions? What is the smallest design that still meets the extension and test requirements?

## Trade-offs, comparisons and Java practice

**Where the pattern helps:** ProtectedReader implements InvoiceReader, checks TenantPolicy, and invokes the delegate only on authorized access. Unit tests verify forbidden requests never hit the underlying reader.

**Limitations:** This Java proxy illustrates authorization order only; it is not a complete Spring Security resource server or a reliable server-side multi-tenant persistence design.

**Alternative:** Spring Security method annotations or an HTTP authorization filter can be appropriate, but backend resource ownership checks remain necessary.

**Implementation and tests:** Read [`ProxyPattern.java`](../../examples/ch15-design-patterns/src/main/java/dev/handbook/patterns/structural/ProxyPattern.java) and [the JUnit tests](../../examples/ch15-design-patterns/src/test/java/dev/handbook/patterns/structural/ProxyPatternTest.java), then write a new implementation without changing the application-facing interface.

**Boundary of the educational example:** Local Java behavior is not equivalent to a real Spring proxy, real provider call, ACID distributed transaction or Kafka delivery guarantee. Add appropriate integration tests before asserting those properties.
