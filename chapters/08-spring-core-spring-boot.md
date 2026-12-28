# Chapter 08 — Spring Core & Spring Boot (SDE II)

**Q159–Q187 · 29 in-depth answers · Spring Framework 6 / Spring Boot 3.5 baseline · Java 17+**

> **Run the companion application:** [examples/ch08-spring-boot](../examples/ch08-spring-boot/README.md). The 29 question snippets are **focused illustrations** and may require surrounding class declarations/imports, separate beans or dependencies; they are not 29 independent runnable files. The companion is a cohesive runnable Maven project with a validation-enabled REST API, bean lifecycle, constructor injection, config properties, secure-by-default actuator exposure, centralized error handling, and tests. The project and snippets have not yet been executed by CI in this repository. Dependency versions are pinned to Spring Boot 3.5.0 for reproducibility rather than claiming they are the newest available.

[Main handbook](../README.md) · [Question index](../QUESTIONS.md) · [Chapter 07](07-modern-java-9-to-25.md)

## What you should master
- Walk through ApplicationContext refresh, BeanFactory dependency resolution, bean post-processing, lifecycle, scopes and lazy boundaries.
- Explain why JDK/class proxies can intercept only eligible calls and why proxy self-invocation bypasses advice such as @Transactional.
- Trace a request through servlet filters, DispatcherServlet, handler mapping, Jackson, validation, service and exception advice.
- Diagnose auto-configuration, conditional bean registration, property precedence and configuration binding.
- Test MVC, persistence and HTTP integrations with the right slice and real dependencies where necessary.
- Choose MVC or reactive WebFlux based on blocking characteristics, required concurrency and backpressure.
- Investigate tail latency by separating JVM contention, JDBC pool wait, database row locks and outbound HTTP.

## Index
- Q159. What happens from SpringApplication.run to application readiness?
- Q160. How do BeanFactory and ApplicationContext differ?
- Q161. How are bean definitions discovered and instantiated?
- Q162. Explain bean lifecycle callbacks and BeanPostProcessor.
- Q163. How do constructor, setter and field injection differ?
- Q164. How do @Primary and @Qualifier resolve ambiguity?
- Q165. How do singleton and prototype scopes interact?
- Q166. How do request-scoped beans work inside singleton services?
- Q167. How do circular dependencies arise and how would you remove them?
- Q168. What distinguishes @Component, @Service and @Repository?
- Q169. What does @Configuration proxying change for @Bean method calls?
- Q170. How do JDK proxies and subclass proxies differ?
- Q171. Why can self-invocation bypass Spring AOP?
- Q172. What does @SpringBootApplication combine?
- Q173. How do auto-configuration imports and conditional annotations work?
- Q174. How do you debug why an auto-configured bean was not created?
- Q175. How do profiles and property-source precedence work?
- Q176. Compare @Value and @ConfigurationProperties.
- Q177. Trace an HTTP request through DispatcherServlet to a controller.
- Q178. Compare servlet filters, interceptors and controller advice.
- Q179. How do @Valid and @Validated differ?
- Q180. How do you return consistent API errors without exposing internals?
- Q181. How does Jackson map JSON to immutable DTOs?
- Q182. How do you secure Actuator endpoints and implement readiness checks?
- Q183. What is the difference between @WebMvcTest, @DataJpaTest and @SpringBootTest?
- Q184. When should you use Testcontainers rather than mocks?
- Q185. How do Spring MVC and WebFlux differ, and why is blocking on an event loop harmful?
- Q186. What is reactive backpressure?
- Q187. How would you diagnose a suddenly slow Spring Boot endpoint?

## Q159. What happens from SpringApplication.run to application readiness?

### What?
SpringApplication.run constructs/configures an Environment, creates the appropriate ApplicationContext, applies initializers, loads bean definitions, refreshes the context, starts the embedded server and executes runners. ApplicationReadyEvent is emitted after startup runners; readiness availability transitions to ACCEPTING_TRAFFIC near that phase.

### Why does Spring provide it?
A TCP port listening is not proof that migrations, caches and external dependencies are ready; readiness separates traffic admission from mere process liveness.

### How Spring works internally
SpringApplication publishes staged application events. AbstractApplicationContext.refresh drives bean-factory post-processing, bean creation and lifecycle initialization; Boot's servlet server factory starts embedded Tomcat during context refresh. ApplicationRunner/CommandLineRunner execute before ready notification.

### Java / Spring Boot example
This is an illustrative focused snippet for the indicated Spring context. Import the relevant Spring annotations and types and use the dependency set described in the runnable companion project. Most snippets are *not* separate standalone Java files; see the complete working application for a runnable starting point.

```java
@Component
class ReadyLog {
  @EventListener(ApplicationReadyEvent.class)
  void ready() { System.out.println("Invoice service is ready"); }
}
```

### Performance and design trade-offs
Fail-fast configuration validation can prevent serving invalid state, while excessively slow startup tasks extend deployment time. Readiness probes should reflect ability to serve.

### Real production scenario
An invoice service must not accept submissions before required config and connection pools are initialized.

### SDE II interview traps
Do not equate @PostConstruct, ContextRefreshedEvent, ApplicationStartedEvent and ApplicationReadyEvent.

### Follow-up question
If a CommandLineRunner fails, is the app ready? How would you prove when Kubernetes should route traffic?

### Interview-ready answer
SpringApplication.run constructs/configures an Environment, creates the appropriate ApplicationContext, applies initializers, loads bean definitions, refreshes the context, starts the embedded server and executes runners. ApplicationReadyEvent is emitted after startup runners; readiness availability transitions to ACCEPTING_TRAFFIC near that phase. A TCP port listening is not proof that migrations, caches and external dependencies are ready; readiness separates traffic admission from mere process liveness.


---

## Q160. How do BeanFactory and ApplicationContext differ?

### What?
BeanFactory is the fundamental bean registration, lookup and wiring abstraction. ApplicationContext extends it with lifecycle management, events, resources, environment/i18n and integration facilities.

### Why does Spring provide it?
Knowing the boundary clarifies why the framework can wire objects without Boot, and why most applications use a context rather than manually allocating beans.

### How Spring works internally
DefaultListableBeanFactory stores BeanDefinitions and singleton caches. An ApplicationContext delegates bean creation to its factory, triggers BeanFactoryPostProcessor and BeanPostProcessor hooks during refresh and publishes application events.

### Java / Spring Boot example
This is an illustrative focused snippet for the indicated Spring context. Import the relevant Spring annotations and types and use the dependency set described in the runnable companion project. Most snippets are *not* separate standalone Java files; see the complete working application for a runnable starting point.

```java
try (var ctx = new AnnotationConfigApplicationContext()) {
  ctx.registerBean("invoiceLabel", String.class, () -> "invoice");
  ctx.refresh();
  System.out.println(ctx.getBean("invoiceLabel")); // invoice
}
```

### Performance and design trade-offs
Direct BeanFactory usage can be lightweight but requires manual setup of post-processors; ApplicationContext has more lifecycle machinery and is the normal app choice.

### Real production scenario
Tests may instantiate AnnotationConfigApplicationContext without launching a web server to validate wiring.

### SDE II interview traps
BeanFactory is not necessarily eager; actual eager singleton pre-instantiation is normally done during context refresh.

### Follow-up question
What changes when a bean definition is registered after context refresh?

### Interview-ready answer
BeanFactory is the fundamental bean registration, lookup and wiring abstraction. ApplicationContext extends it with lifecycle management, events, resources, environment/i18n and integration facilities. Knowing the boundary clarifies why the framework can wire objects without Boot, and why most applications use a context rather than manually allocating beans.


---

## Q161. How are bean definitions discovered and instantiated?

### What?
Component scan discovers candidate classes annotated with @Component or derived stereotypes; @Bean methods and auto-configuration register additional BeanDefinitions. Spring instantiates registered definitions, not every class on the classpath.

### Why does Spring provide it?
SDE II engineers need to explain missing beans, duplicate beans and package scanning surprises during deployments.

### How Spring works internally
ConfigurationClassPostProcessor parses @Configuration and scans. BeanDefinitions carry type, scope, factory method and qualifiers; DefaultListableBeanFactory resolves dependencies, constructs beans, processes properties and applies post-processors. FactoryBean is distinct from an ordinary object.

