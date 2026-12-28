# 10. Granular SDE II Java interview question bank

486 numbered questions and exercises across 16 chapters (278 original Java/LLD/HLD + 120 DSA + 40 design patterns + 48 Spring Boot deep dive). Start with P0; mark a question complete only after answering aloud, explaining internals and handling a follow-up. P1 modern Java questions are useful for version-specific roles. Use the existing eight-week roadmap to sequence the work; do not treat every item as equally urgent.

## Core Java: OOP and dispatch (P0)

- [ ] Q001. How does JVM dynamic dispatch select an implementation?

- [ ] Q002. Can an override omit @Override, and what bug does the annotation catch?

- [ ] Q003. Can a subclass overload rather than override an inherited method accidentally?

- [ ] Q004. How do declared and runtime types affect overloaded calls?

- [ ] Q005. Can an override change return type, visibility or checked exceptions?

- [ ] Q006. Why are static methods hidden rather than overridden?

- [ ] Q007. Can private methods be overridden? What about package-private methods across packages?

- [ ] Q008. What happens if a superclass constructor invokes an overridable method?

- [ ] Q009. How do interface default methods resolve a diamond conflict?

- [ ] Q010. When should an abstract class be preferred over an interface?

- [ ] Q011. Can an interface contain private, static and default methods?

- [ ] Q012. How does composition improve testability compared with inheritance?

- [ ] Q013. Explain LSP using an example where inheritance violates it.

- [ ] Q014. How do final classes, sealed classes and records constrain inheritance?

- [ ] Q015. What is the initialization order of static blocks, instance blocks and constructors?

## Object model, strings, exceptions and generics (P0)

- [ ] Q016. What is Java pass-by-value when the argument is an object reference?

- [ ] Q017. How do ==, equals and identityHashCode differ?

- [ ] Q018. What properties must equals satisfy, and how can inheritance break symmetry?

- [ ] Q019. Why must equal objects have equal hash codes but not vice versa?

- [ ] Q020. How would you implement an immutable class containing a mutable List?

- [ ] Q021. What is the string pool and how does intern work?

- [ ] Q022. When do string concatenation and StringBuilder differ in allocation cost?

- [ ] Q023. Why is String immutable, and what benefits does that provide?

- [ ] Q024. How do boxing, unboxing and Integer caching affect equality?

- [ ] Q025. When can unboxing throw NullPointerException?

- [ ] Q026. How do BigDecimal.equals and compareTo differ for monetary amounts?

- [ ] Q027. What happens when finally returns or throws?

- [ ] Q028. How does try-with-resources order resource closure and suppressed exceptions?

- [ ] Q029. When should an exception be checked versus unchecked?

- [ ] Q030. How does type erasure affect runtime generic types?

- [ ] Q031. Why is List<Integer> not a subtype of List<Number>?

- [ ] Q032. Explain PECS with a method that copies elements between collections.

- [ ] Q033. What is heap pollution and why are generic varargs risky?

- [ ] Q034. How do reflection, annotations and dynamic proxies work?

- [ ] Q035. How do shallow and deep copies differ for nested objects?

## Collections internals (P0)

- [ ] Q036. Trace HashMap put from hash calculation through bucket selection and insertion.

- [ ] Q037. Why does HashMap use power-of-two capacities in common OpenJDK implementations?

- [ ] Q038. How do load factor, threshold and resizing interact?

- [ ] Q039. When can a collision chain become a tree bin, and why does capacity matter?

- [ ] Q040. What happens when a key's hash-relevant field changes after insertion?

- [ ] Q041. How does HashSet use hashing to enforce uniqueness?

- [ ] Q042. Why does TreeSet treat compare(a,b)==0 as duplicate?

- [ ] Q043. How does LinkedHashMap maintain insertion or access order?

- [ ] Q044. Compare ArrayList growth and LinkedList traversal costs.

- [ ] Q045. Why is ArrayDeque generally preferred to Stack for LIFO operations?

- [ ] Q046. How does PriorityQueue maintain heap order, and is iteration sorted?

- [ ] Q047. What is the difference between Iterator.remove and collection.remove during iteration?

- [ ] Q048. Why is fail-fast detection not a concurrency guarantee?

- [ ] Q049. Compare unmodifiable views, immutable copies and fixed-size Arrays.asList.

- [ ] Q050. How does ConcurrentHashMap differ from synchronizedMap?

- [ ] Q051. How did ConcurrentHashMap change between Java 7 and Java 8?

- [ ] Q052. How do computeIfAbsent and putIfAbsent support atomic per-key operations?

- [ ] Q053. Why does ConcurrentHashMap reject null keys and values?

- [ ] Q054. What is weakly consistent iteration?

- [ ] Q055. When is CopyOnWriteArrayList appropriate?

- [ ] Q056. Compare blocking, concurrent and ordinary queues.

- [ ] Q057. How would you implement a bounded LRU cache with eviction?

- [ ] Q058. When is WeakHashMap useful, and what can prevent key collection?

- [ ] Q059. How would you choose between HashMap, TreeMap and EnumMap?

## Java 8 functional programming (P0)

- [ ] Q060. What makes an interface functional?

- [ ] Q061. How do Predicate, Function, Consumer and Supplier differ?

- [ ] Q062. What does effectively final mean for lambda capture?

- [ ] Q063. How do lambda this and anonymous-class this differ?

- [ ] Q064. How do method references resolve overloaded methods?

- [ ] Q065. Why are streams lazy and single-use?

- [ ] Q066. How do map, flatMap and mapMulti differ?

- [ ] Q067. What is short-circuiting and why can peek be unreliable for side effects?

- [ ] Q068. How do encounter order and forEachOrdered differ?

- [ ] Q069. What makes a reduction associative and safe in parallel?

- [ ] Q070. How do collector supplier, accumulator, combiner and finisher work?

- [ ] Q071. How does groupingBy differ from groupingByConcurrent?

- [ ] Q072. How do you resolve duplicate keys with Collectors.toMap?

- [ ] Q073. Compare reduce and collect for mutable accumulation.

- [ ] Q074. When can parallel streams be slower or unsafe?

- [ ] Q075. What happens if you modify a stream source during traversal?

- [ ] Q076. Compare Optional.orElse and orElseGet.

- [ ] Q077. Why should Optional generally not be used as an entity field?

- [ ] Q078. How do primitive streams reduce boxing?

- [ ] Q079. Compare Collectors.toList, toUnmodifiableList and Stream.toList.

## Concurrency and Java Memory Model (P0)

- [ ] Q080. What is a happens-before relationship and how does it establish visibility?

- [ ] Q081. Distinguish atomicity, visibility and ordering.

