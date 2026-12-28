# Chapter 08 — Runnable Spring Boot sample

A small **Java 17 / Spring Boot 3.5.0** Maven app accompanying [Chapter 08](../../chapters/08-spring-core-spring-boot.md). It demonstrates constructor injection, bean lifecycle, immutable settings binding, MVC JSON handling, Jakarta Bean Validation, REST errors and Actuator health.

## Prerequisites
- Java 17+ with `java` and `javac` available
- Maven 3.6.3+ (a recent Maven 3.9 release is preferable)
- Network access on the first Maven build to download dependencies

## Run

```bash
cd examples/ch08-spring-boot
mvn test
mvn spring-boot:run
```

In a second terminal:

```bash
curl -i -X POST http://localhost:8080/api/invoices \
  -H 'Content-Type: application/json' \
  -d '{"id":"INV-1","amount":1250}'

# Repeat the same request: expected HTTP 409 DUPLICATE_INVOICE
curl -i -X POST http://localhost:8080/api/invoices \
  -H 'Content-Type: application/json' \
  -d '{"id":"INV-1","amount":1250}'

# Invalid request: expected HTTP 400
curl -i -X POST http://localhost:8080/api/invoices \
  -H 'Content-Type: application/json' \
  -d '{"id":"","amount":0}'

curl -i http://localhost:8080/actuator/health
curl -i http://localhost:8080/actuator/health/readiness
```

## Why this is deliberately small

This demo stores invoices in a **process-local ConcurrentHashMap**; it is NOT durable, transactional, cluster-wide idempotency or a substitute for DB unique constraints. The conditional Spring integration examples in the chapter (Testcontainers, JPA, WebFlux, Spring Security and production metrics) are **conceptual** until corresponding dependencies and tests are added. Actuator exposes only health and info in the sample. Do not expose diagnostics and secrets publicly.

The code is authored as a runnable sample but **has not been compiled in CI or run in this environment**. Treat the tests as intended checks rather than claiming successful execution.


## SOLID package structure

- `api/` — request/response DTOs, HTTP controller and exception mapping (presentation only).
- `service/` — business operation with constructor injection of repository abstraction (SRP and DIP).
- `repository/` — `InvoiceRepository` contract and replaceable `InMemoryInvoiceRepository` adapter (ISP and OCP).
- `domain/` — duplicate business error.
- `config/` — typed configuration and readiness event.

**Important:** the in-memory adapter is for MVC learning, not ACID persistence or distributed idempotency. For ACID use Chapter 09 JPA entities, DB constraints and `@Transactional` on the service boundary.
