# 01 — Application Startup, Annotations and Lifecycle

[Chapter 16 overview](README.md) · [Runnable Spring Boot 3.5 lab](../../examples/ch16-spring-boot-deep-dive/README.md) · [Earlier Spring fundamentals](../08-spring-core-spring-boot.md)

**Coverage:** Q439–Q444 · **Target:** Java 17+, Spring Boot 3.5/Spring Framework 6.2. Spring Boot 4 and Framework 7 can change package locations or configuration behavior—verify imports against the version you're using.

## Mental model — Application Startup, Annotations and Lifecycle

```mermaid
flowchart TD
 M["main(): SpringApplication.run"] --> Env["Environment / property sources"]
 Env --> Def["Component scan + configuration metadata"]
 Def --> Cond["Auto-configuration conditions"]
 Cond --> Context["Refresh ApplicationContext"]
 Context --> Inst["Instantiate beans + inject dependencies"]
 Inst --> Hooks["BeanPostProcessor, @PostConstruct"]
 Hooks --> Server["Embedded web server ready"]
 Server --> Runner["ApplicationRunner / CommandLineRunner"]
 Runner --> Ready["ApplicationReadyEvent"]
 Ready --> Shutdown["@PreDestroy at context close"]
```

## In-depth interview questions

### Q439. What exactly does @SpringBootApplication include, and where should it be placed?

**Answer and internals:** It combines @SpringBootConfiguration (a specialized @Configuration), @EnableAutoConfiguration and @ComponentScan. By default component scanning begins at the annotated class's package and descendants; repository/entity default package decisions are also affected by auto-configuration packages. Put the entry point in a root package above app components, or explicitly configure scanning when modules are outside it. Do not assume arbitrary sibling packages are scanned.

**Practical Order/Invoice scenario:** In the lab, BootDeepDiveApplication sits above api, application, config and persistence packages.

**Common interview trap:** An annotation is configuration metadata interpreted by the relevant Spring infrastructure. Merely adding an annotation does not automatically provide thread safety, distributed consistency or an operationally correct integration. Always identify the executing proxy/container/HTTP layer and its scope.

**Follow-up interview question:** Why can @ComponentScan over a very broad package create surprising test contexts?

**How to verify:** Start from the [Chapter 16 Maven project](../../examples/ch16-spring-boot-deep-dive/README.md); add a failing input, a slice/integration test, and inspect the actual request or bean lifecycle before drawing conclusions.

---

### Q440. Differentiate @Component, @Service, @Repository and @Controller.

**Answer and internals:** All are component stereotypes eligible for classpath detection. @Service marks application/service responsibilities, @Repository marks persistence boundaries and may participate in exception translation, @Controller supports MVC handler discovery. @RestController composes @Controller with @ResponseBody for return values. The name of an annotation does not automatically make a method transactional, thread-safe or secure.

**Practical Order/Invoice scenario:** InvoiceApplicationService is @Service; InvoiceController is @RestController; repository here is an interface backed by Spring Data.

**Common interview trap:** An annotation is configuration metadata interpreted by the relevant Spring infrastructure. Merely adding an annotation does not automatically provide thread safety, distributed consistency or an operationally correct integration. Always identify the executing proxy/container/HTTP layer and its scope.

**Follow-up interview question:** Would @Component work in place of @Service, and why is the stereotype still useful?

**How to verify:** Start from the [Chapter 16 Maven project](../../examples/ch16-spring-boot-deep-dive/README.md); add a failing input, a slice/integration test, and inspect the actual request or bean lifecycle before drawing conclusions.

---

### Q441. Explain BeanFactory vs ApplicationContext vs SpringApplication.

**Answer and internals:** BeanFactory is the foundational container API for bean definitions and instances. ApplicationContext adds application services such as environment, lifecycle, event publication, resources and post-processing. SpringApplication prepares the environment, creates/configures the context, performs refresh, publishes startup events and drives runners. Avoid claiming that every bean is eagerly created: lazy scope and special lifecycle beans change timing.

**Practical Order/Invoice scenario:** Trace main() to a controller being injectable and an HTTP request being handled.

**Common interview trap:** An annotation is configuration metadata interpreted by the relevant Spring infrastructure. Merely adding an annotation does not automatically provide thread safety, distributed consistency or an operationally correct integration. Always identify the executing proxy/container/HTTP layer and its scope.

