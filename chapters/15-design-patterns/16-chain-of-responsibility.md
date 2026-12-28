# Pattern 16 — Chain of Responsibility

[Chapter 15](README.md) · [Java source](../../examples/ch15-design-patterns/src/main/java/dev/handbook/patterns/behavioral/ChainOfResponsibilityPattern.java) · [JUnit tests](../../examples/ch15-design-patterns/src/test/java/dev/handbook/patterns/behavioral/ChainOfResponsibilityPatternTest.java)

**Category:** Behavioral. **Intent:** pass a request through a sequence of focused processing or authorization handlers. **Use case:** Spring Security-style authentication then tenant authorization before invoice processing.

## Why this pattern exists

A monolithic request validator with many independent checks is hard to reorder and unit test.

**Implementation:** AuthHandler checks principal identity, TenantHandler compares permitted tenant, and TerminalHandler performs the final action. Each handler delegates to next only after its own policy succeeds.

**SOLID principles:** SRP and OCP: add or reorder handlers without modifying each existing handler.

### Pattern and state/class diagram

```mermaid
classDiagram
 class Handler {
  <<interface>>
  +handle(request) String
 }
 class AuthHandler
 class TenantHandler
 class TerminalHandler
 Handler <|.. AuthHandler
 Handler <|.. TenantHandler
 Handler <|.. TerminalHandler
 AuthHandler --> Handler : next
 TenantHandler --> Handler : next
```

### Step-by-step interaction

```mermaid
sequenceDiagram
 participant U as Client
 participant A as AuthHandler
 participant T as TenantHandler
 participant E as TerminalHandler
 U->>A: Request(A,A,INV)
 A->>A: authenticated?
 A->>T: handle(request)
 T->>T: tenant permitted?
 T->>E: handle(request)
 E-->>U: accepted:INV
```

## Interview Q&A

### Q435. Where does Chain of Responsibility appear in Spring Boot?

**Answer:** Servlet Filter chains, Spring Security filters, HTTP interceptors and validation pipelines share the concept of independently applied handlers. Their actual interfaces and lifecycle vary, but each handler decides whether and how to forward.

**Explain in a real project:** Spring Security-style authentication then tenant authorization before invoice processing. Show the relevant conditional branch or interface delegation, identify what the tests prove, and describe why the same design may not be safe across multiple service instances.

**Follow-up:** What changes when operations are retried or when multiple threads or pods share the same logical resource?

### Q436. What ordering pitfalls exist with security filters?

**Answer:** An authorization step cannot trust unauthenticated tenant headers; authenticate and establish a trusted principal first. Fail closed on uncertain identity, avoid accidentally skipping required filters, and verify resource-level permissions in the service.

**Explain in a real project:** Spring Security-style authentication then tenant authorization before invoice processing. Show the relevant conditional branch or interface delegation, identify what the tests prove, and describe why the same design may not be safe across multiple service instances.

**Follow-up:** What changes when operations are retried or when multiple threads or pods share the same logical resource?

## Trade-offs, alternatives and runnable code

**Strength:** AuthHandler checks principal identity, TenantHandler compares permitted tenant, and TerminalHandler performs the final action. Each handler delegates to next only after its own policy succeeds.

**Limitations:** A string principal comparison is only a demonstration. Real Spring Security requires trusted authentication, issuer/audience verification, resource ownership and consistent exception handling.

**Alternative:** Framework-managed servlet filters or Spring SecurityFilterChain is generally preferred for HTTP applications; the pattern is still useful for internal validation pipelines.

**Java/JUnit example:** [`ChainOfResponsibilityPattern.java`](../../examples/ch15-design-patterns/src/main/java/dev/handbook/patterns/behavioral/ChainOfResponsibilityPattern.java) and [`ChainOfResponsibilityPatternTest.java`](../../examples/ch15-design-patterns/src/test/java/dev/handbook/patterns/behavioral/ChainOfResponsibilityPatternTest.java). The examples target Java 17; CI also exercises Java 21 and 25.

**Production reminder:** An in-process state machine, iterator, command or event bus does not establish durable state, cross-instance consistency or exactly-once effects. Add database constraints, tracing, retries, and integration contracts where appropriate.
