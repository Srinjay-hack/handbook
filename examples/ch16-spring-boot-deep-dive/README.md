# Chapter 16 — Spring Boot Deep Dive (Java 17 lab)

[Read the Chapter 16 interviews](../../chapters/16-spring-boot-deep-dive/README.md) · [Existing Chapter 08](../../chapters/08-spring-core-spring-boot.md)

**Runtime version:** Spring Boot **3.5.0** and Java **17**. The reference material additionally describes version differences for Boot 4 and Spring Framework 7. This is a runnable *training service*, not a production invoice or payment system.

### Run locally

```bash
mvn -B -ntp -f examples/ch16-spring-boot-deep-dive/pom.xml verify
mvn -f examples/ch16-spring-boot-deep-dive/pom.xml spring-boot:run
```

```bash
curl -i -X POST http://localhost:8080/api/invoices \
  -H 'Content-Type: application/json' \
  -d '{"id":"42","amountMinor":1500}'
curl -i http://localhost:8080/api/invoices/INV-42
curl -i http://localhost:8080/actuator/health
```

### Concepts demonstrated

- `@SpringBootApplication`, `@ConfigurationPropertiesScan`, `@ConfigurationProperties`, `@Validated` and `@NotBlank`.
- Constructor injection with `@Service`, `@RestController`, `@RequestMapping`, `@PostMapping`, `@GetMapping`, `@RequestBody`, `@PathVariable`, `@Valid`.
- `@Entity`, `@Id`, `@Version`, Spring Data `JpaRepository`, `@Transactional` and `@Transactional(readOnly = true)`.
- `@RestControllerAdvice`, `@ExceptionHandler`, `@ResponseStatus`, `ProblemDetail` and Actuator health.
- `@SpringBootTest` + MockMvc, `@WebMvcTest` + `@MockitoBean`, `@DataJpaTest`.

### Explicit boundaries

H2 `ddl-auto: create-drop` is for demonstrations only. Production database schemas need reviewed Flyway/Liquibase migrations, PostgreSQL integration tests, authentication/authorization, auditing, tenant isolation and structured observability. The `existsById` check is *not* sufficient for race-free duplicate prevention; the database key is authoritative. `@Transactional` covers only the configured local transaction manager; it does not atomically commit Kafka/ActiveMQ/HTTP side effects. The `@Version` field illustrates optimistic locking, but the lab doesn't implement concurrent updates or retry workflows. `@Valid` checks request invariants but does not provide access control.
