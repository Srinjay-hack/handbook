# Chapter 11 — Java coding and output-based JUnit lab

This is the Java 17 + Maven + JUnit 5 companion for [Chapter 11](../../chapters/11-java-coding-output-drills.md).

## Run

```bash
cd examples/ch11-java-coding
mvn test
```

The suite contains **20 JUnit test methods**, associated with Q229–Q248. Q247's test here is only a navigation placeholder; its **real Spring MVC integration tests** are in [Chapter 08](../ch08-spring-boot/README.md). Thus the coding lab substantively covers **19 questions**, with Spring testing delegated to the existing separate project.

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