### Java / Spring Boot example
This is an illustrative focused snippet for the indicated Spring context. Import the relevant Spring annotations and types and use the dependency set described in the runnable companion project. Most snippets are *not* separate standalone Java files; see the complete working application for a runnable starting point.

```java
@Configuration
class InvoiceBeans {
  @Bean Clock invoiceClock() { return Clock.systemUTC(); }
}
@Service
class InvoiceService {
  InvoiceService(Clock clock) { this.clock = clock; }
  private final Clock clock;
}
```

### Performance and design trade-offs
Broad scanning can slow startup and accidentally load unwanted beans; narrow package boundaries and avoid hidden component dependencies.

### Real production scenario
A controller in com.example.api is missing because the application scans only com.example.invoice.

### SDE II interview traps
Component scan and auto-configuration are related but different mechanisms; bean conditions are evaluated against context state.

### Follow-up question
What creates a bean when a class has no @Component annotation?

### Interview-ready answer
Component scan discovers candidate classes annotated with @Component or derived stereotypes; @Bean methods and auto-configuration register additional BeanDefinitions. Spring instantiates registered definitions, not every class on the classpath. SDE II engineers need to explain missing beans, duplicate beans and package scanning surprises during deployments.


---

## Q162. Explain bean lifecycle callbacks and BeanPostProcessor.

### What?
A typical bean is constructed, populated, given aware callbacks, processed before initialization, initialized with @PostConstruct/InitializingBean/custom init, processed after initialization, then possibly proxied. Destruction callbacks run on managed shutdown for applicable scopes.

### Why does Spring provide it?
It explains why dependency fields may be unavailable in constructors or why a returned bean can be a proxy instead of the original target.

### How Spring works internally
BeanPostProcessor runs per bean instance. BeanFactoryPostProcessor transforms *definitions* before creation. @PostConstruct is commonly invoked by CommonAnnotationBeanPostProcessor; proxy creators operate through post-processing, often after initialization. @PreDestroy is handled during destruction; prototypes are not automatically destroyed by the container.

### Java / Spring Boot example
This is an illustrative focused snippet for the indicated Spring context. Import the relevant Spring annotations and types and use the dependency set described in the runnable companion project. Most snippets are *not* separate standalone Java files; see the complete working application for a runnable starting point.

```java
@Component
class Lifecycle {
  @PostConstruct void init() { System.out.println("created"); }
  @PreDestroy void close() { System.out.println("closed"); }
}
```

### Performance and design trade-offs
Expensive initialization increases startup; external I/O in @PostConstruct can delay deployment and complicate retries. Startup hooks and lifecycle phases may be more appropriate.

### Real production scenario
OpenText configuration readers can validate required settings on initialization but must avoid calling a database before migrations.

### SDE II interview traps
BeanPostProcessor and BeanFactoryPostProcessor are not interchangeable. Do not use @PostConstruct for work that requires ApplicationReadyEvent.

### Follow-up question
Where in lifecycle is an AOP proxy created, and why might the proxy type differ from implementation class?

### Interview-ready answer
A typical bean is constructed, populated, given aware callbacks, processed before initialization, initialized with @PostConstruct/InitializingBean/custom init, processed after initialization, then possibly proxied. Destruction callbacks run on managed shutdown for applicable scopes. It explains why dependency fields may be unavailable in constructors or why a returned bean can be a proxy instead of the original target.


---

## Q163. How do constructor, setter and field injection differ?

### What?
Constructor injection declares mandatory collaborators in the constructor and allows final fields. Setter injection supports optional or reconfigurable dependencies. Field injection writes members reflectively and hides requirements from ordinary construction.

### Why does Spring provide it?
Explicit dependencies improve unit tests, immutability and early failure detection. Circular design problems are easier to spot.

### How Spring works internally
Spring resolves constructor parameters by type, qualifier and candidate metadata; with a single constructor, @Autowired is usually unnecessary. Setter/field injection happen after instance construction, so such fields cannot be relied on in the constructor.

### Java / Spring Boot example
This is an illustrative focused snippet for the indicated Spring context. Import the relevant Spring annotations and types and use the dependency set described in the runnable companion project. Most snippets are *not* separate standalone Java files; see the complete working application for a runnable starting point.

```java
@Service
class SubmitService {
  private final Gateway gateway;
  SubmitService(Gateway gateway) { this.gateway = gateway; }
  String submit(String id) { return gateway.send(id); }
}
```

### Performance and design trade-offs
Constructor injection encourages many small, focused services. Very long constructors indicate excessive responsibility, not a reason to switch to field injection.

### Real production scenario
InvoiceSubmissionService should require an InvoiceRepository and GovernmentClient via its constructor, allowing mock replacements in tests.

### SDE II interview traps
@Autowired on fields is supported, not forbidden; the trade-off is hidden dependencies and harder pure unit tests.

### Follow-up question
How would you migrate a field-injected service safely without changing behavior?

### Interview-ready answer
Constructor injection declares mandatory collaborators in the constructor and allows final fields. Setter injection supports optional or reconfigurable dependencies. Field injection writes members reflectively and hides requirements from ordinary construction. Explicit dependencies improve unit tests, immutability and early failure detection. Circular design problems are easier to spot.


---

## Q164. How do @Primary and @Qualifier resolve ambiguity?

### What?
@Primary establishes a preferred bean among otherwise valid candidates; @Qualifier restricts which beans are eligible at an injection point. Exact matching may involve names and qualifier metadata.

### Why does Spring provide it?
Two payment gateways implementing one interface need deterministic routing and test-friendly wiring.

### How Spring works internally
Dependency resolution first finds type-compatible beans, then uses qualifiers, priority/primary markers, names and other rules. A qualifier identifies intended candidates; @Primary is not a universal override of an explicit qualifier.

### Java / Spring Boot example
This is an illustrative focused snippet for the indicated Spring context. Import the relevant Spring annotations and types and use the dependency set described in the runnable companion project. Most snippets are *not* separate standalone Java files; see the complete working application for a runnable starting point.

```java
interface Gateway { String send(String id); }
@Component("sovosGateway") class SovosGateway implements Gateway {
  public String send(String id) { return "sent:"+id; }
}
@Component("mockGateway") class MockGateway implements Gateway {
  public String send(String id) { return "mock:"+id; }
}
@Service class Sender {
  Sender(@Qualifier("sovosGateway") Gateway gateway) { this.gateway=gateway; }
  private final Gateway gateway;
}
```

### Performance and design trade-offs
Qualifiers add explicit dependency knowledge; @Primary is convenient for app-wide defaults but may surprise tests or modules when reused.

### Real production scenario
Select @Qualifier("sovosGateway") for regulatory submissions while a mock or fallback gateway exists.

### SDE II interview traps
Two @Primary beans of same type can still be ambiguous; bean names alone should not be treated as stable design contracts.

### Follow-up question
What happens if two implementations are annotated @Primary or a qualifier is misspelled?

### Interview-ready answer
@Primary establishes a preferred bean among otherwise valid candidates; @Qualifier restricts which beans are eligible at an injection point. Exact matching may involve names and qualifier metadata. Two payment gateways implementing one interface need deterministic routing and test-friendly wiring.


---

## Q165. How do singleton and prototype scopes interact?

### What?
Spring singleton scope means one bean instance per bean definition per container, not necessarily one object in the JVM. Prototype scope creates a new instance on each container request; injecting prototype directly into a singleton resolves it only once during singleton construction.

### Why does Spring provide it?
A mutable per-request object mistakenly injected into a singleton will be reused across every request.

### How Spring works internally
Use ObjectProvider<T>, scoped proxies or lookup methods when a singleton must request fresh prototypes later. The container generally does not track prototype destruction after handoff, so consumers handle cleanup.

### Java / Spring Boot example
This is an illustrative focused snippet for the indicated Spring context. Import the relevant Spring annotations and types and use the dependency set described in the runnable companion project. Most snippets are *not* separate standalone Java files; see the complete working application for a runnable starting point.

```java
@Component @Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
class Draft { final UUID id=UUID.randomUUID(); }
@Service class DraftFactory {
  private final ObjectProvider<Draft> provider;
  DraftFactory(ObjectProvider<Draft> provider){this.provider=provider;}
  Draft fresh(){return provider.getObject();}
}
```