- [ ] Q082. Why is volatile increment not atomic?

- [ ] Q083. How does synchronized establish mutual exclusion and visibility?

- [ ] Q084. What differs between locking an instance and locking its Class?

- [ ] Q085. What is reentrancy and why does it matter?

- [ ] Q086. Compare synchronized, ReentrantLock and StampedLock.

- [ ] Q087. What are the risks of optimistic reads with StampedLock?

- [ ] Q088. How do wait, notify and notifyAll interact with monitor ownership?

- [ ] Q089. Why should wait be used inside a condition loop?

- [ ] Q090. Compare sleep, wait, join and park.

- [ ] Q091. How do you handle InterruptedException correctly?

- [ ] Q092. What are deadlock, livelock and starvation?

- [ ] Q093. How do you prevent lock-order inversion?

- [ ] Q094. How do CAS and AtomicInteger work? What is the ABA problem?

- [ ] Q095. When is LongAdder preferable to AtomicLong?

- [ ] Q096. What makes double-checked locking safe with volatile?

- [ ] Q097. How do final fields contribute to safe publication?

- [ ] Q098. What is false sharing?

- [ ] Q099. How do ThreadLocal values leak in pooled threads?

- [ ] Q100. How do CountDownLatch, CyclicBarrier, Phaser and Semaphore differ?

- [ ] Q101. How do BlockingQueue implementations differ in capacity and ordering?

- [ ] Q102. How does ThreadPoolExecutor decide whether to queue or create a worker?

- [ ] Q103. What happens with an unbounded queue and maximumPoolSize?

- [ ] Q104. Compare AbortPolicy and CallerRunsPolicy.

- [ ] Q105. How do you size pools for CPU work versus blocking I/O?

- [ ] Q106. How do Future.get and CompletableFuture.join differ?

- [ ] Q107. Compare thenApply, thenCompose and thenCombine.

- [ ] Q108. Compare handle, exceptionally and whenComplete.

- [ ] Q109. How do you add deadlines and cancel work safely?

- [ ] Q110. Which executor runs async CompletableFuture stages by default?

- [ ] Q111. How do ForkJoinPool work stealing and managed blocking work?

- [ ] Q112. How do virtual threads differ from platform threads?

- [ ] Q113. Why should virtual threads not be pooled for reuse?

- [ ] Q114. How would you limit concurrent database requests with virtual threads?

## JVM, GC and performance (P0)

- [ ] Q115. Explain JVM, JRE, JDK and bytecode execution.

- [ ] Q116. What are heap, thread stacks, metaspace and native memory?

- [ ] Q117. What are loading, linking and initialization?

- [ ] Q118. How does parent delegation work and when can it differ?

- [ ] Q119. What causes ClassNotFoundException versus NoClassDefFoundError?

- [ ] Q120. How do JIT compilation, inlining and escape analysis affect performance?

- [ ] Q121. What is a safepoint?

- [ ] Q122. What are GC roots and how is reachability determined?

- [ ] Q123. Compare strong, soft, weak and phantom references.

- [ ] Q124. How do generational collectors exploit object lifetime?

- [ ] Q125. Compare Serial, Parallel, G1 and ZGC trade-offs.

- [ ] Q126. What is a stop-the-world pause?

- [ ] Q127. How can a Java program leak memory despite GC?

- [ ] Q128. How do OutOfMemoryError and StackOverflowError differ?

- [ ] Q129. Why can container RSS exceed Java heap usage?

- [ ] Q130. How do you investigate sudden memory growth without existing dashboards?

- [ ] Q131. How do jcmd, JFR, heap dumps and thread dumps complement each other?

- [ ] Q132. How do you distinguish blocked, waiting and runnable threads in a dump?

- [ ] Q133. What would cause excessive allocation and GC pressure?

- [ ] Q134. How would you validate a latency optimization without misleading microbenchmarks?

## Modern Java 9–25 (P1)

- [ ] Q135. Java 9: how do module exports and opens differ?

- [ ] Q136. Java 9: how do List.of and Arrays.asList differ for nulls and mutability?

- [ ] Q137. Java 10: what are the limits of local var inference?

- [ ] Q138. Java 11: how does HttpClient support synchronous and asynchronous calls?

- [ ] Q139. Java 12: what does Collectors.teeing combine?

- [ ] Q140. Java 13–14: how did switch expressions evolve, and when is yield needed?

- [ ] Q141. Java 15: how do text blocks handle indentation?

- [ ] Q142. Java 16: when are records unsuitable, and are they deeply immutable?

- [ ] Q143. Java 16: what is flow scoping for instanceof pattern variables?

- [ ] Q144. Java 17: how do sealed, non-sealed and final subclasses interact?

- [ ] Q145. Java 18: what changes when UTF-8 becomes the default charset?

- [ ] Q146. Java 19–21: how did virtual threads progress from preview to final?

- [ ] Q147. Java 20–25: how do scoped values evolve, and how do they differ from ThreadLocal?

- [ ] Q148. Java 21: how does exhaustive pattern matching for switch work?

- [ ] Q149. Java 21: what are sequenced collections?

- [ ] Q150. Java 22: what are unnamed variables and patterns?

- [ ] Q151. Java 22: how does the Foreign Function & Memory API differ from JNI?

- [ ] Q152. Java 23–24: what problem do stream gatherers solve?

- [ ] Q153. Java 24: how did monitor synchronization change virtual-thread pinning?

- [ ] Q154. Java 25: what are flexible constructor bodies and their restrictions?

- [ ] Q155. Java 25: what are compact source files and instance main methods?

- [ ] Q156. Java 25: what are module import declarations?

- [ ] Q157. Java 25: why is structured concurrency still a preview feature?

- [ ] Q158. How would you migrate a Spring service from Java 8 to 17 or 21 safely?

## Spring Core and Boot (P0)

- [ ] Q159. What happens from SpringApplication.run to application readiness?

- [ ] Q160. How do BeanFactory and ApplicationContext differ?

- [ ] Q161. How are bean definitions discovered and instantiated?

- [ ] Q162. Explain bean lifecycle callbacks and BeanPostProcessor.

- [ ] Q163. How do constructor, setter and field injection differ?

- [ ] Q164. How do @Primary and @Qualifier resolve ambiguity?

- [ ] Q165. How do singleton and prototype scopes interact?

- [ ] Q166. How do request-scoped beans work inside singleton services?

- [ ] Q167. How do circular dependencies arise and how would you remove them?

- [ ] Q168. What distinguishes @Component, @Service and @Repository?

- [ ] Q169. What does @Configuration proxying change for @Bean method calls?

- [ ] Q170. How do JDK proxies and subclass proxies differ?

- [ ] Q171. Why can self-invocation bypass Spring AOP?

