# 07 — Spring Security, OAuth2, JWT and Method Authorization

[Chapter 16 overview](README.md) · [Executable Boot 3.5 lab](../../examples/ch16-spring-boot-deep-dive/README.md) · [Spring/Hibernate foundations](../09-transactions-jpa-sql.md)

**Topics:** Q475–Q480. Version-specific notes identify differences in Spring Boot 3.5 vs 4.0; examples use Boot 3.5.0 and Java 17.

## Architecture / execution model

```mermaid
sequenceDiagram
 participant U as API Client
 participant F as SecurityFilterChain
 participant J as JWT Decoder
 participant A as AuthorizationManager
 participant C as InvoiceController
 participant DB as Tenant-aware Service
 U->>F: GET /api/invoices/INV-1 (Bearer JWT)
 F->>J: signature + exp + issuer + audience validation
 J-->>F: authenticated principal
 F->>A: request authorization
 alt Unauthorized or forbidden
  A-->>U: 401 or 403
 else Allowed
  A->>C: invoke HTTP handler
  C->>DB: enforce resource tenant ownership
  DB-->>U: authorized invoice
 end
```

## Deep interview questions and answers

### Q475. What is SecurityFilterChain and why is WebSecurityConfigurerAdapter no longer used?

**Answer with internals:** Modern Spring Security builds one or more SecurityFilterChain beans, typically through HttpSecurity configuration; the old WebSecurityConfigurerAdapter was removed. Filters establish a SecurityContext, authenticate credentials and authorize requests before MVC handler invocation. Ordering is critical: use a trusted principal instead of blindly trusting tenant headers. The Chapter 16 executable demo deliberately does not include Spring Security starter and is not a secured production API.

**Order/Invoice project illustration:** An invoice API requires authentication before reaching a tenant-scoped business service.

**Production caveat:** Application framework features do not eliminate the need for correct transaction boundaries, authorization, data integrity, bounded resources, tests and observability. Be precise about guarantees and which component actually enforces them.

**Follow-up challenge:** Why does permitAll for health endpoints differ from ignoring the entire security filter chain?

**Hands-on verification:** Adapt the [Chapter 16 Spring Boot lab](../../examples/ch16-spring-boot-deep-dive/README.md). Build a failing-case test and explain the result, not just the annotation name.

---

### Q476. How does OAuth2 Resource Server validate JWT access tokens?

**Answer with internals:** A Resource Server uses a JwtDecoder to validate signature against trusted keys and claims such as expiry, issuer and (when configured) audience, then maps authorities/scopes to an Authentication. A JWT is not encrypted merely because it is signed; avoid embedding secrets or relying on client-controlled tenant claims without issuer trust and resource ownership checks. Rotation of public signing keys needs careful caching and refresh behavior.

**Order/Invoice project illustration:** Government invoice query endpoint requires issuer-scoped invoice:read, but must still verify the requested invoice belongs to the authorized tenant.

**Production caveat:** Application framework features do not eliminate the need for correct transaction boundaries, authorization, data integrity, bounded resources, tests and observability. Be precise about guarantees and which component actually enforces them.

**Follow-up challenge:** Which claims must you validate beyond verifying the cryptographic signature?

**Hands-on verification:** Adapt the [Chapter 16 Spring Boot lab](../../examples/ch16-spring-boot-deep-dive/README.md). Build a failing-case test and explain the result, not just the annotation name.

---

### Q477. What is the difference among authentication, authorization, 401 and 403?

**Answer with internals:** Authentication establishes who the caller is, while authorization checks whether that identity may perform the action on a specific resource. Typically 401 means missing/invalid credentials, and 403 means an authenticated principal lacks authority, with protocol nuances. @PreAuthorize adds method-level checks through managed interception but does not replace database row-level tenant scoping. Never rely exclusively on frontend role controls.

**Order/Invoice project illustration:** A valid JWT for Tenant A must not fetch Tenant B invoice merely by changing the path.

**Production caveat:** Application framework features do not eliminate the need for correct transaction boundaries, authorization, data integrity, bounded resources, tests and observability. Be precise about guarantees and which component actually enforces them.