### Performance and design trade-offs
Prototype instances allocate more but can isolate mutable state; most services should remain stateless singletons.

### Real production scenario
A per-invoice MutableInvoiceDraft should be created per submission, not stored as a field on a singleton service.

### SDE II interview traps
A prototype bean is not magically rebuilt on each method call of a singleton that holds it.

### Follow-up question
How do ObjectProvider.getObject and request scope differ?

### Interview-ready answer
Spring singleton scope means one bean instance per bean definition per container, not necessarily one object in the JVM. Prototype scope creates a new instance on each container request; injecting prototype directly into a singleton resolves it only once during singleton construction. A mutable per-request object mistakenly injected into a singleton will be reused across every request.


---

## Q166. How do request-scoped beans work inside singleton services?

### What?
Request-scoped beans live for an HTTP request while a singleton service may live for the application lifetime. A scoped proxy or ObjectProvider resolves the current request instance at access time.

### Why does Spring provide it?
A singleton cannot safely hold one actual request-scoped instance shared across requests.

### How Spring works internally
@RequestScope(proxyMode=ScopedProxyMode.TARGET_CLASS) registers a proxy injected into singletons. The proxy looks up the actual target using the current thread/request context; outside a bound request, access fails. Context propagation across executors requires explicit planning.

### Java / Spring Boot example
This is an illustrative focused snippet for the indicated Spring context. Import the relevant Spring annotations and types and use the dependency set described in the runnable companion project. Most snippets are *not* separate standalone Java files; see the complete working application for a runnable starting point.

```java
@Component @RequestScope
class RequestId { final String value=UUID.randomUUID().toString(); }
@Service class RequestLogger {
  private final ObjectProvider<RequestId> ids;
  RequestLogger(ObjectProvider<RequestId> ids){this.ids=ids;}
  String current(){return ids.getObject().value;}
}
```

### Performance and design trade-offs
Request scope adds lookup/proxy overhead and binds service logic to HTTP lifecycle; prefer passing immutable tenant/request data explicitly to domain services.

### Real production scenario
A correlation-ID bean is request-scoped for controller logging while the business service is singleton.

### SDE II interview traps
RequestContextHolder is not automatically propagated to arbitrary @Async threads or Kafka consumers.

### Follow-up question
Why do request-scoped beans often need proxies in singleton collaborators?

### Interview-ready answer
Request-scoped beans live for an HTTP request while a singleton service may live for the application lifetime. A scoped proxy or ObjectProvider resolves the current request instance at access time. A singleton cannot safely hold one actual request-scoped instance shared across requests.


---

## Q167. How do circular dependencies arise and how would you remove them?

### What?
A circular dependency occurs when bean A needs B to be constructed and B needs A. Constructor-based cycles cannot be resolved through ordinary construction and are generally rejected.

### Why does Spring provide it?
Cycles represent tangled responsibilities; replacing one constructor with a lazy proxy masks the structure rather than fixing it.

### How Spring works internally
Spring historically exposed some early singleton references for setter/field cycles, but current Boot defaults disallow circular references. Split responsibilities or publish events and move common functionality into a third collaborator. @Lazy can defer one edge if redesign is impossible.

### Java / Spring Boot example
This is an illustrative focused snippet for the indicated Spring context. Import the relevant Spring annotations and types and use the dependency set described in the runnable companion project. Most snippets are *not* separate standalone Java files; see the complete working application for a runnable starting point.

```java
// Preferred acyclic design:
@Service class AuditPublisher { void publish(String id) { } }
@Service class InvoiceWriter {
  private final AuditPublisher audit;
  InvoiceWriter(AuditPublisher audit){this.audit=audit;}
  void save(String id){audit.publish(id);}
}
```

### Performance and design trade-offs
Removing cycles improves testability and startup predictability; @Lazy introduces proxy lookup complexity and can move errors to runtime.

### Real production scenario
InvoiceService uses AuditService while AuditService calls InvoiceService; introduce AuditPublisher and a separate consumer.

### SDE II interview traps
Do not recommend spring.main.allow-circular-references=true as a normal production fix.

### Follow-up question
How do you identify the smallest dependency cycle in an application context failure?

### Interview-ready answer
A circular dependency occurs when bean A needs B to be constructed and B needs A. Constructor-based cycles cannot be resolved through ordinary construction and are generally rejected. Cycles represent tangled responsibilities; replacing one constructor with a lazy proxy masks the structure rather than fixing it.


---

## Q168. What distinguishes @Component, @Service and @Repository?

### What?
@Component is the generic Spring stereotype; @Service indicates a domain/service layer; @Repository indicates persistence and may participate in exception translation for supported persistence infrastructure.

### Why does Spring provide it?
Intentful stereotypes communicate architecture and can trigger additional framework integrations.

### How Spring works internally
All three are meta-annotated with @Component and discovered by component scan. Repository exception translation is typically applied by PersistenceExceptionTranslationPostProcessor for persistence exceptions, translating some vendor exceptions into DataAccessException types.

### Java / Spring Boot example
This is an illustrative focused snippet for the indicated Spring context. Import the relevant Spring annotations and types and use the dependency set described in the runnable companion project. Most snippets are *not* separate standalone Java files; see the complete working application for a runnable starting point.

```java
@Repository class InvoiceStore {
  private final Map<String,String> data=new ConcurrentHashMap<>();
  void save(String id){data.put(id,"new");}
}
@Service class InvoiceCreator {
  private final InvoiceStore store;
  InvoiceCreator(InvoiceStore store){this.store=store;}
  void create(String id){store.save(id);}
}
```

### Performance and design trade-offs
No inherent performance difference among stereotype names; semantics and tooling conventions matter.

### Real production scenario
Mark invoice database adapters as @Repository and business workflows as @Service to keep transaction and exception boundaries clear.

### SDE II interview traps
@Repository by itself does not persist objects, create a datasource, or guarantee every runtime exception is translated.

### Follow-up question
What config enables repository exception translation and how do you test it?

### Interview-ready answer
@Component is the generic Spring stereotype; @Service indicates a domain/service layer; @Repository indicates persistence and may participate in exception translation for supported persistence infrastructure. Intentful stereotypes communicate architecture and can trigger additional framework integrations.


---

## Q169. What does @Configuration proxying change for @Bean method calls?

### What?
In full @Configuration mode, Spring enhances the configuration class so direct calls between @Bean methods can return the container-managed singleton rather than create an untracked new object. proxyBeanMethods=false disables that interception.

### Why does Spring provide it?
Inter-bean calls can accidentally construct duplicate connection pools or clients if configuration semantics are misunderstood.

### How Spring works internally
Full @Configuration uses subclass enhancement/interception when permitted. 'Lite' @Bean methods or proxyBeanMethods=false invoke plain Java when directly called; parameter injection is recommended to express dependencies without relying on method interception.

### Java / Spring Boot example
This is an illustrative focused snippet for the indicated Spring context. Import the relevant Spring annotations and types and use the dependency set described in the runnable companion project. Most snippets are *not* separate standalone Java files; see the complete working application for a runnable starting point.

```java
@Configuration(proxyBeanMethods=false)
class ClientConfig {
  @Bean HttpClient client(){return HttpClient.newHttpClient();}
  @Bean GatewayService gateway(HttpClient client){return new GatewayService(client);}
}
class GatewayService {
  GatewayService(HttpClient client) { this.client=client; }
  private final HttpClient client;
}
```

### Performance and design trade-offs
proxyBeanMethods=false can reduce startup/enhancement costs for independent configuration functions; it changes direct method-call semantics, not injection-managed singletons.

### Real production scenario
Build a shared HTTP client once and inject it into a gateway instead of manually invoking its @Bean method multiple times.

### SDE II interview traps
With proxyBeanMethods=false, direct call inside configuration is not bean lookup; configuration classes/methods must meet proxyability rules in full mode.

### Follow-up question
Why should @Bean factory methods accept dependencies as parameters instead of calling other @Bean methods?

### Interview-ready answer
In full @Configuration mode, Spring enhances the configuration class so direct calls between @Bean methods can return the container-managed singleton rather than create an untracked new object. proxyBeanMethods=false disables that interception. Inter-bean calls can accidentally construct duplicate connection pools or clients if configuration semantics are misunderstood.