- [ ] Q172. What does @SpringBootApplication combine?

- [ ] Q173. How do auto-configuration imports and conditional annotations work?

- [ ] Q174. How do you debug why an auto-configured bean was not created?

- [ ] Q175. How do profiles and property-source precedence work?

- [ ] Q176. Compare @Value and @ConfigurationProperties.

- [ ] Q177. Trace an HTTP request through DispatcherServlet to a controller.

- [ ] Q178. Compare servlet filters, interceptors and controller advice.

- [ ] Q179. How do @Valid and @Validated differ?

- [ ] Q180. How do you return consistent API errors without exposing internals?

- [ ] Q181. How does Jackson map JSON to immutable DTOs?

- [ ] Q182. How do you secure Actuator endpoints and implement readiness checks?

- [ ] Q183. What is the difference between @WebMvcTest, @DataJpaTest and @SpringBootTest?

- [ ] Q184. When should you use Testcontainers rather than mocks?

- [ ] Q185. How do Spring MVC and WebFlux differ, and why is blocking on an event loop harmful?

- [ ] Q186. What is reactive backpressure?

- [ ] Q187. How would you diagnose a suddenly slow Spring Boot endpoint?

## Transactions, SQL and persistence (P0)

- [ ] Q188. What are ACID properties and which failures do they address?

- [ ] Q189. Compare dirty reads, non-repeatable reads and phantom reads.

- [ ] Q190. How do isolation levels differ across database engines?

- [ ] Q191. How do REQUIRED, REQUIRES_NEW and NESTED propagation differ?

- [ ] Q192. When does Spring roll back checked and unchecked exceptions?

- [ ] Q193. Why can @Transactional on self-invocation fail?

- [ ] Q194. What happens if a transactional method catches an exception?

- [ ] Q195. Why should external network calls usually not hold a DB transaction open?

- [ ] Q196. How do optimistic and pessimistic locks differ?

- [ ] Q197. How do you detect and resolve database row-lock contention?

- [ ] Q198. How does JPA dirty checking work?

- [ ] Q199. What are transient, managed, detached and removed entity states?

- [ ] Q200. How do flush and commit differ?

- [ ] Q201. How does lazy loading cause N+1 queries?

- [ ] Q202. Compare fetch joins, entity graphs and batch fetching.

- [ ] Q203. How do cascade and orphanRemoval differ?

- [ ] Q204. How do composite indexes and leftmost-prefix rules work?

- [ ] Q205. How would you read an execution plan for a slow query?

- [ ] Q206. Compare offset and keyset pagination.

- [ ] Q207. Write SQL for the second distinct highest salary, including ties.

- [ ] Q208. How do unique constraints support idempotent inserts?

## Messaging, distributed systems and security (P0)

- [ ] Q209. Compare a queue and a topic in JMS.

- [ ] Q210. How do Kafka topics, partitions, offsets and consumer groups interact?

- [ ] Q211. What ordering guarantees exist within and across partitions?

- [ ] Q212. How do rebalances affect consumer processing?

- [ ] Q213. What happens if processing succeeds but offset commit fails?

- [ ] Q214. How do at-most-once, at-least-once and exactly-once semantics differ?

- [ ] Q215. What can Kafka transactions guarantee and what external effects remain outside them?

- [ ] Q216. How do retries, exponential backoff, jitter and DLQs interact?

- [ ] Q217. How do you design an idempotent payment or invoice consumer?

- [ ] Q218. How does the transactional outbox prevent dual-write inconsistency?

- [ ] Q219. Compare choreography and orchestration in Saga.

- [ ] Q220. How do timeouts, circuit breakers and bulkheads prevent cascading failure?

- [ ] Q221. How do you diagnose rising Kafka consumer lag?

- [ ] Q222. How would you investigate an ActiveMQ consumer blocked on a large file?

- [ ] Q223. What are cache-aside, write-through and cache invalidation trade-offs?

- [ ] Q224. How do you prevent a cache stampede?

- [ ] Q225. How do API gateway rate limits differ from application concurrency limits?

- [ ] Q226. Compare authentication and authorization.

- [ ] Q227. How do OAuth2 client credentials, scopes and JWT validation work?

- [ ] Q228. How do you handle key rotation and token expiry?

## Code-output and hands-on drills (P0)

- [ ] Q229. Predict dispatch for Parent p = new Child() when both declare instance and static methods with identical signatures.

- [ ] Q230. Predict overload selection for f(Object), f(String) and f(null).

- [ ] Q231. Predict whether an override declaring a broader checked exception compiles.

- [ ] Q232. Predict equality for two new String objects and their interned values.

- [ ] Q233. Predict equality for boxed 127 and 128; explain why relying on identity is wrong.

- [ ] Q234. Predict the result when a mutable HashMap key is modified after put.

- [ ] Q235. Predict what happens when Arrays.asList receives add versus set.

- [ ] Q236. Predict what happens when a stream is consumed twice.

- [ ] Q237. Predict when Optional.orElse invokes an expensive fallback.

- [ ] Q238. Predict the return value when try returns 1 and finally returns 2.

- [ ] Q239. Implement a generic linked list with insert and delete by position.

- [ ] Q240. Implement an immutable invoice DTO with defensive copies.

- [ ] Q241. Implement a thread-safe TTL cache and discuss cleanup.

- [ ] Q242. Implement alternating odd/even printing with two threads.

- [ ] Q243. Implement a bounded producer-consumer queue with graceful shutdown.

- [ ] Q244. Implement an atomic inventory reservation and test concurrent requests.

- [ ] Q245. Use streams to find first unique character, group employees by department and find second distinct salary.

- [ ] Q246. Implement a custom collector or gatherer and explain its constraints.

- [ ] Q247. Build a Spring REST endpoint with validation, exception mapping and integration tests.

- [ ] Q248. Implement an idempotent consumer and test duplicate delivery.

## LLD and system-design follow-ups (P0)

- [ ] Q249. Design a payment strategy registry supporting multiple payment providers.

- [ ] Q250. Design a parking lot with extensible allocation and pricing.

- [ ] Q251. Design a workflow engine with sequential and parallel task execution.

- [ ] Q252. Design a snapshot-aware key-value store with historical reads.

- [ ] Q253. Design a job scheduler with timeout and eviction.

- [ ] Q254. Design a database-backed service with a strict concurrent-read quota.

- [ ] Q255. Design a ticket booking service that prevents double booking.

- [ ] Q256. Design a multi-store food ordering system with consistent stock reservations.

- [ ] Q257. Design a notification service with retry and channel adapters.

- [ ] Q258. Design a music player with shuffle without repeats and playback history.

