# Pattern 15 — Template Method

[Chapter 15](README.md) · [Java source](../../examples/ch15-design-patterns/src/main/java/dev/handbook/patterns/behavioral/TemplateMethodPattern.java) · [JUnit tests](../../examples/ch15-design-patterns/src/test/java/dev/handbook/patterns/behavioral/TemplateMethodPatternTest.java)

**Category:** Behavioral. **Intent:** fix the skeleton of an algorithm while allowing subclasses to customize one step. **Use case:** run standard invoice ingestion validation and persistence with CSV/partner-format parsing hooks.

## Why this pattern exists

Each document importer duplicates validation and persistence even though only parsing differs.

**Implementation:** The abstract ImportTemplate provides final importDocument() for validation and saving and delegates parse() to CsvImporter or TaggedImporter.

**SOLID principles:** DRY/SRP: shared workflow is centralized, variant parser logic is isolated in subclasses.

### Pattern and state/class diagram

```mermaid
classDiagram
 class ImportTemplate {
  <<abstract>>
  +importDocument(source) String
  #parse(source) String
 }
 class CsvImporter
 class TaggedImporter
 ImportTemplate <|-- CsvImporter
 ImportTemplate <|-- TaggedImporter
```

### Step-by-step interaction

```mermaid
sequenceDiagram
 participant C as ImportController
 participant I as CsvImporter
 participant L as SavedInvoices
 C->>I: importDocument(INV1,100)
 I->>I: validate source
 I->>I: parse(source) overridden
 I->>L: add(INV1)
 I-->>C: INV1
```

## Interview Q&A

### Q433. Template Method vs Strategy: inheritance or composition?

**Answer:** Template Method defines an algorithm's fixed steps in a base class and changes selected steps through subclass hooks. Strategy supplies a replaceable algorithm object through composition. For Spring Boot services whose parsers change by tenant at runtime, Strategy may be easier to inject.

**Explain in a real project:** run standard invoice ingestion validation and persistence with CSV/partner-format parsing hooks. Show the relevant conditional branch or interface delegation, identify what the tests prove, and describe why the same design may not be safe across multiple service instances.

**Follow-up:** What changes when operations are retried or when multiple threads or pods share the same logical resource?

### Q434. What are dangerous Template Method hooks?

**Answer:** Avoid calling overridable methods from a constructor, because subclass fields may be uninitialized. Define hook invariants, lifecycle, exception contract, and which steps are final. Test that invalid input cannot bypass mandatory validation.

**Explain in a real project:** run standard invoice ingestion validation and persistence with CSV/partner-format parsing hooks. Show the relevant conditional branch or interface delegation, identify what the tests prove, and describe why the same design may not be safe across multiple service instances.

**Follow-up:** What changes when operations are retried or when multiple threads or pods share the same logical resource?

## Trade-offs, alternatives and runnable code

**Strength:** The abstract ImportTemplate provides final importDocument() for validation and saving and delegates parse() to CsvImporter or TaggedImporter.

**Limitations:** Subclass overrides can have unexpected side effects and the inheritance hierarchy can become rigid. This in-memory example uses a list rather than a transaction-managed repository.

**Alternative:** Strategy allows the parser to be injected instead of inherited, often providing more flexible runtime composition.

**Java/JUnit example:** [`TemplateMethodPattern.java`](../../examples/ch15-design-patterns/src/main/java/dev/handbook/patterns/behavioral/TemplateMethodPattern.java) and [`TemplateMethodPatternTest.java`](../../examples/ch15-design-patterns/src/test/java/dev/handbook/patterns/behavioral/TemplateMethodPatternTest.java). The examples target Java 17; CI also exercises Java 21 and 25.

**Production reminder:** An in-process state machine, iterator, command or event bus does not establish durable state, cross-instance consistency or exactly-once effects. Add database constraints, tracing, retries, and integration contracts where appropriate.
