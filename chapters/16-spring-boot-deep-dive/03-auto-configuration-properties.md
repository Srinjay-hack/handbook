# 03 — Auto-Configuration, Configuration Properties and Profiles

[Chapter 16 overview](README.md) · [Runnable Spring Boot 3.5 lab](../../examples/ch16-spring-boot-deep-dive/README.md) · [Earlier Spring fundamentals](../08-spring-core-spring-boot.md)

**Coverage:** Q451–Q456 · **Target:** Java 17+, Spring Boot 3.5/Spring Framework 6.2. Spring Boot 4 and Framework 7 can change package locations or configuration behavior—verify imports against the version you're using.

## Mental model — Auto-Configuration, Configuration Properties and Profiles

```mermaid
flowchart TD
 CP["Classpath starters"] --> Auto["@EnableAutoConfiguration imports"]
 Props["application.yml + env + CLI overrides"] --> Env["Environment"]
 Env --> Bind["@ConfigurationProperties + @Validated"]
 Auto --> Cond{"@ConditionalOnClass / @ConditionalOnMissingBean"}
 Cond -->|match| Bean["Provide default bean"]
 Cond -->|no match| Skip["Back off"]
 UserBean["Explicit user @Bean"] --> Cond
```

## In-depth interview questions

### Q451. How does Spring Boot auto-configuration actually work?

**Answer and internals:** Boot imports auto-configuration classes listed in AutoConfiguration.imports (version-dependent implementation details), evaluates @ConditionalOnClass/@ConditionalOnBean/@ConditionalOnMissingBean and related predicates, and contributes suitable BeanDefinitions. A user's own bean can cause a conditional default to back off. It is not a runtime scan that creates every possible bean regardless of classpath. Inspect the condition evaluation report when defaults surprise you.

**Practical Order/Invoice scenario:** Adding the JPA starter, H2 and configuration properties supplies candidate data-source and JPA infrastructure.

**Common interview trap:** An annotation is configuration metadata interpreted by the relevant Spring infrastructure. Merely adding an annotation does not automatically provide thread safety, distributed consistency or an operationally correct integration. Always identify the executing proxy/container/HTTP layer and its scope.

**Follow-up interview question:** How do you diagnose why a DataSource or web server was not auto-configured?

**How to verify:** Start from the [Chapter 16 Maven project](../../examples/ch16-spring-boot-deep-dive/README.md); add a failing input, a slice/integration test, and inspect the actual request or bean lifecycle before drawing conclusions.

---

### Q452. Explain @SpringBootApplication vs @EnableAutoConfiguration vs @Import.

**Answer and internals:** @SpringBootApplication is a convenience composition of configuration, auto-configuration and component scanning. @EnableAutoConfiguration specifically opts into Boot's conditional defaults; @Import explicitly adds selected configuration/classes and is not a generic replacement for provider metadata registration. Custom auto-configuration classes require tested metadata and ordering.

**Practical Order/Invoice scenario:** The lab uses one @SpringBootApplication and a small configuration-properties record.

**Common interview trap:** An annotation is configuration metadata interpreted by the relevant Spring infrastructure. Merely adding an annotation does not automatically provide thread safety, distributed consistency or an operationally correct integration. Always identify the executing proxy/container/HTTP layer and its scope.

**Follow-up interview question:** When would a library ship its own AutoConfiguration.imports entry?

**How to verify:** Start from the [Chapter 16 Maven project](../../examples/ch16-spring-boot-deep-dive/README.md); add a failing input, a slice/integration test, and inspect the actual request or bean lifecycle before drawing conclusions.

---

### Q453. Compare @Value and @ConfigurationProperties and how validation is performed.

**Answer and internals:** @Value reads individual expressions/properties; @ConfigurationProperties binds a type-safe prefix to a JavaBean/record/constructor-bound object, ideal for related settings. @Validated with Jakarta Bean Validation constraints can fail startup on invalid configuration when validation infrastructure is present. Constructor-bound records provide immutable settings. Do not put secrets in logs or Actuator environment responses.

**Practical Order/Invoice scenario:** InvoiceSettings is @ConfigurationProperties(prefix="app.invoice") and @Validated; YAML sets prefix INV-.

