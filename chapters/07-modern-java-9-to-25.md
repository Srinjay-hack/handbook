# Chapter 07 — Modern Java 9–25 (SDE II)

**Q135–Q158 · 24 detailed answers · version-specific samples · modern syntax, runtime evolution, migrations and interview traps.**

> **Compatibility guide:** Most samples require JDK 17+, later sections explicitly require JDK 21, 22, 24 or 25. Q157 uses a **Java 25 preview API** and must be compiled/run with `--enable-preview`. Preview APIs change across releases. Java 25 finalizes scoped values, module imports, compact source files and flexible constructor bodies; structured concurrency is **not final** in Java 25. Examples are intended to run independently; they have **not** been compiled/tested as a suite.

[README](../README.md) · [263-question checklist](../QUESTIONS.md) · [Chapter 06](06-jvm-gc-performance.md)

## Release-reference quick view

| JDK | Main topic in this chapter | Status at this release |
| --- | --- | --- |
| 9 | Modules, List.of | Final |
| 10 | Local var inference | Final |
| 11 | HTTP Client | Final |
| 12 | Collectors.teeing | Final |
| 14 | Switch expressions | Final after previews in 12–13 |
| 15 | Text blocks | Final |
| 16 | Records and instanceof patterns | Final |
| 17 | Sealed types | Final |
| 18 | UTF-8 default charset | Final |
| 21 | Virtual threads, pattern switch, sequenced collections | Final |
| 22 | Unnamed variables/patterns, FFM API | Final |
| 24 | Gatherers, reduced virtual-thread monitor pinning | Final / JVM enhancement |
| 25 | Scoped values, flexible constructors, module imports, compact source files | Final |
| 25 | Structured concurrency | **Fifth preview; not final** |

## How to use this chapter

For every question, explain the version, compile/run the code on that version, distinguish the Java language/API contract from HotSpot implementation details, identify framework compatibility, and relate the feature to a 3–5 YOE production backend migration. Do not assume a new language feature automatically improves throughput.

## All questions

- Q135. Java 9: how do module exports and opens differ?
- Q136. Java 9: how do List.of and Arrays.asList differ for nulls and mutability?
- Q137. Java 10: what are the limits of local var inference?
- Q138. Java 11: how does HttpClient support synchronous and asynchronous calls?
- Q139. Java 12: what does Collectors.teeing combine?
- Q140. Java 13–14: how did switch expressions evolve, and when is yield needed?
- Q141. Java 15: how do text blocks handle indentation?
- Q142. Java 16: when are records unsuitable, and are they deeply immutable?
- Q143. Java 16: what is flow scoping for instanceof pattern variables?
- Q144. Java 17: how do sealed, non-sealed and final subclasses interact?
- Q145. Java 18: what changes when UTF-8 becomes the default charset?
- Q146. Java 19–21: how did virtual threads progress from preview to final?
- Q147. Java 20–25: how do scoped values evolve, and how do they differ from ThreadLocal?
- Q148. Java 21: how does exhaustive pattern matching for switch work?
- Q149. Java 21: what are sequenced collections?
- Q150. Java 22: what are unnamed variables and patterns?
- Q151. Java 22: how does the Foreign Function & Memory API differ from JNI?
- Q152. Java 23–24: what problem do stream gatherers solve?
- Q153. Java 24: how did monitor synchronization change virtual-thread pinning?
- Q154. Java 25: what are flexible constructor bodies and their restrictions?
- Q155. Java 25: what are compact source files and instance main methods?
- Q156. Java 25: what are module import declarations?
- Q157. Java 25: why is structured concurrency still a preview feature?
- Q158. How would you migrate a Spring service from Java 8 to 17 or 21 safely?

## Q135. Java 9: how do module exports and opens differ?

**Minimum final-feature JDK for the main sample:** 9+. 

### What?
Java Platform Module System (JPMS) distinguishes `exports p` (other modules can compile against public types in package p) from `opens p` (other modules can use deep runtime reflection on members subject to access checks); `opens p to m` narrows reflection access.

### Why did Java introduce it?
Frameworks using reflective serialization or dependency injection need controlled deep access without making packages a public compile-time API.

### How it works internally
At compile time `javac` checks module readability and exported packages; at run time core reflection checks openness for suppression of Java language access control (`setAccessible`). `open module` opens all packages; `exports ... to` offers qualified exports. `--add-opens` is a migration escape hatch rather than a permanent interface.

### Version-specific Java example
Save the following as `DemoQ135.java` and use a matching JDK. Each example is independent; it is not intended to be concatenated with the others.

```java
public class DemoQ135 {
    public static void main(String[] args) {
        System.out.println(String.class.getModule().getName()); // java.base
        System.out.println(DemoQ135.class.getModule().isNamed()); // false on classpath
    }
}
```

```bash
javac --release 17 DemoQ135.java
java DemoQ135
```

### JPMS descriptor example (separate file, not part of DemoQ135.java)

```java
module com.acme.api {
    exports com.acme.api;
    opens com.acme.internal to com.fasterxml.jackson.databind;
}
```

In a real project, both packages must exist, and the named Jackson module must be on the module path.



### Performance and design trade-offs
Narrow exports protect module boundaries and incremental refactoring; widespread opens weakens encapsulation and may hide framework compatibility issues.

### Production migration scenario
A modular Spring/Jackson DTO package is exported to API consumers but specifically opened to a JSON serializer for private constructors.

### SDE II interview traps
`exports` alone does not grant unrestricted access to private members. Unnamed-module classpath code behaves differently from a named module.

### Follow-up interview question
What changes when using `--add-opens` versus editing `module-info.java`?

### Interview-ready summary
Java Platform Module System (JPMS) distinguishes `exports p` (other modules can compile against public types in package p) from `opens p` (other modules can use deep runtime reflection on members subject to access checks); `opens p to m` narrows reflection access. Frameworks using reflective serialization or dependency injection need controlled deep access without making packages a public compile-time API.


---

## Q136. Java 9: how do List.of and Arrays.asList differ for nulls and mutability?

**Minimum final-feature JDK for the main sample:** 9+. 

### What?
`List.of` (Java 9+) creates an unmodifiable list that disallows null elements. `Arrays.asList` makes a fixed-size list backed by the supplied array, permitting `set` and (for reference-array elements) nulls.

### Why did Java introduce it?
An API returning a supposedly immutable response list must not allow callers to change it via an array alias.

### How it works internally
`List.of` has specialized immutable implementations and rejects null on construction. `Arrays.asList` returns a fixed-size list view whose `set` writes through to the underlying array. `List.copyOf` (Java 10+) makes an unmodifiable shallow copy of elements.

### Version-specific Java example
Save the following as `DemoQ136.java` and use a matching JDK. Each example is independent; it is not intended to be concatenated with the others.

```java
import java.util.*;
public class DemoQ136 {
    public static void main(String[] args) {
        String[] a={"A","B"};
        List<String> fixed=Arrays.asList(a);
        fixed.set(0,"X");
        System.out.println(a[0]); // X
        List<String> stable=List.of("A","B");
        try { stable.add("C"); }
        catch (UnsupportedOperationException e) { System.out.println("unmodifiable"); }
        try { List.of("A",null); }
        catch (NullPointerException e) { System.out.println("no nulls"); }
    }
}
```

```bash
javac --release 17 DemoQ136.java
java DemoQ136
```




