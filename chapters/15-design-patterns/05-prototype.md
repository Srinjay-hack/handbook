# Pattern 05 — Prototype

[Chapter 15 overview](README.md) · [Java 17 implementation](../../examples/ch15-design-patterns/src/main/java/dev/handbook/patterns/creational/PrototypePattern.java) · [JUnit tests](../../examples/ch15-design-patterns/src/test/java/dev/handbook/patterns/creational/PrototypePatternTest.java)

**Category:** creational. **Intent:** copy a configured object while preserving independent mutable ownership. **Typical Java/Spring Boot use case:** cloning an onboarding order template for a new buyer without sharing editable line items.

## Problem and design rationale

Shallow copying a mutable list means editing one copied template silently changes another tenant's template. **Pattern implementation:** OrderTemplate.copy creates a new template from a list that the constructor copies into its own mutable ArrayList. Its lines() method exposes an immutable snapshot.

**SOLID mapping:** SRP and defensive ownership of mutable aggregates.

### UML: class and responsibility diagram

```mermaid
classDiagram
 class OrderTemplate {
  -lines List
  +copy() OrderTemplate
  +add(line) void
  +lines() List
 }
 OrderTemplate ..> OrderTemplate : makes owned copy
```

### Request / object interaction

```mermaid
sequenceDiagram
 participant BuyerA
 participant Original as OrderTemplate
 participant Copy as CopiedTemplate
 BuyerA->>Original: copy()
 Original-->>BuyerA: new independent template
 BuyerA->>Copy: add(SKU-2)
 Copy-->>BuyerA: SKU-1 and SKU-2
 BuyerA->>Original: lines()
 Original-->>BuyerA: SKU-1 only
```

## Runnable Java implementation

The linked [`PrototypePattern.java`](../../examples/ch15-design-patterns/src/main/java/dev/handbook/patterns/creational/PrototypePattern.java) is compiled and exercised by [`PrototypePatternTest.java`](../../examples/ch15-design-patterns/src/test/java/dev/handbook/patterns/creational/PrototypePatternTest.java) on Java 17, 21 and 25 in the Maven CI matrix. Read the actual code, then reimplement the same abstraction without looking at it.

## Interview questions and answers

### Q411. What is shallow copy vs deep copy?

**Answer:** A shallow copy duplicates the outer object's references; nested mutable structures remain shared. A deep-enough copy creates owned mutable structures according to domain needs. Test independence by mutating the copy.

**Example to explain:** cloning an onboarding order template for a new buyer without sharing editable line items. Trace the UML arrows and the sequence diagram, and explain which class owns the variation and which depends on an interface rather than a concrete dependency.

**Interviewer follow-up:** What failure mode or overengineering risk appears if this pattern is used for every class? What unit test would reveal that risk?

### Q412. Why not use Java Object.clone()?

**Answer:** Clone can expose unclear field copying semantics, bypass constructors and accidentally share mutable children. An explicit copy constructor or copy() method is usually easier to review and test.

**Example to explain:** cloning an onboarding order template for a new buyer without sharing editable line items. Trace the UML arrows and the sequence diagram, and explain which class owns the variation and which depends on an interface rather than a concrete dependency.

**Interviewer follow-up:** What failure mode or overengineering risk appears if this pattern is used for every class? What unit test would reveal that risk?

### Q413. How would you copy a complex onboarding template safely between tenants?

**Answer:** Define the ownership boundary first: immutable values can be shared, while lists, maps and mutable nested configuration nodes must be copied or replaced with immutable snapshots. Never share tenant-scoped secrets or runtime state when copying a template. Use a named copy method, test independence after mutation, and validate every referenced ID before publishing the copy.

**Example to explain:** Clone a buyer onboarding template with nested document rules. The clone starts with the same immutable rule definitions but owns its editable line collection, unique tenant ID and deployment status.

**Interviewer follow-up:** How would you detect a shallow-copy leak using a test that mutates the copy?

## Trade-offs and failure boundaries

**When it works:** OrderTemplate.copy creates a new template from a list that the constructor copies into its own mutable ArrayList. Its lines() method exposes an immutable snapshot.

**Costs and caveats:** A copy must be deep enough for the application's ownership model. If elements themselves are mutable, copying the list alone does not recursively clone elements. Object.clone() is not inherently safe.

**Alternatives:** Prefer an immutable record plus 'with' factory/copy methods for small value objects. Prototype is useful when assembling the initial object is expensive or configurable.

**Practice challenge:** Add a third implementation or variation without editing the existing business use case. Write a JUnit test for both normal execution and the most relevant invalid input, and describe whether it remains correct under concurrent requests.

**Production note:** These Java-only examples are not distributed services. They do not establish ACID across systems, Kafka delivery guarantees, real authorization of remote traffic, regulatory compliance or production readiness.