- [ ] Q259. Design a distributed pub-sub service with subscription and delivery semantics.

- [ ] Q260. Design an invoice submission pipeline with audit history and deduplication.

- [ ] Q261. Design a rate limiter and explain local versus distributed state.

- [ ] Q262. Design an LRU/TTL cache and explain synchronization choices.

- [ ] Q263. For each design, identify invariants, interfaces, data model, concurrency hazards, failure recovery and test cases.

# 11. Internet research and company interview patterns

Candidate reports are anecdotal, role-specific and not official question banks. The questions above are original practice prompts synthesized from reported themes and expanded into follow-ups; they are not verbatim transcripts or claims that every question was asked at every company.

- [Trip Jack, SDE II Java backend, March 2026](https://leetcode.com/discuss/post/7651537/trip-jack-sde-2-interview-experience-mar-4vnz/): map concurrency, equality, garbage collection, SQL locking, messaging and thread coordination.

- [Walmart, Software Engineer 3, March 2025](https://leetcode.com/discuss/post/6492160/Walmart-or-Software-Engineer-3-or-Bengaluru-or-Offer/): functional Java, asynchronous execution, workflow design and Kafka.

- [Walmart, SDE II, 4+ years](https://interviewexperiences.in/experience/walmart/walmart-sde-2-4-yoe): JVM troubleshooting and concurrent programming.

- [Microsoft, SDE II, Bengaluru, 2021](https://leetcode.com/discuss/post/1446570/microsoft-sde2-bengaluru-august-2021/): concurrent service design, historical state and scheduling.

- [Oracle, SMTS / SDE II-level](https://leetcode.com/discuss/post/7348868/): Java/Spring, algorithms, SQL and booking concurrency.

- [Intuit, SDE II, 2022](https://leetcode.com/discuss/post/2004534/): abstraction, collection internals and generic data structures.

- [EPAM, senior engineer, 5 years, 2024](https://leetcode.com/discuss/post/6203677/EPAM-or-Senior-Software-Engineer-or-5-YOE-or-Bangalore-or-27th-Dec-2024/): stream exercises, cache design, JVM and concurrent collections.

- [Tekion, SDE II, March 2026](https://leetcode.com/discuss/post/7774031/): messaging diagnosis, duplicate-payment prevention and data modeling.

- [Nykaa, SDE II, March 2026](https://leetcode.com/discuss/post/7773726/): implementation-oriented design and concurrent inventory.

- [Yes Madam, SDE II, January 2026](https://leetcode.com/discuss/post/7649722/yes-madam-interview-experience-sde-2-jan-6bvb/): Spring lifecycle, Java internals, latency and LLD.

- [Syfe, SDE II, January 2026](https://leetcode.com/discuss/post/7592843/): algorithms and concurrent object-oriented design.

For Google/Amazon and other generalist SDE II loops, use this bank alongside timed DSA, system design and behavioral preparation; Java framework trivia is not necessarily tested. No public sample can establish coverage of every company.

Technical verification references: [Java 25 API](https://docs.oracle.com/en/java/javase/25/docs/api/), [Java Language Specification](https://docs.oracle.com/javase/specs/jls/se25/html/index.html), [OpenJDK JEP index](https://openjdk.org/jeps/0), [Spring Framework reference](https://docs.spring.io/spring-framework/reference/), [Spring Boot reference](https://docs.spring.io/spring-boot/reference/), [Kafka documentation](https://kafka.apache.org/documentation/).


## High-Level Design (HLD) systems and architecture (P0/P1)

Original questions Q001–Q263 are supplemented by 15 HLD deep dives. Follow the [Chapter 13 capacity and architecture guide](chapters/13-hld/README.md). Mark as complete only after defending sizing assumptions, trade-offs, data invariants and failure recovery.

- [ ] Q264. Design URL Shortener: derive functional/nonfunctional requirements, traffic/storage estimates, architecture, APIs, data model, consistency, scaling, resilience and security. [Full design](chapters/13-hld/01-url-shortener.md)

- [ ] Q265. Design Distributed API Rate Limiter: derive functional/nonfunctional requirements, traffic/storage estimates, architecture, APIs, data model, consistency, scaling, resilience and security. [Full design](chapters/13-hld/02-distributed-rate-limiter.md)

- [ ] Q266. Design Notification Platform (Email / SMS / Push): derive functional/nonfunctional requirements, traffic/storage estimates, architecture, APIs, data model, consistency, scaling, resilience and security. [Full design](chapters/13-hld/03-notification-platform.md)

- [ ] Q267. Design B2B Order Management: derive functional/nonfunctional requirements, traffic/storage estimates, architecture, APIs, data model, consistency, scaling, resilience and security. [Full design](chapters/13-hld/04-order-management.md)

- [ ] Q268. Design Large-Scale Invoice Processing and Government API Integration: derive functional/nonfunctional requirements, traffic/storage estimates, architecture, APIs, data model, consistency, scaling, resilience and security. [Full design](chapters/13-hld/05-invoice-processing.md)

- [ ] Q269. Design Payment Platform and Ledger: derive functional/nonfunctional requirements, traffic/storage estimates, architecture, APIs, data model, consistency, scaling, resilience and security. [Full design](chapters/13-hld/06-payment-platform.md)

- [ ] Q270. Design High-Concurrency Ticket Booking: derive functional/nonfunctional requirements, traffic/storage estimates, architecture, APIs, data model, consistency, scaling, resilience and security. [Full design](chapters/13-hld/07-ticket-booking.md)

- [ ] Q271. Design Distributed File Upload and Document Processing: derive functional/nonfunctional requirements, traffic/storage estimates, architecture, APIs, data model, consistency, scaling, resilience and security. [Full design](chapters/13-hld/08-distributed-file-upload.md)

- [ ] Q272. Design API Gateway and Authentication Edge: derive functional/nonfunctional requirements, traffic/storage estimates, architecture, APIs, data model, consistency, scaling, resilience and security. [Full design](chapters/13-hld/09-api-gateway.md)

- [ ] Q273. Design Distributed Cache (Redis-like): derive functional/nonfunctional requirements, traffic/storage estimates, architecture, APIs, data model, consistency, scaling, resilience and security. [Full design](chapters/13-hld/10-distributed-cache.md)

- [ ] Q274. Design Real-Time Chat and Presence: derive functional/nonfunctional requirements, traffic/storage estimates, architecture, APIs, data model, consistency, scaling, resilience and security. [Full design](chapters/13-hld/11-realtime-chat.md)

- [ ] Q275. Design Centralized Logging and Observability: derive functional/nonfunctional requirements, traffic/storage estimates, architecture, APIs, data model, consistency, scaling, resilience and security. [Full design](chapters/13-hld/12-logging-observability.md)

- [ ] Q276. Design E-Commerce Marketplace: derive functional/nonfunctional requirements, traffic/storage estimates, architecture, APIs, data model, consistency, scaling, resilience and security. [Full design](chapters/13-hld/13-ecommerce-marketplace.md)

- [ ] Q277. Design Distributed Job Scheduler: derive functional/nonfunctional requirements, traffic/storage estimates, architecture, APIs, data model, consistency, scaling, resilience and security. [Full design](chapters/13-hld/14-distributed-job-scheduler.md)

- [ ] Q278. Design Kafka-like Distributed Messaging Broker: derive functional/nonfunctional requirements, traffic/storage estimates, architecture, APIs, data model, consistency, scaling, resilience and security. [Full design](chapters/13-hld/15-kafka-like-broker.md)


## Java Data Structures and Algorithms — 120 coding problems (P0)

**Q279–Q398:** 15 curated patterns with code, baseline and optimized reasoning, dry runs, complexity, edge cases, follow-ups and Java 17/JUnit implementations. [Chapter 14 index](chapters/14-dsa/README.md).

### Arrays

- [ ] Q279. Solve Maximum subarray sum in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/01-arrays.md)

- [ ] Q280. Solve Product except self in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/01-arrays.md)

- [ ] Q281. Solve Rotate array right in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/01-arrays.md)

- [ ] Q282. Solve Merge sorted arrays in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/01-arrays.md)

- [ ] Q283. Solve Find missing number in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/01-arrays.md)

- [ ] Q284. Solve Move zeros to end in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/01-arrays.md)

- [ ] Q285. Solve First duplicate value in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/01-arrays.md)

- [ ] Q286. Solve Majority element in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/01-arrays.md)

### Strings

- [ ] Q287. Solve Reverse string by code points in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/02-strings.md)

- [ ] Q288. Solve Valid palindrome ignoring punctuation in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/02-strings.md)

- [ ] Q289. Solve Longest common prefix in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/02-strings.md)

- [ ] Q290. Solve String compression in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/02-strings.md)

