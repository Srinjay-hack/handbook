# Chapter 16 — Spring Boot Deep Dive: Annotations, Internals, Security and Production

**48 detailed interview questions · Q439–Q486 · 8 topic modules · 8 Mermaid system/lifecycle diagrams · executable Spring Boot 3.5 / Java 17 project**

[Handbook home](../../README.md) · [All 486 questions](../../QUESTIONS.md) · [Spring Boot Java/Maven lab](../../examples/ch16-spring-boot-deep-dive/README.md) · [Chapter 08 foundations](../08-spring-core-spring-boot.md) · [Chapter 15 design patterns](../15-design-patterns/README.md)

## How to learn Spring Boot beyond memorizing annotations

For each annotation, answer **(1) What infrastructure reads it? (2) When is the feature activated? (3) Where is its scope or proxy boundary? (4) What goes wrong under concurrency or failure? (5) How would you verify it with a test?** The eight modules below provide specific definitions, Spring internals, Order/Invoice examples, diagrams and follow-ups. They build on Chapters 08–10 rather than replace those chapters.

**Version scope:** The executable lab targets **Spring Boot 3.5.0** on Java 17 (also tested on Java 21/25). Spring Boot 4.x / Framework 7 change modules/import paths and remove some deprecated testing annotations; cross-check code against the correct documentation version. `@MockitoBean` is used for test-slice mocking in the lab instead of deprecated `@MockBean`.

## Detailed topic navigation

| Module | Questions | What's inside |
|---|---|---|
| [Application Startup, Annotations and Lifecycle](01-bootstrap-and-lifecycle.md) | Q439–Q444 | What exactly does @SpringBootApplication include; Differentiate @Component; Explain BeanFactory vs ApplicationContext vs SpringApplication. |
| [IoC, Dependency Injection and Bean Resolution](02-dependency-injection-and-beans.md) | Q445–Q450 | Compare constructor; How are @Autowired; What is the difference between @Bean and @Component |
| [Auto-Configuration, Configuration Properties and Profiles](03-auto-configuration-properties.md) | Q451–Q456 | How does Spring Boot auto-configuration actually work; Explain @SpringBootApplication vs @EnableAutoConfiguration vs @Import.; Compare @Value and @ConfigurationProperties and how validation is performed. |
| [Spring MVC, REST, Validation and Exceptions](04-spring-mvc-rest-validation.md) | Q457–Q462 | What is the request flow through DispatcherServlet; @Controller vs @RestController vs @ResponseBody; How do @PathVariable |
| [JPA, Hibernate, Transactions and Locking](05-jpa-transactions.md) | Q463–Q468 | What does @Transactional do internally; What is propagation REQUIRED; Explain isolation |
| [AOP, Async, Scheduling, Caching and Events](06-aop-async-events.md) | Q469–Q474 | How do Spring AOP proxies work: JDK dynamic proxy vs CGLIB; What is @Async and why does it not make blocking code non-blocking; Compare @Scheduled fixedRate |
| [Spring Security, OAuth2 and JWT](07-security-oauth.md) | Q475–Q480 | What is SecurityFilterChain and why is WebSecurityConfigurerAdapter no longer used; How does OAuth2 Resource Server validate JWT access tokens; What is the difference among authentication |
| [Testing, Actuator, Observability and Debugging](08-testing-observability-performance.md) | Q481–Q486 | Compare @SpringBootTest; How do @MockitoBean; Why are Testcontainers and database migration tests important |

## Annotation cheat sheet (interview intent and traps)

| Annotation | Category | Runtime meaning / trap |
|---|---|---|
| `@SpringBootApplication` | Boot | Config + component scan + conditional auto-configuration, package placement matters |
| `@Component`, `@Service`, `@Repository` | IoC | Roles/bean registration; not automatic thread safety or transactions |
| `@Configuration`, `@Bean` | IoC | Explicit bean factory, distinguish proxyBeanMethods semantics |
| `@Autowired`, `@Qualifier`, `@Primary` | DI | Candidate selection, constructor injection and ambiguity |
| `@Scope`, `@Lazy`, `@PostConstruct`, `@PreDestroy` | Lifecycle | Scope timing, resource cleanup, and proxy limitations |
| `@Profile`, `@ConditionalOnProperty` | Config | Startup-time conditional registration, not per-request routing |
| `@ConfigurationProperties`, `@Validated` | Config | Validated, typed externalized settings |
| `@RestController`, `@RequestMapping`, `@GetMapping`, `@PostMapping` | MVC | Request mapping, HTTP status, message conversion |
| `@PathVariable`, `@RequestParam`, `@RequestBody`, `@RequestHeader` | MVC | Different HTTP argument sources; no implied authorization |
| `@Valid`, `@NotBlank`, `@Positive` | Validation | Syntactic constraints; not a substitute for RBAC/tenant checks |
| `@RestControllerAdvice`, `@ExceptionHandler` | Errors | Centralized safe HTTP error mapping, ProblemDetail |
| `@Transactional` | Persistence | Proxy-based local transaction; rollback defaults and self-invocation |
| `@Entity`, `@Id`, `@Version` | JPA | Entity lifecycle, identity, optimistic concurrency checks |
| `@Async`, `@Scheduled` | Execution | Worker scheduling, executor queues, no cluster uniqueness |
| `@Cacheable`, `@CachePut`, `@CacheEvict` | Cache | Proxy-based cache calls, key scope and invalidation |
| `@EventListener`, `@TransactionalEventListener` | Events | In-process callbacks; no durable Kafka delivery guarantee |
| `@PreAuthorize`, `@EnableMethodSecurity` | Security | Proxy-mediated method security; still needs resource ownership |
| `@SpringBootTest`, `@WebMvcTest`, `@DataJpaTest` | Testing | Full Boot vs targeted MVC/persistence slices |
| `@MockitoBean` | Testing | Spring-managed mock override in Framework 6.2 / Boot 3.5 |

