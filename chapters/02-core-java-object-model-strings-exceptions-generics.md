# Chapter 02 — Java Object Model, Strings, Exceptions & Generics

**SDE II interview handbook · Q016–Q035 · 20 detailed answers · Java 17+ examples (concepts generally applicable across Java 8–25 where supported).**

> Each example is independent. Do not concatenate all examples into a single Java file. Q033 is an intentionally unsafe demonstration and produces unchecked compilation warnings. Examples are designed to be compilable individually; they have not been executed as a test suite.

[Back to handbook README](../README.md) · [Full 263-question index](../QUESTIONS.md) · [Chapter 01](01-oop-polymorphism.md)

## Study objectives
- Explain aliasing, equality contracts and why Java uses pass-by-value.
- Defend immutable DTO design, use Strings and boxed primitives safely.
- Predict exception precedence, resource cleanup and suppressed exceptions.
- Reason about erasure, variance, wildcards, heap pollution and runtime proxies.
- Connect each mechanism to production defects in invoice/order management.

## Question directory
- [Q016: What is Java pass-by-value when the argument is an object reference?](#q016-what-is-java-passbyvalue-when-the-argument-is-an-object-reference)
- [Q017: How do ==, equals and identityHashCode differ?](#q017-how-do-equals-and-identityhashcode-differ)
- [Q018: What properties must equals satisfy, and how can inheritance break symmetry?](#q018-what-properties-must-equals-satisfy-and-how-can-inheritance-break-symmetry)
- [Q019: Why must equal objects have equal hash codes but not vice versa?](#q019-why-must-equal-objects-have-equal-hash-codes-but-not-vice-versa)
- [Q020: How would you implement an immutable class containing a mutable List?](#q020-how-would-you-implement-an-immutable-class-containing-a-mutable-list)
- [Q021: What is the string pool and how does intern work?](#q021-what-is-the-string-pool-and-how-does-intern-work)
- [Q022: When do string concatenation and StringBuilder differ in allocation cost?](#q022-when-do-string-concatenation-and-stringbuilder-differ-in-allocation-cost)
- [Q023: Why is String immutable, and what benefits does that provide?](#q023-why-is-string-immutable-and-what-benefits-does-that-provide)
- [Q024: How do boxing, unboxing and Integer caching affect equality?](#q024-how-do-boxing-unboxing-and-integer-caching-affect-equality)
- [Q025: When can unboxing throw NullPointerException?](#q025-when-can-unboxing-throw-nullpointerexception)
- [Q026: How do BigDecimal.equals and compareTo differ for monetary amounts?](#q026-how-do-bigdecimalequals-and-compareto-differ-for-monetary-amounts)
- [Q027: What happens when finally returns or throws?](#q027-what-happens-when-finally-returns-or-throws)
- [Q028: How does try-with-resources order resource closure and suppressed exceptions?](#q028-how-does-trywithresources-order-resource-closure-and-suppressed-exceptions)
- [Q029: When should an exception be checked versus unchecked?](#q029-when-should-an-exception-be-checked-versus-unchecked)
- [Q030: How does type erasure affect runtime generic types?](#q030-how-does-type-erasure-affect-runtime-generic-types)
- [Q031: Why is List<Integer> not a subtype of List<Number>?](#q031-why-is-listinteger-not-a-subtype-of-listnumber)
- [Q032: Explain PECS with a method that copies elements between collections.](#q032-explain-pecs-with-a-method-that-copies-elements-between-collections)
- [Q033: What is heap pollution and why are generic varargs risky?](#q033-what-is-heap-pollution-and-why-are-generic-varargs-risky)
- [Q034: How do reflection, annotations and dynamic proxies work?](#q034-how-do-reflection-annotations-and-dynamic-proxies-work)
- [Q035: How do shallow and deep copies differ for nested objects?](#q035-how-do-shallow-and-deep-copies-differ-for-nested-objects)

## Q016. What is Java pass-by-value when the argument is an object reference?

### What?
Java always passes an argument's value. For a reference variable, that value identifies an object; Java copies the reference value into the parameter. Therefore two variables can point to the same mutable object, but reassigning the parameter cannot reassign the caller's variable.

### Why?
Confusion here causes bugs in service methods that mutate request DTOs or incorrectly expect an output parameter to be replaced.

### How does it work internally?
At invocation, parameters are initialized from evaluated argument values. A mutation through the copied reference operates on the shared object; assigning a new object changes only the local parameter. No object is automatically deep-copied.

### Runnable Java example (Java 17+)
Save as `DemoQ016.java`, then run `javac DemoQ016.java && java DemoQ016` (in a shell that supports `&&`). Snippets are independent.

```java
import java.util.*;
class DemoQ016 {
  static void change(List<String> values) {
    values.add("changed");
    values = new ArrayList<>();
    values.add("local-only");
  }
  public static void main(String[] args) {
    List<String> a = new ArrayList<>(List.of("initial"));
    change(a);
    System.out.println(a); // [initial, changed]
  }
}
```

### Production scenario
An API service that appends to a caller-owned list modifies state visible to other layers. Prefer immutable DTOs or defensive copies at boundaries.

### Interview trap
Neither “objects are passed by reference” nor “Java passes a copy of the object” is accurate. Java passes a copy of the reference value.

### Interview follow-up
What changes if the caller uses List.of instead of ArrayList? Why doesn't reassignment propagate?

### Interview-ready explanation
Java always passes an argument's value. For a reference variable, that value identifies an object; Java copies the reference value into the parameter. Therefore two variables can point to the same mutable object, but reassigning the parameter cannot reassign the caller's variable. Confusion here causes bugs in service methods that mutate request DTOs or incorrectly expect an output parameter to be replaced.

---

## Q017. How do ==, equals and identityHashCode differ?

### What?
For reference operands, == tests whether both references identify the same object; Object.equals defaults to identity but a class may override it for logical equality. System.identityHashCode returns the identity-based hash value even if hashCode was overridden.

### Why?
Business identifiers such as invoice IDs should often compare by value, while identity checks matter for object graphs, caches keyed by exact instances, and diagnosing aliasing.

### How does it work internally?
The == operator compares reference identity; equals dispatches dynamically to the receiver's implementation; identityHashCode does not call the override. Identity hash codes are not guaranteed unique and are not memory addresses.

### Runnable Java example (Java 17+)
Save as `DemoQ017.java`, then run `javac DemoQ017.java && java DemoQ017` (in a shell that supports `&&`). Snippets are independent.

```java
class DemoQ017 {
  record Id(String value) {}
  public static void main(String[] args) {
    Id a = new Id("INV-1"), b = new Id("INV-1");
    System.out.println(a == b); // false
    System.out.println(a.equals(b)); // true
    System.out.println(a.hashCode() == b.hashCode()); // true
    System.out.println(System.identityHashCode(a) == System.identityHashCode(b));
    // not specified: identity hashes may collide
  }
}
```

### Production scenario
A deduplication Map keyed by invoice value objects needs equals/hashCode, not reference identity.

### Interview trap
Identical hash codes do not prove identity or equality. Never infer a physical memory address from identityHashCode.

### Interview follow-up
When would IdentityHashMap be appropriate, and how does it treat equal-but-distinct keys?

### Interview-ready explanation
For reference operands, == tests whether both references identify the same object; Object.equals defaults to identity but a class may override it for logical equality. System.identityHashCode returns the identity-based hash value even if hashCode was overridden. Business identifiers such as invoice IDs should often compare by value, while identity checks matter for object graphs, caches keyed by exact instances, and diagnosing aliasing.

---

## Q018. What properties must equals satisfy, and how can inheritance break symmetry?

### What?
For non-null references, equals must be reflexive, symmetric, transitive, consistent, and return false for null. A subclass that adds equality-relevant fields can violate symmetry when a parent accepts any instanceof Parent but a child requires Child.

### Why?
Equality inconsistencies produce non-deterministic-looking behavior in sets, maps, assertions and domain deduplication.

### How does it work internally?
If Parent.equals(child) returns true based on an ID while Child.equals(parent) returns false because the parent lacks a region, symmetry breaks. Prefer immutable final value types/records, composition, or deliberately designed canEqual logic when inheritance is unavoidable.

### Runnable Java example (Java 17+)
Save as `DemoQ018.java`, then run `javac DemoQ018.java && java DemoQ018` (in a shell that supports `&&`). Snippets are independent.

```java
class DemoQ018 {
  record AccountKey(String id, String region) {}
  public static void main(String[] args) {
    AccountKey a = new AccountKey("A", "EU");
    AccountKey b = new AccountKey("A", "US");
    System.out.println(a.equals(b)); // false: both fields count
    System.out.println(a.equals(null)); // false
  }
}
```

### Production scenario
A customer hierarchy where different subtypes disagree on which fields define identity can allow apparent duplicates or failed lookups.

### Interview trap
Using getClass instead of instanceof changes cross-subclass equality but does not, by itself, guarantee a sound hierarchy-wide business contract.

### Interview follow-up
Show a concrete Parent/Child pair that violates symmetry. How would you redesign it?

### Interview-ready explanation
For non-null references, equals must be reflexive, symmetric, transitive, consistent, and return false for null. A subclass that adds equality-relevant fields can violate symmetry when a parent accepts any instanceof Parent but a child requires Child. Equality inconsistencies produce non-deterministic-looking behavior in sets, maps, assertions and domain deduplication.

---

## Q019. Why must equal objects have equal hash codes but not vice versa?

### What?
The equals/hashCode contract demands that a.equals(b) implies a.hashCode()==b.hashCode(). The converse is not required: finite int hash space means distinct values inevitably collide.

### Why?
Hash collections use a hash to locate candidate buckets, then equality to discriminate candidate keys. Unequal hashes for equal keys can make a HashMap lookup fail.

### How does it work internally?
A hash map spreads the key hash to choose a bucket; candidates in the bucket are examined using key equality. The exact layout is implementation-dependent, but the contract is part of Java's API.

### Runnable Java example (Java 17+)
Save as `DemoQ019.java`, then run `javac DemoQ019.java && java DemoQ019` (in a shell that supports `&&`). Snippets are independent.

```java
import java.util.*;
class DemoQ019 {
  record Key(int id) { @Override public int hashCode() { return 7; } }
  public static void main(String[] args) {
    Key a = new Key(1), b = new Key(2), c = new Key(1);
    System.out.println(a.hashCode() == b.hashCode()); // true
    System.out.println(a.equals(b)); // false
    Map<Key,String> map = new HashMap<>();
    map.put(a, "found");
    System.out.println(map.get(c)); // found
  }
}
```

### Production scenario
An entity ID is mutated after insertion into a HashSet; its hash may change and removal can fail. Immutable keys are safer.

### Interview trap
A good hash reduces collision frequency but is not a uniqueness guarantee. Equal keys must use consistent hash code across the period they are used as keys.

### Interview follow-up
What happens when an object is mutated after insertion? Why can a constant hash be correct but slow?

### Interview-ready explanation
The equals/hashCode contract demands that a.equals(b) implies a.hashCode()==b.hashCode(). The converse is not required: finite int hash space means distinct values inevitably collide. Hash collections use a hash to locate candidate buckets, then equality to discriminate candidate keys. Unequal hashes for equal keys can make a HashMap lookup fail.

---

## Q020. How would you implement an immutable class containing a mutable List?

### What?
A class is immutable when its externally observable state cannot change after construction. A final reference to a mutable List is insufficient: callers may still change list contents.

### Why?
Immutable request and configuration data are easier to share between threads, cache safely and reason about without hidden aliasing.

### How does it work internally?
Validate in the constructor; defensively copy incoming mutable collections; keep fields private final; expose immutable views/copies rather than mutable internals. Copy nested mutable elements too: List.copyOf performs a shallow element copy and rejects null elements.

### Runnable Java example (Java 17+)
Save as `DemoQ020.java`, then run `javac DemoQ020.java && java DemoQ020` (in a shell that supports `&&`). Snippets are independent.

```java
import java.util.*;
final class Invoice {
  private final List<String> lines;
  Invoice(List<String> input) {
    this.lines = List.copyOf(Objects.requireNonNull(input));
  }
  List<String> lines() { return lines; }
}
class DemoQ020 {
  public static void main(String[] args) {
    List<String> input = new ArrayList<>(List.of("one"));
    Invoice invoice = new Invoice(input);
    input.add("two");
    System.out.println(invoice.lines()); // [one]
    try { invoice.lines().add("x"); }
    catch (UnsupportedOperationException e) { System.out.println("immutable"); }
  }
}
```

### Production scenario
A shared configuration snapshot should not change when an admin DTO or request collection is reused and modified elsewhere.

### Interview trap
Unmodifiable wrappers such as Collections.unmodifiableList may reflect mutations in the underlying source. List.copyOf protects against structural aliasing, not mutation of contained objects.

### Interview follow-up
How would you make List<MutableLineItem> deeply immutable? Are records always deeply immutable?

### Interview-ready explanation
A class is immutable when its externally observable state cannot change after construction. A final reference to a mutable List is insufficient: callers may still change list contents. Immutable request and configuration data are easier to share between threads, cache safely and reason about without hidden aliasing.

---

## Q021. What is the string pool and how does intern work?

### What?
The string pool is a JVM-maintained canonicalization mechanism for String values. String literals (and compile-time constant string expressions) refer to interned strings. String.intern returns a canonical reference equal in value to the receiver.

### Why?
Sharing common immutable strings saves duplicates and allows canonical references, although equality logic must still use equals.

### How does it work internally?
Literal and constant-expression references are resolved according to Java string interning rules. new String(...) explicitly creates a distinct String instance; calling intern on it finds or establishes the canonical pooled String. Pool implementation/storage details can vary by JVM/version.

### Runnable Java example (Java 17+)
Save as `DemoQ021.java`, then run `javac DemoQ021.java && java DemoQ021` (in a shell that supports `&&`). Snippets are independent.

```java
class DemoQ021 {
  public static void main(String[] args) {
    String literal = "invoice";
    String folded = "in" + "voice";
    String built = new String("invoice");
    System.out.println(literal == folded); // true
    System.out.println(literal == built); // false
    System.out.println(literal == built.intern()); // true
  }
}
```

### Production scenario
Thousands of repeated status labels may benefit from stable enums or canonical representations; indiscriminate interning of user-supplied values can increase retained data.

### Interview trap
Do not use == for value comparison even when literals happen to share references. Runtime concatenation is not necessarily interned.

### Interview follow-up
What is the difference between compile-time constants and runtime string construction?

### Interview-ready explanation
The string pool is a JVM-maintained canonicalization mechanism for String values. String literals (and compile-time constant string expressions) refer to interned strings. String.intern returns a canonical reference equal in value to the receiver. Sharing common immutable strings saves duplicates and allows canonical references, although equality logic must still use equals.

---

## Q022. When do string concatenation and StringBuilder differ in allocation cost?

### What?
String is immutable. Repeated concatenation in a loop can create many intermediate values, whereas StringBuilder maintains a mutable expandable buffer and typically avoids repeated intermediate String creation.

### Why?
Hot paths such as audit record formatting and constructing large response fragments can create avoidable garbage and GC pressure.

### How does it work internally?
Java compilers may fold literal constants and use invokedynamic/StringConcatFactory for many + expressions on modern JDKs. A single expression is often efficient; a loop that repeatedly extends an existing String can still perform repeated copying. Benchmark realistic workloads rather than assuming all + uses explicit builders.

### Runnable Java example (Java 17+)
Save as `DemoQ022.java`, then run `javac DemoQ022.java && java DemoQ022` (in a shell that supports `&&`). Snippets are independent.

```java
class DemoQ022 {
  static String build(int n) {
    StringBuilder b = new StringBuilder(n * 3);
    for (int i = 0; i < n; i++) b.append(i).append(',');
    return b.toString();
  }
  public static void main(String[] args) {
    System.out.println(build(3)); // 0,1,2,
    System.out.println("order-" + 42); // order-42
  }
}
```

### Production scenario
A batch service logging a very long concatenated payload should use structured logging or a builder only when needed, avoiding sensitive data exposure.

### Interview trap
Do not claim + is always O(n²) or StringBuilder is always faster; compiler optimizations, data size and escape analysis matter.

### Interview follow-up
How would you benchmark builder vs concatenation without dead-code elimination?

### Interview-ready explanation
String is immutable. Repeated concatenation in a loop can create many intermediate values, whereas StringBuilder maintains a mutable expandable buffer and typically avoids repeated intermediate String creation. Hot paths such as audit record formatting and constructing large response fragments can create avoidable garbage and GC pressure.

---

## Q023. Why is String immutable, and what benefits does that provide?

### What?
A String's character sequence cannot be changed through its API. Mutating operations return another String rather than modifying the original.

### Why?
Immutability enables safe sharing across threads, predictable hash-based keys, string pooling and reliable class or resource names. Some security properties benefit from stable strings, although String is not ideal for clearing sensitive secrets from memory.

### How does it work internally?
The String class prevents subclassing; its internal representation is not exposed mutably. Modern OpenJDK uses a compact byte[] representation with a coder indicator for common encodings, but that is an implementation detail, not an API guarantee.

### Runnable Java example (Java 17+)
Save as `DemoQ023.java`, then run `javac DemoQ023.java && java DemoQ023` (in a shell that supports `&&`). Snippets are independent.

```java
import java.util.*;
class DemoQ023 {
  public static void main(String[] args) {
    String key = "INV-1";
    Map<String,Integer> counts = new HashMap<>();
    counts.put(key, 1);
    String upper = key.toLowerCase();
    System.out.println(key); // INV-1
    System.out.println(upper); // inv-1
    System.out.println(counts.get("INV-1")); // 1
  }
}
```

### Production scenario
Request IDs and map keys remain stable even if another component invokes replacement or normalization functions.

### Interview trap
String immutability does not make a mutable container holding Strings thread-safe; nor does it guarantee safe handling of passwords in heap dumps.

### Interview follow-up
Why is StringBuilder mutable and not generally thread-safe?

### Interview-ready explanation
A String's character sequence cannot be changed through its API. Mutating operations return another String rather than modifying the original. Immutability enables safe sharing across threads, predictable hash-based keys, string pooling and reliable class or resource names. Some security properties benefit from stable strings, although String is not ideal for clearing sensitive secrets from memory.

---

## Q024. How do boxing, unboxing and Integer caching affect equality?

### What?
Boxing converts primitive int to Integer; unboxing converts Integer to int. Integer.valueOf caches at least values -128 through 127, so some separately boxed equal values can share a reference.

### Why?
Mistaking cached object identity for numeric equality causes data-dependent bugs when account IDs or counts move outside the cache range.

### How does it work internally?
Autoboxing generally uses valueOf. == between two references compares identity; == between a primitive and an Integer can unbox the wrapper and compare numeric values. Cache boundaries beyond the required range are implementation/configuration details.

### Runnable Java example (Java 17+)
Save as `DemoQ024.java`, then run `javac DemoQ024.java && java DemoQ024` (in a shell that supports `&&`). Snippets are independent.

```java
class DemoQ024 {
  public static void main(String[] args) {
    Integer a = 127, b = 127;
    Integer x = 128, y = 128;
    System.out.println(a == b); // true (guaranteed cached range)
    System.out.println(x.equals(y)); // true
    System.out.println(x == y); // do not rely on this result
    int z = 128;
    System.out.println(x == z); // true via unboxing
  }
}
```

### Production scenario
An API compares boxed status codes using == and passes tests for 100 but fails for 500. Use Objects.equals or primitive comparisons appropriately.

### Interview trap
The cached range can vary outside -128..127. Never present Integer 128 identity as guaranteed false on every JVM.

### Interview follow-up
Why is Objects.equals(a,b) safer when either wrapper may be null?

### Interview-ready explanation
Boxing converts primitive int to Integer; unboxing converts Integer to int. Integer.valueOf caches at least values -128 through 127, so some separately boxed equal values can share a reference. Mistaking cached object identity for numeric equality causes data-dependent bugs when account IDs or counts move outside the cache range.

---

## Q025. When can unboxing throw NullPointerException?

### What?
Unboxing a null wrapper throws NullPointerException because there is no primitive value to extract.

### Why?
Nullable database columns, JSON fields and configuration properties frequently use Integer/Boolean wrappers. Implicit unboxing can make a seemingly harmless arithmetic or conditional expression fail.

### How does it work internally?
Compiler-inserted unboxing behaves like calling intValue or booleanValue on the wrapper. This can happen in assignments, arithmetic, comparisons with primitives, and conditional expressions.

### Runnable Java example (Java 17+)
Save as `DemoQ025.java`, then run `javac DemoQ025.java && java DemoQ025` (in a shell that supports `&&`). Snippets are independent.

```java
import java.util.*;
class DemoQ025 {
  static int safe(Integer count) { return Objects.requireNonNullElse(count, 0); }
  public static void main(String[] args) {
    Integer count = null;
    System.out.println(safe(count)); // 0
    try { int unsafe = count; System.out.println(unsafe); }
    catch (NullPointerException ex) { System.out.println("NPE on unboxing"); }
  }
}
```

### Production scenario
An order quantity fetched via LEFT JOIN is nullable; auto-unboxing in total calculation produces a 500 error. Validate or assign a domain-appropriate default at boundary.

### Interview trap
A null Boolean in if(flag) also unboxes and throws. Defaulting null to zero may mask missing-data defects; validate where zero is not a legal fallback.

### Interview follow-up
What is the difference between nullable Integer and OptionalInt at an API boundary?

### Interview-ready explanation
Unboxing a null wrapper throws NullPointerException because there is no primitive value to extract. Nullable database columns, JSON fields and configuration properties frequently use Integer/Boolean wrappers. Implicit unboxing can make a seemingly harmless arithmetic or conditional expression fail.

---

## Q026. How do BigDecimal.equals and compareTo differ for monetary amounts?

### What?
BigDecimal.equals compares both numerical value and scale; compareTo compares numeric value ignoring scale. Thus 2.0 and 2.00 compare equal numerically but are not equals-equal.

### Why?
Monetary APIs may preserve decimal scale for display/accounting while comparisons typically need numeric equality. Inconsistent choice can cause duplicate keys or surprising sorted-set behavior.

### How does it work internally?
The unscaled integer and scale together represent the value. HashMap and HashSet use equals/hashCode; TreeSet ordinarily uses compareTo or a comparator to determine equivalence. Prefer explicit currency and scale policies.

### Runnable Java example (Java 17+)
Save as `DemoQ026.java`, then run `javac DemoQ026.java && java DemoQ026` (in a shell that supports `&&`). Snippets are independent.

```java
import java.math.*;
import java.util.*;
class DemoQ026 {
  public static void main(String[] args) {
    BigDecimal a = new BigDecimal("2.0"), b = new BigDecimal("2.00");
    System.out.println(a.equals(b)); // false
    System.out.println(a.compareTo(b) == 0); // true
    System.out.println(new HashSet<>(List.of(a,b)).size()); // 2
    System.out.println(new TreeSet<>(List.of(a,b)).size()); // 1
    System.out.println(new BigDecimal("10.00").multiply(new BigDecimal("0.05")));
  }
}
```

### Production scenario
A finance service checks tax thresholds with compareTo and normalizes amounts to a specified currency scale before persistence.

### Interview trap
Avoid new BigDecimal(0.1) for decimal expectations; prefer strings or BigDecimal.valueOf. Never assume two numerically equal BigDecimals hash identically.

### Interview follow-up
Which rounding mode should a payment system use and where must rounding occur?

### Interview-ready explanation
BigDecimal.equals compares both numerical value and scale; compareTo compares numeric value ignoring scale. Thus 2.0 and 2.00 compare equal numerically but are not equals-equal. Monetary APIs may preserve decimal scale for display/accounting while comparisons typically need numeric equality. Inconsistent choice can cause duplicate keys or surprising sorted-set behavior.

---

## Q027. What happens when finally returns or throws?

### What?
A finally block normally runs after try/catch as the flow leaves it, even when the try returns or throws. If finally itself returns or throws, its abrupt completion replaces the prior pending return or exception.

### Why?
A cleanup block that returns or throws unexpectedly can hide the original failure, making incident diagnosis and retry behavior misleading.

### How does it work internally?
Java preserves a pending completion reason while entering finally, then uses finally's outcome if it is abrupt. System.exit, process termination or VM failure are examples where execution of finally is not assured.

### Runnable Java example (Java 17+)
Save as `DemoQ027.java`, then run `javac DemoQ027.java && java DemoQ027` (in a shell that supports `&&`). Snippets are independent.

```java
class DemoQ027 {
  static int bad() {
    try { return 1; }
    finally { return 2; }
  }
  public static void main(String[] args) {
    System.out.println(bad()); // 2
    try { throw new IllegalStateException("original"); }
    finally { System.out.println("cleanup"); }
  }
}
```

### Production scenario
An invoice submitter catches a service failure but a finally-return reports success to the caller. Never return from finally; use try-with-resources for AutoCloseable cleanup.

### Interview trap
A finally block may not complete on abrupt process termination; do not claim it is guaranteed under all conditions.

### Interview follow-up
What if close also throws while the business operation already failed?

### Interview-ready explanation
A finally block normally runs after try/catch as the flow leaves it, even when the try returns or throws. If finally itself returns or throws, its abrupt completion replaces the prior pending return or exception. A cleanup block that returns or throws unexpectedly can hide the original failure, making incident diagnosis and retry behavior misleading.

---

## Q028. How does try-with-resources order resource closure and suppressed exceptions?

### What?
Resources declared in try-with-resources are closed in reverse declaration order. If the try body throws and close also throws, the body exception is primary and closure exceptions are attached as suppressed exceptions.

### Why?
Preserving the original failure prevents cleanup errors from obscuring the business failure. This is especially important for JDBC, streams, transaction helpers and file parsing.

### How does it work internally?
The compiler arranges structured finally-like cleanup. Each AutoCloseable is initialized in declaration order and closed right-to-left. If no body failure occurs, a close failure can become the primary exception.

### Runnable Java example (Java 17+)
Save as `DemoQ028.java`, then run `javac DemoQ028.java && java DemoQ028` (in a shell that supports `&&`). Snippets are independent.

```java
class DemoQ028 {
  static class R implements AutoCloseable {
    final String id; R(String id) { this.id = id; }
    public void close() { System.out.println("close " + id); throw new IllegalStateException(id); }
  }
  public static void main(String[] args) {
    try (R a = new R("A"); R b = new R("B")) {
      throw new IllegalArgumentException("body");
    } catch (Exception e) {
      System.out.println(e.getMessage()); // body
      for (Throwable t : e.getSuppressed()) System.out.println(t.getMessage()); // B, A
    }
  }
}
```

### Production scenario
An S3-to-database import fails parsing while both file and cursor cleanup fail; logs should include suppressed exceptions, not just the top-level message.

### Interview trap
Do not confuse suppressed exceptions with causal chains (getCause). Closing order is opposite of initialization order.

### Interview follow-up
What happens if resource construction fails halfway through the resource declaration?

### Interview-ready explanation
Resources declared in try-with-resources are closed in reverse declaration order. If the try body throws and close also throws, the body exception is primary and closure exceptions are attached as suppressed exceptions. Preserving the original failure prevents cleanup errors from obscuring the business failure. This is especially important for JDBC, streams, transaction helpers and file parsing.

---

## Q029. When should an exception be checked versus unchecked?

### What?
Checked exceptions must be caught or declared (excluding subclasses of RuntimeException and Error). Unchecked exceptions do not require compile-time declaration.

### Why?
Checked errors can document a recoverable operation-specific failure; unchecked errors often represent contract violations or failures that cannot usefully be recovered at each call layer.

### How does it work internally?
throws participates in compilation and overriding constraints, not automatic recovery. Design domain exceptions around meaningful policy: retryable timeout vs permanent validation failure; preserve causes and avoid leaking vendor-specific internals.

### Runnable Java example (Java 17+)
Save as `DemoQ029.java`, then run `javac DemoQ029.java && java DemoQ029` (in a shell that supports `&&`). Snippets are independent.

```java
import java.io.*;
class DemoQ029 {
  static String read(String path) throws IOException {
    try (BufferedReader in = new BufferedReader(new StringReader(path))) {
      return in.readLine();
    }
  }
  public static void main(String[] args) {
    try { System.out.println(read("hello")); }
    catch (IOException e) { System.out.println("I/O failure: " + e.getMessage()); }
  }
}
```

### Production scenario
An external government API timeout should be categorized for bounded retry; invalid invoice payloads should be rejected without retry. Whether an exception is checked does not itself determine retryability.

### Interview trap
Do not catch Exception indiscriminately or swallow InterruptedException. Avoid throwing new RuntimeException without a cause when wrapping a checked failure.

### Interview follow-up
How should Spring @Transactional rollback rules change for checked business exceptions?

### Interview-ready explanation
Checked exceptions must be caught or declared (excluding subclasses of RuntimeException and Error). Unchecked exceptions do not require compile-time declaration. Checked errors can document a recoverable operation-specific failure; unchecked errors often represent contract violations or failures that cannot usefully be recovered at each call layer.

---

## Q030. How does type erasure affect runtime generic types?

### What?
Java's generics are primarily compile-time type checks. Erasure removes most type arguments from runtime class identity, replacing type parameters with bounds (or Object) and generating casts and bridge methods as needed.

### Why?
Erasure supports compatibility with pre-generics bytecode but constrains reflection, overloading, runtime checks and certain serializers.

### How does it work internally?
List<String> and List<Integer> are instances of the same raw List implementation at runtime. Parameterized type metadata may still be available on declared fields, method signatures and superclass/interface relationships through reflection; do not claim all generic type information disappears.

### Runnable Java example (Java 17+)
Save as `DemoQ030.java`, then run `javac DemoQ030.java && java DemoQ030` (in a shell that supports `&&`). Snippets are independent.

```java
import java.util.*;
class DemoQ030 {
  public static void main(String[] args) {
    List<String> a = new ArrayList<>();
    List<Integer> b = new ArrayList<>();
    System.out.println(a.getClass() == b.getClass()); // true
    // if (a instanceof List<String>) {} // illegal generic type test
    System.out.println(a instanceof List<?>); // true
  }
}
```

### Production scenario
A JSON parser cannot reliably construct List<Invoice> using only List.class; it often requires an explicit type token or reflection metadata.

### Interview trap
You cannot overload f(List<String>) and f(List<Integer>) because their erased signatures clash.

### Interview follow-up
What bridge method might a compiler synthesize for a generic override?

### Interview-ready explanation
Java's generics are primarily compile-time type checks. Erasure removes most type arguments from runtime class identity, replacing type parameters with bounds (or Object) and generating casts and bridge methods as needed. Erasure supports compatibility with pre-generics bytecode but constrains reflection, overloading, runtime checks and certain serializers.

---

## Q031. Why is List<Integer> not a subtype of List<Number>?

### What?
Java mutable generic collections are invariant: even though Integer extends Number, List<Integer> is not a List<Number>.

### Why?
If it were assignable, code accepting List<Number> could append a Double to a List<Integer>, defeating compile-time type safety.

### How does it work internally?
Use a bounded wildcard to express restricted variance: List<? extends Number> permits reading Number values but generally cannot accept a non-null element; List<? super Integer> permits adding Integers but yields Object on general reads.

### Runnable Java example (Java 17+)
Save as `DemoQ031.java`, then run `javac DemoQ031.java && java DemoQ031` (in a shell that supports `&&`). Snippets are independent.

```java
import java.util.*;
class DemoQ031 {
  static double sum(List<? extends Number> nums) {
    return nums.stream().mapToDouble(Number::doubleValue).sum();
  }
  public static void main(String[] args) {
    List<Integer> values = new ArrayList<>(List.of(1,2,3));
    System.out.println(sum(values)); // 6.0
    List<? super Integer> destination = new ArrayList<Number>();
    destination.add(5);
    System.out.println(destination.get(0)); // 5 (static type Object)
  }
}
```

### Production scenario
A reporting service should accept List<? extends Number> for read-only aggregation and avoid forcing callers to copy List<Integer> into List<Number>.

### Interview trap
Arrays are covariant and can throw ArrayStoreException at runtime, but Java generics intentionally reject the analogous unsafe assignment.

### Interview follow-up
Why can't you add a Number to List<? extends Number>?

### Interview-ready explanation
Java mutable generic collections are invariant: even though Integer extends Number, List<Integer> is not a List<Number>. If it were assignable, code accepting List<Number> could append a Double to a List<Integer>, defeating compile-time type safety.

---

## Q032. Explain PECS with a method that copies elements between collections.

### What?
PECS means Producer Extends, Consumer Super. A source that provides T values uses ? extends T; a destination that consumes T values uses ? super T.

### Why?
The API can safely copy from a subtype collection to a broader-type collection without callers making unsafe casts.

### How does it work internally?
The source read returns T-compatible values, while the destination is guaranteed to accept T. Wildcard capture lets the implementation handle unknown exact generic arguments while preserving constraints.

### Runnable Java example (Java 17+)
Save as `DemoQ032.java`, then run `javac DemoQ032.java && java DemoQ032` (in a shell that supports `&&`). Snippets are independent.

```java
import java.util.*;
class DemoQ032 {
  static <T> void copy(List<? super T> dest, List<? extends T> src) {
    for (T item : src) dest.add(item);
  }
  public static void main(String[] args) {
    List<Integer> src = List.of(1,2);
    List<Number> dst = new ArrayList<>();
    copy(dst, src);
    System.out.println(dst); // [1, 2]
  }
}
```

### Production scenario
An ETL ingestion API copies typed parsed events into a broader event sink while preserving compile-time guarantees.

### Interview trap
PECS is about the usage of a collection in a method, not whether its class is inherently producer or consumer. A List<T> can be both.

### Interview follow-up
When would a type parameter <T> be better than a wildcard, and when is Collections.copy preferable?

### Interview-ready explanation
PECS means Producer Extends, Consumer Super. A source that provides T values uses ? extends T; a destination that consumes T values uses ? super T. The API can safely copy from a subtype collection to a broader-type collection without callers making unsafe casts.

---

## Q033. What is heap pollution and why are generic varargs risky?

### What?
Heap pollution occurs when a variable of a parameterized type refers to an object that is not of that type. Generic varargs create an array of an erased type, enabling unsafe aliasing through Object[].

### Why?
A method can compile with warnings and later fail with ClassCastException far from the unsafe assignment.

### How does it work internally?
Arrays are reified and covariant; generic type arguments are erased. A generic-varargs array can be assigned to Object[] and have an incompatible List stored. @SafeVarargs is a programmer assertion, only valid when implementation does not make unsafe operations on the varargs array.

### Runnable Java example (Java 17+)
Save as `DemoQ033.java`, then run `javac DemoQ033.java && java DemoQ033` (in a shell that supports `&&`). Snippets are independent.

```java
import java.util.*;
class DemoQ033 {
  static void corrupt(List<String>... lists) {
    Object[] array = lists;
    array[0] = List.of(42);
  }
  public static void main(String[] args) {
    List<String> strings = new ArrayList<>(List.of("a"));
    List<String>[] arr = new List[]{strings}; // unchecked assignment
    corrupt(arr);
    try { String s = arr[0].get(0); System.out.println(s); }
    catch (ClassCastException e) { System.out.println("heap pollution detected"); }
  }
}
```

### Production scenario
A homegrown generic utility with @SafeVarargs can conceal a type-safety defect that breaks a data transformation pipeline at runtime.

### Interview trap
This demo intentionally triggers unchecked warnings. Never add @SafeVarargs merely to silence a warning; prove array contents are neither mutated unsafely nor exposed.

### Interview follow-up
Why is new List<String>[10] illegal while new List<?>[10] is allowed?

### Interview-ready explanation
Heap pollution occurs when a variable of a parameterized type refers to an object that is not of that type. Generic varargs create an array of an erased type, enabling unsafe aliasing through Object[]. A method can compile with warnings and later fail with ClassCastException far from the unsafe assignment.

---

## Q034. How do reflection, annotations and dynamic proxies work?

### What?
Reflection inspects classes, members and metadata at runtime. Annotations are structured metadata whose retention policy controls whether they are visible to reflection. A JDK dynamic proxy implements interfaces and routes method calls through an InvocationHandler.

### Why?
Dependency injection, validation, transactional interception, serialization and testing frameworks use these tools to build behavior around domain classes.

### How does it work internally?
Reflection APIs expose Method/Field/Constructor; runtime-retained annotations can be queried with getAnnotation. Proxy.newProxyInstance generates an object implementing designated interfaces, and its InvocationHandler receives reflective Method objects. Class-based proxies require other mechanisms, such as bytecode-generated subclasses.

### Runnable Java example (Java 17+)
Save as `DemoQ034.java`, then run `javac DemoQ034.java && java DemoQ034` (in a shell that supports `&&`). Snippets are independent.

```java
import java.lang.annotation.*;
import java.lang.reflect.*;
class DemoQ034 {
  @Retention(RetentionPolicy.RUNTIME) @interface Audited {}
  interface Service { @Audited String run(String id); }
  public static void main(String[] args) {
    Service s = (Service) Proxy.newProxyInstance(
      Service.class.getClassLoader(), new Class<?>[]{Service.class},
      (proxy, method, arguments) -> {
        System.out.println(method.isAnnotationPresent(Audited.class)); // true
        return "done:" + arguments[0];
      });
    System.out.println(s.run("INV-1")); // done:INV-1
  }
}
```

### Production scenario
Spring transactional advice often depends on proxies. Self-invocation on the target object may bypass proxy interception, so a @Transactional method may not open a new transaction.

### Interview trap
JDK proxies implement interfaces; they do not inherit concrete class implementations. Reflective access can be restricted by Java's module boundaries and security policies.

### Interview follow-up
Why can self-invocation bypass AOP advice? What are the limits of class-based proxying for final methods?

### Interview-ready explanation
Reflection inspects classes, members and metadata at runtime. Annotations are structured metadata whose retention policy controls whether they are visible to reflection. A JDK dynamic proxy implements interfaces and routes method calls through an InvocationHandler. Dependency injection, validation, transactional interception, serialization and testing frameworks use these tools to build behavior around domain classes.

---

## Q035. How do shallow and deep copies differ for nested objects?

### What?
A shallow copy creates a new outer object but reuses references to nested objects. A deep copy duplicates the mutable nested state needed for isolation, potentially recursively.

### Why?
Accidental sharing of nested invoice line items can corrupt audit snapshots, async jobs and rollback previews.

### How does it work internally?
Define the intended isolation boundary explicitly. Copy constructors or mapping functions are often clearer than Object.clone or general-purpose serialization. Immutable nested objects can safely be shared; cycles, polymorphism and external resources complicate full deep copying.

### Runnable Java example (Java 17+)
Save as `DemoQ035.java`, then run `javac DemoQ035.java && java DemoQ035` (in a shell that supports `&&`). Snippets are independent.

```java
import java.util.*;
class DemoQ035 {
  static class Item { String name; Item(String n) { name=n; } }
  public static void main(String[] args) {
    List<Item> original = new ArrayList<>(List.of(new Item("A")));
    List<Item> shallow = new ArrayList<>(original);
    List<Item> deep = new ArrayList<>();
    for (Item item : original) deep.add(new Item(item.name));
    original.get(0).name = "B";
    System.out.println(shallow.get(0).name); // B
    System.out.println(deep.get(0).name); // A
  }
}
```

### Production scenario
An invoice edit request should preserve an independent pre-change snapshot for audit; simply copying the List does not snapshot mutable line objects.

### Interview trap
List.copyOf and record constructors alone do not deep-copy elements. A naïve recursive copier can loop forever on cyclic object graphs.

### Interview follow-up
How would you deep-copy a graph with shared references or cycles without duplicating the same logical node?

### Interview-ready explanation
A shallow copy creates a new outer object but reuses references to nested objects. A deep copy duplicates the mutable nested state needed for isolation, potentially recursively. Accidental sharing of nested invoice line items can corrupt audit snapshots, async jobs and rollback previews.


## Hands-on practice and self-assessment

1. Explain Q016, Q018 and Q020 on a whiteboard in five minutes without using the words “Java passes objects by reference.”
2. Write property-based tests for the equals/hashCode contract, then mutate a HashMap key to reproduce broken lookup behavior.
3. Compare `new BigDecimal("2.0")` with `new BigDecimal("2.00")` in HashSet and TreeSet, including a custom comparator.
4. For Q028, change which resource throws on close and predict the primary versus suppressed exceptions.
5. Rewrite an unsafe `List` API with bounded wildcards; remove all unchecked warnings except Q033's intentional example.
6. Build a small `Service` dynamic proxy that logs call duration, and state why a proxied interface method is different from subclass interception.

**Completion rubric:** mark the corresponding question complete in `QUESTIONS.md` only when you can explain the contract, predict the code output, identify at least one trap and apply it to a production scenario.

## Authoritative references
- [Java SE 25 JLS — Types, values and variables](https://docs.oracle.com/javase/specs/jls/se25/html/jls-4.html)
- [Java SE 25 JLS — Classes](https://docs.oracle.com/javase/specs/jls/se25/html/jls-8.html)
- [Java SE 25 JLS — Exceptions](https://docs.oracle.com/javase/specs/jls/se25/html/jls-11.html)
- [Java SE 25 JLS — Expressions and try-with-resources](https://docs.oracle.com/javase/specs/jls/se25/html/jls-14.html)
- [Java SE 25 JLS — Method invocation and conversions](https://docs.oracle.com/javase/specs/jls/se25/html/jls-15.html)
- [Java SE 25 API — Object](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/lang/Object.html)
- [Java SE 25 API — BigDecimal](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/math/BigDecimal.html)
- [Java SE 25 API — Proxy](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/lang/reflect/Proxy.html)