- [ ] Q291. Solve Longest substring without repeating characters in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/02-strings.md)

- [ ] Q292. Solve Remove adjacent duplicates in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/02-strings.md)

- [ ] Q293. Solve Parse integer with overflow detection in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/02-strings.md)

- [ ] Q294. Solve Check rotation in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/02-strings.md)

### Hashing

- [ ] Q295. Solve Two sum indices in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/03-hashing.md)

- [ ] Q296. Solve Valid anagram in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/03-hashing.md)

- [ ] Q297. Solve Group anagrams in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/03-hashing.md)

- [ ] Q298. Solve Longest consecutive sequence in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/03-hashing.md)

- [ ] Q299. Solve Subarray sum equals K in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/03-hashing.md)

- [ ] Q300. Solve First unique character index in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/03-hashing.md)

- [ ] Q301. Solve Contains duplicate within K in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/03-hashing.md)

- [ ] Q302. Solve Set intersection sorted in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/03-hashing.md)

### Sliding Window

- [ ] Q303. Solve Maximum sum fixed window in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/04-sliding-window.md)

- [ ] Q304. Solve Minimum length sum at least target in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/04-sliding-window.md)

- [ ] Q305. Solve Longest at most K distinct in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/04-sliding-window.md)

- [ ] Q306. Solve Minimum window containing characters in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/04-sliding-window.md)

- [ ] Q307. Solve Longest ones after K flips in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/04-sliding-window.md)

- [ ] Q308. Solve Find anagram start indices in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/04-sliding-window.md)

- [ ] Q309. Solve Maximum consecutive fruits in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/04-sliding-window.md)

- [ ] Q310. Solve Longest repeating char replacement in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/04-sliding-window.md)

### Two Pointers

- [ ] Q311. Solve Sorted two sum in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/05-two-pointers.md)

- [ ] Q312. Solve Three sum unique triplets in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/05-two-pointers.md)

- [ ] Q313. Solve Container with most water in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/05-two-pointers.md)

- [ ] Q314. Solve Remove duplicates sorted array in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/05-two-pointers.md)

- [ ] Q315. Solve Sort colors in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/05-two-pointers.md)

- [ ] Q316. Solve Trapping rain water in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/05-two-pointers.md)

- [ ] Q317. Solve Valid palindrome after one deletion in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/05-two-pointers.md)

- [ ] Q318. Solve Squares of sorted array in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/05-two-pointers.md)

### Binary Search

- [ ] Q319. Solve Classic binary search in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/06-binary-search.md)

- [ ] Q320. Solve Lower bound in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/06-binary-search.md)

- [ ] Q321. Solve First and last occurrence in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/06-binary-search.md)

- [ ] Q322. Solve Search rotated sorted array in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/06-binary-search.md)

- [ ] Q323. Solve Minimum rotated array in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/06-binary-search.md)

- [ ] Q324. Solve Integer square root in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/06-binary-search.md)

- [ ] Q325. Solve Peak element index in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/06-binary-search.md)

- [ ] Q326. Solve Ship packages within D days in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/06-binary-search.md)

### Stacks & Queues

- [ ] Q327. Solve Valid parentheses in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/07-stacks-queues.md)

- [ ] Q328. Solve Next greater element to right in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/07-stacks-queues.md)

- [ ] Q329. Solve Daily temperatures in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/07-stacks-queues.md)

- [ ] Q330. Solve Evaluate reverse Polish notation in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/07-stacks-queues.md)

- [ ] Q331. Solve Largest rectangle histogram in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/07-stacks-queues.md)

- [ ] Q332. Solve Min stack in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/07-stacks-queues.md)

- [ ] Q333. Solve Queue using two stacks in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/07-stacks-queues.md)

- [ ] Q334. Solve Sliding window maximum in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/07-stacks-queues.md)

### Linked Lists

- [ ] Q335. Solve Reverse singly linked list in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/08-linked-lists.md)

- [ ] Q336. Solve Detect cycle Floyd in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/08-linked-lists.md)

- [ ] Q337. Solve Middle node in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/08-linked-lists.md)

- [ ] Q338. Solve Merge two sorted lists in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/08-linked-lists.md)

- [ ] Q339. Solve Remove nth node from end in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/08-linked-lists.md)

- [ ] Q340. Solve Palindrome linked list in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/08-linked-lists.md)

- [ ] Q341. Solve Intersection of linked lists in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/08-linked-lists.md)

- [ ] Q342. Solve Add two numbers reversed digits in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/08-linked-lists.md)

### Trees

- [ ] Q343. Solve Binary tree maximum depth in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/09-trees.md)