## End-to-end Boot request architecture

```mermaid
flowchart LR
 User[HTTP client] --> Security[Servlet filters + security]
 Security --> Servlet[DispatcherServlet]
 Servlet --> Controller[InvoiceController + @Valid]
 Controller --> Proxy["@Transactional proxy"]
 Proxy --> Service[InvoiceApplicationService]
 Service --> Repo[JpaRepository / EntityManager]
 Repo --> DB[(H2 in lab; PostgreSQL in production)]
 Service --> DTO[Response DTO]
 Controller --> Advice[ControllerAdvice on failures]
 Service -. durable outbox required .-> Broker[Kafka / ActiveMQ]
```

**Important:** The code lab does **not** configure Spring Security, Kafka/Artemis or an external government API. Those appear only as interview design boundaries and require a separate integration environment. The lab uses H2 and a local transaction manager, and its demonstration of duplicate rejection is not a complete idempotency protocol.

## Hands-on study procedure

1. Read the question and draw the associated diagram before seeing the answer.
2. Identify the proxy/container component responsible for the behavior, including bean scope and thread boundary.
3. Modify the [lab](../../examples/ch16-spring-boot-deep-dive/README.md), write a failing test for the edge case, then rerun `mvn -B -ntp -f examples/ch16-spring-boot-deep-dive/pom.xml verify`.
4. Explain a **real Order/Invoice production failure**: row lock wait, duplicate event, HTTP timeout or missing tenant check.
5. Revisit version-specific changes when moving from Spring Boot 3.5 to 4.x—do not copy imports from a different generation without checking.

## Official references