---

## Q170. How do JDK proxies and subclass proxies differ?

### What?
Spring AOP typically uses an interface-based JDK dynamic proxy or a class-based subclass proxy. JDK proxy implements interfaces; class-based proxy subclasses target type and can intercept eligible overridable methods.

### Why does Spring provide it?
Knowing the proxy type explains ClassCastException, missing advice and failures to intercept final/private methods.

### How Spring works internally
ProxyFactory/auto-proxy creation chooses a proxy strategy based on configuration and interfaces. A method call passes through interceptors and target invocation. In proxy mode, private, final or effectively invisible methods cannot be overridden/advised by class proxies; Java modules can constrain subclass generation. Boot commonly uses class-based proxies by default.

### Java / Spring Boot example
This is an illustrative focused snippet for the indicated Spring context. Import the relevant Spring annotations and types and use the dependency set described in the runnable companion project. Most snippets are *not* separate standalone Java files; see the complete working application for a runnable starting point.

```java
@Service class PricingService {
  public int total(int a,int b){return a+b;}
}
// Diagnostic when an actual advised bean exists:
System.out.println(AopUtils.isAopProxy(bean));
System.out.println(AopUtils.isJdkDynamicProxy(bean));
```

### Performance and design trade-offs
Proxy interception adds some call overhead; it is usually small versus database/network costs. Avoid excessive cross-cutting advice on tight loops.

### Real production scenario
Transactional invoice services must be invoked through their proxied Spring bean, not constructed with new in application code.

### SDE II interview traps
A class-based proxy is not 'full bytecode weaving'; AspectJ weaving differs and can advise self calls.

### Follow-up question
Can a final method annotated @Transactional be advised in default proxy mode?

### Interview-ready answer
Spring AOP typically uses an interface-based JDK dynamic proxy or a class-based subclass proxy. JDK proxy implements interfaces; class-based proxy subclasses target type and can intercept eligible overridable methods. Knowing the proxy type explains ClassCastException, missing advice and failures to intercept final/private methods.


---

## Q171. Why can self-invocation bypass Spring AOP?

### What?
Self-invocation is a call from one target method to another through this, which bypasses an external Spring proxy. Therefore proxy-based annotations such as @Transactional, @Cacheable and @Async may not activate for that internal call.

### Why does Spring provide it?
A developer may add @Transactional(REQUIRES_NEW) on a private/internal method and mistakenly assume a new DB transaction will begin.

### How Spring works internally
Spring's proxy intercepts calls made through the proxy object. Inside the target, this.otherMethod() directly invokes the target method. Prefer moving advised behavior to a separate injected service or using explicit TransactionTemplate; AspectJ weaving has different semantics.

### Java / Spring Boot example
This is an illustrative focused snippet for the indicated Spring context. Import the relevant Spring annotations and types and use the dependency set described in the runnable companion project. Most snippets are *not* separate standalone Java files; see the complete working application for a runnable starting point.

```java
@Service class InvoiceOrchestrator {
  private final InvoicePersistence persistence;
  InvoiceOrchestrator(InvoicePersistence persistence){this.persistence=persistence;}
  void run(String id){persistence.persist(id);}
}
@Service class InvoicePersistence {
  @Transactional public void persist(String id){ /* JPA write */ }
}
```

### Performance and design trade-offs
Separating orchestration from transactional units clarifies boundaries. Proxy workarounds and self-injection add coupling and complexity.

### Real production scenario
A batch invoice submission should call a separate transactional SaveInvoiceService to isolate each transaction and prevent partial batch rollback surprises.

### SDE II interview traps
Even a public annotated method is bypassed during ordinary self-invocation; private methods cannot be proxied as public method joinpoints.

### Follow-up question
Would @Transactional on an internal method work with AspectJ compile-time weaving?

### Interview-ready answer
Self-invocation is a call from one target method to another through this, which bypasses an external Spring proxy. Therefore proxy-based annotations such as @Transactional, @Cacheable and @Async may not activate for that internal call. A developer may add @Transactional(REQUIRES_NEW) on a private/internal method and mistakenly assume a new DB transaction will begin.


---

## Q172. What does @SpringBootApplication combine?

### What?
@SpringBootApplication combines @SpringBootConfiguration (specialized @Configuration), @EnableAutoConfiguration and @ComponentScan. The application class package normally sets the default component scan root.

### Why does Spring provide it?
It reduces boilerplate and makes bootstrapping predictable, while package placement can silently omit controllers or services.

### How Spring works internally
Boot inspects metadata to activate auto-configurations and scans components under the base package. Auto-configuration package registration also matters for some entity/repository discovery rules. The annotation does not turn every class on classpath into a bean.

### Java / Spring Boot example
This is an illustrative focused snippet for the indicated Spring context. Import the relevant Spring annotations and types and use the dependency set described in the runnable companion project. Most snippets are *not* separate standalone Java files; see the complete working application for a runnable starting point.

```java
@SpringBootApplication
public class InvoiceApplication {
  public static void main(String[] args) { SpringApplication.run(InvoiceApplication.class,args); }
}
```

### Performance and design trade-offs
Narrow scanning shortens initialization and minimizes accidental beans; too broad a scan can introduce conflicts.

### Real production scenario
Put Application under com.example.invoice so com.example.invoice.api and .service are scanned.

### SDE II interview traps
@SpringBootApplication does not itself enable @EnableJpaRepositories for every arbitrary package, nor expose every actuator endpoint.

### Follow-up question
How do you override scanBasePackages safely in a multi-module application?

### Interview-ready answer
@SpringBootApplication combines @SpringBootConfiguration (specialized @Configuration), @EnableAutoConfiguration and @ComponentScan. The application class package normally sets the default component scan root. It reduces boilerplate and makes bootstrapping predictable, while package placement can silently omit controllers or services.


---

## Q173. How do auto-configuration imports and conditional annotations work?

### What?
Spring Boot auto-configuration applies conditional configuration according to classpath, property values, web application type and existing beans. It 'backs off' when user configuration supplies a bean that satisfies a missing-bean condition.

### Why does Spring provide it?
Understanding it explains why adding a dependency creates infrastructure automatically and why a custom bean disables a default.

### How Spring works internally
Boot discovers candidates from META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports; @ConditionalOnClass, @ConditionalOnMissingBean, @ConditionalOnProperty and related conditions select definitions. Evaluation order and metadata determine which candidates match.

### Java / Spring Boot example
This is an illustrative focused snippet for the indicated Spring context. Import the relevant Spring annotations and types and use the dependency set described in the runnable companion project. Most snippets are *not* separate standalone Java files; see the complete working application for a runnable starting point.

```java
@AutoConfiguration
@ConditionalOnClass(HttpClient.class)
class GovernmentClientAutoConfiguration {
  @Bean @ConditionalOnMissingBean
  HttpClient governmentHttpClient(){return HttpClient.newHttpClient();}
}
// This is an illustrative auto-configuration class; a real starter must register it
// in META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports.
```

### Performance and design trade-offs
Auto-configuration saves setup but implicit defaults can surprise deployments. Explicitly define only what you need to customize.

### Real production scenario
A custom ObjectMapper or DataSource changes Boot defaults and may affect JSON parsing/database connections.

### SDE II interview traps
A condition evaluates during configuration processing; it isn't a per-request switch. Do not use @ConditionalOnMissingBean casually in arbitrary component scan configurations.

### Follow-up question
How do you determine which auto-configurations matched in a running service?

### Interview-ready answer
Spring Boot auto-configuration applies conditional configuration according to classpath, property values, web application type and existing beans. It 'backs off' when user configuration supplies a bean that satisfies a missing-bean condition. Understanding it explains why adding a dependency creates infrastructure automatically and why a custom bean disables a default.


---

## Q174. How do you debug why an auto-configured bean was not created?

### What?
Diagnose missing auto-configured beans using the condition evaluation report, debug logging, Actuator conditions endpoint (if securely enabled), effective properties and classpath/dependency checks.

### Why does Spring provide it?
Guessing that 'Spring didn't scan it' can waste time; conditions often failed for a deliberate reason.