**Follow-up interview question:** What changes if initialization throws before the context is fully refreshed?

**How to verify:** Start from the [Chapter 16 Maven project](../../examples/ch16-spring-boot-deep-dive/README.md); add a failing input, a slice/integration test, and inspect the actual request or bean lifecycle before drawing conclusions.

---

### Q442. What are the bean lifecycle phases and @PostConstruct / @PreDestroy limits?

**Answer and internals:** In general, instantiate → dependency injection → aware callbacks → BeanPostProcessor before init → @PostConstruct/InitializingBean/custom init → post-process after init (possibly proxy) → use → destruction callbacks on context close. Prototype instances are not normally destroyed by the container after creation; you own resource cleanup. Avoid doing slow remote I/O in init hooks or assuming hooks run inside business transactions.

**Practical Order/Invoice scenario:** Close an application and describe when DB pools and listeners are shut down.

**Common interview trap:** An annotation is configuration metadata interpreted by the relevant Spring infrastructure. Merely adding an annotation does not automatically provide thread safety, distributed consistency or an operationally correct integration. Always identify the executing proxy/container/HTTP layer and its scope.

**Follow-up interview question:** Why can injecting a proxied bean during early initialization be dangerous?

**How to verify:** Start from the [Chapter 16 Maven project](../../examples/ch16-spring-boot-deep-dive/README.md); add a failing input, a slice/integration test, and inspect the actual request or bean lifecycle before drawing conclusions.

---

### Q443. ApplicationRunner vs CommandLineRunner vs @EventListener(ApplicationReadyEvent)?

**Answer and internals:** Both runners execute after application context refresh as part of SpringApplication startup; ApplicationRunner receives parsed ApplicationArguments while CommandLineRunner sees raw String arguments. ApplicationReadyEvent is emitted toward the end of startup after runners. They are not generic durable background job schedulers, and a failing startup runner can fail startup. Carefully distinguish server binding from readiness and external load balancer visibility.

**Practical Order/Invoice scenario:** Use a runner for a bounded local validation, not for long-running Kafka consumption.

**Common interview trap:** An annotation is configuration metadata interpreted by the relevant Spring infrastructure. Merely adding an annotation does not automatically provide thread safety, distributed consistency or an operationally correct integration. Always identify the executing proxy/container/HTTP layer and its scope.

**Follow-up interview question:** How would you prevent an initialization task from running independently on all 10 replicas?

**How to verify:** Start from the [Chapter 16 Maven project](../../examples/ch16-spring-boot-deep-dive/README.md); add a failing input, a slice/integration test, and inspect the actual request or bean lifecycle before drawing conclusions.

---

### Q444. What happens with bean scopes: singleton, prototype, request, session?

**Answer and internals:** Spring singleton means one bean per container/bean definition, not a JVM-global singleton across multiple contexts or pods. Prototype creates on retrieval but destruction is not automatically managed for those objects. Web scopes require an appropriate web-aware context; injecting narrower scopes into singleton collaborators often uses scoped proxies or ObjectProvider. Shared singleton mutable fields are unsafe for per-request data.

**Practical Order/Invoice scenario:** Do not store current invoiceId or authenticated tenant in a singleton controller field.

**Common interview trap:** An annotation is configuration metadata interpreted by the relevant Spring infrastructure. Merely adding an annotation does not automatically provide thread safety, distributed consistency or an operationally correct integration. Always identify the executing proxy/container/HTTP layer and its scope.

**Follow-up interview question:** What happens if a singleton directly captures a prototype bean only once at startup?

**How to verify:** Start from the [Chapter 16 Maven project](../../examples/ch16-spring-boot-deep-dive/README.md); add a failing input, a slice/integration test, and inspect the actual request or bean lifecycle before drawing conclusions.

---

## Learn-by-doing exercise

Draw the diagram without looking. Implement the relevant annotation in the Invoice lab, run `mvn -B -ntp -f examples/ch16-spring-boot-deep-dive/pom.xml verify`, and describe both the successful behavior and an error or concurrency boundary. The code lab exercises selected annotations; not every conceptual question is separately executable.

**Reference:** [Official Spring Boot documentation](https://docs.spring.io/spring-boot/reference/) · [Spring Framework core reference](https://docs.spring.io/spring-framework/reference/core/beans/).
