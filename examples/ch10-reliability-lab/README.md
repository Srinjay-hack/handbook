# Chapter 10 — Reliability testing lab

Java 17 and Maven JUnit 5 companion to [Chapter 10](../../chapters/10-messaging-distributed-security.md).

```bash
cd examples/ch10-reliability-lab
mvn test
```

Tests cover concurrent duplicate admission, conflicting payload hashes, bounded transient retries vs permanent failures, and a concurrency bulkhead including failure cleanup.

**Important:** This code uses only process-local ConcurrentHashMap. It is not durable, cluster-aware or Kafka/Artemis-integrated. The retries intentionally omit delays for fast deterministic tests, so they are NOT a complete production retry policy. For real exactly-once business effects, integrate PostgreSQL UNIQUE constraints and database transactions, and use Testcontainers/EmbeddedKafka plus broker crash/replay tests. See chapter test plan.

The files were authored but have not been compiled or tested in this environment.

## SOLID code layout

`inbox/Inbox.java` owns duplicate detection; `retry/RetryPolicy.java` and `TransientFailure.java` own retry classification; `bulkhead/Bulkhead.java` owns concurrency limiting. Each is independently testable and replaceable. They are educational process-local components, not an ACID transaction manager.