### How Spring works internally
Run with --debug or inspect ConditionEvaluationReport to see matched/unmatched auto-configurations. Actuator /actuator/conditions can show reasons if enabled and authorized. Inspect property source precedence, profiles, @Primary/qualifiers and user-defined beans.

### Java / Spring Boot example
This is an illustrative focused snippet for the indicated Spring context. Import the relevant Spring annotations and types and use the dependency set described in the runnable companion project. Most snippets are *not* separate standalone Java files; see the complete working application for a runnable starting point.

```java
@Component class ConditionalReport {
  ConditionalReport(ApplicationContext ctx) {
    var report=ConditionEvaluationReport.get(((ConfigurableApplicationContext)ctx)
      .getBeanFactory());
    System.out.println(report.getConditionAndOutcomesBySource().size());
  }
}
```

### Performance and design trade-offs
Don't enable sensitive actuator endpoints publicly while debugging. Narrow debug logs and disable afterward.

### Real production scenario
A DataSource bean is absent because the JDBC driver is missing or datasource properties are invalid.

### SDE II interview traps
`--debug` prints a conditions report but does not guarantee all runtime wiring problems are autoconfiguration failures.

### Follow-up question
What would you inspect if @ConditionalOnClass matches but @ConditionalOnMissingBean does not?

### Interview-ready answer
Diagnose missing auto-configured beans using the condition evaluation report, debug logging, Actuator conditions endpoint (if securely enabled), effective properties and classpath/dependency checks. Guessing that 'Spring didn't scan it' can waste time; conditions often failed for a deliberate reason.


---

## Q175. How do profiles and property-source precedence work?

### What?
Profiles activate environment-specific bean definitions and config documents. Property precedence determines which of several values wins; command-line arguments, environment variables, system properties, files and defaults have a defined but nuanced ordering.

### Why does Spring provide it?
Wrong environment precedence can silently direct invoice traffic to staging or load production credentials incorrectly.

### How Spring works internally
Spring Environment aggregates PropertySources. Boot Config Data loads application.yml and profile-specific variants with defined override rules; property origins can be inspected through Actuator env/configprops when appropriately secured. Placeholder substitution and relaxed binding apply differently across APIs.

### Java / Spring Boot example
This is an illustrative focused snippet for the indicated Spring context. Import the relevant Spring annotations and types and use the dependency set described in the runnable companion project. Most snippets are *not* separate standalone Java files; see the complete working application for a runnable starting point.

```java
@Component class ProfileProbe {
  ProfileProbe(Environment env){
    System.out.println(Arrays.toString(env.getActiveProfiles()));
    System.out.println(env.getProperty("app.mode","unspecified"));
  }
}
```

### Performance and design trade-offs
Explicit environment management reduces drift; never package secrets in Git. Favor deployment secrets and validate critical endpoints at startup.

### Real production scenario
A production pod sets SPRING_PROFILES_ACTIVE=prod while a command-line override points to a different government gateway URL.

### SDE II interview traps
There is no one universal 'application.properties always wins' rule. Test the actual boot version and deployment PropertySource order.

### Follow-up question
How would you show the effective value and origin of a property without logging its secret?

### Interview-ready answer
Profiles activate environment-specific bean definitions and config documents. Property precedence determines which of several values wins; command-line arguments, environment variables, system properties, files and defaults have a defined but nuanced ordering. Wrong environment precedence can silently direct invoice traffic to staging or load production credentials incorrectly.


---

## Q176. Compare @Value and @ConfigurationProperties.

### What?
@Value injects an individual expression/property into a field/parameter; @ConfigurationProperties binds a structured namespace onto a type, supporting constructor binding, nested objects, validation and metadata.

### Why does Spring provide it?
Large sets of gateway timeout/retry properties are easier to validate and test as one immutable configuration object.

### How Spring works internally
Boot's Binder performs relaxed binding from Environment to Java structures, including conversion, constructor/record binding and validation. @ConfigurationPropertiesScan or @EnableConfigurationProperties registers the type. @Value uses placeholder/expression resolution and is better for isolated values.

### Java / Spring Boot example
This is an illustrative focused snippet for the indicated Spring context. Import the relevant Spring annotations and types and use the dependency set described in the runnable companion project. Most snippets are *not* separate standalone Java files; see the complete working application for a runnable starting point.

```java
@ConfigurationProperties(prefix="gov")
public record GovProps(URI baseUrl, Duration timeout) {}
// Annotate the main @SpringBootApplication with @ConfigurationPropertiesScan
// application.yml: gov.base-url: https://example.com ; gov.timeout: 2s
```

### Performance and design trade-offs
Grouped immutable config improves maintainability; avoid hot-path property lookups and do not put secrets in toString/logging.

### Real production scenario
A GovApiProperties record contains base URL, connect timeout, retry count and is validated before ready traffic.

### SDE II interview traps
@ConfigurationProperties classes are not automatically scanned merely because they have the annotation; register/scan them.

### Follow-up question
How would you fail application startup if a required URL is empty or malformed?

### Interview-ready answer
@Value injects an individual expression/property into a field/parameter; @ConfigurationProperties binds a structured namespace onto a type, supporting constructor binding, nested objects, validation and metadata. Large sets of gateway timeout/retry properties are easier to validate and test as one immutable configuration object.


---

## Q177. Trace an HTTP request through DispatcherServlet to a controller.

### What?
Servlet HTTP request path: container accepts connection, creates servlet request, applies filter chain, enters DispatcherServlet, HandlerMapping selects handler, HandlerAdapter resolves arguments/converts body and invokes controller, then return-value processing serializes the response.

### Why does Spring provide it?
Layer awareness helps localize 400 validation errors, 404 mapping failures, 500 service errors and serializer issues.

### How Spring works internally
DispatcherServlet is the front controller. RequestMappingHandlerMapping matches method/path/content negotiation; RequestMappingHandlerAdapter delegates to argument resolvers (e.g., @RequestBody Jackson converter, @Valid validator). Exception resolvers and ResponseBodyAdvice shape errors/response; HttpMessageConverters serialize the result.

### Java / Spring Boot example
This is an illustrative focused snippet for the indicated Spring context. Import the relevant Spring annotations and types and use the dependency set described in the runnable companion project. Most snippets are *not* separate standalone Java files; see the complete working application for a runnable starting point.

```java
@RestController @RequestMapping("/invoices")
class InvoiceController {
  @PostMapping
  ResponseEntity<String> create(@Valid @RequestBody CreateInvoice req) {
    return ResponseEntity.status(201).body(req.id());
  }
}
record CreateInvoice(@NotBlank String id) {}
```

### Performance and design trade-offs
Every filter/interceptor/converter adds overhead; avoid blocking work in filters unnecessarily and instrument the full path.

### Real production scenario
POST /invoices validates JSON, invokes service, and returns 201 with an ID or standardized 400 error.

### SDE II interview traps
A controller is not called if a security filter rejects the request; serialization can fail after the service returns.

### Follow-up question
Where does Jackson deserialization happen relative to @Valid validation?

### Interview-ready answer
Servlet HTTP request path: container accepts connection, creates servlet request, applies filter chain, enters DispatcherServlet, HandlerMapping selects handler, HandlerAdapter resolves arguments/converts body and invokes controller, then return-value processing serializes the response. Layer awareness helps localize 400 validation errors, 404 mapping failures, 500 service errors and serializer issues.


---

## Q178. Compare servlet filters, interceptors and controller advice.

### What?
Servlet Filter wraps the servlet request/response chain (security, tracing, encoding). HandlerInterceptor runs within Spring MVC handler mapping around controller invocation. @ControllerAdvice centralizes cross-controller exception handling and response binding.

### Why does Spring provide it?
Choose the right integration layer to avoid duplicated logging, incorrect auth order, or unhandled exceptions.

### How Spring works internally
Filter#doFilter can prevent MVC from seeing a request; HandlerInterceptor preHandle/postHandle/afterCompletion operate after handler selection; @ExceptionHandler works through MVC exception resolution for exceptions it handles. Exceptions from filters before DispatcherServlet do not necessarily reach @ControllerAdvice.

### Java / Spring Boot example
This is an illustrative focused snippet for the indicated Spring context. Import the relevant Spring annotations and types and use the dependency set described in the runnable companion project. Most snippets are *not* separate standalone Java files; see the complete working application for a runnable starting point.