- [Spring Boot reference (current)](https://docs.spring.io/spring-boot/reference/)
- [Spring Boot 3.5 reference](https://docs.spring.io/spring-boot/3.5/reference/)
- [Spring Framework core beans](https://docs.spring.io/spring-framework/reference/core/beans/)
- [Spring transactions](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/)
- [Spring Security servlet architecture](https://docs.spring.io/spring-security/reference/servlet/architecture.html)
- [Spring Boot testing](https://docs.spring.io/spring-boot/reference/testing/spring-boot-applications.html)
- [Spring Boot 4.0 migration guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide)

## Complete question list

### [Application Startup, Annotations and Lifecycle](01-bootstrap-and-lifecycle.md)

- **Q439.** [What exactly does @SpringBootApplication include, and where should it be placed?](01-bootstrap-and-lifecycle.md)
- **Q440.** [Differentiate @Component, @Service, @Repository and @Controller.](01-bootstrap-and-lifecycle.md)
- **Q441.** [Explain BeanFactory vs ApplicationContext vs SpringApplication.](01-bootstrap-and-lifecycle.md)
- **Q442.** [What are the bean lifecycle phases and @PostConstruct / @PreDestroy limits?](01-bootstrap-and-lifecycle.md)
- **Q443.** [ApplicationRunner vs CommandLineRunner vs @EventListener(ApplicationReadyEvent)?](01-bootstrap-and-lifecycle.md)
- **Q444.** [What happens with bean scopes: singleton, prototype, request, session?](01-bootstrap-and-lifecycle.md)

### [IoC, Dependency Injection and Bean Resolution](02-dependency-injection-and-beans.md)

- **Q445.** [Compare constructor, field and setter injection. Which is best?](02-dependency-injection-and-beans.md)
- **Q446.** [How are @Autowired, @Qualifier, @Primary and @Bean resolved with multiple implementations?](02-dependency-injection-and-beans.md)
- **Q447.** [What is the difference between @Bean and @Component?](02-dependency-injection-and-beans.md)
- **Q448.** [What causes circular dependencies and how do you resolve them?](02-dependency-injection-and-beans.md)
- **Q449.** [What is @Lazy and what is the difference from lazy repository/database loading?](02-dependency-injection-and-beans.md)
- **Q450.** [How do BeanPostProcessor, BeanFactoryPostProcessor and Aware callbacks differ?](02-dependency-injection-and-beans.md)

### [Auto-Configuration, Configuration Properties and Profiles](03-auto-configuration-properties.md)

- **Q451.** [How does Spring Boot auto-configuration actually work?](03-auto-configuration-properties.md)
- **Q452.** [Explain @SpringBootApplication vs @EnableAutoConfiguration vs @Import.](03-auto-configuration-properties.md)
- **Q453.** [Compare @Value and @ConfigurationProperties and how validation is performed.](03-auto-configuration-properties.md)
- **Q454.** [How do properties and profiles override one another?](03-auto-configuration-properties.md)
- **Q455.** [What do @Profile and @ConditionalOnProperty really mean?](03-auto-configuration-properties.md)
- **Q456.** [How should you troubleshoot a failing Boot startup or conflicting auto-configuration?](03-auto-configuration-properties.md)

### [Spring MVC, REST, Validation and Exceptions](04-spring-mvc-rest-validation.md)

- **Q457.** [What is the request flow through DispatcherServlet?](04-spring-mvc-rest-validation.md)
- **Q458.** [@Controller vs @RestController vs @ResponseBody, @RequestMapping and method mappings?](04-spring-mvc-rest-validation.md)
- **Q459.** [How do @PathVariable, @RequestParam, @RequestHeader and @RequestBody differ?](04-spring-mvc-rest-validation.md)
- **Q460.** [How do @Valid, @Validated and Bean Validation work in Spring MVC?](04-spring-mvc-rest-validation.md)
- **Q461.** [How should @RestControllerAdvice, @ExceptionHandler and ProblemDetail be used?](04-spring-mvc-rest-validation.md)
- **Q462.** [When should you use WebFlux vs Spring MVC, and what is backpressure?](04-spring-mvc-rest-validation.md)

### [JPA, Hibernate, Transactions and Locking](05-jpa-transactions.md)

- **Q463.** [What does @Transactional do internally, and why do self-invocation and exceptions matter?](05-jpa-transactions.md)
- **Q464.** [What is propagation REQUIRED, REQUIRES_NEW, NESTED and what can go wrong?](05-jpa-transactions.md)
- **Q465.** [Explain isolation, optimistic locking @Version and lost updates.](05-jpa-transactions.md)
- **Q466.** [When do Hibernate flush, commit and lazy-loading occur?](05-jpa-transactions.md)
- **Q467.** [What is @Repository, Spring Data JpaRepository and exception translation?](05-jpa-transactions.md)
- **Q468.** [How do you implement idempotent invoice intake with SQL and Kafka?](05-jpa-transactions.md)

### [AOP, Async, Scheduling, Caching and Events](06-aop-async-events.md)

- **Q469.** [How do Spring AOP proxies work: JDK dynamic proxy vs CGLIB?](06-aop-async-events.md)
- **Q470.** [What is @Async and why does it not make blocking code non-blocking?](06-aop-async-events.md)
- **Q471.** [Compare @Scheduled fixedRate, fixedDelay and cron, including clustered deployments.](06-aop-async-events.md)
- **Q472.** [How does @Cacheable differ from @CachePut and @CacheEvict?](06-aop-async-events.md)
- **Q473.** [What is @EventListener vs @TransactionalEventListener and what are its pitfalls?](06-aop-async-events.md)
- **Q474.** [How do @Retryable, circuit breakers and timeouts differ?](06-aop-async-events.md)

### [Spring Security, OAuth2 and JWT](07-security-oauth.md)

- **Q475.** [What is SecurityFilterChain and why is WebSecurityConfigurerAdapter no longer used?](07-security-oauth.md)
- **Q476.** [How does OAuth2 Resource Server validate JWT access tokens?](07-security-oauth.md)
- **Q477.** [What is the difference among authentication, authorization, 401 and 403?](07-security-oauth.md)
- **Q478.** [How do @PreAuthorize, @EnableMethodSecurity and proxy bypass interact?](07-security-oauth.md)
- **Q479.** [CSRF vs CORS: are either equivalent to authentication?](07-security-oauth.md)
- **Q480.** [What are password encoding, secrets management and mTLS service-to-service security?](07-security-oauth.md)

### [Testing, Actuator, Observability and Debugging](08-testing-observability-performance.md)

- **Q481.** [Compare @SpringBootTest, @WebMvcTest, @DataJpaTest and plain Mockito tests.](08-testing-observability-performance.md)
- **Q482.** [How do @MockitoBean, @MockBean, @Mock, @InjectMocks and @MockMvc relate?](08-testing-observability-performance.md)
- **Q483.** [Why are Testcontainers and database migration tests important?](08-testing-observability-performance.md)
- **Q484.** [Which Actuator endpoints and Micrometer metrics matter for Spring Boot health?](08-testing-observability-performance.md)
- **Q485.** [How do you debug high CPU, thread contention, memory pressure and slow HTTP in production?](08-testing-observability-performance.md)
- **Q486.** [What belongs in a production-ready Spring Boot deployment checklist?](08-testing-observability-performance.md)

