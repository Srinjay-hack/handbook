# Pattern 12 — Observer

[Chapter 15](README.md) · [Java implementation](../../examples/ch15-design-patterns/src/main/java/dev/handbook/patterns/behavioral/ObserverPattern.java) · [JUnit tests](../../examples/ch15-design-patterns/src/test/java/dev/handbook/patterns/behavioral/ObserverPatternTest.java)

**Category:** behavioral. **Intent:** notify subscribed listeners when a subject emits an event. **Project use case:** in-process order-created listeners updating local metrics or UI state.

## Design problem and solution

Without observers the subject depends on every listener and must change to add a new subscriber.

**How this implementation addresses it:** EventBus stores Consumer<OrderEvent> listeners in CopyOnWriteArrayList, publishes synchronously and returns AutoCloseable subscriptions so observers can unregister.

**SOLID relationship:** OCP/DIP: subject publishes an event without knowing individual listener implementations.

### Class diagram

```mermaid
classDiagram
 class EventBus {
  +subscribe(listener) AutoCloseable
  +publish(event)
 }
 class OrderEvent {
  <<record>>
  +orderId String
  +type String
 }
 class Consumer {
  <<interface>>
  +accept(event)
 }
 EventBus o--> Consumer : observers
 EventBus --> OrderEvent
```

### Interaction sequence

```mermaid
sequenceDiagram
 participant O as OrderService
 participant B as EventBus
 participant M as MetricsListener
 participant A as AuditListener
 O->>B: publish(OrderEvent)
 B->>M: accept(event)
 M-->>B: return
 B->>A: accept(event)
 A-->>B: return
 B-->>O: complete
```

## Interview questions and worked answers

### Q427. Observer vs Kafka publish/subscribe?

Observer often means in-process callbacks with no persistence. Kafka provides a durable partitioned log, consumer groups and replay, plus delivery/ordering semantics scoped to partitions. A Spring in-process event does not automatically become a transactional outbox event.

**Apply it to a project:** in-process order-created listeners updating local metrics or UI state. In your explanation, identify the interface, the component responsible for choosing an implementation, the failure point and how to test it with a mock/fake.

**Follow-up challenge:** Could the same behavior be expressed with plain functions? What is the smallest design that still meets the extension and test requirements?

### Q428. How should you handle an observer throwing an exception?

Define the dispatch contract explicitly: synchronous fail-fast, isolate errors per subscriber, or offload to bounded worker queues. Here it is synchronous fail-fast for transparency. Distributed notifications need persistent retries, DLQ and idempotency.

**Apply it to a project:** in-process order-created listeners updating local metrics or UI state. In your explanation, identify the interface, the component responsible for choosing an implementation, the failure point and how to test it with a mock/fake.

**Follow-up challenge:** Could the same behavior be expressed with plain functions? What is the smallest design that still meets the extension and test requirements?

## Trade-offs, comparisons and Java practice

**Where the pattern helps:** EventBus stores Consumer<OrderEvent> listeners in CopyOnWriteArrayList, publishes synchronously and returns AutoCloseable subscriptions so observers can unregister.

**Limitations:** One listener exception propagates and can stop later listeners; callbacks are synchronous and blocking. There is no durable replay, ordering across nodes or at-least-once delivery.

**Alternative:** Use Kafka/ActiveMQ for cross-process durable messaging, Spring ApplicationEventPublisher for local framework events, or an outbox for reliable DB-to-event publication.

**Implementation and tests:** Read [`ObserverPattern.java`](../../examples/ch15-design-patterns/src/main/java/dev/handbook/patterns/behavioral/ObserverPattern.java) and [the JUnit tests](../../examples/ch15-design-patterns/src/test/java/dev/handbook/patterns/behavioral/ObserverPatternTest.java), then write a new implementation without changing the application-facing interface.

**Boundary of the educational example:** Local Java behavior is not equivalent to a real Spring proxy, real provider call, ACID distributed transaction or Kafka delivery guarantee. Add appropriate integration tests before asserting those properties.