```java
@RestControllerAdvice
class ApiAdvice {
  @ExceptionHandler(IllegalArgumentException.class)
  ResponseEntity<Map<String,String>> invalid(IllegalArgumentException ex) {
    return ResponseEntity.badRequest().body(Map.of("error","INVALID_ARGUMENT"));
  }
}
```

### Performance and design trade-offs
Filters are broad and can run for static/error dispatches, interceptors are MVC-specific, advice scopes controller handling; security belongs in well-supported security filters.

### Real production scenario
Add correlation IDs in a filter, authorization in Spring Security, and business-error mapping in controller advice.

### SDE II interview traps
An exception thrown in a security filter won't automatically be caught by @RestControllerAdvice.

### Follow-up question
What is the execution ordering between a OncePerRequestFilter and HandlerInterceptor?

### Interview-ready answer
Servlet Filter wraps the servlet request/response chain (security, tracing, encoding). HandlerInterceptor runs within Spring MVC handler mapping around controller invocation. @ControllerAdvice centralizes cross-controller exception handling and response binding. Choose the right integration layer to avoid duplicated logging, incorrect auth order, or unhandled exceptions.


---

## Q179. How do @Valid and @Validated differ?

### What?
@Valid is the Jakarta Bean Validation cascading annotation; Spring's @Validated supports groups and method-validation integration. Their observable effect depends on the argument resolver, validation configuration and Spring version.

### Why does Spring provide it?
Group-aware validation differentiates create from update requirements and fails bad input before business processing.

### How Spring works internally
For @RequestBody arguments, MVC invokes configured Validator after Jackson conversion; @Valid triggers default group and nested cascade; @Validated(Create.class) selects groups. Spring MVC 6.1+ has built-in handler method validation with exception behavior differing from argument validation. A constraint provider (e.g., Hibernate Validator) is needed.

### Java / Spring Boot example
This is an illustrative focused snippet for the indicated Spring context. Import the relevant Spring annotations and types and use the dependency set described in the runnable companion project. Most snippets are *not* separate standalone Java files; see the complete working application for a runnable starting point.

```java
record InvoiceRequest(@NotBlank String id,@Positive long amount) {}
@RestController class ValidateController {
  @PostMapping("/validate")
  String validate(@Valid @RequestBody InvoiceRequest request) {
    return request.id();
  }
}
```

### Performance and design trade-offs
Validation prevents unnecessary DB/API work but deep graphs can be costly; validate boundaries and keep domain invariants separately enforced.

### Real production scenario
Reject blank invoice IDs and negative amounts with field-level errors rather than calling the government gateway.

### SDE II interview traps
@Valid alone on a POJO field is not a constraint; pair it with @NotBlank, @Positive and cascaded @Valid where appropriate.

### Follow-up question
Why might validation throw MethodArgumentNotValidException versus HandlerMethodValidationException?

### Interview-ready answer
@Valid is the Jakarta Bean Validation cascading annotation; Spring's @Validated supports groups and method-validation integration. Their observable effect depends on the argument resolver, validation configuration and Spring version. Group-aware validation differentiates create from update requirements and fails bad input before business processing.


---

## Q180. How do you return consistent API errors without exposing internals?

### What?
Consistent REST errors should use stable machine codes, HTTP status, field violations and trace identifiers without revealing stack traces, SQL, internal hostnames or credentials. Spring supports ProblemDetail and centralized @RestControllerAdvice.

### Why does Spring provide it?
Clients need predictable retry/reject behavior, and leaking exception messages is a security and privacy issue.

### How Spring works internally
Map known domain exceptions to explicit 4xx/409/429 and transient infrastructure faults to controlled 5xx. ProblemDetail represents RFC 9457 problem details in newer Spring; @ExceptionHandler can add safe extensions. Exceptions arising before MVC may need security/filter-specific handling.

### Java / Spring Boot example
This is an illustrative focused snippet for the indicated Spring context. Import the relevant Spring annotations and types and use the dependency set described in the runnable companion project. Most snippets are *not* separate standalone Java files; see the complete working application for a runnable starting point.

```java
@RestControllerAdvice
class ProblemAdvice {
  @ExceptionHandler(IllegalArgumentException.class)
  ResponseEntity<ProblemDetail> bad(IllegalArgumentException e) {
    var p=ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
    p.setTitle("Invalid invoice");
    p.setDetail("Input could not be accepted");
    p.setProperty("code","INVALID_INVOICE");
    return ResponseEntity.badRequest().body(p);
  }
}
```

### Performance and design trade-offs
Uniform error shape helps clients and observability, but avoid excessive per-error serialization/stack logging. Sanitization is essential.

### Real production scenario
Duplicate invoice returns 409 with code DUPLICATE_INVOICE; backend row lock timeout returns a retry-safe 503 with correlation ID.

### SDE II interview traps
Returning ex.getMessage() from SQLException/HttpClient can expose database SQL and secrets.

### Follow-up question
Which errors should return 400, 409, 422, 429, 500 and 503?

### Interview-ready answer
Consistent REST errors should use stable machine codes, HTTP status, field violations and trace identifiers without revealing stack traces, SQL, internal hostnames or credentials. Spring supports ProblemDetail and centralized @RestControllerAdvice. Clients need predictable retry/reject behavior, and leaking exception messages is a security and privacy issue.


---

## Q181. How does Jackson map JSON to immutable DTOs?

### What?
Jackson uses its ObjectMapper, introspection and registered modules to convert JSON into Java objects. For records, canonical constructors and component names support immutable DTO deserialization; validation is a subsequent concern.

### Why does Spring provide it?
Constructor-based DTOs prevent partial mutable state and avoid exposing setters merely to satisfy JSON binding.

### How Spring works internally
Spring MVC's MappingJackson2HttpMessageConverter chooses ObjectMapper; Jackson resolves constructor/record properties and converts values by configured modules. JSON parse errors may fail before bean validation. ObjectMapper is reusable after configuration; mutating global config while serving traffic is unsafe.

### Java / Spring Boot example
This is an illustrative focused snippet for the indicated Spring context. Import the relevant Spring annotations and types and use the dependency set described in the runnable companion project. Most snippets are *not* separate standalone Java files; see the complete working application for a runnable starting point.

```java
record InvoiceDto(String id,long amount) {}
var mapper=new ObjectMapper();
var item=mapper.readValue("{\"id\":\"INV-1\",\"amount\":5}",InvoiceDto.class);
System.out.println(item.id()); // INV-1
```

### Performance and design trade-offs
Caching metadata and reusing an ObjectMapper is efficient; streaming very large JSON avoids materializing whole trees.

### Real production scenario
A 5-MB invoice JSON payload may need streaming/chunking, precise size limits and DTO validation to prevent heap pressure.

### SDE II interview traps
Jackson ignoring unknown fields depends on configuration; a record is not deeply immutable when it contains a mutable list or object.

### Follow-up question
How do you deserialize java.time.Instant and enforce unknown-property behavior?

### Interview-ready answer
Jackson uses its ObjectMapper, introspection and registered modules to convert JSON into Java objects. For records, canonical constructors and component names support immutable DTO deserialization; validation is a subsequent concern. Constructor-based DTOs prevent partial mutable state and avoid exposing setters merely to satisfy JSON binding.


---

## Q182. How do you secure Actuator endpoints and implement readiness checks?

### What?
Actuator offers health, metrics, info, readiness/liveness and diagnostic endpoints. Exposure and security must be intentionally configured; readiness should reflect whether a replica can serve traffic, while liveness indicates whether restarting it may help.

### Why does Spring provide it?
Exposing env, heapdump or loggers publicly risks leakage. A readiness probe that includes a flaky optional dependency can create fleet-wide restarts or outage amplification.

### How Spring works internally
Boot registers HealthIndicators and health groups. With probes enabled, endpoints such as /actuator/health/liveness and /actuator/health/readiness reflect ApplicationAvailability states and additional indicators if configured. Spring Security and network policies enforce access. A readiness failure removes an instance from routing; liveness failure may restart it.

### Java / Spring Boot example
This is an illustrative focused snippet for the indicated Spring context. Import the relevant Spring annotations and types and use the dependency set described in the runnable companion project. Most snippets are *not* separate standalone Java files; see the complete working application for a runnable starting point.

