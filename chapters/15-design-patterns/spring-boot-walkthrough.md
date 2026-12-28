# Spring Boot walkthrough — applying patterns to Order and Invoice Management

[Chapter 15](README.md) · [Strategy](11-strategy.md) · [Adapter](06-adapter.md) · [Abstract Factory](04-abstract-factory.md) · [State](13-state.md) · [Proxy](08-proxy.md) · [Maven reference project](../../examples/ch13-hld-order-invoice/README.md)

**Scope:** This document is a *design walkthrough* for a Spring Boot deployment. Snippets show the relevant boundaries but are not part of the Java-only Chapter 15 Maven module. The [existing Chapter 13 Spring Boot example](../../examples/ch13-hld-order-invoice/README.md) has a runnable local order/invoice/outbox transaction; it deliberately does not include live government APIs, Kafka or Artemis integrations.

## 1. Choose the pattern based on responsibility

| Layer | Suggested pattern | Why |
| --- | --- | --- |
| REST Controller | Facade/application service | One use case rather than many remote calls in a controller |
| Business invoice status | State | Explicit permitted lifecycle transitions |
| Country submission | Strategy / Abstract Factory | Select provider behavior, and pair matching rules with gateway |
| External API SDK | Adapter | Isolate supplier-specific HTTP/JMS method signatures |
| Audit and metrics | Decorator | Compose cross-cutting behavior without branching everywhere |
| Method security and transactions | Proxy | Spring AOP advice intercepts calls through supported proxies |
| Validation middleware | Chain of Responsibility | Authenticated principal, tenant checks, payload validation |
| Async delivery intent | Command + durable outbox | Represent work and commit local state before publishing |
| In-memory listeners | Observer | Local change notifications; not a replacement for Kafka |
| Immutable payload construction | Builder | Validate cross-field constraints and defensively copy lists |

## 2. Source-of-truth and event topology

```mermaid
flowchart LR
  Buyer[Buyer / supplier client] --> WAF[Gateway + JWT validation]
  WAF --> Controller[Spring Boot InvoiceController]
  Controller --> Service[InvoiceIntakeService @Transactional]
  Service --> Policy[Validation + State policy]
  Service --> SQL[(Invoice / idempotency / outbox SQL)]
  SQL --> Relay[Outbox publisher]
  Relay --> Kafka[(Kafka invoice.events)]
  Kafka --> Worker[SubmissionWorker: Strategy registry]
  Worker --> Factory[CountryIntegrationFactory]
  Factory --> Adapter[GovernmentGateway Adapter]
  Adapter --> Gov[Government e-invoicing API]
  Gov --> Reconciler[Status lookup / reconciliation]
  Reconciler --> SQL
  Legacy[Partner JMS event] --> Artemis[(ActiveMQ Artemis)]
  Artemis --> Bridge[Idempotent inbound adapter]
  Bridge --> Service
```

**ACID and reliability:** The only atomic boundary shown is the local database transaction. An accepted `202` means durable local admission, not government acceptance. Kafka and Artemis can redeliver; consumers need stable IDs, durable dedupe and state-aware retries. External status after HTTP timeout may be **UNKNOWN** and requires reconciliation.

## 3. Dependency inversion — real Java/Spring boundary

These interfaces are illustrative; the actual Chapter 15 lab compiles equivalent pure Java pattern examples.

```java
public interface GovernmentGateway {
    SubmissionResult submit(InvoiceDocument invoice, String requestKey);
    Optional<SubmissionResult> lookup(String requestKey);
}

public interface CountryIntegration {
    boolean supports(String countryCode);
    ValidationResult validate(InvoiceDocument invoice);
    GovernmentGateway gateway();
}
```

The gateway adapter owns HTTP/JMS transport and vendor errors. The country integration chooses a coherent family of validators and gateway settings. The use case depends on interfaces, not on an SDK.

## 4. Keep the database transaction short

An illustrative service boundary (types such as `InvoiceRepository`, `OutboxRepository`, `InvoiceDocument` and `InvoiceRecord` must be provided by the application):

