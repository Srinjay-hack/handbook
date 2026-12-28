# Pattern 14 — Command

[Chapter 15](README.md) · [Java source](../../examples/ch15-design-patterns/src/main/java/dev/handbook/patterns/behavioral/CommandPattern.java) · [JUnit tests](../../examples/ch15-design-patterns/src/test/java/dev/handbook/patterns/behavioral/CommandPatternTest.java)

**Category:** Behavioral. **Intent:** package one requested action as a first-class object that can be invoked or queued. **Use case:** encapsulating submit-invoice jobs before asynchronous execution.

## Why this pattern exists

Passing arbitrary method calls around mixes scheduling and business execution code, making retries and telemetry awkward.

**Implementation:** A Command contains id() and execute(). SubmitInvoice packages the action; Executor dispatches commands and records successful IDs to prevent repeat execution within one process.

**SOLID principles:** SRP: command represents requested work; executor governs execution and local deduplication.

### Pattern and state/class diagram

```mermaid
classDiagram
 class Command {
  <<interface>>
  +id() String
  +execute() void
 }
 class SubmitInvoice
 class Executor {
  +dispatch(cmd) boolean
 }
 Command <|.. SubmitInvoice
 Executor --> Command : executes
```

### Step-by-step interaction

```mermaid
sequenceDiagram
 participant A as QueueAdapter
 participant E as CommandExecutor
 participant C as SubmitInvoice
 participant D as DedupSet
 A->>E: dispatch(cmd)
 E->>D: already succeeded?
 alt New ID
  E->>C: execute()
  C-->>E: success
  E->>D: record ID
  E-->>A: true
 else Already done
  E-->>A: false
 end
```

## Interview Q&A

### Q431. Command vs Strategy vs Observer?

**Answer:** Command represents a request to perform an action, Strategy chooses an algorithm, and Observer notifies subscribers of an event. A Command may internally use a Strategy or publish an Observer event; the roles are orthogonal.

**Explain in a real project:** encapsulating submit-invoice jobs before asynchronous execution. Show the relevant conditional branch or interface delegation, identify what the tests prove, and describe why the same design may not be safe across multiple service instances.

**Follow-up:** What changes when operations are retried or when multiple threads or pods share the same logical resource?

### Q432. Can a Command guarantee exactly-once invoice submission?

**Answer:** No. Serialization and retry do not make external effects transactional. Durable jobs need persistent idempotency keys, an inbox/outbox or coordinator and a status-query/reconciliation path for ambiguous government API responses.

**Explain in a real project:** encapsulating submit-invoice jobs before asynchronous execution. Show the relevant conditional branch or interface delegation, identify what the tests prove, and describe why the same design may not be safe across multiple service instances.

**Follow-up:** What changes when operations are retried or when multiple threads or pods share the same logical resource?

## Trade-offs, alternatives and runnable code

**Strength:** A Command contains id() and execute(). SubmitInvoice packages the action; Executor dispatches commands and records successful IDs to prevent repeat execution within one process.

**Limitations:** In-memory dedupe cannot survive restart, coordinate replicas, or provide exactly-once external effects. A task that succeeded remotely but threw locally can be retried, creating duplicates.

**Alternative:** Use Runnable for simple ephemeral jobs. Use Command with persisted payload, durable inbox and idempotent external operation when delivery can replay.

**Java/JUnit example:** [`CommandPattern.java`](../../examples/ch15-design-patterns/src/main/java/dev/handbook/patterns/behavioral/CommandPattern.java) and [`CommandPatternTest.java`](../../examples/ch15-design-patterns/src/test/java/dev/handbook/patterns/behavioral/CommandPatternTest.java). The examples target Java 17; CI also exercises Java 21 and 25.

**Production reminder:** An in-process state machine, iterator, command or event bus does not establish durable state, cross-instance consistency or exactly-once effects. Add database constraints, tracing, retries, and integration contracts where appropriate.