- [ ] Q344. Solve Inorder traversal iterative in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/09-trees.md)

- [ ] Q345. Solve Binary tree level order in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/09-trees.md)

- [ ] Q346. Solve Validate BST range in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/09-trees.md)

- [ ] Q347. Solve Lowest common ancestor BST in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/09-trees.md)

- [ ] Q348. Solve Diameter of binary tree in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/09-trees.md)

- [ ] Q349. Solve Invert binary tree in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/09-trees.md)

- [ ] Q350. Solve Path sum root-to-leaf in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/09-trees.md)

### Heaps

- [ ] Q351. Solve Kth largest element in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/10-heaps.md)

- [ ] Q352. Solve Top K frequent numbers in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/10-heaps.md)

- [ ] Q353. Solve Merge K sorted arrays in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/10-heaps.md)

- [ ] Q354. Solve Median from data stream in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/10-heaps.md)

- [ ] Q355. Solve K closest points to origin in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/10-heaps.md)

- [ ] Q356. Solve Connect ropes minimum cost in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/10-heaps.md)

- [ ] Q357. Solve Last stone weight in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/10-heaps.md)

- [ ] Q358. Solve Smallest range across K lists in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/10-heaps.md)

### Tries

- [ ] Q359. Solve Insert and search word in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/11-tries.md)

- [ ] Q360. Solve Longest common prefix via trie in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/11-tries.md)

- [ ] Q361. Solve Wildcard dictionary dot matches one in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/11-tries.md)

- [ ] Q362. Solve Find words on board in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/11-tries.md)

- [ ] Q363. Solve Replace words by shortest root in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/11-tries.md)

- [ ] Q364. Solve Autocomplete prefix suggestions in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/11-tries.md)

- [ ] Q365. Solve Count distinct substrings in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/11-tries.md)

- [ ] Q366. Solve Longest word with all prefixes in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/11-tries.md)

### Graphs

- [ ] Q367. Solve BFS shortest path unweighted in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/12-graphs.md)

- [ ] Q368. Solve DFS count components in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/12-graphs.md)

- [ ] Q369. Solve Course schedule topological order possible in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/12-graphs.md)

- [ ] Q370. Solve Bipartite graph in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/12-graphs.md)

- [ ] Q371. Solve Dijkstra shortest distance in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/12-graphs.md)

- [ ] Q372. Solve Union-find cycle undirected in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/12-graphs.md)

- [ ] Q373. Solve Number of islands in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/12-graphs.md)

- [ ] Q374. Solve Flood fill in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/12-graphs.md)

### Dynamic Programming

- [ ] Q375. Solve Climbing stairs in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/13-dynamic-programming.md)

- [ ] Q376. Solve House robber in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/13-dynamic-programming.md)

- [ ] Q377. Solve Coin change min coins in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/13-dynamic-programming.md)

- [ ] Q378. Solve Longest increasing subsequence in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/13-dynamic-programming.md)

- [ ] Q379. Solve Longest common subsequence in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/13-dynamic-programming.md)

- [ ] Q380. Solve Unique paths grid in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/13-dynamic-programming.md)

- [ ] Q381. Solve 0/1 knapsack value in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/13-dynamic-programming.md)

- [ ] Q382. Solve Edit distance in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/13-dynamic-programming.md)

### Greedy & Backtracking

- [ ] Q383. Solve Jump game reachability in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/14-greedy-backtracking.md)

- [ ] Q384. Solve Minimum jumps in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/14-greedy-backtracking.md)

- [ ] Q385. Solve Non-overlapping intervals deletions in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/14-greedy-backtracking.md)

- [ ] Q386. Solve Merge overlapping intervals in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/14-greedy-backtracking.md)

- [ ] Q387. Solve Subsets power set in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/14-greedy-backtracking.md)

- [ ] Q388. Solve Generate balanced parentheses in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/14-greedy-backtracking.md)

- [ ] Q389. Solve Permutations of distinct values in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/14-greedy-backtracking.md)

- [ ] Q390. Solve Combination sum reusable choices in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/14-greedy-backtracking.md)

### Bit Manipulation

- [ ] Q391. Solve Single number among pairs in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/15-bit-manipulation.md)

- [ ] Q392. Solve Count set bits in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/15-bit-manipulation.md)

- [ ] Q393. Solve Is power of two in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/15-bit-manipulation.md)

- [ ] Q394. Solve Missing number via XOR in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/15-bit-manipulation.md)

- [ ] Q395. Solve Reverse 32 bits in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/15-bit-manipulation.md)

- [ ] Q396. Solve Hamming distance in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/15-bit-manipulation.md)

- [ ] Q397. Solve Subset masks in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/15-bit-manipulation.md)

- [ ] Q398. Solve Sum without plus in Java: brute-force alternative, optimized implementation, complexity, dry run and edge cases. [Solution](chapters/14-dsa/15-bit-manipulation.md)



## Chapter 15 — Java Design Patterns and SOLID (P0/P1)

**Q399–Q438:** 40 detailed pattern Q&A with Java 17 examples, UML/sequence diagrams, SOLID mapping, Spring Boot contexts and tradeoffs. [Full Chapter 15](chapters/15-design-patterns/README.md).

- [ ] Q399. How does an enum Singleton remain safe under concurrent initialization? [Answer and UML](chapters/15-design-patterns/01-singleton.md)

- [ ] Q400. Is a Spring @Scope("singleton") bean the same as the GoF Singleton? [Answer and UML](chapters/15-design-patterns/01-singleton.md)

- [ ] Q401. When should you avoid Singleton? [Answer and UML](chapters/15-design-patterns/01-singleton.md)

- [ ] Q402. Explain Factory Method vs a simple static factory. [Answer and UML](chapters/15-design-patterns/02-factory-method.md)

- [ ] Q403. How does the pattern satisfy Open/Closed Principle? [Answer and UML](chapters/15-design-patterns/02-factory-method.md)

- [ ] Q404. When would dependency injection make a factory unnecessary? [Answer and UML](chapters/15-design-patterns/02-factory-method.md)

- [ ] Q405. How do Builder and Factory Method differ? [Answer and UML](chapters/15-design-patterns/03-builder.md)

- [ ] Q406. Does using a record automatically create a deeply immutable object? [Answer and UML](chapters/15-design-patterns/03-builder.md)

- [ ] Q407. Where should validation live: builder or constructed object? [Answer and UML](chapters/15-design-patterns/03-builder.md)

- [ ] Q408. Factory Method vs Abstract Factory: what differs? [Answer and UML](chapters/15-design-patterns/04-abstract-factory.md)

- [ ] Q409. How does Abstract Factory help with government API integrations? [Answer and UML](chapters/15-design-patterns/04-abstract-factory.md)

