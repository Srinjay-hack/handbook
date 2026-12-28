# Chapter 09 — Transactions/JPA runnable tests

This companion project uses **Java 17**, **Maven**, **Spring Boot 3.5.0**, **Hibernate via Spring Data JPA**, and an in-memory **H2** test database.

[Return to Chapter 09](../../chapters/09-transactions-jpa-sql.md)

## Run tests

```bash
cd examples/ch09-transactions-jpa
mvn test
```

The tests are designed to demonstrate:
- Rollback of flushed work after an unchecked exception.
- A checked IOException rolling back when `rollbackFor` is specified.
- Dirty checking on a managed entity.
- A database unique constraint rejecting a duplicate idempotency key.
- **ACID atomicity**: an invoice row plus outbox event commit together or both roll back after an injected exception (`AcidTransactionTest`).
- Optimistic version conflict for a detached stale entity.

**Accuracy and limits:** Build results depend on the [latest GitHub Actions workflow run](../../.github/workflows/maven-ci.yml); the current refactor must be verified independently. Its tests are intended examples, not verified passing CI results. H2 is not PostgreSQL or Oracle: its MVCC, locking, constraint timing and SQL dialect may differ. Don't claim PostgreSQL-specific row locks, savepoints, isolation phenomena or `ON CONFLICT` behavior are covered by H2 tests. For vendor-realistic concurrency tests, add Testcontainers PostgreSQL (or an authorized Oracle test environment).

## SQL reference

[postgresql-labs.sql](postgresql-labs.sql) contains example PostgreSQL DDL, idempotency insert, keyset pagination, lock-wait monitoring and EXPLAIN. Run it only in a disposable database or after reviewing DDL/permissions.

## Spring @Transactional reminders

The test class deliberately has no `@Transactional`: calling a separate Spring-injected InvoiceWriter bean ensures the service method's proxy owns its transaction and commits/rolls back before the repository assertion runs. Conversely, tests annotated @Transactional can keep one shared transaction and mask the behavior under study.

For real concurrency tests, use **two independent transactions / EntityManagers** and a barrier; don't mistake sequential stale-entity tests for a measured lock wait or genuine racing transaction.


## Persistence and ACID responsibilities

The refactor separates `entity/` (JPA objects and `@Version` / `@UniqueConstraint`), `repository/` (Spring Data persistence contracts), and `service/InvoiceWriter` (short transactional use-cases). The database transaction—not a synchronized Java collection—provides atomicity and durability; the configured H2 database is for testing only. Uniqueness protects a consistency invariant, isolation depends on the database and transaction settings, and rollback covers writes made within the same transaction.
