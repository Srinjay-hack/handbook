# Chapter 11 — Java coding and output-based JUnit lab

This is the Java 17 + Maven + JUnit 5 companion for [Chapter 11](../../chapters/11-java-coding-output-drills.md).

## Run

```bash
cd examples/ch11-java-coding
mvn test
```

The suite has **19 focused JUnit test classes** for Q229–Q246 and Q248. Q247's real Spring MVC integration tests are in [Chapter 08](../ch08-spring-boot/README.md). Each algorithm/output exercise is in its own Q-numbered Java class; Q232–Q233 share one class for related string and boxing semantics.

## Coverage

- Q229–Q238: dispatch, overload, checked-exception rules, Strings, boxing, map key mutation, array-backed lists, stream reuse, Optional eagerness and finally.
- Q239: positional generic singly linked list.
- Q240: immutable record + immutable line values.
- Q241: concurrent TTL cache, lazy expiration and explicit cleanup.
- Q242–Q243: alternating odd/even threads and bounded producer-consumer.
- Q244: atomic inventory reservation under 120 concurrent attempts.
- Q245: Unicode first-unique code point, department grouping and second distinct salary (sorted and linear variants).
- Q246: custom collector sequential and parallel.
- Q248: local in-memory idempotent message admission, including 100 concurrent duplicate attempts.

**Important:** The TTL test uses a deliberate sleep and could be timing-sensitive on overloaded CI runners. The bounded queue demo uses a poison pill and one producer/one consumer; a production shutdown protocol must address interrupted producers, queue fullness and multiple workers. The cache and inbox are **not** durable or multi-node. This suite was authored for compilation but **has not been run**.

For Q247 run:

```bash
cd examples/ch08-spring-boot
mvn test
```

No test results are claimed until a build actually executes.


## Segregated layout

Source: `src/main/java/dev/handbook/coding/Q*` — one small educational class per problem/theme, instead of a giant `CodingSolutions.java`. Tests: `src/test/java/dev/handbook/coding/Q*Test.java`. This is deliberate SRP separation; algorithm problems do not require a Spring controller or database layer.
