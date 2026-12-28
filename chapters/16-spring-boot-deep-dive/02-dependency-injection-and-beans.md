# 02 — IoC, Dependency Injection and Bean Resolution

[Chapter 16 overview](README.md) · [Runnable Spring Boot 3.5 lab](../../examples/ch16-spring-boot-deep-dive/README.md) · [Earlier Spring fundamentals](../08-spring-core-spring-boot.md)

**Coverage:** Q445–Q450 · **Target:** Java 17+, Spring Boot 3.5/Spring Framework 6.2. Spring Boot 4 and Framework 7 can change package locations or configuration behavior—verify imports against the version you're using.

## Mental model — IoC, Dependency Injection and Bean Resolution

```mermaid
flowchart LR
 Register["BeanDefinition: @Component or @Bean"] --> Candidates["Resolve candidates by type"]
 Candidates --> Filter["@Qualifier, @Primary, name fallback"]
 Filter --> Create["Resolve constructor dependencies"]
 Create --> Apply["BeanPostProcessor and proxies"]
 Apply --> Inject["Inject InvoiceController → Service → Repository"]
 Candidates --> Conflict["NoUniqueBeanDefinitionException if ambiguous"]
```

## In-depth interview questions

### Q445. Compare constructor, field and setter injection. Which is best?

**Answer and internals:** Constructor injection makes mandatory dependencies explicit, allows final fields, enables plain-Java tests and fails fast when a dependency cannot be provided. A single constructor does not require @Autowired in modern Spring. Setter injection can express genuinely optional or replaceable properties, while field injection hides dependencies and makes instances harder to construct outside Spring. Constructor injection alone does not stop circular constructor dependencies.

**Practical Order/Invoice scenario:** InvoiceController declares a final InvoiceApplicationService and a single constructor.

**Common interview trap:** An annotation is configuration metadata interpreted by the relevant Spring infrastructure. Merely adding an annotation does not automatically provide thread safety, distributed consistency or an operationally correct integration. Always identify the executing proxy/container/HTTP layer and its scope.

**Follow-up interview question:** How would you test a service using fakes without loading Spring?

**How to verify:** Start from the [Chapter 16 Maven project](../../examples/ch16-spring-boot-deep-dive/README.md); add a failing input, a slice/integration test, and inspect the actual request or bean lifecycle before drawing conclusions.

---

### Q446. How are @Autowired, @Qualifier, @Primary and @Bean resolved with multiple implementations?

**Answer and internals:** Dependency injection initially considers type-compatible candidates. @Qualifier narrows eligible candidates, @Primary prefers one candidate for a single-valued injection point, and names can participate in resolution according to Spring's documented rules. Constructor parameter names should not be a replacement for meaningful qualifiers. List<T> or Map<String,T> can receive multiple beans for strategy registries.

**Practical Order/Invoice scenario:** Two GovernmentGateway adapters require explicit country selection or a qualified registry.

**Common interview trap:** An annotation is configuration metadata interpreted by the relevant Spring infrastructure. Merely adding an annotation does not automatically provide thread safety, distributed consistency or an operationally correct integration. Always identify the executing proxy/container/HTTP layer and its scope.

**Follow-up interview question:** What exception would you see if two unqualified candidates remain?

**How to verify:** Start from the [Chapter 16 Maven project](../../examples/ch16-spring-boot-deep-dive/README.md); add a failing input, a slice/integration test, and inspect the actual request or bean lifecycle before drawing conclusions.

---

### Q447. What is the difference between @Bean and @Component?

**Answer and internals:** @Component describes a class detected by component scanning; @Bean describes an object returned from a factory method in a configuration class, which is useful for third-party libraries and explicit setup. Full @Configuration classes intercept certain inter-@Bean method calls by proxying; proxyBeanMethods=false uses lighter semantics and should not rely on direct calls yielding container-managed singletons. Avoid assuming any ordinary new statement creates a bean.

**Practical Order/Invoice scenario:** Use @Bean to configure a third-party HTTP client, but @Service to register your invoice use case.

**Common interview trap:** An annotation is configuration metadata interpreted by the relevant Spring infrastructure. Merely adding an annotation does not automatically provide thread safety, distributed consistency or an operationally correct integration. Always identify the executing proxy/container/HTTP layer and its scope.

