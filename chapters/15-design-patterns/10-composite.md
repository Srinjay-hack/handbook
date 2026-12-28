# Pattern 10 — Composite

[Chapter 15](README.md) · [Java implementation](../../examples/ch15-design-patterns/src/main/java/dev/handbook/patterns/structural/CompositePattern.java) · [JUnit tests](../../examples/ch15-design-patterns/src/test/java/dev/handbook/patterns/structural/CompositePatternTest.java)

**Category:** structural. **Intent:** treat leaf objects and containers uniformly through one interface. **Project use case:** estimating document attachment storage for nested folders in an invoice archive.

## Design problem and solution

Without a common type, callers repeatedly check whether an item is a file or a folder.

**How this implementation addresses it:** Entry exposes size(); FileEntry returns its bytes; Folder recursively aggregates child Entry sizes using Math.addExact to detect long overflow.

**SOLID relationship:** OCP/LSP: client code can use any Entry without special-casing leaf versus tree node.

### Class diagram

```mermaid
classDiagram
 class Entry {
  <<interface>>
  +size() long
 }
 class FileEntry {
  +bytes long
 }
 class Folder {
  -children List
  +size() long
 }
 Entry <|.. FileEntry
 Entry <|.. Folder
 Folder o--> Entry : children
```

### Interaction sequence

```mermaid
sequenceDiagram
 participant C as ArchiveService
 participant F as Folder
 participant F1 as FileEntry
 participant Sub as ChildFolder
 C->>F: size()
 F->>F1: size()
 F1-->>F: 10
 F->>Sub: size()
 Sub-->>F: 50
 F-->>C: 60
```

## Interview questions and worked answers

### Q423. Where is Composite useful beyond a file system?

It fits hierarchical organizations, UI component trees, product bundles and nested approval groups. A common operation like size() or calculate() lets callers work against Entry regardless of leaf or container.

**Apply it to a project:** estimating document attachment storage for nested folders in an invoice archive. In your explanation, identify the interface, the component responsible for choosing an implementation, the failure point and how to test it with a mock/fake.

**Follow-up challenge:** Could the same behavior be expressed with plain functions? What is the smallest design that still meets the extension and test requirements?

### Q424. What LSP and performance traps occur in Composite?

If leaf nodes throw for operations promised by the interface, substitutability breaks. Deep nesting can exhaust the call stack and cyclic graphs can loop forever, so decide whether the domain is a strict tree or a graph.

**Apply it to a project:** estimating document attachment storage for nested folders in an invoice archive. In your explanation, identify the interface, the component responsible for choosing an implementation, the failure point and how to test it with a mock/fake.

**Follow-up challenge:** Could the same behavior be expressed with plain functions? What is the smallest design that still meets the extension and test requirements?

## Trade-offs, comparisons and Java practice

**Where the pattern helps:** Entry exposes size(); FileEntry returns its bytes; Folder recursively aggregates child Entry sizes using Math.addExact to detect long overflow.

**Limitations:** Cycle detection and maximum recursion depth are intentionally omitted; an actual mutable folder graph must reject self-references and guard stack depth.

**Alternative:** For shallow fixed schemas a flat list and aggregation may be simpler than an object tree.

**Implementation and tests:** Read [`CompositePattern.java`](../../examples/ch15-design-patterns/src/main/java/dev/handbook/patterns/structural/CompositePattern.java) and [the JUnit tests](../../examples/ch15-design-patterns/src/test/java/dev/handbook/patterns/structural/CompositePatternTest.java), then write a new implementation without changing the application-facing interface.

**Boundary of the educational example:** Local Java behavior is not equivalent to a real Spring proxy, real provider call, ACID distributed transaction or Kafka delivery guarantee. Add appropriate integration tests before asserting those properties.