- [ ] Q410. When is the pattern overengineering? [Answer and UML](chapters/15-design-patterns/04-abstract-factory.md)

- [ ] Q411. What is shallow copy vs deep copy? [Answer and UML](chapters/15-design-patterns/05-prototype.md)

- [ ] Q412. Why not use Java Object.clone()? [Answer and UML](chapters/15-design-patterns/05-prototype.md)

- [ ] Q413. How would you copy a complex onboarding template safely between tenants? [Answer and UML](chapters/15-design-patterns/05-prototype.md)

- [ ] Q414. What problem does Adapter solve in Java integration code? [Answer and UML](chapters/15-design-patterns/06-adapter.md)

- [ ] Q415. Adapter vs Facade: which changes an interface? [Answer and UML](chapters/15-design-patterns/06-adapter.md)

- [ ] Q416. How should Adapter handle external API timeout and idempotency? [Answer and UML](chapters/15-design-patterns/06-adapter.md)

- [ ] Q417. How is Decorator different from inheritance? [Answer and UML](chapters/15-design-patterns/07-decorator.md)

- [ ] Q418. Decorator vs Proxy and Spring AOP? [Answer and UML](chapters/15-design-patterns/07-decorator.md)

- [ ] Q419. Why can @Transactional fail on a self-invoked Spring method? [Answer and UML](chapters/15-design-patterns/08-proxy.md)

- [ ] Q420. Proxy vs Adapter vs Decorator? [Answer and UML](chapters/15-design-patterns/08-proxy.md)

- [ ] Q421. Why is Facade useful for Spring Boot controllers? [Answer and UML](chapters/15-design-patterns/09-facade.md)

- [ ] Q422. How does a Facade differ from a distributed Saga orchestrator? [Answer and UML](chapters/15-design-patterns/09-facade.md)

- [ ] Q423. Where is Composite useful beyond a file system? [Answer and UML](chapters/15-design-patterns/10-composite.md)

- [ ] Q424. What LSP and performance traps occur in Composite? [Answer and UML](chapters/15-design-patterns/10-composite.md)

- [ ] Q425. Strategy vs State: why do both use polymorphism? [Answer and UML](chapters/15-design-patterns/11-strategy.md)

- [ ] Q426. How do you implement Strategy selection in Spring Boot? [Answer and UML](chapters/15-design-patterns/11-strategy.md)

- [ ] Q427. Observer vs Kafka publish/subscribe? [Answer and UML](chapters/15-design-patterns/12-observer.md)

- [ ] Q428. How should you handle an observer throwing an exception? [Answer and UML](chapters/15-design-patterns/12-observer.md)

- [ ] Q429. State vs Strategy in an invoice workflow? [Answer and UML](chapters/15-design-patterns/13-state.md)

- [ ] Q430. Why is checking enum.ordinal() incorrect for workflow ordering? [Answer and UML](chapters/15-design-patterns/13-state.md)

- [ ] Q431. Command vs Strategy vs Observer? [Answer and UML](chapters/15-design-patterns/14-command.md)

- [ ] Q432. Can a Command guarantee exactly-once invoice submission? [Answer and UML](chapters/15-design-patterns/14-command.md)

- [ ] Q433. Template Method vs Strategy: inheritance or composition? [Answer and UML](chapters/15-design-patterns/15-template-method.md)

- [ ] Q434. What are dangerous Template Method hooks? [Answer and UML](chapters/15-design-patterns/15-template-method.md)

- [ ] Q435. Where does Chain of Responsibility appear in Spring Boot? [Answer and UML](chapters/15-design-patterns/16-chain-of-responsibility.md)

- [ ] Q436. What ordering pitfalls exist with security filters? [Answer and UML](chapters/15-design-patterns/16-chain-of-responsibility.md)

- [ ] Q437. How does Iterator differ from Stream and paging? [Answer and UML](chapters/15-design-patterns/17-iterator.md)

- [ ] Q438. What happens if a collection changes while iterating? [Answer and UML](chapters/15-design-patterns/17-iterator.md)



## Chapter 16 — Spring Boot Annotations, Internals and Production (P0)

**Q439–Q486:** 48 deep Spring Boot questions, each with an architecture diagram for its module, explanation, Order/Invoice use case, follow-up and testing prompt. [Full Chapter 16](chapters/16-spring-boot-deep-dive/README.md).

- [ ] Q439. What exactly does @SpringBootApplication include, and where should it be placed? [Deep answer](chapters/16-spring-boot-deep-dive/01-bootstrap-and-lifecycle.md)

- [ ] Q440. Differentiate @Component, @Service, @Repository and @Controller. [Deep answer](chapters/16-spring-boot-deep-dive/01-bootstrap-and-lifecycle.md)

- [ ] Q441. Explain BeanFactory vs ApplicationContext vs SpringApplication. [Deep answer](chapters/16-spring-boot-deep-dive/01-bootstrap-and-lifecycle.md)

- [ ] Q442. What are the bean lifecycle phases and @PostConstruct / @PreDestroy limits? [Deep answer](chapters/16-spring-boot-deep-dive/01-bootstrap-and-lifecycle.md)

- [ ] Q443. ApplicationRunner vs CommandLineRunner vs @EventListener(ApplicationReadyEvent)? [Deep answer](chapters/16-spring-boot-deep-dive/01-bootstrap-and-lifecycle.md)

- [ ] Q444. What happens with bean scopes: singleton, prototype, request, session? [Deep answer](chapters/16-spring-boot-deep-dive/01-bootstrap-and-lifecycle.md)

- [ ] Q445. Compare constructor, field and setter injection. Which is best? [Deep answer](chapters/16-spring-boot-deep-dive/02-dependency-injection-and-beans.md)

- [ ] Q446. How are @Autowired, @Qualifier, @Primary and @Bean resolved with multiple implementations? [Deep answer](chapters/16-spring-boot-deep-dive/02-dependency-injection-and-beans.md)

- [ ] Q447. What is the difference between @Bean and @Component? [Deep answer](chapters/16-spring-boot-deep-dive/02-dependency-injection-and-beans.md)

- [ ] Q448. What causes circular dependencies and how do you resolve them? [Deep answer](chapters/16-spring-boot-deep-dive/02-dependency-injection-and-beans.md)

- [ ] Q449. What is @Lazy and what is the difference from lazy repository/database loading? [Deep answer](chapters/16-spring-boot-deep-dive/02-dependency-injection-and-beans.md)

- [ ] Q450. How do BeanPostProcessor, BeanFactoryPostProcessor and Aware callbacks differ? [Deep answer](chapters/16-spring-boot-deep-dive/02-dependency-injection-and-beans.md)

