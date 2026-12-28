# Pattern 17 — Iterator

[Chapter 15](README.md) · [Java source](../../examples/ch15-design-patterns/src/main/java/dev/handbook/patterns/behavioral/IteratorPattern.java) · [JUnit tests](../../examples/ch15-design-patterns/src/test/java/dev/handbook/patterns/behavioral/IteratorPatternTest.java)

**Category:** Behavioral. **Intent:** traverse elements while hiding the underlying collection representation. **Use case:** iterate invoice batches without allowing callers to modify internal mutable state.

## Why this pattern exists

Returning a mutable internal collection exposes representation and lets clients accidentally change an aggregate.

**Implementation:** InvoiceBatch makes a List.copyOf snapshot and implements Iterable<Invoice>, so callers use for-each while the backing representation stays encapsulated.

**SOLID principles:** ISP/encapsulation: expose only Iterable and iteration semantics instead of list mutation methods.

### Pattern and state/class diagram

```mermaid
classDiagram
 class Iterable~Invoice~ {
  <<interface>>
  +iterator() Iterator
 }
 class InvoiceBatch {
  -snapshot List
  +iterator() Iterator
 }
 class Invoice {
  <<record>>
  +id String
 }
 Iterable~Invoice~ <|.. InvoiceBatch
 InvoiceBatch o--> Invoice
```

### Step-by-step interaction

```mermaid
sequenceDiagram
 participant C as InvoiceExporter
 participant B as InvoiceBatch
 participant I as Iterator
 C->>B: iterator()
 B-->>C: immutable snapshot iterator
 loop Each invoice
  C->>I: hasNext()
  C->>I: next()
  I-->>C: Invoice
 end
```

## Interview Q&A

### Q437. How does Iterator differ from Stream and paging?

**Answer:** Iterator exposes sequential traversal, Streams compose declarative transformations, and paging bounds fetches from persistent storage. Stream execution may be lazy but it does not by itself guarantee efficient database streaming or resource closure.

**Explain in a real project:** iterate invoice batches without allowing callers to modify internal mutable state. Show the relevant conditional branch or interface delegation, identify what the tests prove, and describe why the same design may not be safe across multiple service instances.

**Follow-up:** What changes when operations are retried or when multiple threads or pods share the same logical resource?

### Q438. What happens if a collection changes while iterating?

**Answer:** A normal fail-fast collection iterator may throw ConcurrentModificationException (best effort, not synchronization). A snapshot iterator like the example isolates prior elements; concurrent additions are not visible, trading freshness and memory for predictability.

**Explain in a real project:** iterate invoice batches without allowing callers to modify internal mutable state. Show the relevant conditional branch or interface delegation, identify what the tests prove, and describe why the same design may not be safe across multiple service instances.

**Follow-up:** What changes when operations are retried or when multiple threads or pods share the same logical resource?

## Trade-offs, alternatives and runnable code

**Strength:** InvoiceBatch makes a List.copyOf snapshot and implements Iterable<Invoice>, so callers use for-each while the backing representation stays encapsulated.

**Limitations:** This is an in-memory snapshot, not server-side cursor pagination; loading all invoices at once is unsafe for millions of records. Iterator.remove is unsupported.

**Alternative:** Use database keyset pagination with explicit cursor, read consistency and bounded page sizes for large datasets.

**Java/JUnit example:** [`IteratorPattern.java`](../../examples/ch15-design-patterns/src/main/java/dev/handbook/patterns/behavioral/IteratorPattern.java) and [`IteratorPatternTest.java`](../../examples/ch15-design-patterns/src/test/java/dev/handbook/patterns/behavioral/IteratorPatternTest.java). The examples target Java 17; CI also exercises Java 21 and 25.

**Production reminder:** An in-process state machine, iterator, command or event bus does not establish durable state, cross-instance consistency or exactly-once effects. Add database constraints, tracing, retries, and integration contracts where appropriate.
