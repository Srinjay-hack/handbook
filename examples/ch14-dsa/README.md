# Chapter 14 — 120 Java DSA Interview Problems

A **Java 17 / Maven / JUnit 5** code lab corresponding to [Chapter 14](../../chapters/14-dsa/README.md). The project is segregated into 15 topic classes containing eight distinct problems each, and 15 focused JUnit classes with at least one `@Test` method for each problem (120 total). No Spring Boot dependency is necessary for algorithm exercises.

```bash
mvn -B -ntp -f examples/ch14-dsa/pom.xml verify
```

Java 17 bytecode is verified on Java 17, 21 and 25 by the repository [CI matrix](../../.github/workflows/maven-ci.yml), once the updated workflow run completes. A passing unit test demonstrates the tested inputs and invariants, **not** universal correctness. Add property-based, randomized, overflow and performance tests before treating the implementations as exhaustive.

**Conventions:** `null` inputs are generally rejected or excluded by documented preconditions. Most problems assume in-memory inputs of reasonable size. Algorithms that mutate the array say so explicitly; asymptotic space generally excludes input and output unless stated. Each topic document records sample dry runs, complexity, brute-force alternatives where relevant, and interview follow-ups. Source is intentionally organized by algorithm family rather than one giant `Solutions.java`.

This is interview practice, not a production order/invoice service. SOLID applies proportionally: one topic has cohesive pure algorithms; methods have narrow contracts and individual tests. Introducing repositories or DI containers solely for DSA would add unnecessary complexity.
