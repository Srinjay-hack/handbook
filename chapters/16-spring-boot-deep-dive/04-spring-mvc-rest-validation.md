# 04 — Spring MVC, REST Controllers, Validation and Exception Handling

[Chapter 16 overview](README.md) · [Runnable Spring Boot 3.5 lab](../../examples/ch16-spring-boot-deep-dive/README.md) · [Earlier Spring fundamentals](../08-spring-core-spring-boot.md)

**Coverage:** Q457–Q462 · **Target:** Java 17+, Spring Boot 3.5/Spring Framework 6.2. Spring Boot 4 and Framework 7 can change package locations or configuration behavior—verify imports against the version you're using.

## Mental model — Spring MVC, REST Controllers, Validation and Exception Handling

```mermaid
sequenceDiagram
 participant Client
 participant Filter as ServletFilterChain
 participant Dispatch as DispatcherServlet
 participant Mapping as HandlerMapping
 participant Ctrl as InvoiceController
 participant Service as InvoiceService
 participant Handler as ControllerAdvice
 Client->>Filter: POST /api/invoices JSON
 Filter->>Dispatch: validated request context
 Dispatch->>Mapping: select handler method
 Mapping-->>Dispatch: mapped method + argument resolvers
 Dispatch->>Ctrl: @Valid @RequestBody record
 Ctrl->>Service: create()
 alt normal
 Service-->>Ctrl: InvoiceResponse
 Ctrl-->>Client: HTTP 201 JSON
 else domain exception
 Ctrl-->>Handler: exception
 Handler-->>Client: ProblemDetail / 4xx
 end
```

## In-depth interview questions

### Q457. What is the request flow through DispatcherServlet?

**Answer and internals:** In servlet MVC a servlet filter chain runs first, then DispatcherServlet uses handler mappings/adapters to resolve the controller and method arguments, invokes interceptors/validation/handler, and applies message conversion to serialize the response. Exception resolvers may delegate to @ControllerAdvice. Servlet Filter, HandlerInterceptor and AOP advice run at different layers and have distinct capabilities.

**Practical Order/Invoice scenario:** Trace a POST to InvoiceController with JSON, input validation, database call and status code.

**Common interview trap:** An annotation is configuration metadata interpreted by the relevant Spring infrastructure. Merely adding an annotation does not automatically provide thread safety, distributed consistency or an operationally correct integration. Always identify the executing proxy/container/HTTP layer and its scope.

**Follow-up interview question:** Why can't an MVC interceptor reliably replace request-body authentication filters?

**How to verify:** Start from the [Chapter 16 Maven project](../../examples/ch16-spring-boot-deep-dive/README.md); add a failing input, a slice/integration test, and inspect the actual request or bean lifecycle before drawing conclusions.

---

### Q458. @Controller vs @RestController vs @ResponseBody, @RequestMapping and method mappings?

**Answer and internals:** @Controller normally participates in view-oriented MVC; @RestController is @Controller plus @ResponseBody so return values are serialized by HTTP message converters rather than resolved as views. @GetMapping/@PostMapping narrow @RequestMapping by HTTP method. A ResponseEntity conveys status and headers; a plain DTO generally gets HTTP 200 unless status is specified.

**Practical Order/Invoice scenario:** The sample responds 201 Created on POST and JSON on GET.

**Common interview trap:** An annotation is configuration metadata interpreted by the relevant Spring infrastructure. Merely adding an annotation does not automatically provide thread safety, distributed consistency or an operationally correct integration. Always identify the executing proxy/container/HTTP layer and its scope.

**Follow-up interview question:** How would you return Location headers for a newly created resource?

**How to verify:** Start from the [Chapter 16 Maven project](../../examples/ch16-spring-boot-deep-dive/README.md); add a failing input, a slice/integration test, and inspect the actual request or bean lifecycle before drawing conclusions.

---

### Q459. How do @PathVariable, @RequestParam, @RequestHeader and @RequestBody differ?

**Answer and internals:** @PathVariable binds URI template segments, @RequestParam typically binds query or form values, @RequestHeader binds header values, and @RequestBody uses a configured HttpMessageConverter to deserialize request content. Type conversion and missing required values can fail before the service runs. Treat external IDs as untrusted and never assume a path tenant matches the authorized principal.

**Practical Order/Invoice scenario:** POST /api/invoices uses @RequestBody; GET /api/invoices/{id} uses @PathVariable.

**Common interview trap:** An annotation is configuration metadata interpreted by the relevant Spring infrastructure. Merely adding an annotation does not automatically provide thread safety, distributed consistency or an operationally correct integration. Always identify the executing proxy/container/HTTP layer and its scope.