```java
@Service
public class InvoiceIntakeService {
    private final InvoiceRepository invoices;
    private final OutboxRepository outbox;

    public InvoiceIntakeService(
            InvoiceRepository invoices,
            OutboxRepository outbox) {
        this.invoices = invoices;
        this.outbox = outbox;
    }

    @Transactional
    public String accept(InvoiceDocument request, String key) {
        InvoiceRecord saved = invoices.insertIfAbsent(request, key);
        outbox.insertIfAbsent(
                saved.id(),
                "INVOICE_ACCEPTED",
                saved.documentUri());
        return saved.id();
    }
}
```

Important: `insertIfAbsent` must be a **real DB-enforced unique-key operation**, and `outbox.insertIfAbsent` must run on the **same participating database transaction**. A remote `GovernmentGateway.submit(...)` call must happen outside this transaction. A Spring `@Transactional` annotation alone does not prove those conditions.

## 5. Provider Strategy and Adapter — failure-safe sequence

```mermaid
sequenceDiagram
  participant K as Kafka consumer
  participant W as SubmissionWorker
  participant D as Invoice DB
  participant S as Country Strategy
  participant G as Government Adapter
  participant R as Reconciler
  K->>W: Invoice event (possible duplicate)
  W->>D: Durable inbox claim, provider request key
  alt Already completed
    D-->>W: Skip duplicate
  else New submission
    W->>S: select configured country integration
    S-->>W: matching gateway + validator
    W->>G: submit(invoice, same stable key)
    alt Confirmed provider acceptance
      G-->>W: provider reference
      W->>D: ACCEPTED + audit + outbox
    else Timeout / ambiguous
      W->>D: UNKNOWN + reconciliation due
      R->>G: lookup(same key)
      G-->>R: provider status
      R->>D: State transition with version check
    end
  end
  W-->>K: Ack only after durable step
```

To add a provider, create another CountryIntegration/Adapter behind the same interfaces and register it through trusted configuration. Avoid relying solely on untrusted request fields to select credentials or tenant scope.

## 6. Spring Security/AOP Proxy and Chain of Responsibility

The servlet security filter chain validates identity before request-specific authorization. The backend still needs resource ownership checks. For an application service:

```java
@Service
public class InvoiceQueryService {
    private final InvoiceRepository invoices;

    public InvoiceQueryService(InvoiceRepository invoices) {
        this.invoices = invoices;
    }

    @PreAuthorize("hasAuthority('SCOPE_invoice:read')")
    @Transactional(readOnly = true)
    public InvoiceView find(String tenantId, String invoiceId) {
        return invoices.findAuthorized(tenantId, invoiceId)
                .orElseThrow(NotFoundException::new);
    }
}
```

**Proxy trap:** With Spring's common proxy-based interception, calling an advised method from another method on the *same target instance* bypasses advice. Place transactional/authorization boundaries on injected services and test them with Spring-managed beans, not by `new InvoiceQueryService(...)`.

## 7. Integration tests worth adding

- **MockMvc / Spring Security:** missing JWT 401, insufficient scope 403, cross-tenant read denied at repository/service.
- **PostgreSQL Testcontainers:** concurrent duplicate idempotency keys admit at most one invoice; order/invoice/outbox commit and roll back atomically.
- **Kafka Testcontainers:** event replay after consumer failure updates business state once, but delivery may repeat.
- **Artemis integration:** durable subscription/queue semantics, redelivery and large-message backpressure where relevant.
- **Government API stub:** timeout *after remote success* leads to UNKNOWN and lookup, **not blind second submission**.
- **Resilience and observability:** bounded timeouts, retries with jitter, thread pools, DB lock waits, consumer lag and DLQ alerting.

The standalone [Chapter 15 Java/JUnit pattern lab](../../examples/ch15-design-patterns/README.md) only tests in-process pattern responsibilities; these cross-system integrations are a separate next step.

## 8. SDE II mock interview drill

Describe a live Order → Invoice pipeline in 15 minutes. Draw the components, identify the source of truth, explain Strategy vs Abstract Factory and Adapter, mark the `@Transactional` boundary and explain Spring proxy self-invocation. Finally, simulate a Kafka event replay and a government API timeout. The correct answer is *not* “the design pattern guarantees exactly once”; it is a durable event/command protocol with idempotency and reconciliation.