```yaml
# application.yml
management:
  endpoint:
    health:
      probes:
        enabled: true
  endpoints:
    web:
      exposure:
        include: health,info,metrics
# Protect exposed endpoints using Spring Security and network policy.
```

### Performance and design trade-offs
Health checks must be cheap, bounded, and avoid triggering expensive DB queries every second. Metric cardinality also matters.

### Real production scenario
A government API outage should not necessarily make every invoice service pod fail liveness; stop accepting affected traffic or degrade gracefully.

### SDE II interview traps
Actuator endpoint `exposure.include=*` is not safe by default. Readiness and liveness should not be treated as synonyms.

### Follow-up question
When should an external downstream API be part of readiness rather than a business circuit breaker?

### Interview-ready answer
Actuator offers health, metrics, info, readiness/liveness and diagnostic endpoints. Exposure and security must be intentionally configured; readiness should reflect whether a replica can serve traffic, while liveness indicates whether restarting it may help. Exposing env, heapdump or loggers publicly risks leakage. A readiness probe that includes a flaky optional dependency can create fleet-wide restarts or outage amplification.


---

## Q183. What is the difference between @WebMvcTest, @DataJpaTest and @SpringBootTest?

### What?
@WebMvcTest loads a focused MVC test slice, @DataJpaTest loads a persistence-focused slice with repository/entity support, and @SpringBootTest bootstraps a larger application context, optionally with a real web server.

### Why does Spring provide it?
Focused slices execute faster and pinpoint failures; full integration tests verify actual wiring and cross-layer behavior.

### How Spring works internally
Web slice imports MVC auto-config, controllers and relevant MVC infrastructure, commonly using @MockitoBean for service collaborators in newer Spring. DataJpaTest configures JPA and typically a test transaction with rollback and embedded test DB when available. SpringBootTest resolves the whole app unless narrowed.

### Java / Spring Boot example
This is an illustrative focused snippet for the indicated Spring context. Import the relevant Spring annotations and types and use the dependency set described in the runnable companion project. Most snippets are *not* separate standalone Java files; see the complete working application for a runnable starting point.

```java
@WebMvcTest(InvoiceController.class)
class InvoiceControllerTest {
  @Autowired MockMvc mvc;
  @MockitoBean InvoiceService service; // Spring Framework 6.2 / Boot 3.4+
  @Test void rejectsInvalid() throws Exception {
    mvc.perform(post("/invoices").contentType(APPLICATION_JSON)
        .content("{\"id\":\"\"}"))
       .andExpect(status().isBadRequest());
  }
}
```

### Performance and design trade-offs
Use a test pyramid: many unit/slice tests and fewer expensive full-context tests. Don't over-mock the part you're testing.

### Real production scenario
Test invoice JSON validation with @WebMvcTest, JPA mapping with @DataJpaTest, and a full submission path with SpringBootTest/Testcontainers.

### SDE II interview traps
@WebMvcTest does not load every @Service automatically; @DataJpaTest may replace your DataSource unless configured otherwise.

### Follow-up question
When would you choose MockMvc versus RANDOM_PORT and a real HTTP client?

### Interview-ready answer
@WebMvcTest loads a focused MVC test slice, @DataJpaTest loads a persistence-focused slice with repository/entity support, and @SpringBootTest bootstraps a larger application context, optionally with a real web server. Focused slices execute faster and pinpoint failures; full integration tests verify actual wiring and cross-layer behavior.


---

## Q184. When should you use Testcontainers rather than mocks?

### What?
Testcontainers starts disposable real dependencies (PostgreSQL, Kafka, etc.) for integration tests; Mockito mocks simulate collaborators and are best for isolated behavior tests.

### Why does Spring provide it?
A mocked repository cannot reveal SQL dialect, constraints, isolation, lock behavior or real message-broker semantics.

### How Spring works internally
The test framework starts containers, exposes connection properties (Boot @ServiceConnection can integrate with supported containers), and tears them down. Use deterministic test data, clear topics/schemas and ensure CI has Docker-compatible runtime. For HTTP third-party APIs, WireMock/mock web servers often suffice.

### Java / Spring Boot example
This is an illustrative focused snippet for the indicated Spring context. Import the relevant Spring annotations and types and use the dependency set described in the runnable companion project. Most snippets are *not* separate standalone Java files; see the complete working application for a runnable starting point.

```java
@Testcontainers
@SpringBootTest
class InvoiceDbIT {
  @Container @ServiceConnection
  static PostgreSQLContainer<?> postgres =
      new PostgreSQLContainer<>("postgres:16");
  @Test void bootsWithRealDb() { /* assert repository behavior */ }
}
// Requires testcontainers, postgresql driver and boot-testcontainers dependencies.
```

### Performance and design trade-offs
Containers improve fidelity but cost startup time, CPU and flaky environmental dependencies; reuse deliberate test fixtures and minimize unnecessary containers.

### Real production scenario
Test an invoice uniqueness constraint and rollback using real PostgreSQL; mock a government HTTP response to avoid live external calls.

### SDE II interview traps
H2 can hide PostgreSQL SQL differences; Testcontainers is not a replacement for unit tests.

### Follow-up question
How would you test row-lock contention and idempotent Kafka consumption in CI?

### Interview-ready answer
Testcontainers starts disposable real dependencies (PostgreSQL, Kafka, etc.) for integration tests; Mockito mocks simulate collaborators and are best for isolated behavior tests. A mocked repository cannot reveal SQL dialect, constraints, isolation, lock behavior or real message-broker semantics.


---

## Q185. How do Spring MVC and WebFlux differ, and why is blocking on an event loop harmful?

### What?
Spring MVC uses the servlet request-per-thread model with blocking controllers typical; WebFlux uses reactive streams and often a small number of event-loop threads when Reactor Netty is the server.

### Why does Spring provide it?
Blocking JDBC, sleep or network I/O on a WebFlux event loop can stall many unrelated requests; reactive only helps with a compatible end-to-end nonblocking stack.

### How Spring works internally
MVC DispatcherServlet delegates to HandlerAdapters and servlet I/O; WebFlux DispatcherHandler processes Publisher-based flows and routes Mono/Flux through an event-loop/reactive runtime. Blocking operations may be moved to boundedElastic, but that still consumes threads and is not a scalable fix for all blocking calls.

### Java / Spring Boot example
This is an illustrative focused snippet for the indicated Spring context. Import the relevant Spring annotations and types and use the dependency set described in the runnable companion project. Most snippets are *not* separate standalone Java files; see the complete working application for a runnable starting point.

```java
@RestController class ReactiveInvoiceController {
  @GetMapping("/reactive-invoices/{id}")
  Mono<String> get(@PathVariable String id) {
    return Mono.just("INV:"+id);
  }
}
// Requires spring-boot-starter-webflux and compatible app configuration.
```

### Performance and design trade-offs
MVC with virtual threads can scale blocking workflows while retaining familiar code. WebFlux excels for nonblocking high-concurrency I/O but imposes debugging/context and library constraints.

### Real production scenario
An invoice API backed by blocking JPA can stay MVC instead of using WebFlux only for fashionable syntax.

### SDE II interview traps
Spring WebFlux can also run on Servlet containers; it isn't synonymous with Netty. Reactive types do not magically make JDBC nonblocking.

### Follow-up question
How would you choose between MVC + virtual threads and WebFlux for a gateway?

### Interview-ready answer
Spring MVC uses the servlet request-per-thread model with blocking controllers typical; WebFlux uses reactive streams and often a small number of event-loop threads when Reactor Netty is the server. Blocking JDBC, sleep or network I/O on a WebFlux event loop can stall many unrelated requests; reactive only helps with a compatible end-to-end nonblocking stack.


---

## Q186. What is reactive backpressure?

### What?
Reactive backpressure is a demand-signaling protocol where a Subscriber requests a bounded number of items from a Publisher. It prevents a fast producer from unboundedly overwhelming a slower consumer when all operators honor demand.

### Why does Spring provide it?
Without demand control, a stream of large invoice events can overrun memory or overload downstream serialization/network responses.