- [ ] Q451. How does Spring Boot auto-configuration actually work? [Deep answer](chapters/16-spring-boot-deep-dive/03-auto-configuration-properties.md)

- [ ] Q452. Explain @SpringBootApplication vs @EnableAutoConfiguration vs @Import. [Deep answer](chapters/16-spring-boot-deep-dive/03-auto-configuration-properties.md)

- [ ] Q453. Compare @Value and @ConfigurationProperties and how validation is performed. [Deep answer](chapters/16-spring-boot-deep-dive/03-auto-configuration-properties.md)

- [ ] Q454. How do properties and profiles override one another? [Deep answer](chapters/16-spring-boot-deep-dive/03-auto-configuration-properties.md)

- [ ] Q455. What do @Profile and @ConditionalOnProperty really mean? [Deep answer](chapters/16-spring-boot-deep-dive/03-auto-configuration-properties.md)

- [ ] Q456. How should you troubleshoot a failing Boot startup or conflicting auto-configuration? [Deep answer](chapters/16-spring-boot-deep-dive/03-auto-configuration-properties.md)

- [ ] Q457. What is the request flow through DispatcherServlet? [Deep answer](chapters/16-spring-boot-deep-dive/04-spring-mvc-rest-validation.md)

- [ ] Q458. @Controller vs @RestController vs @ResponseBody, @RequestMapping and method mappings? [Deep answer](chapters/16-spring-boot-deep-dive/04-spring-mvc-rest-validation.md)

- [ ] Q459. How do @PathVariable, @RequestParam, @RequestHeader and @RequestBody differ? [Deep answer](chapters/16-spring-boot-deep-dive/04-spring-mvc-rest-validation.md)

- [ ] Q460. How do @Valid, @Validated and Bean Validation work in Spring MVC? [Deep answer](chapters/16-spring-boot-deep-dive/04-spring-mvc-rest-validation.md)

- [ ] Q461. How should @RestControllerAdvice, @ExceptionHandler and ProblemDetail be used? [Deep answer](chapters/16-spring-boot-deep-dive/04-spring-mvc-rest-validation.md)

- [ ] Q462. When should you use WebFlux vs Spring MVC, and what is backpressure? [Deep answer](chapters/16-spring-boot-deep-dive/04-spring-mvc-rest-validation.md)

- [ ] Q463. What does @Transactional do internally, and why do self-invocation and exceptions matter? [Deep answer](chapters/16-spring-boot-deep-dive/05-jpa-transactions.md)

- [ ] Q464. What is propagation REQUIRED, REQUIRES_NEW, NESTED and what can go wrong? [Deep answer](chapters/16-spring-boot-deep-dive/05-jpa-transactions.md)

- [ ] Q465. Explain isolation, optimistic locking @Version and lost updates. [Deep answer](chapters/16-spring-boot-deep-dive/05-jpa-transactions.md)

- [ ] Q466. When do Hibernate flush, commit and lazy-loading occur? [Deep answer](chapters/16-spring-boot-deep-dive/05-jpa-transactions.md)

- [ ] Q467. What is @Repository, Spring Data JpaRepository and exception translation? [Deep answer](chapters/16-spring-boot-deep-dive/05-jpa-transactions.md)

- [ ] Q468. How do you implement idempotent invoice intake with SQL and Kafka? [Deep answer](chapters/16-spring-boot-deep-dive/05-jpa-transactions.md)

- [ ] Q469. How do Spring AOP proxies work: JDK dynamic proxy vs CGLIB? [Deep answer](chapters/16-spring-boot-deep-dive/06-aop-async-events.md)

- [ ] Q470. What is @Async and why does it not make blocking code non-blocking? [Deep answer](chapters/16-spring-boot-deep-dive/06-aop-async-events.md)

- [ ] Q471. Compare @Scheduled fixedRate, fixedDelay and cron, including clustered deployments. [Deep answer](chapters/16-spring-boot-deep-dive/06-aop-async-events.md)

- [ ] Q472. How does @Cacheable differ from @CachePut and @CacheEvict? [Deep answer](chapters/16-spring-boot-deep-dive/06-aop-async-events.md)

- [ ] Q473. What is @EventListener vs @TransactionalEventListener and what are its pitfalls? [Deep answer](chapters/16-spring-boot-deep-dive/06-aop-async-events.md)

- [ ] Q474. How do @Retryable, circuit breakers and timeouts differ? [Deep answer](chapters/16-spring-boot-deep-dive/06-aop-async-events.md)

- [ ] Q475. What is SecurityFilterChain and why is WebSecurityConfigurerAdapter no longer used? [Deep answer](chapters/16-spring-boot-deep-dive/07-security-oauth.md)

- [ ] Q476. How does OAuth2 Resource Server validate JWT access tokens? [Deep answer](chapters/16-spring-boot-deep-dive/07-security-oauth.md)

- [ ] Q477. What is the difference among authentication, authorization, 401 and 403? [Deep answer](chapters/16-spring-boot-deep-dive/07-security-oauth.md)

- [ ] Q478. How do @PreAuthorize, @EnableMethodSecurity and proxy bypass interact? [Deep answer](chapters/16-spring-boot-deep-dive/07-security-oauth.md)

- [ ] Q479. CSRF vs CORS: are either equivalent to authentication? [Deep answer](chapters/16-spring-boot-deep-dive/07-security-oauth.md)

- [ ] Q480. What are password encoding, secrets management and mTLS service-to-service security? [Deep answer](chapters/16-spring-boot-deep-dive/07-security-oauth.md)

- [ ] Q481. Compare @SpringBootTest, @WebMvcTest, @DataJpaTest and plain Mockito tests. [Deep answer](chapters/16-spring-boot-deep-dive/08-testing-observability-performance.md)

- [ ] Q482. How do @MockitoBean, @MockBean, @Mock, @InjectMocks and @MockMvc relate? [Deep answer](chapters/16-spring-boot-deep-dive/08-testing-observability-performance.md)

- [ ] Q483. Why are Testcontainers and database migration tests important? [Deep answer](chapters/16-spring-boot-deep-dive/08-testing-observability-performance.md)

- [ ] Q484. Which Actuator endpoints and Micrometer metrics matter for Spring Boot health? [Deep answer](chapters/16-spring-boot-deep-dive/08-testing-observability-performance.md)

- [ ] Q485. How do you debug high CPU, thread contention, memory pressure and slow HTTP in production? [Deep answer](chapters/16-spring-boot-deep-dive/08-testing-observability-performance.md)

- [ ] Q486. What belongs in a production-ready Spring Boot deployment checklist? [Deep answer](chapters/16-spring-boot-deep-dive/08-testing-observability-performance.md)