**Follow-up interview question:** Why does @Bean inside a plain @Component behave differently on direct method invocation?

**How to verify:** Start from the [Chapter 16 Maven project](../../examples/ch16-spring-boot-deep-dive/README.md); add a failing input, a slice/integration test, and inspect the actual request or bean lifecycle before drawing conclusions.

---

### Q448. What causes circular dependencies and how do you resolve them?

**Answer and internals:** A↔B constructor injection cycle cannot be satisfied by construction order and generally causes startup failure. Field/setter cycles may be resolvable in some contexts, but modern Boot defaults discourage circular references. Prefer extracting a shared abstraction, moving orchestration upward or using domain events. @Lazy can defer creation in selected designs, but may hide an architectural smell.

**Practical Order/Invoice scenario:** InvoiceService should not call GovernmentCallbackService which in turn constructor-injects InvoiceService without a refactor.

**Common interview trap:** An annotation is configuration metadata interpreted by the relevant Spring infrastructure. Merely adding an annotation does not automatically provide thread safety, distributed consistency or an operationally correct integration. Always identify the executing proxy/container/HTTP layer and its scope.

**Follow-up interview question:** When is ObjectProvider a legitimate alternative to directly injecting a bean?

**How to verify:** Start from the [Chapter 16 Maven project](../../examples/ch16-spring-boot-deep-dive/README.md); add a failing input, a slice/integration test, and inspect the actual request or bean lifecycle before drawing conclusions.

---

### Q449. What is @Lazy and what is the difference from lazy repository/database loading?

**Answer and internals:** @Lazy on a bean definition can defer creating a bean until requested; @Lazy at an injection point can inject a resolution proxy. This is a Spring bean lifecycle concept distinct from Hibernate lazy entity associations, which affect when SQL is executed. Lazy initialization can shift failures to runtime and change startup behavior, so decide deliberately.

**Practical Order/Invoice scenario:** A payment gateway client can be lazy while entity associations use JPA fetch configuration separately.

**Common interview trap:** An annotation is configuration metadata interpreted by the relevant Spring infrastructure. Merely adding an annotation does not automatically provide thread safety, distributed consistency or an operationally correct integration. Always identify the executing proxy/container/HTTP layer and its scope.

**Follow-up interview question:** What happens when a lazy bean is first requested by concurrent threads?

**How to verify:** Start from the [Chapter 16 Maven project](../../examples/ch16-spring-boot-deep-dive/README.md); add a failing input, a slice/integration test, and inspect the actual request or bean lifecycle before drawing conclusions.

---

### Q450. How do BeanPostProcessor, BeanFactoryPostProcessor and Aware callbacks differ?

**Answer and internals:** BeanFactoryPostProcessor can change bean-definition metadata before ordinary bean instantiation; BeanPostProcessor can inspect or wrap actual bean instances before/after initialization and powers many infrastructure features; Aware interfaces supply context services such as bean name or environment. Avoid using these for routine business logic. Infrastructure beans can initialize early and require particular care around their own dependencies.

**Practical Order/Invoice scenario:** Spring AOP post-processors may replace a target with a proxy used by @Transactional consumers.

**Common interview trap:** An annotation is configuration metadata interpreted by the relevant Spring infrastructure. Merely adding an annotation does not automatically provide thread safety, distributed consistency or an operationally correct integration. Always identify the executing proxy/container/HTTP layer and its scope.

**Follow-up interview question:** Why might calling an @Transactional method in @PostConstruct not go through its final proxy?

**How to verify:** Start from the [Chapter 16 Maven project](../../examples/ch16-spring-boot-deep-dive/README.md); add a failing input, a slice/integration test, and inspect the actual request or bean lifecycle before drawing conclusions.

---

## Learn-by-doing exercise

Draw the diagram without looking. Implement the relevant annotation in the Invoice lab, run `mvn -B -ntp -f examples/ch16-spring-boot-deep-dive/pom.xml verify`, and describe both the successful behavior and an error or concurrency boundary. The code lab exercises selected annotations; not every conceptual question is separately executable.

**Reference:** [Official Spring Boot documentation](https://docs.spring.io/spring-boot/reference/) · [Spring Framework core reference](https://docs.spring.io/spring-framework/reference/core/beans/).