### Performance and design trade-offs
`List.of` avoids mutable aliasing and often uses compact internal layouts; `Arrays.asList` makes a cheap O(1) view; neither deeply freezes referenced mutable objects.

### Production migration scenario
A shared invoice status lookup should use `List.of` rather than an array-backed mutable view.

### SDE II interview traps
`Arrays.asList(intArray)` yields a one-element `List<int[]>`, not `List<Integer>`; all these lists differ from mutable `ArrayList`.

### Follow-up interview question
How do `List.of`, `List.copyOf`, `Collections.unmodifiableList`, and `Arrays.asList` differ?

### Interview-ready summary
`List.of` (Java 9+) creates an unmodifiable list that disallows null elements. `Arrays.asList` makes a fixed-size list backed by the supplied array, permitting `set` and (for reference-array elements) nulls. An API returning a supposedly immutable response list must not allow callers to change it via an array alias.


---

## Q137. Java 10: what are the limits of local var inference?

**Minimum final-feature JDK for the main sample:** 10+. 

### What?
`var` (Java 10+) requests local-variable type inference, not dynamic typing. The compiler determines a fixed static type from the initializer. It is allowed for initialized local declarations, enhanced-for variables, and resource variables; Java 11 also permits it for explicitly typed lambda parameters as a group.

### Why did Java introduce it?
Local inference reduces ceremony while retaining type checking; excessive inference can make APIs harder to review.

### How it works internally
`var x = expression` is desugared to the inferred compile-time type, with special capture/projection rules for non-denotable types. It cannot be used for fields, ordinary method parameters, return types, or a local with no initializer; `var x = null` gives no usable inferred type.

### Version-specific Java example
Save the following as `DemoQ137.java` and use a matching JDK. Each example is independent; it is not intended to be concatenated with the others.

```java
import java.util.*;
public class DemoQ137 {
    public static void main(String[] args) {
        var counts = new HashMap<String,Integer>();
        counts.put("INV",2);
        // counts.put(42, "wrong"); // compilation error
        var total = counts.get("INV") + 3;
        System.out.println(total); // 5
        // var missing = null; // illegal inference
    }
}
```

```bash
javac --release 17 DemoQ137.java
java DemoQ137
```




### Performance and design trade-offs
No runtime performance advantage: generated bytecode has statically determined types. Prefer explicit types when interface contracts or generic arguments would be obscured.

### Production migration scenario
A service that uses `var result = repository.findAll()` must still confirm that the inferred result type and mutation semantics match assumptions.

### SDE II interview traps
`var` does not mean Object; assigning incompatible values afterward is a compile error.

### Follow-up interview question
Why does `var items = new ArrayList<String>()` differ from `List<String> items = ...` in inferred public methods?

### Interview-ready summary
`var` (Java 10+) requests local-variable type inference, not dynamic typing. The compiler determines a fixed static type from the initializer. It is allowed for initialized local declarations, enhanced-for variables, and resource variables; Java 11 also permits it for explicitly typed lambda parameters as a group. Local inference reduces ceremony while retaining type checking; excessive inference can make APIs harder to review.


---

## Q138. Java 11: how does HttpClient support synchronous and asynchronous calls?

**Minimum final-feature JDK for the main sample:** 11+. 

### What?
Java 11 standardized `java.net.http.HttpClient`, with synchronous `send` and asynchronous `sendAsync` returning `CompletableFuture<HttpResponse<T>>`. Clients share connection resources and have configurable redirects, timeouts and protocols.

### Why did Java introduce it?
A modern client can manage connection reuse and compose external API calls without manually opening sockets.

### How it works internally
`HttpRequest` is immutable and built through a builder. `send` blocks the caller; `sendAsync` arranges asynchronous exchange and completes a future. The client is reusable; request timeout differs from connect timeout. Redirect, cancellation and executor behavior should be configured and measured explicitly.

### Version-specific Java example
Save the following as `DemoQ138.java` and use a matching JDK. Each example is independent; it is not intended to be concatenated with the others.

```java
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
public class DemoQ138 {
    public static void main(String[] args) {
        HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(2)).build();
        HttpRequest req = HttpRequest.newBuilder(URI.create("https://example.com"))
            .timeout(Duration.ofSeconds(3)).GET().build();
        // Explicitly optional: network access is not needed to run this demo.
        System.out.println(client.version());
        System.out.println(req.method() + " " + req.uri());
        // HttpResponse<String> r = client.send(req, HttpResponse.BodyHandlers.ofString());
        // CompletableFuture<HttpResponse<String>> f =
        //     client.sendAsync(req, HttpResponse.BodyHandlers.ofString());
    }
}
```

```bash
javac --release 17 DemoQ138.java
java DemoQ138
```




### Performance and design trade-offs
Async improves concurrency for waiting I/O but may not reduce individual latency. Do not create a fresh HttpClient for every request; enforce bounded downstream concurrency and deadlines.

### Production migration scenario
Government invoice submissions can use a shared HttpClient with explicit request timeout, idempotency key and retry classification.

### SDE II interview traps
`sendAsync` does not guarantee a remote operation is cancelled simply because the caller times out. A 5xx should not automatically be retried without idempotency policy.

### Follow-up interview question
How would you implement retries with jitter and deadline propagation around `sendAsync`?

### Interview-ready summary
Java 11 standardized `java.net.http.HttpClient`, with synchronous `send` and asynchronous `sendAsync` returning `CompletableFuture<HttpResponse<T>>`. Clients share connection resources and have configurable redirects, timeouts and protocols. A modern client can manage connection reuse and compose external API calls without manually opening sockets.


---

## Q139. Java 12: what does Collectors.teeing combine?

**Minimum final-feature JDK for the main sample:** 12+. 

### What?
`Collectors.teeing` (Java 12) executes two downstream collectors over the same logical stream input and then combines their results with a merger function.

### Why did Java introduce it?
Compute a count and sum, min/max, or validation totals without building separate traversals and temporary source copies.

### How it works internally
The composed collector creates a combined accumulation state holding both downstream accumulators, forwards each element to each, combines partial pairs and runs the merger on finished results. This does not mean two independent asynchronous streams.

### Version-specific Java example
Save the following as `DemoQ139.java` and use a matching JDK. Each example is independent; it is not intended to be concatenated with the others.

```java
import java.util.*;
import java.util.stream.*;
public class DemoQ139 {
    record Summary(long count,long total) {}
    public static void main(String[] args) {
        Summary s = Stream.of(10L,20L,30L).collect(Collectors.teeing(
            Collectors.counting(), Collectors.summingLong(Long::longValue),
            Summary::new));
        System.out.println(s); // Summary[count=3, total=60]
    }
}
```

```bash
javac --release 17 DemoQ139.java
java DemoQ139
```




### Performance and design trade-offs
One traversal may save input passes; both downstream accumulators still cost time/memory. Associativity and correct combination matter in parallel pipelines.

### Production migration scenario
A billing report can compute both total invoice amount and invoice count together into a summary DTO.

### SDE II interview traps
`teeing` is not a Java 8 API; use a custom collector or one-pass loop when restricted to Java 8.

### Follow-up interview question
How would you combine `counting()` with `summingLong()` in a parallel-safe collector?

### Interview-ready summary
`Collectors.teeing` (Java 12) executes two downstream collectors over the same logical stream input and then combines their results with a merger function. Compute a count and sum, min/max, or validation totals without building separate traversals and temporary source copies.


