# Chapter 13 — SOLID Order + Invoice HLD reference project

A small **Spring Boot 3.5 / Java 17 / JPA** application that turns the [Order Management](../../chapters/13-hld/04-order-management.md) and [Invoice Processing](../../chapters/13-hld/05-invoice-processing.md) HLD discussion into a runnable, segregated codebase.

## Package boundaries

```text
dev.handbook.hld/
  HldApplication.java                 # bootstrap
  api/
    OrderRequest.java                 # Jakarta validation DTO
    OrderReceipt.java                 # immutable response
    OrderController.java              # HTTP mapping only
  domain/
    OrderAccepted.java                # immutable invariant-checked command
  port/
    OrderPersistencePort.java         # domain/application-facing interface
  application/
    OrderApplicationService.java      # use-case orchestration & @Transactional boundary
  persistence/
    OrderRow.java, InvoiceRow.java, OutboxRow.java   # JPA entities
    OrderJpaRepository.java, InvoiceJpaRepository.java, OutboxJpaRepository.java
    JpaOrderPersistenceAdapter.java   # DIP adapter to SQL
```

**SOLID:** controller handles HTTP only (SRP); application depends on `OrderPersistencePort` rather than Hibernate (DIP); adapter can be substituted while maintaining persist-all-or-nothing semantics (LSP); the port is narrow (ISP); new integrations can implement ports without rewriting use cases (OCP).

**ACID example:** service accepts order + pending invoice + outbox event under **one local database transaction**; tests confirm commit of all three and rollback of all three when an exception is injected after inserts. A UNIQUE constraint on `(tenant_id, request_key)` rejects duplicate idempotency keys. H2 provides in-process atomicity tests only; it does not validate production PostgreSQL/Oracle isolation, durable data on crash or cross-system exactly-once Kafka delivery.

## Run

```bash
cd examples/ch13-hld-order-invoice
mvn test
mvn spring-boot:run
```

In another terminal:

```bash
curl -i -X POST http://localhost:8080/api/orders \
  -H 'Content-Type: application/json' \
  -d '{"tenantId":"T1","orderId":"ORDER-1","idempotencyKey":"REQ-1","amountMinor":1250}'
```

Expected on successful acceptance: HTTP 202 with an accepted receipt. A repeated idempotency key currently raises a persistence conflict; a production API should map it to a stable 409 or replay the original receipt after validating the request hash. Do **not** call an external government gateway from within this DB transaction.

## Not included (deliberate)

The outbox relay, Kafka/ActiveMQ clients, actual government API adapter, retry/DLQ worker, OAuth2 resource server and cross-replica failure tests are architectural extensions, **not implemented** here. Add Testcontainers PostgreSQL + Kafka/Artemis and fault injection to prove replay and concurrency guarantees. The project is intended to be verified by the handbook's GitHub Actions Maven matrix; check the latest run for actual results.

[All Chapter 13 HLD designs](../../chapters/13-hld/README.md) · [SOLID/ACID guide](../../SOLID_ACID_ARCHITECTURE.md)