### How Spring works internally
Reactive Streams uses subscribe, onSubscribe and Subscription.request(n); Reactor Flux/Mono operators propagate demand, while buffer/flatMap/prefetch operators can change actual upstream request patterns. A hot source may have its own overflow strategy and cannot always be slowed by one subscriber.

### Java / Spring Boot example
This is an illustrative focused snippet for the indicated Spring context. Import the relevant Spring annotations and types and use the dependency set described in the runnable companion project. Most snippets are *not* separate standalone Java files; see the complete working application for a runnable starting point.

```java
Flux.range(1,5)
    .doOnRequest(n -> System.out.println("demand="+n))
    .limitRate(2)
    .subscribe(System.out::println);
// Requires reactor-core / spring-webflux; request signals may be operator dependent.
```

### Performance and design trade-offs
Bounded buffers and admission control reduce OOME risk, but backpressure alone does not cap external API calls or DB connection occupancy; concurrency limits remain essential.

### Real production scenario
Send 100K invoice status changes through Flux with bounded flatMap concurrency and managed overflow.

### SDE II interview traps
Backpressure is not the same as a thread pool or retry. Block() inside an event loop risks deadlock/starvation.

### Follow-up question
How do flatMap concurrency, prefetch and onBackpressureBuffer interact?

### Interview-ready answer
Reactive backpressure is a demand-signaling protocol where a Subscriber requests a bounded number of items from a Publisher. It prevents a fast producer from unboundedly overwhelming a slower consumer when all operators honor demand. Without demand control, a stream of large invoice events can overrun memory or overload downstream serialization/network responses.


---

## Q187. How would you diagnose a suddenly slow Spring Boot endpoint?

### What?
Diagnose latency by separating admission/queue time, servlet or event-loop scheduling, serialization, service logic, DB pool acquisition, SQL lock waits, outbound HTTP, GC and CPU contention. Use measurements before changing pool sizes.

### Why does Spring provide it?
A slow endpoint often results from a saturated dependency rather than Java code execution; incorrect tuning can amplify load and failures.

### How Spring works internally
Check Micrometer timers/traces, p50/p95/p99, executor/pool metrics, thread dumps/JFR, GC logs and database active sessions/lock graphs. Reproduce by endpoint, payload size and concurrency. Test suspected root causes one at a time, implement bounded timeouts and verify throughput/errors after changes.

### Java / Spring Boot example
This is an illustrative focused snippet for the indicated Spring context. Import the relevant Spring annotations and types and use the dependency set described in the runnable companion project. Most snippets are *not* separate standalone Java files; see the complete working application for a runnable starting point.

```java
// Example metrics in a Spring service:
var sample=Timer.start(meterRegistry);
try {
  invoiceService.process(request);
} finally {
  sample.stop(meterRegistry.timer("invoice.process.duration"));
}
// Monitor JDBC pool wait, HTTP timeouts and DB locks separately.
```

### Performance and design trade-offs
Large worker pools can worsen DB lock contention; caching can hide stale data. Benchmark equivalent traffic and review correctness/idempotency.

### Real production scenario
TIM service sends event bursts, backend gets row-lock contention and invoice API slows: correlate SQL sessions with consumer lag, thread state and connection pool exhaustion.

### SDE II interview traps
Java Thread.State.BLOCKED signifies JVM monitor waiting, not DB row-lock contention; JDBC socket waits may appear RUNNABLE.

### Follow-up question
What is your first ten-minute checklist if p99 rises from 200 ms to 4 seconds with CPU at 35%?

### Interview-ready answer
Diagnose latency by separating admission/queue time, servlet or event-loop scheduling, serialization, service logic, DB pool acquisition, SQL lock waits, outbound HTTP, GC and CPU contention. Use measurements before changing pool sizes. A slow endpoint often results from a saturated dependency rather than Java code execution; incorrect tuning can amplify load and failures.


## Runnable companion

[**Open the Maven sample project**](../examples/ch08-spring-boot/README.md) for exact commands and tests. The sample intentionally demonstrates request validation, bean creation, a clean constructor-injected service, lifecycle event, `@ConfigurationProperties`, a JSON response, `@RestControllerAdvice`, and a test against Spring's MVC stack. Persistence, Kafka, Testcontainers and Spring Security are described conceptually here rather than bundled into a misleading all-in-one demo.

## Spring MVC request lifecycle

```text
Client
  -> Servlet container
  -> Security / servlet Filter chain
  -> DispatcherServlet
  -> HandlerMapping -> HandlerAdapter
  -> Argument resolvers -> Jackson HttpMessageConverter -> Bean Validation
  -> @RestController -> @Service -> gateway/repository
  <- Return value handler / exception resolvers
  <- Jackson response serialization -> HTTP response
```

## Production incident drill: invoice backend slows after event burst

1. Identify slow endpoint and scope (all calls or only submissions). Capture request IDs, p50/p95/p99, queue time, error rate and recent deployment.
2. Observe Tomcat active threads, Hikari connection acquisition wait, SQL execution time, lock holders, JMS/Kafka lag, client timeouts and GC/JFR events.
3. Classify whether response threads are waiting on **JVM monitors**, **connection pool**, **database row locks** or **external government API**. Java `BLOCKED` by itself describes a monitor wait, not a database row lock.
4. Reduce contention by choosing consistent DB lock ordering, smaller transaction scope and bounded downstream concurrency; add idempotency and retry jitter where appropriate.
5. Re-run production-like load, verify no duplicate invoice submission, compare p95/p99 and watch backlog, DB waits and resource ceilings.
6. Prefer an incident-safe rollback plan to unverified increases in executor size or DB pool capacity.

## Interview exercises

1. Implement a `BeanPostProcessor` that logs bean types, then explain how it differs from `BeanFactoryPostProcessor`.
2. Create two Gateway implementations and select the correct one with `@Qualifier`; deliberately misconfigure two candidates.
3. Write a self-invoking `@Transactional` service, reproduce why its inner advice is skipped, then refactor to a separate injected collaborator.
4. Add a request-scoped correlation ID, then demonstrate why naive propagation into `@Async` work fails.
5. Add auto-configuration conditional on a missing bean and inspect `--debug` ConditionEvaluationReport.
6. Test validation failures with `@WebMvcTest` and a real PostgreSQL unique constraint with Testcontainers (separate integration test).
7. Compare a blocking controller under load with the equivalent reactive design and state what would need to be truly nonblocking end-to-end.
8. Investigate an artificially slow endpoint using Micrometer timers, a connection-pool metric, JFR and a simulated DB lock.

## Official references

- [Spring Framework — IoC container](https://docs.spring.io/spring-framework/reference/core/beans.html)
- [Spring Framework — bean lifecycle](https://docs.spring.io/spring-framework/reference/core/beans/factory-nature.html)
- [Spring Framework — proxying mechanisms](https://docs.spring.io/spring-framework/reference/core/aop/proxying.html)
- [Spring Framework — declarative transactions](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative.html)
- [Spring Framework — Web MVC DispatcherServlet](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-servlet.html)
- [Spring Boot 3.5 reference](https://docs.spring.io/spring-boot/3.5/reference/)
- [Spring Boot 3.5 auto-configuration](https://docs.spring.io/spring-boot/3.5/reference/using/auto-configuration.html)
- [Spring Boot 3.5 Actuator endpoints](https://docs.spring.io/spring-boot/3.5/reference/actuator/endpoints.html)
- [Spring Boot 3.5 test utilities](https://docs.spring.io/spring-boot/3.5/reference/testing/)
- [Reactor backpressure reference](https://projectreactor.io/docs/core/release/reference/)

**Progress policy:** these are 29 *authored answers*, not 29 mastered skills. Mark Q159–Q187 complete in [QUESTIONS.md](../QUESTIONS.md) only after you can explain internals, build the focused scenario, predict failures and defend trade-offs.


## Continue with advanced Spring Boot internals

[Chapter 16 — Spring Boot Deep Dive](16-spring-boot-deep-dive/README.md) adds 48 interview answers about bean lifecycle, configuration, annotations, Spring MVC, transaction proxies, JPA concurrency, AOP, WebFlux, Spring Security, Testcontainers, metrics and production debugging. [Executable Boot lab](../examples/ch16-spring-boot-deep-dive/README.md) includes slice and full-context tests. Chapter 08 remains the foundations track rather than duplicating the later material.