**Follow-up challenge:** How would you test BOLA/IDOR attacks with a second tenant's token?

**Hands-on verification:** Adapt the [Chapter 16 Spring Boot lab](../../examples/ch16-spring-boot-deep-dive/README.md). Build a failing-case test and explain the result, not just the annotation name.

---

### Q478. How do @PreAuthorize, @EnableMethodSecurity and proxy bypass interact?

**Answer with internals:** @EnableMethodSecurity enables method authorization infrastructure; @PreAuthorize expressions evaluate authority and method arguments on eligible proxied invocations. As with other proxy-based advice, self-invocation can bypass method-level interception in common arrangements. Secure at trust boundaries and use service/data ownership checks, not only annotations. Parameter names and expressions need tests to prevent unexpected resolution changes.

**Order/Invoice project illustration:** @PreAuthorize("hasAuthority('SCOPE_invoice:read')") is relevant but tenant ownership requires a separate trusted check.

**Production caveat:** Application framework features do not eliminate the need for correct transaction boundaries, authorization, data integrity, bounded resources, tests and observability. Be precise about guarantees and which component actually enforces them.

**Follow-up challenge:** Why would a controller-level role check be insufficient for document IDs?

**Hands-on verification:** Adapt the [Chapter 16 Spring Boot lab](../../examples/ch16-spring-boot-deep-dive/README.md). Build a failing-case test and explain the result, not just the annotation name.

---

### Q479. CSRF vs CORS: are either equivalent to authentication?

**Answer with internals:** CORS is a browser cross-origin access policy driven by response headers and preflights, not server authorization; a non-browser client ignores it. CSRF protection addresses browsers automatically sending ambient credentials (typically cookies). Stateless bearer-token APIs often use a different CSRF threat model, but disabling CSRF without understanding cookies/session flows is unsafe. Configure allowed origins, credentials and security headers explicitly.

**Order/Invoice project illustration:** Browser invoice administration using session cookies has different CSRF requirements than a mobile client using bearer tokens.

**Production caveat:** Application framework features do not eliminate the need for correct transaction boundaries, authorization, data integrity, bounded resources, tests and observability. Be precise about guarantees and which component actually enforces them.

**Follow-up challenge:** Why can wildcard CORS origins with credentials be a security problem?

**Hands-on verification:** Adapt the [Chapter 16 Spring Boot lab](../../examples/ch16-spring-boot-deep-dive/README.md). Build a failing-case test and explain the result, not just the annotation name.

---

### Q480. What are password encoding, secrets management and mTLS service-to-service security?

**Answer with internals:** For user passwords use adaptive one-way hashes such as Argon2/bcrypt via PasswordEncoder, not reversible encryption or plain SHA-256. Store service secrets in a secret manager rather than YAML/Git. mTLS authenticates client and server certificates at transport level but does not replace per-operation authorization. Workload identity, OAuth2 client credentials and audience-bound tokens have separate trust roles.

**Order/Invoice project illustration:** A Spring Boot invoice service calling a government gateway needs vault-managed credentials and controlled access by service identity.

**Production caveat:** Application framework features do not eliminate the need for correct transaction boundaries, authorization, data integrity, bounded resources, tests and observability. Be precise about guarantees and which component actually enforces them.

**Follow-up challenge:** How would you rotate credentials and certificates without interrupting all requests?

**Hands-on verification:** Adapt the [Chapter 16 Spring Boot lab](../../examples/ch16-spring-boot-deep-dive/README.md). Build a failing-case test and explain the result, not just the annotation name.

---

## Practice checklist

Explain the diagram from HTTP entry to DB/broker/provider boundary, identify failure paths and stateful dependencies, and answer all six questions without notes. Use `mvn -B -ntp -f examples/ch16-spring-boot-deep-dive/pom.xml verify`. Tests cover selected behavior in the example, not every point above.

**Primary documentation:** [Spring Boot reference](https://docs.spring.io/spring-boot/reference/) · [Spring Framework reference](https://docs.spring.io/spring-framework/reference/) · [Spring Security reference](https://docs.spring.io/spring-security/reference/).