**Follow-up interview question:** Where should you place an Idempotency-Key header and how is it validated?

**How to verify:** Start from the [Chapter 16 Maven project](../../examples/ch16-spring-boot-deep-dive/README.md); add a failing input, a slice/integration test, and inspect the actual request or bean lifecycle before drawing conclusions.

---

### Q460. How do @Valid, @Validated and Bean Validation work in Spring MVC?

**Answer and internals:** @Valid triggers cascaded Bean Validation of a request DTO when a validator is configured; field constraints such as @NotBlank/@Positive reject invalid instances. @Validated is a Spring variant that supports validation groups and participates in method validation. For nested structures apply @Valid to child properties. Validation protects syntactic and domain-input constraints, but is not authorization or concurrency control.

**Practical Order/Invoice scenario:** CreateInvoiceRequest with blank ID or nonpositive amount returns 400 in the MVC lab.

**Common interview trap:** An annotation is configuration metadata interpreted by the relevant Spring infrastructure. Merely adding an annotation does not automatically provide thread safety, distributed consistency or an operationally correct integration. Always identify the executing proxy/container/HTTP layer and its scope.

**Follow-up interview question:** How do you validate a list of nested invoice lines and avoid leaking confidential request data?

**How to verify:** Start from the [Chapter 16 Maven project](../../examples/ch16-spring-boot-deep-dive/README.md); add a failing input, a slice/integration test, and inspect the actual request or bean lifecycle before drawing conclusions.

---

### Q461. How should @RestControllerAdvice, @ExceptionHandler and ProblemDetail be used?

**Answer and internals:** Centralized exception handlers translate known application exceptions to stable HTTP status and safe error bodies. @RestControllerAdvice applies response-body semantics. Spring's ProblemDetail supports RFC 9457-style problem responses in modern Spring. Map duplicate IDs to 409 and absent IDs to 404; do not surface raw SQL errors, stack traces or internal credential details. Clarify whether binding errors need a separate handler.

**Practical Order/Invoice scenario:** ApiExceptionHandler maps DuplicateInvoiceException/DataIntegrityViolationException to 409 and InvoiceNotFoundException to 404.

**Common interview trap:** An annotation is configuration metadata interpreted by the relevant Spring infrastructure. Merely adding an annotation does not automatically provide thread safety, distributed consistency or an operationally correct integration. Always identify the executing proxy/container/HTTP layer and its scope.

**Follow-up interview question:** What might go wrong with a catch-all exception handler returning HTTP 200?

**How to verify:** Start from the [Chapter 16 Maven project](../../examples/ch16-spring-boot-deep-dive/README.md); add a failing input, a slice/integration test, and inspect the actual request or bean lifecycle before drawing conclusions.

---

### Q462. When should you use WebFlux vs Spring MVC, and what is backpressure?

**Answer and internals:** MVC uses the servlet request model with thread-per-request style execution (virtual threads may alter thread handling). WebFlux uses a reactive model and Reactor publishers; non-blocking I/O helps high-concurrency I/O workloads if dependencies also avoid blocking. Reactor backpressure lets downstream demand regulate some upstream signals, not unlimited broker queue growth. Blocking JPA inside an event loop can destroy scalability; it is not automatically safe because the controller returns Mono.

**Practical Order/Invoice scenario:** A document upload endpoint using blocking JPA may remain simpler in MVC, while a fully reactive outbound-gateway chain might use WebFlux.

**Common interview trap:** An annotation is configuration metadata interpreted by the relevant Spring infrastructure. Merely adding an annotation does not automatically provide thread safety, distributed consistency or an operationally correct integration. Always identify the executing proxy/container/HTTP layer and its scope.

**Follow-up interview question:** What is the impact of calling block() on Reactor Netty event-loop threads?

**How to verify:** Start from the [Chapter 16 Maven project](../../examples/ch16-spring-boot-deep-dive/README.md); add a failing input, a slice/integration test, and inspect the actual request or bean lifecycle before drawing conclusions.

---

## Learn-by-doing exercise

Draw the diagram without looking. Implement the relevant annotation in the Invoice lab, run `mvn -B -ntp -f examples/ch16-spring-boot-deep-dive/pom.xml verify`, and describe both the successful behavior and an error or concurrency boundary. The code lab exercises selected annotations; not every conceptual question is separately executable.

**Reference:** [Official Spring Boot documentation](https://docs.spring.io/spring-boot/reference/) · [Spring Framework core reference](https://docs.spring.io/spring-framework/reference/core/beans/).
