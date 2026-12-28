# Pattern 13 — State

[Chapter 15](README.md) · [Java source](../../examples/ch15-design-patterns/src/main/java/dev/handbook/patterns/behavioral/StatePattern.java) · [JUnit tests](../../examples/ch15-design-patterns/src/test/java/dev/handbook/patterns/behavioral/StatePatternTest.java)

**Category:** Behavioral. **Intent:** make permitted behavior depend on a controlled lifecycle state. **Use case:** invoice DRAFT → SUBMITTED → ACCEPTED/REJECTED, with terminal statuses.

## Why this pattern exists

Numeric enum ordering or unrestricted status setters allow illegal transitions, such as DRAFT directly to ACCEPTED.

**Implementation:** InvoiceWorkflow explicitly maps every Status to allowed successor statuses and guards the transition method under synchronization. Successful transitions update state only after validation.

**SOLID principles:** SRP for the lifecycle policy and OCP when states/behaviors are modeled through separate state objects in richer workflows.

### Pattern and state/class diagram

```mermaid
stateDiagram-v2
 [*] --> DRAFT
 DRAFT --> SUBMITTED: submit
 SUBMITTED --> ACCEPTED: confirmed
 SUBMITTED --> REJECTED: rejection
 ACCEPTED --> [*]
 REJECTED --> [*]
```

### Step-by-step interaction

```mermaid
sequenceDiagram
 participant S as InvoiceService
 participant W as InvoiceWorkflow
 S->>W: move(SUBMITTED)
 W->>W: Check DRAFT successors
 W-->>S: SUBMITTED
 S->>W: move(ACCEPTED)
 W->>W: Validate SUBMITTED successors
 W-->>S: ACCEPTED
```

## Interview Q&A

### Q429. State vs Strategy in an invoice workflow?

**Answer:** State encapsulates behavior and allowed actions determined by an object's lifecycle, while Strategy selects interchangeable algorithms such as country-specific submission. The sample uses a state-transition table because the states have little distinct behavior; a full State-object hierarchy is unnecessary.

**Explain in a real project:** invoice DRAFT → SUBMITTED → ACCEPTED/REJECTED, with terminal statuses. Show the relevant conditional branch or interface delegation, identify what the tests prove, and describe why the same design may not be safe across multiple service instances.

**Follow-up:** What changes when operations are retried or when multiple threads or pods share the same logical resource?

### Q430. Why is checking enum.ordinal() incorrect for workflow ordering?

**Answer:** Enum ordinal is declaration order, not a business transition rule. An invoice may move from SUBMITTED to ACCEPTED or REJECTED, but not from DRAFT straight to ACCEPTED even if enum index increases. Explicit legal edges and optimistic-locking for concurrent updates are needed.

**Explain in a real project:** invoice DRAFT → SUBMITTED → ACCEPTED/REJECTED, with terminal statuses. Show the relevant conditional branch or interface delegation, identify what the tests prove, and describe why the same design may not be safe across multiple service instances.

**Follow-up:** What changes when operations are retried or when multiple threads or pods share the same logical resource?

## Trade-offs, alternatives and runnable code

**Strength:** InvoiceWorkflow explicitly maps every Status to allowed successor statuses and guards the transition method under synchronization. Successful transitions update state only after validation.

**Limitations:** The example uses an enum transition table and is intentionally simpler than a full State-object hierarchy. It has no database versioning, audit persistence or cross-node locking.

**Alternative:** For simple lifecycles an enum transition table is preferable to a class per state; use the class-based State pattern when each state has substantial behavior.

**Java/JUnit example:** [`StatePattern.java`](../../examples/ch15-design-patterns/src/main/java/dev/handbook/patterns/behavioral/StatePattern.java) and [`StatePatternTest.java`](../../examples/ch15-design-patterns/src/test/java/dev/handbook/patterns/behavioral/StatePatternTest.java). The examples target Java 17; CI also exercises Java 21 and 25.

**Production reminder:** An in-process state machine, iterator, command or event bus does not establish durable state, cross-instance consistency or exactly-once effects. Add database constraints, tracing, retries, and integration contracts where appropriate.