---

## Q140. Java 13–14: how did switch expressions evolve, and when is yield needed?

**Minimum final-feature JDK for the main sample:** 14+. 

### What?
Switch expressions were previewed in Java 12/13 and finalized in Java 14. They produce a value, allow arrow rules (`case X ->`) and use `yield value` to return a result from a block case.

### Why did Java introduce it?
They reduce missing assignments and fallthrough bugs in business-state transitions.

### How it works internally
The compiler type-checks that the switch expression is exhaustive. Arrow rules avoid implicit fallthrough. A block rule uses `yield` instead of `break value`; the older colon-statement switch remains available. Enum switches may require a default or complete cases depending on context/version.

### Version-specific Java example
Save the following as `DemoQ140.java` and use a matching JDK. Each example is independent; it is not intended to be concatenated with the others.

```java
public class DemoQ140 {
    enum State { NEW, SENT, FAILED }
    static String action(State s) {
        return switch(s) {
            case NEW -> "validate";
            case SENT -> "archive";
            case FAILED -> {
                String next = "retry";
                yield next;
            }
        };
    }
    public static void main(String[] args) { System.out.println(action(State.FAILED)); }
}
```

```bash
javac --release 17 DemoQ140.java
java DemoQ140
```




### Performance and design trade-offs
No generic performance guarantee over statement switch: compiler may use switch tables or comparisons; prioritize exhaustive, readable state handling.

### Production migration scenario
Convert invoice status into retry policy using an expression to prevent accidental fallthrough from FAILED to SENT.

### SDE II interview traps
`yield` is not `return`: it exits the switch expression, not the enclosing method. Java 14 is the finalized baseline.

### Follow-up interview question
How does exhaustive enum switch behave if a new constant is added and code isn't recompiled?

### Interview-ready summary
Switch expressions were previewed in Java 12/13 and finalized in Java 14. They produce a value, allow arrow rules (`case X ->`) and use `yield value` to return a result from a block case. They reduce missing assignments and fallthrough bugs in business-state transitions.


---

## Q141. Java 15: how do text blocks handle indentation?

**Minimum final-feature JDK for the main sample:** 15+. 

### What?
Text blocks (final in Java 15) express multiline String literals with three double quotes and standardized incidental-indentation stripping.

### Why did Java introduce it?
SQL, JSON fixtures and documentation samples become readable without concatenation and manual `\n` escaping.

