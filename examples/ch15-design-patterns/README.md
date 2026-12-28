# Chapter 15 — Java Design Patterns and SOLID Lab

Java 17, Maven, JUnit 5. **17 separately named pattern examples and 17 focused JUnit classes**, organized into `creational/`, `structural/`, and `behavioral/`. A real Spring Boot runtime is **not** required for the pure Java tests.

```bash
mvn -B -ntp -f examples/ch15-design-patterns/pom.xml verify
```

Each example is an educational in-memory reference with an explicit seam for dependency inversion and testability. It illustrates application-layer relationships and **does not implement** durable message delivery, external government APIs, money movement, security enforcement across service boundaries, or a distributed transaction. Java 17 compatibility and test results are verified only by a completed Maven CI run.

Read [Chapter 15's 40 interview answers and Mermaid diagrams](../../chapters/15-design-patterns/README.md) and the [Spring Boot Order/Invoice integration walkthrough](../../chapters/15-design-patterns/spring-boot-walkthrough.md). The source code is the authoritative runnable reference; markdown examples are excerpts.
