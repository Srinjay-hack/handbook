# Pattern 02 — Factory Method

[Chapter 15 overview](README.md) · [Java 17 implementation](../../examples/ch15-design-patterns/src/main/java/dev/handbook/patterns/creational/FactoryMethodPattern.java) · [JUnit tests](../../examples/ch15-design-patterns/src/test/java/dev/handbook/patterns/creational/FactoryMethodPatternTest.java)

**Category:** creational. **Intent:** let a subclass decide which implementation to instantiate. **Typical Java/Spring Boot use case:** choosing a JSON or CSV document formatter in an invoice export pipeline.

## Problem and design rationale

Hard-coded switch statements spread product construction details throughout business services. **Pattern implementation:** An abstract Exporter exposes a final export algorithm and a protected createFormatter factory method. JsonExporter and CsvExporter supply their own Formatter product. The caller uses the Exporter API.

**SOLID mapping:** OCP through product interfaces and a stable factory method.

### UML: class and responsibility diagram

```mermaid
classDiagram
 class Exporter {
  <<abstract>>
  +export(ref) String
  #createFormatter() Formatter
 }
 class Formatter {
  <<interface>>
  +format(ref) String
 }
 class JsonExporter
 class CsvExporter
 Exporter <|-- JsonExporter
 Exporter <|-- CsvExporter
 Exporter ..> Formatter : creates
```

### Request / object interaction

```mermaid
sequenceDiagram
 participant Client
 participant Exporter as JsonExporter
 participant Formatter as Formatter
 Client->>Exporter: export(INV-1)
 Exporter->>Exporter: createFormatter()
 Exporter->>Formatter: format(INV-1)
 Formatter-->>Client: JSON text
```

## Runnable Java implementation

The linked [`FactoryMethodPattern.java`](../../examples/ch15-design-patterns/src/main/java/dev/handbook/patterns/creational/FactoryMethodPattern.java) is compiled and exercised by [`FactoryMethodPatternTest.java`](../../examples/ch15-design-patterns/src/test/java/dev/handbook/patterns/creational/FactoryMethodPatternTest.java) on Java 17, 21 and 25 in the Maven CI matrix. Read the actual code, then reimplement the same abstraction without looking at it.

## Interview questions and answers

### Q402. Explain Factory Method vs a simple static factory.

**Answer:** Factory Method is a polymorphic creation hook overridden by subclasses; a static factory is simply a named method returning an object and need not use inheritance. In the sample, JsonExporter overrides createFormatter, which is the distinguishing feature.

**Example to explain:** choosing a JSON or CSV document formatter in an invoice export pipeline. Trace the UML arrows and the sequence diagram, and explain which class owns the variation and which depends on an interface rather than a concrete dependency.

**Interviewer follow-up:** What failure mode or overengineering risk appears if this pattern is used for every class? What unit test would reveal that risk?

### Q403. How does the pattern satisfy Open/Closed Principle?

**Answer:** New exporters can supply other Formatter implementations without modifying Exporter.export. The abstraction remains stable while new product choices extend creator behavior. Changing the shared export protocol still requires modifying the base class.

**Example to explain:** choosing a JSON or CSV document formatter in an invoice export pipeline. Trace the UML arrows and the sequence diagram, and explain which class owns the variation and which depends on an interface rather than a concrete dependency.

**Interviewer follow-up:** What failure mode or overengineering risk appears if this pattern is used for every class? What unit test would reveal that risk?

### Q404. When would dependency injection make a factory unnecessary?

**Answer:** For Spring applications, a constructor-injected Map<String,Formatter> often implements selection with fewer classes. Use a factory if creation requires parameters, controlled lifecycle, object families or runtime per-request construction.

**Example to explain:** choosing a JSON or CSV document formatter in an invoice export pipeline. Trace the UML arrows and the sequence diagram, and explain which class owns the variation and which depends on an interface rather than a concrete dependency.

**Interviewer follow-up:** What failure mode or overengineering risk appears if this pattern is used for every class? What unit test would reveal that risk?

## Trade-offs and failure boundaries

**When it works:** An abstract Exporter exposes a final export algorithm and a protected createFormatter factory method. JsonExporter and CsvExporter supply their own Formatter product. The caller uses the Exporter API.

**Costs and caveats:** Creating a new formatter every request may be unnecessary; factories can cache immutable products. This instructional JSON formatter does not replace Jackson escaping and schema validation in production.

**Alternatives:** A Spring registry of injected formatters is often simpler than subclass inheritance if product selection is runtime configuration; use Factory Method when creator subclasses own variation.

**Practice challenge:** Add a third implementation or variation without editing the existing business use case. Write a JUnit test for both normal execution and the most relevant invalid input, and describe whether it remains correct under concurrent requests.

**Production note:** These Java-only examples are not distributed services. They do not establish ACID across systems, Kafka delivery guarantees, real authorization of remote traffic, regulatory compliance or production readiness.