### How it works internally
The compiler normalizes line terminators, strips incidental indentation relative to closing delimiter/blank lines, and processes escapes; `\s` explicitly preserves a space, and a trailing `\` suppresses a newline. A text block is still an ordinary immutable `String`.

### Version-specific Java example
Save the following as `DemoQ141.java` and use a matching JDK. Each example is independent; it is not intended to be concatenated with the others.

```java
public class DemoQ141 {
    public static void main(String[] args) {
        String json = """
            {
              "invoice": "INV-1",
              "amount": 10
            }
            """;
        System.out.println(json.contains("\"invoice\"")); // true
        System.out.println(json.endsWith("\n")); // true
    }
}
```

```bash
javac --release 17 DemoQ141.java
java DemoQ141
```




### Performance and design trade-offs
No intrinsic runtime speed promise; constants may be interned like other string literals. Text blocks can reduce formatting mistakes in tests.

### Production migration scenario
Express an invoice JSON fixture or multi-line SQL query as a text block, but always parameterize external SQL values.

### SDE II interview traps
Text blocks do not interpolate variables and indentation affects resulting contents; use `.formatted(...)` or templates with safe context-specific escaping.

### Follow-up interview question
How do you preserve trailing spaces and prevent a final newline in a text block?

### Interview-ready summary
Text blocks (final in Java 15) express multiline String literals with three double quotes and standardized incidental-indentation stripping. SQL, JSON fixtures and documentation samples become readable without concatenation and manual `\n` escaping.


---

## Q142. Java 16: when are records unsuitable, and are they deeply immutable?

**Minimum final-feature JDK for the main sample:** 16+. 

### What?
Records (final in Java 16) are transparent data carriers whose declared components determine a canonical constructor, accessors, equals/hashCode and toString. They are shallowly immutable, not necessarily deeply immutable.

### Why did Java introduce it?
Reduce DTO boilerplate while preserving value semantics; avoid records when domain entities need identity, lifecycle mutation, inheritance or framework-specific proxying.

### How it works internally
A record implicitly extends `java.lang.Record`, is final, and instance component fields are final. A compact constructor can validate or normalize arguments; mutable nested objects must be copied, and component accessors can require defensive copies. A record cannot extend another class.

### Version-specific Java example
Save the following as `DemoQ142.java` and use a matching JDK. Each example is independent; it is not intended to be concatenated with the others.

```java
import java.util.*;
public record DemoQ142(List<String> lines) {
    public DemoQ142 {
        lines = List.copyOf(lines);
    }
    public static void main(String[] args) {
        var input=new ArrayList<>(List.of("A"));
        var dto=new DemoQ142(input);input.add("B");
        System.out.println(dto.lines()); // [A]
    }
}
```

```bash
javac --release 17 DemoQ142.java
java DemoQ142
```




### Performance and design trade-offs
Less boilerplate and concise data layout; no universal performance improvement over an equivalent final class. Records can be poor JPA entities due to proxy/no-arg/mutable lifecycle requirements.

### Production migration scenario
Expose a validated invoice summary as a record while keeping mutable persistence entities as classes.

### SDE II interview traps
`record R(List<String> x)` does not stop mutation of the original mutable List; copying elements is shallow.

### Follow-up interview question
How would you make a record containing `List<MutableLine>` deeply immutable?

### Interview-ready summary
Records (final in Java 16) are transparent data carriers whose declared components determine a canonical constructor, accessors, equals/hashCode and toString. They are shallowly immutable, not necessarily deeply immutable. Reduce DTO boilerplate while preserving value semantics; avoid records when domain entities need identity, lifecycle mutation, inheritance or framework-specific proxying.


---

## Q143. Java 16: what is flow scoping for instanceof pattern variables?

**Minimum final-feature JDK for the main sample:** 16+. 

### What?
`instanceof` pattern matching (final in Java 16) combines a type test with a pattern variable whose scope is determined by definite matching along control-flow paths.

### Why did Java introduce it?
It avoids repetitive casts and reduces incorrect assumptions about object type.

### How it works internally
The compiler applies flow-sensitive scoping: a pattern variable is only in scope where matching is known to have succeeded. With `if (value instanceof String s && !s.isBlank())`, `s` is available on the right of && and inside the true branch, but not generally after branches where match can fail.

### Version-specific Java example
Save the following as `DemoQ143.java` and use a matching JDK. Each example is independent; it is not intended to be concatenated with the others.

```java
public class DemoQ143 {
    static String describe(Object x) {
        if (!(x instanceof String text)) return "not a string";
        return text.isBlank() ? "blank" : text.toUpperCase();
    }
    public static void main(String[] args) {
        System.out.println(describe("invoice")); // INVOICE
        System.out.println(describe(10)); // not a string
    }
}
```

```bash
javac --release 17 DemoQ143.java
java DemoQ143
```




### Performance and design trade-offs
Compiler-level change with no required allocation; eliminate hand-written casts and improve auditability.

### Production migration scenario
Handle heterogeneous message payloads safely before dispatching them to specific parsers.

### SDE II interview traps
`if (o instanceof String s || s.isEmpty())` cannot use `s` on RHS because the pattern may not have matched.

### Follow-up interview question
How does pattern variable scoping change after a negated guard with an early return?

### Interview-ready summary
`instanceof` pattern matching (final in Java 16) combines a type test with a pattern variable whose scope is determined by definite matching along control-flow paths. It avoids repetitive casts and reduces incorrect assumptions about object type.


---

## Q144. Java 17: how do sealed, non-sealed and final subclasses interact?

**Minimum final-feature JDK for the main sample:** 17+. 

### What?
Sealed classes/interfaces (final in Java 17) list permitted direct subtypes. Each permitted subtype must itself be `final`, `sealed` or `non-sealed`, subject to the special rules for records/enums.

### Why did Java introduce it?
They let an API model a known set of business outcomes while making deliberate which branches may be extended.

### How it works internally
The compiler writes permits relationships into class-file metadata and enforces subtype restrictions. All permitted direct subclasses must meet module/package proximity requirements. `non-sealed` reopens further subclassing through that branch; `final` closes it; `sealed` continues constrained inheritance.

### Version-specific Java example
Save the following as `DemoQ144.java` and use a matching JDK. Each example is independent; it is not intended to be concatenated with the others.

```java
public class DemoQ144 {
    sealed interface Result permits Success, Failure {}
    record Success(String id) implements Result {}
    static final class Failure implements Result {
        final String error;
        Failure(String error){this.error=error;}
    }
    public static void main(String[] args) {
        Result r=new Success("INV");
        System.out.println(r instanceof Success); // true
    }
}
```

```bash
javac --release 17 DemoQ144.java
java DemoQ144
```




### Performance and design trade-offs
Exhaustive pattern matching and well-defined hierarchies improve maintenance; sealed designs can restrict plugin extensibility.

### Production migration scenario
Represent success, retryable failure and permanent failure of government invoice submission as sealed result variants.

### SDE II interview traps
Sealed does not mean every nested object is immutable; Java 17 does not yet have final pattern matching switch (final in 21).

### Follow-up interview question
How would you extend a sealed hierarchy in another module?

### Interview-ready summary
Sealed classes/interfaces (final in Java 17) list permitted direct subtypes. Each permitted subtype must itself be `final`, `sealed` or `non-sealed`, subject to the special rules for records/enums. They let an API model a known set of business outcomes while making deliberate which branches may be extended.


---

## Q145. Java 18: what changes when UTF-8 becomes the default charset?

**Minimum final-feature JDK for the main sample:** 18+. 

### What?
JEP 400 made UTF-8 the default charset for standard Java APIs in Java 18 across supported environments (with compatibility controls). Code that previously relied on platform defaults may read/write different bytes.

### Why did Java introduce it?
Implicit encodings can corrupt invoices or CSVs across Windows, Linux, and container locales; explicit UTF-8 removes environmental ambiguity.

### How it works internally
APIs using `Charset.defaultCharset()` select UTF-8 by default on Java 18+, with special console/native behaviors and configuration exceptions. Encoding conversions may change bytes for legacy files. Test BOM handling, delimiters, and byte-level round trips.

### Version-specific Java example
Save the following as `DemoQ145.java` and use a matching JDK. Each example is independent; it is not intended to be concatenated with the others.

```java
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
public class DemoQ145 {
    public static void main(String[] args) throws Exception {
        String value="Café";
        byte[] bytes=value.getBytes(StandardCharsets.UTF_8);
        System.out.println(new String(bytes,StandardCharsets.UTF_8)); // Café
        System.out.println(java.nio.charset.Charset.defaultCharset());
    }
}
```

```bash
javac --release 18 DemoQ145.java
java DemoQ145
```




### Performance and design trade-offs
Explicit UTF-8 incurs normal transcoding cost but provides deterministic interoperability; beware legacy files in Windows-1252 or other encodings.

### Production migration scenario
A Galderma CSV parser deployed from Windows to Linux should specify its expected charset, not silently inherit the host default.

### SDE II interview traps
`Files.readString` defaults to UTF-8 even on earlier Java releases where introduced; don't assume all APIs used platform defaults before Java 18.

### Follow-up interview question
How would you detect and migrate a legacy file encoded in Windows-1252?

### Interview-ready summary
JEP 400 made UTF-8 the default charset for standard Java APIs in Java 18 across supported environments (with compatibility controls). Code that previously relied on platform defaults may read/write different bytes. Implicit encodings can corrupt invoices or CSVs across Windows, Linux, and container locales; explicit UTF-8 removes environmental ambiguity.


---

## Q146. Java 19–21: how did virtual threads progress from preview to final?

**Minimum final-feature JDK for the main sample:** 21+. This sample uses the finalized JDK 21 virtual-thread API.

### What?
Virtual threads first previewed in Java 19 (JEP 425), previewed again in Java 20 (JEP 436), and became final in Java 21 (JEP 444). They are lightweight Java Thread instances multiplexed onto platform carrier threads.

### Why did Java introduce it?
They enable simple blocking request-per-thread code to scale across many waiting I/O operations without maintaining large OS-thread pools.

### How it works internally
On supported blocking operations, a virtual thread can unmount its carrier while waiting. Scheduling remains constrained by CPUs, and native or monitor-related pinning behavior depends on JDK version (see Q153). Virtual threads are not pooled for reuse; create one per task and bound the scarce downstream service.

### Version-specific Java example
Save the following as `DemoQ146.java` and use a matching JDK. Each example is independent; it is not intended to be concatenated with the others.

```java
import java.util.concurrent.*;
public class DemoQ146 {
    public static void main(String[] args) throws Exception {
        try (ExecutorService tasks=Executors.newVirtualThreadPerTaskExecutor()) {
            Future<String> f=tasks.submit(
                () -> "virtual="+Thread.currentThread().isVirtual());
            System.out.println(f.get()); // virtual=true
        }
    }
}
```

```bash
javac --release 21 DemoQ146.java
java DemoQ146
```




### Performance and design trade-offs
Great for latency-heavy network I/O, not faster for pure CPU tasks; per-task stack/data memory and DB connections still bound throughput.

### Production migration scenario
Government API invoice submissions can run per virtual thread while only a limited number of JDBC requests are admitted.

### SDE II interview traps
Don't claim every blocking function unmounts, or that Java 19 virtual threads were final.

### Follow-up interview question
Which Java releases require `--enable-preview`, and how do you impose backpressure with virtual threads?

### Interview-ready summary
Virtual threads first previewed in Java 19 (JEP 425), previewed again in Java 20 (JEP 436), and became final in Java 21 (JEP 444). They are lightweight Java Thread instances multiplexed onto platform carrier threads. They enable simple blocking request-per-thread code to scale across many waiting I/O operations without maintaining large OS-thread pools.


---

## Q147. Java 20–25: how do scoped values evolve, and how do they differ from ThreadLocal?

**Minimum final-feature JDK for the main sample:** 25+. 

### What?
Scoped Values were incubated in Java 20/21, previewed in Java 22–24 and finalized in Java 25 (JEP 506). They provide a read-only, dynamically scoped binding visible through a call tree, unlike ThreadLocal's mutable per-thread slot.

### Why did Java introduce it?
They make request context easier to reason about, particularly with short-lived virtual threads and child tasks, and reduce stale context leaks from pooled workers.

### How it works internally
Declare a `static final ScopedValue<T>`, bind with `ScopedValue.where(KEY,value).run(...)` or `.call(...)`, and read with `KEY.get()` inside the dynamic scope. Bindings are nested and automatically unwind; they do not provide arbitrary mutation or a permanently stored value. Structured child tasks can inherit bindings under defined rules.

### Version-specific Java example
Save the following as `DemoQ147.java` and use a matching JDK. Each example is independent; it is not intended to be concatenated with the others.

```java
public class DemoQ147 {
    static final ScopedValue<String> TENANT=ScopedValue.newInstance();
    static void process(){System.out.println(TENANT.get());}
    public static void main(String[] args) {
        ScopedValue.where(TENANT,"tenant-A").run(DemoQ147::process);
        System.out.println(TENANT.isBound()); // false after scope ends
    }
}
```

```bash
javac --release 25 DemoQ147.java
java DemoQ147
```




### Performance and design trade-offs
Scope nesting avoids explicit remove and encourages immutable context; context propagation remains controlled, and ThreadLocal can still be needed for mutable per-thread data.

### Production migration scenario
Propagate a tenant/correlation identifier across request validation and nested invoice service calls without ThreadLocal cleanup omissions.

### SDE II interview traps
Scoped values do not automatically propagate to an arbitrary executor task; scoped inheritance is tied to supported structured concurrency mechanisms.

### Follow-up interview question
What is different between nested ScopedValue binding and ThreadLocal.set/remove?

### Interview-ready summary
Scoped Values were incubated in Java 20/21, previewed in Java 22–24 and finalized in Java 25 (JEP 506). They provide a read-only, dynamically scoped binding visible through a call tree, unlike ThreadLocal's mutable per-thread slot. They make request context easier to reason about, particularly with short-lived virtual threads and child tasks, and reduce stale context leaks from pooled workers.


---

## Q148. Java 21: how does exhaustive pattern matching for switch work?

**Minimum final-feature JDK for the main sample:** 21+. 

### What?
Pattern matching for switch (final Java 21) can match types, guards (`when`) and null explicitly, and requires exhaustive handling for switch expressions and pattern-switch constructs.

### Why did Java introduce it?
It lets you express sealed-result dispatch without chains of downcasts or a catch-all that hides missing domain outcomes.

### How it works internally
The compiler checks dominance (earlier patterns must not subsume later patterns), exhaustiveness using sealed subtype knowledge and total patterns, plus runtime type matching. For null handling, `case null` is explicit; a default alone generally does not match null in ordinary reference switches.

### Version-specific Java example
Save the following as `DemoQ148.java` and use a matching JDK. Each example is independent; it is not intended to be concatenated with the others.

```java
public class DemoQ148 {
    sealed interface Result permits Ok, Failed {}
    record Ok(String id) implements Result {}
    record Failed(String reason) implements Result {}
    static String describe(Result r) {
        return switch(r) {
            case Ok ok -> "OK:"+ok.id();
            case Failed f -> "FAIL:"+f.reason();
        };
    }
    public static void main(String[] args) {
        System.out.println(describe(new Ok("INV-1")));
    }
}
```

```bash
javac --release 21 DemoQ148.java
java DemoQ148
```




### Performance and design trade-offs
Readable algebraic-style handlers can prevent unhandled message states; too many broad patterns reduce clarity.

### Production migration scenario
Dispatch different invoice result variants and reject unexpected message shapes deterministically.

### SDE II interview traps
Use specific patterns before broad ones; `case Object obj` can dominate later cases. Null behavior must be deliberately specified.

### Follow-up interview question
How do guarded patterns affect exhaustiveness, and what happens when a sealed hierarchy changes?

### Interview-ready summary
Pattern matching for switch (final Java 21) can match types, guards (`when`) and null explicitly, and requires exhaustive handling for switch expressions and pattern-switch constructs. It lets you express sealed-result dispatch without chains of downcasts or a catch-all that hides missing domain outcomes.


---

## Q149. Java 21: what are sequenced collections?

**Minimum final-feature JDK for the main sample:** 21+. 

### What?
SequencedCollection, SequencedSet, and SequencedMap (Java 21, JEP 431) unify first/last element operations and reversed-order views for collections with defined encounter order.

### Why did Java introduce it?
They reduce special-case handling between List, LinkedHashSet, LinkedHashMap and deque-like ordered collections.

### How it works internally
New interfaces expose `getFirst`, `getLast`, `addFirst`, `addLast`, `reversed` where supported. `reversed()` generally returns a view, not a detached reverse copy; mutations may reflect through it where modification is supported. `SequencedMap.firstEntry/lastEntry` expose boundary entries.

### Version-specific Java example
Save the following as `DemoQ149.java` and use a matching JDK. Each example is independent; it is not intended to be concatenated with the others.

```java
import java.util.*;
public class DemoQ149 {
    public static void main(String[] args) {
        SequencedCollection<String> items=new ArrayList<>(List.of("A","B","C"));
        System.out.println(items.getFirst()+" "+items.getLast()); // A C
        System.out.println(items.reversed()); // [C, B, A]
        SequencedMap<Integer,String> m=new LinkedHashMap<>();
        m.put(1,"one");m.put(2,"two");
        System.out.println(m.lastEntry()); // 2=two
    }
}
```

```bash
javac --release 21 DemoQ149.java
java DemoQ149
```




### Performance and design trade-offs
Views avoid copying but share backing state and fail-fast/concurrency characteristics. Methods can throw UnsupportedOperationException on collections that do not support requested mutation.

### Production migration scenario
A delivery history service can display the most recent/oldest ordered events using a uniform collection interface.

### SDE II interview traps
HashMap has no encounter order and is not SequencedMap. Don't assume reversed() creates an immutable snapshot.

### Follow-up interview question
How does `List.reversed()` differ from `Collections.reverse(list)`?

### Interview-ready summary
SequencedCollection, SequencedSet, and SequencedMap (Java 21, JEP 431) unify first/last element operations and reversed-order views for collections with defined encounter order. They reduce special-case handling between List, LinkedHashSet, LinkedHashMap and deque-like ordered collections.


---

## Q150. Java 22: what are unnamed variables and patterns?

**Minimum final-feature JDK for the main sample:** 22+. 

### What?
Unnamed variables and patterns (`_`) became final in Java 22 (JEP 456). They explicitly discard values that are intentionally not used, improving intent and preventing accidental references.

### Why did Java introduce it?
Many callback signatures and record patterns require a position, even when the code needs none of the value.

### How it works internally
Underscore is not a usable variable identifier: it is a declaration for an unnamed variable or pattern permitted only in defined contexts (for example catch parameters, enhanced for, lambda parameters, record patterns). A discarded binding cannot be read later.

### Version-specific Java example
Save the following as `DemoQ150.java` and use a matching JDK. Each example is independent; it is not intended to be concatenated with the others.

```java
import java.util.*;
public class DemoQ150 {
    public static void main(String[] args) {
        List<String> words=List.of("a","b","c");
        int[] count={0};
        words.forEach(_ -> count[0]++);
        System.out.println(count[0]); // 3
        try { Integer.parseInt("bad"); }
        catch(NumberFormatException _) { System.out.println("invalid"); }
    }
}
```

```bash
javac --release 22 DemoQ150.java
java DemoQ150
```




### Performance and design trade-offs
No inherent runtime speed guarantee; readability and static analysis benefit by avoiding unused-binding warnings.

### Production migration scenario
An event handler records only a count and deliberately ignores irrelevant payload positions.

### SDE II interview traps
`_` is not a general wildcard expression and cannot be referenced later. Syntax legality varies by statement context and JDK release.

### Follow-up interview question
What happens if you try to access `_` after declaring it as an unnamed lambda parameter?

### Interview-ready summary
Unnamed variables and patterns (`_`) became final in Java 22 (JEP 456). They explicitly discard values that are intentionally not used, improving intent and preventing accidental references. Many callback signatures and record patterns require a position, even when the code needs none of the value.


---

## Q151. Java 22: how does the Foreign Function & Memory API differ from JNI?

**Minimum final-feature JDK for the main sample:** 22+. 

### What?
The Foreign Function & Memory (FFM) API became final in Java 22 (JEP 454), offering foreign function calls and native memory access through typed layouts, arenas and method handles, rather than manually authored JNI glue.

### Why did Java introduce it?
FFM makes native integration easier to express and manage safely in Java where external native libraries are unavoidable.

### How it works internally
A `MemorySegment` represents a bounded memory region; `Arena` governs its lifetime; `Linker` and `SymbolLookup` resolve native symbols and create downcall handles. Access checks and restricted operations help avoid misuse, but native code can still crash the JVM. Native access policy can require `--enable-native-access` for modules.

### Version-specific Java example
Save the following as `DemoQ151.java` and use a matching JDK. Each example is independent; it is not intended to be concatenated with the others.

```java
import java.lang.foreign.*;
public class DemoQ151 {
    public static void main(String[] args) {
        try (Arena arena=Arena.ofConfined()) {
            MemorySegment segment=arena.allocate(ValueLayout.JAVA_INT);
            segment.set(ValueLayout.JAVA_INT,0,42);
            System.out.println(segment.get(ValueLayout.JAVA_INT,0)); // 42
        }
    }
}
```

```bash
javac --release 22 DemoQ151.java
java DemoQ151
```




### Performance and design trade-offs
Native calls may avoid bespoke JNI wrappers but carry call-boundary, layout, lifetime and safety costs; prefer ordinary Java libraries where possible.

### Production migration scenario
A document OCR/native compression SDK might be integrated through FFM when no maintained Java binding exists.

### SDE II interview traps
FFM is not a security sandbox and doesn't make arbitrary native pointer use memory-safe. Review platform ABI and deployment architecture.

### Follow-up interview question
How does an Arena enforce lifetime, and why does a stale MemorySegment fail?

### Interview-ready summary
The Foreign Function & Memory (FFM) API became final in Java 22 (JEP 454), offering foreign function calls and native memory access through typed layouts, arenas and method handles, rather than manually authored JNI glue. FFM makes native integration easier to express and manage safely in Java where external native libraries are unavoidable.


---

## Q152. Java 23–24: what problem do stream gatherers solve?

**Minimum final-feature JDK for the main sample:** 24+. 

### What?
Stream Gatherers were previewed in Java 22 (JEP 461), previewed again in Java 23 (JEP 473), and finalized in Java 24 (JEP 485). They enable custom intermediate operations that can keep state, emit several outputs and coordinate pipeline execution.

### Why did Java introduce it?
Standard map/filter/flatMap cannot conveniently express every sliding-window, fold-and-scan or stateful transformation without awkward intermediate collections.

### How it works internally
`Stream.gather(Gatherer)` installs a stage with optional initializer, integrator, combiner and finisher. `Gatherers.windowFixed(n)`, `scan(...)`, `fold(...)`, and `mapConcurrent(...)` offer common patterns; custom gatherers must respect cancellation and parallel combining contracts.

### Version-specific Java example
Save the following as `DemoQ152.java` and use a matching JDK. Each example is independent; it is not intended to be concatenated with the others.

```java
import java.util.*;
import java.util.stream.*;
public class DemoQ152 {
    public static void main(String[] args) {
        List<List<Integer>> windows=Stream.of(1,2,3,4,5)
            .gather(Gatherers.windowFixed(2)).toList();
        System.out.println(windows); // [[1, 2], [3, 4], [5]]
    }
}
```

```bash
javac --release 24 DemoQ152.java
java DemoQ152
```




### Performance and design trade-offs
Built-in gatherers avoid boilerplate, but state buffering and ordering constraints can increase memory and reduce parallel scaling.

### Production migration scenario
Process invoice events into fixed-size reconciliation batches without collecting all events up front.

### SDE II interview traps
Gatherers are not Java 23 final; Java 24 is the stable baseline. `windowFixed` produces lists of at most requested size, including possibly a final partial window.

### Follow-up interview question
How does a stateful gatherer interact with parallel streams and short-circuiting?

### Interview-ready summary
Stream Gatherers were previewed in Java 22 (JEP 461), previewed again in Java 23 (JEP 473), and finalized in Java 24 (JEP 485). They enable custom intermediate operations that can keep state, emit several outputs and coordinate pipeline execution. Standard map/filter/flatMap cannot conveniently express every sliding-window, fold-and-scan or stateful transformation without awkward intermediate collections.


---

## Q153. Java 24: how did monitor synchronization change virtual-thread pinning?

**Minimum final-feature JDK for the main sample:** 24+. 

### What?
Java 24's JEP 491 reworked monitor synchronization so virtual threads blocked in synchronized methods/blocks can release their carrier platform threads rather than being pinned by monitor use as in earlier implementations.

### Why did Java introduce it?
Legacy synchronized libraries can run more scalably with virtual threads when blocking on monitors or performing blocking operations under monitor ownership.

### How it works internally
The HotSpot implementation changed how Java monitors cooperate with virtual thread scheduling; it preserves mutual-exclusion semantics but reduces monitor-related pinning. Other pinning conditions, notably native/foreign code paths and certain VM interactions, can remain. JFR and thread dumps remain essential for version-specific investigation.

### Version-specific Java example
Save the following as `DemoQ153.java` and use a matching JDK. Each example is independent; it is not intended to be concatenated with the others.

```java
import java.util.concurrent.*;
public class DemoQ153 {
    static synchronized void guarded() throws InterruptedException {
        Thread.sleep(20);
        System.out.println(Thread.currentThread().isVirtual());
    }
    public static void main(String[] args) throws Exception {
        try(var exec=Executors.newVirtualThreadPerTaskExecutor()){
            Future<?> f=exec.submit(() -> {
                try { guarded(); } catch(InterruptedException e){Thread.currentThread().interrupt();}
            });
            f.get();
        }
    }
}
```

```bash
javac --release 24 DemoQ153.java
java DemoQ153
```




### Performance and design trade-offs
Less pinning improves concurrency under monitor contention, but long lock hold time still serializes critical sections and can harm throughput.

### Production migration scenario
A legacy invoice parser uses synchronized caches; on Java 21 it may limit carrier availability, while Java 24 reduces some pinning issues without fixing lock contention.

### SDE II interview traps
The change does not eliminate all virtual-thread pinning or turn synchronized into a nonblocking lock.

### Follow-up interview question
How would you differentiate 'carrier pinning' from ordinary long monitor contention in JFR?

### Interview-ready summary
Java 24's JEP 491 reworked monitor synchronization so virtual threads blocked in synchronized methods/blocks can release their carrier platform threads rather than being pinned by monitor use as in earlier implementations. Legacy synchronized libraries can run more scalably with virtual threads when blocking on monitors or performing blocking operations under monitor ownership.


---

## Q154. Java 25: what are flexible constructor bodies and their restrictions?

**Minimum final-feature JDK for the main sample:** 25+. 

### What?
Flexible Constructor Bodies (final Java 25, JEP 513) allow statements before `super(...)` or `this(...)` in a constructor, provided they do not use the not-yet-initialized object in ways forbidden by Java's construction rules.

### Why did Java introduce it?
Input validation and normalization can occur before a superclass constructor executes, reducing constructor pitfalls and improving invariant establishment.

### How it works internally
The constructor prologue permits certain computations and initializations, including assignment to fields declared in the class in controlled circumstances, but may not access instance members through an uninitialized `this` or invoke instance behavior prematurely. Constructor delegation and definite-assignment rules still apply.

### Version-specific Java example
Save the following as `DemoQ154.java` and use a matching JDK. Each example is independent; it is not intended to be concatenated with the others.

```java
public class DemoQ154 {
    static class Base {
        Base(String name){System.out.println("base:"+name);}
    }
    static class Child extends Base {
        Child(String name) {
            if(name==null||name.isBlank())throw new IllegalArgumentException("name");
            super(name.strip()); // legal Java 25
        }
    }
    public static void main(String[] args){new Child(" order ");}
}
```

```bash
javac --release 25 DemoQ154.java
java DemoQ154
```




### Performance and design trade-offs
No assured runtime speed improvement; clearer validation and fewer invalid partially initialized objects are the main benefits.

### Production migration scenario
Validate a tenant or invoice ID before calling a legacy base constructor that may log or invoke overridable hooks.

### SDE II interview traps
Do not claim any arbitrary `this` usage is allowed before `super`. The feature changes source legality, not the need to avoid overridable calls from constructors.

### Follow-up interview question
What may safely be done before `super`, and why does invoking an instance method there fail?

### Interview-ready summary
Flexible Constructor Bodies (final Java 25, JEP 513) allow statements before `super(...)` or `this(...)` in a constructor, provided they do not use the not-yet-initialized object in ways forbidden by Java's construction rules. Input validation and normalization can occur before a superclass constructor executes, reducing constructor pitfalls and improving invariant establishment.


---

## Q155. Java 25: what are compact source files and instance main methods?

**Minimum final-feature JDK for the main sample:** 25+. 

### What?
Compact Source Files and Instance Main Methods (final Java 25, JEP 512) allow small programs without an explicit class declaration and with an instance `void main()` entry point.

### Why did Java introduce it?
They improve approachability for scripts, demos and teaching while remaining Java source compiled into ordinary class-file structures.

### How it works internally
A compact compilation unit implicitly declares a class and makes java.base exports available. A launcher can invoke an eligible instance main, instantiating the implicit class. Source-file mode can run the file directly; full project modularity and explicit classes remain appropriate for large services.

### Version-specific Java example
Save the following as `DemoQ155.java` and use a matching JDK. Each example is independent; it is not intended to be concatenated with the others.

```java
// File: DemoQ155.java (JDK 25)
void main() {
    IO.println("invoice-tool");
    IO.println(42);
}
```

```bash
java DemoQ155.java
```




### Performance and design trade-offs
This is a developer-experience change, not a throughput optimization; it shouldn't replace maintainable package/module structure for Spring apps.

### Production migration scenario
Write an ad hoc JSON migration validation utility with less boilerplate, keeping production code modular.

### SDE II interview traps
A compact source file example must be saved exactly as shown, without a public class wrapper. It requires JDK 25 final support.

### Follow-up interview question
How does an instance main differ from static public main and how is it launched?

### Interview-ready summary
Compact Source Files and Instance Main Methods (final Java 25, JEP 512) allow small programs without an explicit class declaration and with an instance `void main()` entry point. They improve approachability for scripts, demos and teaching while remaining Java source compiled into ordinary class-file structures.


---

## Q156. Java 25: what are module import declarations?

**Minimum final-feature JDK for the main sample:** 25+. 

### What?
Module Import Declarations (final Java 25, JEP 511) allow `import module java.base;` to import on demand public top-level types from all packages exported by a module.

### Why did Java introduce it?
They shorten import lists in demos and modular code, particularly for modules exporting many packages.

### How it works internally
The compiler resolves imported public types through a module's exported packages, subject to module readability and name ambiguity rules. A single-type import can disambiguate collisions. Importing a module does not `opens` its packages for deep reflection and does not automatically resolve every missing dependency.

### Version-specific Java example
Save the following as `DemoQ156.java` and use a matching JDK. Each example is independent; it is not intended to be concatenated with the others.

```java
// File: DemoQ156.java (JDK 25)
import module java.base;
public class DemoQ156 {
    public static void main(String[] args) {
        List<String> ids=List.of("INV-1","INV-2");
        Path file=Path.of("invoices.txt");
        System.out.println(ids.size()+" "+file.getFileName());
    }
}
```

```bash
javac --release 25 DemoQ156.java
java DemoQ156
```




### Performance and design trade-offs
Compile-time convenience with no intrinsic runtime speed effect; explicit imports can remain clearer in large codebases.

### Production migration scenario
A small tool needs collection, time and file APIs; a single java.base module import can simplify its source.

### SDE II interview traps
`import module` is not a Java module declaration and does not make private/internal packages accessible.

### Follow-up interview question
How do you disambiguate `Date` if two imported modules export matching simple names?

### Interview-ready summary
Module Import Declarations (final Java 25, JEP 511) allow `import module java.base;` to import on demand public top-level types from all packages exported by a module. They shorten import lists in demos and modular code, particularly for modules exporting many packages.


---

## Q157. Java 25: why is structured concurrency still a preview feature?

**Minimum final-feature JDK for the main sample:** 25 (Java 25 preview; enable preview). 

### What?
Structured Concurrency remained a preview feature in Java 25 (JEP 505, fifth preview). Its API groups related concurrent subtasks into a lexical scope with well-defined joining, result collection and cancellation policies.

### Why did Java introduce it?
It makes failures, deadlines and cancellation of parallel operations easier to reason about than detached CompletableFuture graphs.

### How it works internally
A StructuredTaskScope (JDK 25 preview API) owns forked subtasks; scope joins and enforces lifecycle before closing, allowing cancellation and observability to be linked to a request. API design has evolved across previews, especially between JDK 21 and 25, so examples must target one exact release and enable preview.

### Version-specific Java example
Save the following as `DemoQ157.java` and use a matching JDK. Each example is independent; it is not intended to be concatenated with the others.

```java
// File: DemoQ157.java; JDK 25 with --enable-preview
// Demonstrates preview API shape; review JDK 25 docs before adopting.
import java.util.concurrent.*;
public class DemoQ157 {
    public static void main(String[] args) throws Exception {
        try (var scope = StructuredTaskScope.open()) {
            var a = scope.fork(() -> "customer");
            var b = scope.fork(() -> "risk");
            scope.join();
            System.out.println(a.get()+"-"+b.get());
        }
    }
}
```

```bash
javac --enable-preview --release 25 DemoQ157.java
java --enable-preview DemoQ157
```




### Performance and design trade-offs
Lexical ownership can reduce leaked work and improve observability, but concurrent I/O still consumes external resources. Preview APIs may change, making them risky for long-lived stable-service code.

### Production migration scenario
Fetch risk score and customer information in parallel for invoice approval, cancelling sibling work when business policy requires it.

### SDE II interview traps
A preview is not a permanent, compatibility-guaranteed feature, and StructuredTaskScope APIs from JDK 21 previews are not guaranteed source-compatible with JDK 25.

### Follow-up interview question
When is CompletableFuture preferable in a Java 17 production service?

### Interview-ready summary
Structured Concurrency remained a preview feature in Java 25 (JEP 505, fifth preview). Its API groups related concurrent subtasks into a lexical scope with well-defined joining, result collection and cancellation policies. It makes failures, deadlines and cancellation of parallel operations easier to reason about than detached CompletableFuture graphs.


---

## Q158. How would you migrate a Spring service from Java 8 to 17 or 21 safely?

**Minimum final-feature JDK for the main sample:** 17+. 

### What?
A Java 8→17/21 migration is a dependency, build-tool, runtime, behavior and operational rollout, not just changing sourceCompatibility. Start with supported JDK and framework baselines, scan removed APIs and illegal reflection, then upgrade libraries and tests.

### Why did Java introduce it?
Frameworks, bytecode plugins, JAXB/JAX-WS dependencies, javax→jakarta namespace changes, TLS/charset defaults, GC flags and container behavior can fail independently.

### How it works internally
Inventory services, `java -version`, Maven/Gradle plugins, dependency trees, TLS providers and JVM flags. Upgrade Gradle/Maven and Spring Boot to compatible branches (Spring Boot 3 requires Java 17 and Spring Framework 6; Boot 2 is older and uses javax for many APIs). Compile with `--release`; run `jdeps`, `jdeprscan`, tests, contract tests and load tests. Canary, compare heap/RSS/GC/p99 and maintain rollback.

### Version-specific Java example
Save the following as `DemoQ158.java` and use a matching JDK. Each example is independent; it is not intended to be concatenated with the others.

```java
import java.nio.charset.StandardCharsets;
public class DemoQ158 {
    public static void main(String[] args) {
        System.out.println("runtime="+Runtime.version());
        System.out.println("charset="+StandardCharsets.UTF_8);
        System.out.println("feature="+Runtime.version().feature());
    }
}
```

```bash
javac --release 17 DemoQ158.java
java DemoQ158
jdeps -summary app.jar # if app.jar exists
```


**Additional note:** Build compatibility: javac --release 17 DemoQ158.java; jdeps -summary app.jar; jdeprscan app.jar


### Performance and design trade-offs
New JDKs can improve GC and virtual-thread scalability, but older agents, bytecode tools and native libraries can regress; measure under matched traffic.

### Production migration scenario
Migrate an OpenText invoice Spring service in stages: first 8→17 with current dependencies, then Spring Boot 3/Jakarta as a separate scoped change, and finally consider Java 21 virtual threads where useful.

### SDE II interview traps
Don't replace javax.persistence with jakarta.persistence blindly without matching framework stack; watch Date/Time and encoding behavior, serialization and reflective access.

### Follow-up interview question
How would you stage migration for zero downtime with Kafka consumers and pending retries?

### Interview-ready summary
A Java 8→17/21 migration is a dependency, build-tool, runtime, behavior and operational rollout, not just changing sourceCompatibility. Start with supported JDK and framework baselines, scan removed APIs and illegal reflection, then upgrade libraries and tests. Frameworks, bytecode plugins, JAXB/JAX-WS dependencies, javax→jakarta namespace changes, TLS/charset defaults, GC flags and container behavior can fail independently.


## Migration playbook: Java 8 → 17 → 21/25

1. **Discover the baseline:** list runtime images, OS, build plugin versions, Maven/Gradle versions, Spring Boot version, JNI/native libraries, agents, JDK vendor, GC flags and dependencies.
2. **Separate migrations:** move the JVM and build chain first where supported; plan Spring Boot 2 → 3 / Jakarta migration distinctly because this is not just a Java language upgrade.
3. **Compile accurately:** use `--release 17` or `--release 21` for the target; don't assume compiling with JDK 25 makes the output compatible with 17.
4. **API scan:** run `jdeps` and `jdeprscan` on artifacts, search removed Java EE modules, illegal deep reflection, internal `sun.*` access, charset assumptions and old TLS/certificate behavior.
5. **Behavioral tests:** verify JSON date/time parsing, decimal precision, queue delivery/idempotency, database isolation, ActiveMQ/Kafka integration, HTTP client timeouts and security filters.
6. **Perf baseline:** compare warmup, startup, allocation, heap/RSS, GC pauses, CPU, queue lag and p50/p95/p99 using the same workloads.
7. **Incremental rollout:** use canaries and rollback-ready images; avoid multiple concurrent changes to JDK, JVM flags, framework and persistence behavior if you cannot isolate their impact.
8. **Optional features:** adopt virtual threads only where I/O waits justify them and respect downstream connection limits; defer preview APIs in production without explicit upgrade/testing plans.

## SDE II exercises

1. Build a **multi-release compatibility matrix** for snippets, clearly marking Java 8, 11, 17, 21, 22, 24 and 25 support.
2. Refactor an old Java 8 status switch into Java 14+ switch expressions, then Java 21 sealed-type pattern switch.
3. Compare Java 8 `Collectors.toList()` and Java 16 `Stream.toList()` mutability/null expectations.
4. Implement a validated record for immutable invoice summary with a defensive copy of line items.
5. Profile 1000 blocking HTTP requests on platform pools vs virtual threads, limiting concurrent outbound requests and comparing tail latency.
6. Migrate a legacy Spring Boot test app from Java 8 to 17 and document removed modules and reflective access failures.
7. Demonstrate ScopedValue dynamic binding versus ThreadLocal cleanup, including a request-bound nested call.
8. Evaluate structured concurrency **only** in a Java 25 preview lab and explain source-compatibility risks.

## Primary references

- [Oracle Java SE 25: Language changes by release](https://docs.oracle.com/en/java/javase/25/language/java-language-changes-release.html)
- [Oracle JDK 25 migration notes](https://docs.oracle.com/en/java/javase/25/migrate/significant-changes-jdk-25.html)
- [OpenJDK JEP index](https://openjdk.org/jeps/0)
- [JEP 400: UTF-8 by default](https://openjdk.org/jeps/400)
- [JEP 444: Virtual Threads](https://openjdk.org/jeps/444)
- [JEP 454: Foreign Function & Memory API](https://openjdk.org/jeps/454)
- [JEP 485: Stream Gatherers](https://openjdk.org/jeps/485)
- [JEP 491: Synchronize virtual threads without pinning](https://openjdk.org/jeps/491)
- [JEP 505: Structured Concurrency (Fifth Preview)](https://openjdk.org/jeps/505)
- [JEP 506: Scoped Values](https://openjdk.org/jeps/506)
- [JEP 511: Module Import Declarations](https://openjdk.org/jeps/511)
- [JEP 512: Compact Source Files and Instance Main Methods](https://openjdk.org/jeps/512)
- [JEP 513: Flexible Constructor Bodies](https://openjdk.org/jeps/513)

**Progress policy:** the chapter records authored answers, not mastery. Mark questions done in [QUESTIONS.md](../QUESTIONS.md) after explaining contract + mechanism, running a version-appropriate sample, discussing production trade-offs and answering a follow-up.
