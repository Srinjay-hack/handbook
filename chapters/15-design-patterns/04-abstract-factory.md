# Pattern 04 — Abstract Factory

[Chapter 15 overview](README.md) · [Java 17 implementation](../../examples/ch15-design-patterns/src/main/java/dev/handbook/patterns/creational/AbstractFactoryPattern.java) · [JUnit tests](../../examples/ch15-design-patterns/src/test/java/dev/handbook/patterns/creational/AbstractFactoryPatternTest.java)

**Category:** creational. **Intent:** build a compatible family of related product interfaces. **Typical Java/Spring Boot use case:** country-specific government invoice validation paired with the matching submission gateway.

## Problem and design rationale

Mixing a country validator with the wrong country gateway causes integration errors that simple factory selection may miss. **Pattern implementation:** CountryFactory supplies Validator and Gateway as a coordinated family. IndiaFactory returns IN-prefixed tax validation and an India gateway; EuropeFactory supplies the corresponding EU pair.

**SOLID mapping:** DIP and OCP at the provider-family boundary.

### UML: class and responsibility diagram

```mermaid
classDiagram
 class CountryFactory {
  <<interface>>
  +validator() Validator
  +gateway() Gateway
 }
 class IndiaFactory
 class EuropeFactory
 class Validator {
  <<interface>>
  +valid(taxId) boolean
 }
 class Gateway {
  <<interface>>
  +submit(invoiceId) String
 }
 CountryFactory <|.. IndiaFactory
 CountryFactory <|.. EuropeFactory
 CountryFactory --> Validator
 CountryFactory --> Gateway
```

### Request / object interaction

```mermaid
sequenceDiagram
 participant C as InvoiceService
 participant F as IndiaFactory
 participant V as Validator
 participant G as Gateway
 C->>F: validator()
 F-->>C: India validator
 C->>V: valid(IN-123)
 V-->>C: true
 C->>F: gateway()
 F-->>C: India gateway
 C->>G: submit(INV-1)
 G-->>C: reference
```

## Runnable Java implementation

The linked [`AbstractFactoryPattern.java`](../../examples/ch15-design-patterns/src/main/java/dev/handbook/patterns/creational/AbstractFactoryPattern.java) is compiled and exercised by [`AbstractFactoryPatternTest.java`](../../examples/ch15-design-patterns/src/test/java/dev/handbook/patterns/creational/AbstractFactoryPatternTest.java) on Java 17, 21 and 25 in the Maven CI matrix. Read the actual code, then reimplement the same abstraction without looking at it.

## Interview questions and answers

### Q408. Factory Method vs Abstract Factory: what differs?

**Answer:** Factory Method creates one product through a method overridden by subclasses. Abstract Factory offers a family of methods creating related products that must remain compatible, such as country validator and country gateway.

**Example to explain:** country-specific government invoice validation paired with the matching submission gateway. Trace the UML arrows and the sequence diagram, and explain which class owns the variation and which depends on an interface rather than a concrete dependency.

**Interviewer follow-up:** What failure mode or overengineering risk appears if this pattern is used for every class? What unit test would reveal that risk?

### Q409. How does Abstract Factory help with government API integrations?

**Answer:** It groups country-specific validation rules and outbound gateway behavior behind stable interfaces, allowing onboarding a new country without changing the core invoice use case. A registry chooses the family using trusted tenant/country configuration.

**Example to explain:** country-specific government invoice validation paired with the matching submission gateway. Trace the UML arrows and the sequence diagram, and explain which class owns the variation and which depends on an interface rather than a concrete dependency.

**Interviewer follow-up:** What failure mode or overengineering risk appears if this pattern is used for every class? What unit test would reveal that risk?

### Q410. When is the pattern overengineering?

**Answer:** If there is only one provider, or no meaningful family of related products, a constructor-injected adapter is simpler. Do not add factories that merely call new once with no variation.

**Example to explain:** country-specific government invoice validation paired with the matching submission gateway. Trace the UML arrows and the sequence diagram, and explain which class owns the variation and which depends on an interface rather than a concrete dependency.

**Interviewer follow-up:** What failure mode or overengineering risk appears if this pattern is used for every class? What unit test would reveal that risk?

## Trade-offs and failure boundaries

**When it works:** CountryFactory supplies Validator and Gateway as a coordinated family. IndiaFactory returns IN-prefixed tax validation and an India gateway; EuropeFactory supplies the corresponding EU pair.

**Costs and caveats:** The factories model only a sample prefix check and stub gateway. Real country rules, certificates, API versioning, retries and reconciliation belong behind tested adapters.

**Alternatives:** A registry of typed CountryIntegration objects containing both Validator and Gateway can be simpler than a family of subclasses if integrations are configured dynamically.

**Practice challenge:** Add a third implementation or variation without editing the existing business use case. Write a JUnit test for both normal execution and the most relevant invalid input, and describe whether it remains correct under concurrent requests.

**Production note:** These Java-only examples are not distributed services. They do not establish ACID across systems, Kafka delivery guarantees, real authorization of remote traffic, regulatory compliance or production readiness.