**Common interview trap:** An annotation is configuration metadata interpreted by the relevant Spring infrastructure. Merely adding an annotation does not automatically provide thread safety, distributed consistency or an operationally correct integration. Always identify the executing proxy/container/HTTP layer and its scope.

**Follow-up interview question:** How would you rotate a credential when beans normally bind their settings only at startup?

**How to verify:** Start from the [Chapter 16 Maven project](../../examples/ch16-spring-boot-deep-dive/README.md); add a failing input, a slice/integration test, and inspect the actual request or bean lifecycle before drawing conclusions.

---

### Q454. How do properties and profiles override one another?

**Answer and internals:** Boot composes multiple ordered PropertySources: packaged defaults, profile-specific files, environment variables, system properties and command-line arguments (precise precedence is version-dependent). Profiles group environment-specific configuration, not separate compiled binaries. Bind settings and validate startup assumptions rather than hardcoding passwords. Avoid keeping production secrets in Git.

**Practical Order/Invoice scenario:** application.yml is suitable for development defaults, production should use secret management and environment overrides.

**Common interview trap:** An annotation is configuration metadata interpreted by the relevant Spring infrastructure. Merely adding an annotation does not automatically provide thread safety, distributed consistency or an operationally correct integration. Always identify the executing proxy/container/HTTP layer and its scope.

**Follow-up interview question:** How do you debug a property value that differs locally and in Kubernetes?

**How to verify:** Start from the [Chapter 16 Maven project](../../examples/ch16-spring-boot-deep-dive/README.md); add a failing input, a slice/integration test, and inspect the actual request or bean lifecycle before drawing conclusions.

---

### Q455. What do @Profile and @ConditionalOnProperty really mean?

**Answer and internals:** @Profile restricts bean/configuration registration to active profiles; @ConditionalOnProperty checks an Environment property and its configured value/matchIfMissing behavior. Conditional beans are decided at context registration/startup, not usually selected afresh for each request. Avoid creating divergent business semantics under ambiguous active profiles.

**Practical Order/Invoice scenario:** Enable a test-only fake connector using an explicit local profile, or a configured conditional with a safe default.

**Common interview trap:** An annotation is configuration metadata interpreted by the relevant Spring infrastructure. Merely adding an annotation does not automatically provide thread safety, distributed consistency or an operationally correct integration. Always identify the executing proxy/container/HTTP layer and its scope.

**Follow-up interview question:** Why could a missing environment property accidentally create a real external client?

**How to verify:** Start from the [Chapter 16 Maven project](../../examples/ch16-spring-boot-deep-dive/README.md); add a failing input, a slice/integration test, and inspect the actual request or bean lifecycle before drawing conclusions.

---

### Q456. How should you troubleshoot a failing Boot startup or conflicting auto-configuration?

**Answer and internals:** Start from the primary causal exception in the startup failure report, enable the condition evaluation report (--debug / appropriate actuator visibility), inspect package scanning, candidate beans, missing classpath entries, properties and validation failures. Distinguish a bean definition conflict from an unresolved injection, missing DB driver or a failed initialization hook. Avoid fixing issues by broadening component scanning or disabling all conditions without evidence.

**Practical Order/Invoice scenario:** Compare why @ConfigurationProperties validation fails early versus a database connection refused at startup.

**Common interview trap:** An annotation is configuration metadata interpreted by the relevant Spring infrastructure. Merely adding an annotation does not automatically provide thread safety, distributed consistency or an operationally correct integration. Always identify the executing proxy/container/HTTP layer and its scope.

**Follow-up interview question:** When should management endpoints be exposed only on an internal network?

**How to verify:** Start from the [Chapter 16 Maven project](../../examples/ch16-spring-boot-deep-dive/README.md); add a failing input, a slice/integration test, and inspect the actual request or bean lifecycle before drawing conclusions.

---

## Learn-by-doing exercise

Draw the diagram without looking. Implement the relevant annotation in the Invoice lab, run `mvn -B -ntp -f examples/ch16-spring-boot-deep-dive/pom.xml verify`, and describe both the successful behavior and an error or concurrency boundary. The code lab exercises selected annotations; not every conceptual question is separately executable.

**Reference:** [Official Spring Boot documentation](https://docs.spring.io/spring-boot/reference/) · [Spring Framework core reference](https://docs.spring.io/spring-framework/reference/core/beans/).
