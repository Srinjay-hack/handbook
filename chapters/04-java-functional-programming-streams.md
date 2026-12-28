# Chapter 04 — Java 8 Functional Programming & Stream Internals (SDE II)

**Q060–Q079 · 20 in-depth answers · standalone Java 17+ examples**

This chapter covers foundational Java 8 APIs plus later extensions (Java 10 `toUnmodifiableList`, Java 16 `mapMulti` and `Stream.toList`). Each `DemoQxxx.java` example is independent; snippets are intended to compile on Java 17+, but **have not yet been run as a test suite**.

[Handbook README](../README.md) · [Full question checklist](../QUESTIONS.md) · [Chapter 03](03-java-collections-internals.md)

## Learning outcomes
- Explain how SAM target typing and lambda capture work (including invokedynamic implementation strategies).
- Describe lazy pipeline traversal, spliterators, short-circuiting and ordered versus unordered streams.
- Use composition, grouping, collectors, reduction and primitive streams correctly.
- Distinguish safety from performance in parallel streams; avoid external side effects and dangerous blocking.
- Answer version-specific interview traps and connect examples to invoice/order processing.

## Index
- Q060. What makes an interface functional?
- Q061. How do Predicate, Function, Consumer and Supplier differ?
- Q062. What does effectively final mean for lambda capture?
- Q063. How do lambda this and anonymous-class this differ?
- Q064. How do method references resolve overloaded methods?
- Q065. Why are streams lazy and single-use?
- Q066. How do map, flatMap and mapMulti differ?
- Q067. What is short-circuiting and why can peek be unreliable for side effects?
- Q068. How do encounter order and forEachOrdered differ?
- Q069. What makes a reduction associative and safe in parallel?
- Q070. How do collector supplier, accumulator, combiner and finisher work?
- Q071. How does groupingBy differ from groupingByConcurrent?
- Q072. How do you resolve duplicate keys with Collectors.toMap?
- Q073. Compare reduce and collect for mutable accumulation.
- Q074. When can parallel streams be slower or unsafe?
- Q075. What happens if you modify a stream source during traversal?
- Q076. Compare Optional.orElse and orElseGet.
- Q077. Why should Optional generally not be used as an entity field?
- Q078. How do primitive streams reduce boxing?
- Q079. Compare Collectors.toList, toUnmodifiableList and Stream.toList.

## Q060. What makes an interface functional?

### What?
A functional interface has exactly one abstract method after ignoring public Object-method redeclarations and accounting for inherited signatures. It can still declare any number of default, static, and private methods. @FunctionalInterface requests compile-time checking but is not necessary for lambda compatibility.

### Why?
Lambda expressions provide implementations of a *target type* rather than existing as standalone untyped functions. A single abstract method (SAM) gives the compiler an unambiguous parameter/return contract.

### How it works internally
During target typing, javac infers the SAM's parameter and result types, checks the lambda body, and generally emits invokedynamic linked to LambdaMetafactory on common JVMs. The JVM may realize the function through a generated implementation object; lambda object identity and allocation strategy are not guaranteed. Generic SAM signatures may be specialized by target typing.

### Runnable Java example
Save this independent snippet as `DemoQ60.java` and execute with a Java 17+ JDK:

```bash
javac DemoQ60.java
java DemoQ60
```

```java
@FunctionalInterface
interface Validator {
    boolean valid(String value);
    default boolean invalid(String v) { return !valid(v); }
    static Validator nonBlank() { return s -> s != null && !s.isBlank(); }
}
public class DemoQ060 {
    public static void main(String[] args) {
        Validator v = Validator.nonBlank();
        System.out.println(v.valid("order")); // true
        System.out.println(v.invalid("  ")); // true
    }
}
```

### Performance trade-offs
Usually concise and efficient but capture allocations and megamorphic calls can matter; benchmark hot paths rather than assume lambdas are free.

### Production scenario
Invoice validation rules can be passed as functional collaborators without creating a new class per rule; keep business rule names understandable.

### Interview traps
Two declared methods can still form one functional contract if one overrides an Object method; conversely unrelated abstract methods make an interface nonfunctional. An abstract class is not a functional interface.

### SDE II follow-up question
Can a functional interface extend two interfaces with identical abstract method signatures? Why is Comparator functional despite having many methods?

### Interview-ready explanation
A functional interface has exactly one abstract method after ignoring public Object-method redeclarations and accounting for inherited signatures. It can still declare any number of default, static, and private methods. @FunctionalInterface requests compile-time checking but is not necessary for lambda compatibility. Lambda expressions provide implementations of a *target type* rather than existing as standalone untyped functions. A single abstract method (SAM) gives the compiler an unambiguous parameter/return contract.


---

## Q061. How do Predicate, Function, Consumer and Supplier differ?

### What?
Predicate<T> tests T and returns boolean; Function<T,R> transforms T into R; Consumer<T> accepts T and returns void; Supplier<T> provides T without an input argument. BinaryOperator<T> and UnaryOperator<T> specialize Function-like contracts.

### Why?
Matching semantic roles makes higher-order code easier to test and compose, for example filter, mapping, notifications, and lazy creation.

### How it works internally
Stream.filter accepts Predicate; Stream.map accepts Function; forEach accepts Consumer; Stream.generate accepts Supplier. Predicate has and/or/negate; Function has andThen/compose; Consumer has andThen. Supplier has no inherent caching: get can execute fresh work each call.

### Runnable Java example
Save this independent snippet as `DemoQ61.java` and execute with a Java 17+ JDK:

```bash
javac DemoQ61.java
java DemoQ61
```

```java
import java.util.*;
import java.util.function.*;
public class DemoQ061 {
    public static void main(String[] args) {
        Predicate<String> good = s -> s.startsWith("INV");
        Function<String,Integer> length = String::length;
        Consumer<Integer> print = System.out::println;
        Supplier<String> fallback = () -> "INV-DEFAULT";
        String id = Optional.of("INV-123").filter(good).orElseGet(fallback);
        print.accept(length.apply(id)); // 7
    }
}
```

### Performance trade-offs
Composition adds call layers that the JIT may inline. Side-effectful Consumers can complicate retry and parallel execution; prefer pure transformations in stream stages.

### Production scenario
For a Spring service, use Predicate<Invoice> for reusable filtering and Supplier<Client> for deferred creation, without hiding network I/O behind innocent-looking lambdas.

### Interview traps
Consumer and Supplier need not be pure; no automatic memoization, synchronization, exception wrapping, or asynchronous execution is provided.

### SDE II follow-up question
What is the difference between Function.andThen and Function.compose, and how would you handle checked exceptions?

### Interview-ready explanation
Predicate<T> tests T and returns boolean; Function<T,R> transforms T into R; Consumer<T> accepts T and returns void; Supplier<T> provides T without an input argument. BinaryOperator<T> and UnaryOperator<T> specialize Function-like contracts. Matching semantic roles makes higher-order code easier to test and compose, for example filter, mapping, notifications, and lazy creation.


---

## Q062. What does effectively final mean for lambda capture?

### What?
A local variable captured by a lambda must be final or *effectively final*: assigned at most once and never subsequently reassigned. This restricts the variable binding, not mutation of a referenced object's contents.

### Why?
Stack-local variables can disappear after their method returns; capturing a stable value avoids ambiguous synchronization semantics for reassignment and enables safe lambda implementation strategies.

### How it works internally
Javac validates definite assignment and effective finality; captures of local values become part of the lambda's runtime environment. Fields are not subject to this restriction, and mutation of captured mutable objects remains possible but may be unsafe between threads.

### Runnable Java example
Save this independent snippet as `DemoQ62.java` and execute with a Java 17+ JDK:

```bash
javac DemoQ62.java
java DemoQ62
```

```java
import java.util.*;
public class DemoQ062 {
    public static void main(String[] args) {
        String prefix = "INV-";
        List<String> out = new ArrayList<>();
        List.of("1", "2").forEach(s -> out.add(prefix + s));
        System.out.println(out); // [INV-1, INV-2]
        // prefix = "NEW-"; // would break effective finality
    }
}
```

### Performance trade-offs
Non-capturing lambdas can often be reused; capturing lambdas may retain their captured objects and create allocation or memory-lifetime costs depending on optimization.

### Production scenario
A stream capturing a mutable ArrayList may work sequentially, but parallel tasks that call add concurrently risk corruption and incorrect results. Use collect instead.

### Interview traps
Effectively final does not mean the captured object is immutable or thread-safe. Reassigning a captured local causes a compile error, not a concurrent visibility issue.

### SDE II follow-up question
Why does AtomicInteger permit mutation inside a lambda but still require reasoning about shared state?

### Interview-ready explanation
A local variable captured by a lambda must be final or *effectively final*: assigned at most once and never subsequently reassigned. This restricts the variable binding, not mutation of a referenced object's contents. Stack-local variables can disappear after their method returns; capturing a stable value avoids ambiguous synchronization semantics for reassignment and enables safe lambda implementation strategies.


---

## Q063. How do lambda this and anonymous-class this differ?

### What?
Inside a lambda, this refers to the *enclosing instance* and super denotes its superclass context. In an anonymous inner class, this refers to the new anonymous-class instance, which has its own scope.

### Why?
Lambdas express behavior without introducing a new lexical this binding. This distinction matters in callbacks, event handlers, and object ownership.

### How it works internally
A lambda's body shares the surrounding lexical environment, so unqualified instance members resolve against the enclosing class. An anonymous class declares a new anonymous type, potentially shadowing fields and method names.

### Runnable Java example
Save this independent snippet as `DemoQ63.java` and execute with a Java 17+ JDK:

```bash
javac DemoQ63.java
java DemoQ63
```

```java
public class DemoQ063 {
    private final String name = "outer";
    Runnable lambda() { return () -> System.out.println(this.name); }
    Runnable anonymous() {
        return new Runnable() {
            final String name = "inner";
            @Override public void run() { System.out.println(this.name); }
        };
    }
    public static void main(String[] args) {
        DemoQ063 d = new DemoQ063();
        d.lambda().run(); // outer
        d.anonymous().run(); // inner
    }
}
```

### Performance trade-offs
A capturing lambda may retain its enclosing instance; so may an anonymous class. Avoid long-lived listeners that accidentally hold large service graphs.

### Production scenario
A listener registered with a scheduler might keep a controller object reachable. Capture only the needed immutable data or unregister listeners.

### Interview traps
Do not assume this in a lambda points to a generated synthetic lambda object. Lambdas cannot directly declare their own instance fields.

### SDE II follow-up question
How can an anonymous class call a method on the enclosing instance if it shadows that method?

### Interview-ready explanation
Inside a lambda, this refers to the *enclosing instance* and super denotes its superclass context. In an anonymous inner class, this refers to the new anonymous-class instance, which has its own scope. Lambdas express behavior without introducing a new lexical this binding. This distinction matters in callbacks, event handlers, and object ownership.


---

## Q064. How do method references resolve overloaded methods?

### What?
A method reference is shorthand for a lambda whose body invokes a method or constructor. The compiler resolves overloaded method names using the functional interface's target parameter types, arity, and applicable overload rules.

### Why?
Target typing allows concise APIs such as list.sort(String::compareToIgnoreCase), but overloaded references can be ambiguous unless the target type is explicit.

### How it works internally
There are static references Type::staticMethod, bound receiver refs expression::instanceMethod, unbound Type::instanceMethod, and constructor refs Type::new. For unbound instance methods, the first SAM parameter typically supplies the receiver. Resolution happens at compile time; dispatch of an overridden selected instance method is still dynamic at runtime.

### Runnable Java example
Save this independent snippet as `DemoQ64.java` and execute with a Java 17+ JDK:

```bash
javac DemoQ64.java
java DemoQ64
```

```java
import java.util.*;
import java.util.function.*;
public class DemoQ064 {
    static String show(Object x) { return "object"; }
    static String show(String x) { return "string"; }
    public static void main(String[] args) {
        Function<String,String> a = DemoQ064::show;
        Function<Object,String> b = DemoQ064::show;
        System.out.println(a.apply("id")); // string
        System.out.println(b.apply("id")); // object
        ToIntFunction<String> size = String::length;
        System.out.println(size.applyAsInt("INV")); // 3
    }
}
```

### Performance trade-offs
References and equivalent lambdas are often similarly optimized; use whichever is clearer, rather than assuming method references are faster.

### Production scenario
Refactoring an overloaded mapper method can silently affect which overload a specific target-typed method reference resolves to; keep types explicit in complex mappings.

### Interview traps
A method reference doesn't bypass overload resolution or generics. Null and unrelated overloads can create compile-time ambiguity.

### SDE II follow-up question
Explain the receiver and argument mapping for String::length versus someString::length.

### Interview-ready explanation
A method reference is shorthand for a lambda whose body invokes a method or constructor. The compiler resolves overloaded method names using the functional interface's target parameter types, arity, and applicable overload rules. Target typing allows concise APIs such as list.sort(String::compareToIgnoreCase), but overloaded references can be ambiguous unless the target type is explicit.


---

## Q065. Why are streams lazy and single-use?

### What?
Stream intermediate operations are lazy: they normally create a pipeline description, not process elements immediately. A terminal operation triggers traversal. A stream instance is consumable once and cannot be reused after a terminal operation.

### Why?
Laziness permits fusion of operations and short-circuiting, reducing passes and unnecessary processing for large inputs.

### How it works internally
A stream pipeline contains a source, intermediate stages and terminal sink. On terminal evaluation, the implementation traverses the source with chained operations, commonly via a Spliterator. Stateful stages such as sorted can buffer data. Stream reuse after consumption can throw IllegalStateException.

### Runnable Java example
Save this independent snippet as `DemoQ65.java` and execute with a Java 17+ JDK:

```bash
javac DemoQ65.java
java DemoQ65
```

```java
import java.util.*;
import java.util.stream.*;
public class DemoQ065 {
    public static void main(String[] args) {
        Stream<Integer> s = Stream.of(1,2,3)
            .map(x -> { System.out.println("map " + x); return x * 2; });
        System.out.println("constructed");
        System.out.println(s.findFirst().orElseThrow()); // map 1; 2
        try { s.count(); }
        catch (IllegalStateException e) { System.out.println("already used"); }
    }
}
```

### Performance trade-offs
Filter/map stages may fuse into one traversal; however sorting and distinct can require memory or barriers. Streams aren't automatically faster than loops.

### Production scenario
Processing a batch of invoice objects can avoid mapping unused elements with findFirst, but don't assume the same benefit after sorted.

### Interview traps
Some terminal operations (for example count on a sized pipeline with optimizable stages) may avoid executing intermediate actions such as peek. Side effects cannot be used to infer how many elements were visited.

### SDE II follow-up question
Why might sorted().findFirst() still examine all elements?

### Interview-ready explanation
Stream intermediate operations are lazy: they normally create a pipeline description, not process elements immediately. A terminal operation triggers traversal. A stream instance is consumable once and cannot be reused after a terminal operation. Laziness permits fusion of operations and short-circuiting, reducing passes and unnecessary processing for large inputs.


---

## Q066. How do map, flatMap and mapMulti differ?

### What?
map makes one output per input; flatMap replaces each input with a stream and flattens the nested streams; mapMulti (introduced in Java 16) emits zero or more outputs directly to a downstream consumer.

### Why?
Nested order lines and optional transformations require different cardinalities. flatMap is expressive, while mapMulti can avoid creating many tiny intermediary streams.

### How it works internally
map applies Function<T,R>; flatMap applies Function<T,Stream<R>> and closes generated streams after use; mapMulti passes an element and downstream Consumer to BiConsumer, where the callback emits values. Type inference for mapMulti can require explicit type witnesses.

### Runnable Java example
Save this independent snippet as `DemoQ66.java` and execute with a Java 17+ JDK:

```bash
javac DemoQ66.java
java DemoQ66
```

```java
import java.util.*;
import java.util.stream.*;
public class DemoQ066 {
    public static void main(String[] args) {
        List<List<Integer>> nested = List.of(List.of(1,2), List.of(3));
        System.out.println(nested.stream().map(List::size).toList()); // [2, 1]
        System.out.println(nested.stream().flatMap(List::stream).toList()); // [1, 2, 3]
        System.out.println(nested.stream().<Integer>mapMulti(
            (items, downstream) -> items.forEach(downstream)).toList()); // [1, 2, 3]
    }
}
```

### Performance trade-offs
flatMap commonly allocates intermediary streams; mapMulti can improve small-fanout workloads. Measure before optimizing and avoid side-effectful external mutation in callbacks.

### Production scenario
Flatten Invoice -> List<LineItem> with flatMap. If each input conditionally generates just one/two audit events, mapMulti may remove tiny stream overhead.

### Interview traps
mapMulti is not Java 8; use flatMap in Java 8-specific projects. map(List::stream) produces Stream<Stream<T>>, not Stream<T>.

### SDE II follow-up question
How would you eliminate null/empty nested lists without violating the non-null stream contract?

### Interview-ready explanation
map makes one output per input; flatMap replaces each input with a stream and flattens the nested streams; mapMulti (introduced in Java 16) emits zero or more outputs directly to a downstream consumer. Nested order lines and optional transformations require different cardinalities. flatMap is expressive, while mapMulti can avoid creating many tiny intermediary streams.


---

## Q067. What is short-circuiting and why can peek be unreliable for side effects?

### What?
Short-circuit operations such as anyMatch, findFirst, limit and takeWhile may terminate without consuming every source element. peek is intended for diagnostics, not correctness-critical side effects.

### Why?
The stream contract permits optimizations that bypass processing and reduce work. Requiring a side effect in a lazy stage makes business behavior depend on traversal strategy.

### How it works internally
With findFirst, the pipeline can stop once a result is found. With count on a sized source, the implementation may compute cardinality without visiting each element if stages don't change cardinality. Parallel pipelines may invoke callbacks on unexpected threads or on elements that never contribute to the final result.

### Runnable Java example
Save this independent snippet as `DemoQ67.java` and execute with a Java 17+ JDK:

```bash
javac DemoQ67.java
java DemoQ67
```

```java
import java.util.*;
public class DemoQ067 {
    public static void main(String[] args) {
        boolean any = List.of(2,4,5,6).stream()
            .peek(n -> System.out.println("seen " + n))
            .anyMatch(n -> n % 2 != 0);
        System.out.println(any); // true; may stop at 5
        long count = List.of(1,2,3).stream().peek(n -> System.out.println(n)).count();
        System.out.println(count); // 3; peek may not execute
    }
}
```

### Performance trade-offs
Short-circuiting can save substantial work; ordering constraints in parallel pipelines can reduce those gains.

### Production scenario
Never persist invoice audit records from peek in a stream. Perform durable writes in an explicit service operation with error handling and idempotency.

### Interview traps
peek calls are not guaranteed exactly once per source element. In parallel they can run in different threads and output order may vary.

### SDE II follow-up question
Can anyMatch return before all tasks in a parallel stream have stopped running?

### Interview-ready explanation
Short-circuit operations such as anyMatch, findFirst, limit and takeWhile may terminate without consuming every source element. peek is intended for diagnostics, not correctness-critical side effects. The stream contract permits optimizations that bypass processing and reduce work. Requiring a side effect in a lazy stage makes business behavior depend on traversal strategy.


---

## Q068. How do encounter order and forEachOrdered differ?

### What?
Encounter order is the order established by the source and pipeline (for example List or sorted). forEach is free to execute unordered on parallel streams; forEachOrdered preserves encounter order when defined.

### Why?
Preserving output order may matter for CSV exports, but ordering constraints can undermine parallel throughput.

### How it works internally
Spliterators communicate ORDERED characteristics. Stateful operators and forEachOrdered coordinate to deliver results in encounter order even if computation occurs concurrently. For unordered sources such as HashSet, forEachOrdered cannot invent a meaningful business order.

### Runnable Java example
Save this independent snippet as `DemoQ68.java` and execute with a Java 17+ JDK:

```bash
javac DemoQ68.java
java DemoQ68
```

```java
import java.util.*;
public class DemoQ068 {
    public static void main(String[] args) {
        List<Integer> ids = List.of(1,2,3,4);
        ids.parallelStream().forEachOrdered(System.out::print); // 1234
        System.out.println();
        System.out.println(ids.stream().map(x -> x*2).toList()); // [2, 4, 6, 8]
    }
}
```

### Performance trade-offs
forEachOrdered can require buffering/synchronization and reduce parallelism. Use sorted plus explicit ordered terminal only if downstream genuinely requires ordering.

### Production scenario
An order-export report that must list invoice lines by sequence should sort deterministically and write in order rather than rely on HashMap traversal.

### Interview traps
forEachOrdered says nothing about side-effect thread affinity or a natural order for an unordered source.

### SDE II follow-up question
What does unordered() let a parallel stream optimize, especially for distinct/limit?

### Interview-ready explanation
Encounter order is the order established by the source and pipeline (for example List or sorted). forEach is free to execute unordered on parallel streams; forEachOrdered preserves encounter order when defined. Preserving output order may matter for CSV exports, but ordering constraints can undermine parallel throughput.


---

## Q069. What makes a reduction associative and safe in parallel?

### What?
A parallel reduction must use a proper identity and an associative, stateless, non-interfering accumulation operation. Associative means grouping inputs differently does not change the result.

### Why?
The framework partitions data, reduces chunks independently and combines partial results in an unspecified grouping; a non-associative operation changes answers depending on partitioning.

### How it works internally
reduce(identity, accumulator) may apply identity to each partition, then combine partial values. For three-argument reduce, the combiner must be compatible with accumulator and identity. Mutable shared state inside reducers violates stream reduction requirements.

### Runnable Java example
Save this independent snippet as `DemoQ69.java` and execute with a Java 17+ JDK:

```bash
javac DemoQ69.java
java DemoQ69
```

```java
import java.util.*;
public class DemoQ069 {
    public static void main(String[] args) {
        List<Integer> n = List.of(1,2,3,4);
        System.out.println(n.parallelStream().reduce(0,Integer::sum)); // 10
        // Subtraction is not associative: don't use it for parallel reduce.
        System.out.println((10-3)-2); // 5
        System.out.println(10-(3-2)); // 9
    }
}
```

### Performance trade-offs
Parallel reductions can outperform sequential for substantial CPU-intensive associative work; tiny datasets or expensive coordination usually lose.

### Production scenario
A distributed or parallel invoice-total reducer needs an associative aggregation and a well-defined numeric policy; floating-point addition is not mathematically associative due to rounding.

### Interview traps
Even an operation such as double addition can yield different rounding under parallel regrouping. Avoid relying on deterministic encounter order for reduction.

### SDE II follow-up question
Why is identity=1 wrong for a sum reduction? What are trade-offs of BigDecimal?

### Interview-ready explanation
A parallel reduction must use a proper identity and an associative, stateless, non-interfering accumulation operation. Associative means grouping inputs differently does not change the result. The framework partitions data, reduces chunks independently and combines partial results in an unspecified grouping; a non-associative operation changes answers depending on partitioning.


---

## Q070. How do collector supplier, accumulator, combiner and finisher work?

### What?
A Collector defines how to fold stream elements into a result: supplier creates a mutable accumulator; accumulator incorporates an element; combiner merges partial accumulators; finisher transforms the accumulator to its result.

### Why?
These parts allow generic, potentially parallel aggregate construction while isolating intermediate state.

### How it works internally
Collector.of accepts these functions and optional characteristics. In parallel execution, multiple accumulators may exist and the combiner must merge correctly. IDENTITY_FINISH requires that accumulator is also the result; CONCURRENT has additional requirements.

### Runnable Java example
Save this independent snippet as `DemoQ70.java` and execute with a Java 17+ JDK:

```bash
javac DemoQ70.java
java DemoQ70
```

```java
import java.util.*;
import java.util.stream.*;
public class DemoQ070 {
    public static void main(String[] args) {
        Collector<String,StringBuilder,String> join = Collector.of(
            StringBuilder::new,
            (b,s) -> { if(b.length()>0)b.append(","); b.append(s); },
            (left,right) -> {
                if(right.length()>0){if(left.length()>0)left.append(",");left.append(right);}
                return left;
            },
            StringBuilder::toString
        );
        System.out.println(Stream.of("A","B","C").collect(join)); // A,B,C
    }
}
```

### Performance trade-offs
Custom collectors can avoid intermediate collections but may cost more than standard collectors and become incorrect if combiners mutate shared containers unsafely.

### Production scenario
Aggregate invoice validation warnings into compact summaries. In parallel, ensure combiner preserves a valid result and don't assume a shared StringBuilder.

### Interview traps
StringBuilder is not thread-safe, but its use can be safe with isolated per-partition accumulators. Don't mark such a collector CONCURRENT.

### SDE II follow-up question
What would break if the combiner simply returned the left accumulator?

### Interview-ready explanation
A Collector defines how to fold stream elements into a result: supplier creates a mutable accumulator; accumulator incorporates an element; combiner merges partial accumulators; finisher transforms the accumulator to its result. These parts allow generic, potentially parallel aggregate construction while isolating intermediate state.


---

## Q071. How does groupingBy differ from groupingByConcurrent?

### What?
groupingBy produces a Map<K,List<T>> by default, often using HashMap; groupingByConcurrent uses a ConcurrentMap and is an unordered concurrent grouping collector in typical overloads.

### Why?
Grouping can aggregate payments by tenant or invoices by status. Concurrent grouping may scale better under parallel streams when order is irrelevant.

### How it works internally
groupingBy uses the classifier to obtain a key and a downstream collector per group; parallel combining can be expensive as partial maps merge. groupingByConcurrent inserts into concurrent grouping structures; the returned lists are not themselves guaranteed to support independent concurrent mutation after collection.

### Runnable Java example
Save this independent snippet as `DemoQ71.java` and execute with a Java 17+ JDK:

```bash
javac DemoQ71.java
java DemoQ71
```

```java
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.*;
public class DemoQ071 {
    record Invoice(String tenant, int amount) {}
    public static void main(String[] args) {
        List<Invoice> data = List.of(new Invoice("A",10),new Invoice("B",20),new Invoice("A",30));
        Map<String,Long> counts = data.stream().collect(
            Collectors.groupingBy(Invoice::tenant, Collectors.counting()));
        ConcurrentMap<String,List<Invoice>> grouped = data.parallelStream().collect(
            Collectors.groupingByConcurrent(Invoice::tenant));
        System.out.println(counts.get("A")); // 2
        System.out.println(grouped.get("A").size()); // 2
    }
}
```

### Performance trade-offs
groupingByConcurrent may improve parallel workloads with many keys; high contention on a few keys, ordered downstream requirements, and overhead can offset gains.

### Production scenario
Group inbound government invoice callbacks per customer. For canonical order use groupingBy on an ordered stream and choose a downstream collection consciously.

### Interview traps
Neither collector allows a null classifier result in standard implementations. ConcurrentMap does not imply nested values are concurrently mutable.

### SDE II follow-up question
Why might parallel groupingBy spend significant time in its combiner?

### Interview-ready explanation
groupingBy produces a Map<K,List<T>> by default, often using HashMap; groupingByConcurrent uses a ConcurrentMap and is an unordered concurrent grouping collector in typical overloads. Grouping can aggregate payments by tenant or invoices by status. Concurrent grouping may scale better under parallel streams when order is irrelevant.


---

## Q072. How do you resolve duplicate keys with Collectors.toMap?

### What?
Collectors.toMap(keyMapper,valueMapper) throws IllegalStateException on duplicate keys. A merge function resolves collisions; a map supplier controls implementation and ordering.

### Why?
Production data often has repeated invoice IDs due to retries; duplicate-key handling is a business decision, not a convenience default.

### How it works internally
The collector calls key and value mappers and uses Map.merge-like collision semantics with the provided merge function. Choosing first, last, summation or rejection carries distinct meaning. Parallel streams require merge behavior consistent with desired algebra and ordering.

### Runnable Java example
Save this independent snippet as `DemoQ72.java` and execute with a Java 17+ JDK:

```bash
javac DemoQ72.java
java DemoQ72
```

```java
import java.util.*;
import java.util.stream.*;
public class DemoQ072 {
    record Event(String id,long version) {}
    public static void main(String[] args) {
        List<Event> data=List.of(new Event("INV",1),new Event("INV",3));
        Map<String,Event> latest=data.stream().collect(Collectors.toMap(
            Event::id, e->e,
            (a,b)->a.version()>=b.version()?a:b,
            LinkedHashMap::new));
        System.out.println(latest.get("INV").version()); // 3
    }
}
```

### Performance trade-offs
Expected O(n) building with good hashing; merging expensive records can dominate. Duplicate detection should happen with appropriate durability constraints beyond process-local maps.

### Production scenario
When consuming repeated invoice versions, choose the max-version merge; blindly keeping the last encountered element can be nondeterministic in parallel or unordered processing.

### Interview traps
A merge function returning null removes the mapping in Map.merge semantics; null mapped values are not generally supported by toMap.

### SDE II follow-up question
How would you detect conflicting events with the same version but different payload hashes?

### Interview-ready explanation
Collectors.toMap(keyMapper,valueMapper) throws IllegalStateException on duplicate keys. A merge function resolves collisions; a map supplier controls implementation and ordering. Production data often has repeated invoice IDs due to retries; duplicate-key handling is a business decision, not a convenience default.


---

## Q073. Compare reduce and collect for mutable accumulation.

### What?
reduce combines stream elements into a value using associative functions; collect is designed for mutable reduction with controlled accumulator creation and combination.

### Why?
Trying to build a List or StringBuilder with reduce often creates inefficient copies or unsafe shared mutable accumulators in parallel execution.

### How it works internally
The two-argument reduce takes a BinaryOperator<T>; the identity form defines a neutral identity. collect uses a supplier to allocate independent containers and a combiner for parallel merging. Stream.collect(Collectors.toList()) is clearer for building lists than mutating an identity object in reduce.

### Runnable Java example
Save this independent snippet as `DemoQ73.java` and execute with a Java 17+ JDK:

```bash
javac DemoQ73.java
java DemoQ73
```

```java
import java.util.*;
import java.util.stream.*;
public class DemoQ073 {
    public static void main(String[] args) {
        List<Integer> nums=List.of(1,2,3);
        int sum=nums.stream().reduce(0,Integer::sum);
        List<Integer> doubled=nums.stream().map(x->x*2).collect(Collectors.toList());
        String joined=nums.stream().map(String::valueOf).collect(Collectors.joining(","));
        System.out.println(sum); // 6
        System.out.println(doubled); // [2, 4, 6]
        System.out.println(joined); // 1,2,3
    }
}
```

### Performance trade-offs
Immutable list concatenation in reduce can become O(n²) copying; a well-designed mutable collector is typically O(n) amortized.

### Production scenario
For invoice line totals, reduce on immutable numeric values; for building a grouped DTO list, use collect. Avoid accumulating shared mutable state in a parallel reduce.

### Interview traps
Never use (list,item)->{list.add(item);return list;} in parallel reduce with a shared mutable identity list.

### SDE II follow-up question
What compatibility rule must a three-argument reduce combiner satisfy?

### Interview-ready explanation
reduce combines stream elements into a value using associative functions; collect is designed for mutable reduction with controlled accumulator creation and combination. Trying to build a List or StringBuilder with reduce often creates inefficient copies or unsafe shared mutable accumulators in parallel execution.


---

## Q074. When can parallel streams be slower or unsafe?

### What?
Parallel streams partition a source and process chunks on worker threads, commonly using the common ForkJoinPool. They can be slower for small inputs, blocking I/O, skewed costs, or operations requiring coordination and ordered merging.

### Why?
Parallelism is not a free switch: splitting, scheduling, cache effects, allocation, merging, and shared-resource contention impose overhead.

### How it works internally
Spliterator.trySplit divides work; fork-join workers steal tasks. Stateful operations, limited splittability, encounter order and side effects affect throughput. Parallel streams should not be treated as request-level async execution.

### Runnable Java example
Save this independent snippet as `DemoQ74.java` and execute with a Java 17+ JDK:

```bash
javac DemoQ74.java
java DemoQ74
```

```java
import java.util.*;
import java.util.stream.*;
public class DemoQ074 {
    public static void main(String[] args) {
        long seq=LongStream.rangeClosed(1,100_000).sum();
        long par=LongStream.rangeClosed(1,100_000).parallel().sum();
        System.out.println(seq==par); // true
        // This proves correctness of this example, not parallel speed superiority.
    }
}
```

### Performance trade-offs
Benchmark CPU-heavy workloads under realistic load and tune dedicated executors for I/O workflows instead of relying on the shared common pool.

### Production scenario
Avoid parallelStream around blocking government API requests: it can exhaust common-pool workers and amplify downstream rate-limit failures.

### Interview traps
Parallel stream tasks do not necessarily run on separate threads per element; timing on a single warmup run proves little.

### SDE II follow-up question
How would you design bounded, cancellable concurrent API calls instead?

### Interview-ready explanation
Parallel streams partition a source and process chunks on worker threads, commonly using the common ForkJoinPool. They can be slower for small inputs, blocking I/O, skewed costs, or operations requiring coordination and ordered merging. Parallelism is not a free switch: splitting, scheduling, cache effects, allocation, merging, and shared-resource contention impose overhead.


---

## Q075. What happens if you modify a stream source during traversal?

### What?
Stream behavioral parameters must generally be non-interfering: they should not structurally modify the underlying stream source during traversal. Doing so can cause ConcurrentModificationException, nondeterministic output or other unsupported behavior depending on the source.

### Why?
A pipeline assumes a reasonably stable source for correct traversal and optimization. Mutating the source makes element boundaries and size unreliable.

### How it works internally
ArrayList spliterators use modCount-style fail-fast checks; concurrent collections have different traversal contracts; immutable snapshots are easiest to reason about. Stream source changes before terminal execution can be seen because streams are lazy, but interference during execution is the hazard.

### Runnable Java example
Save this independent snippet as `DemoQ75.java` and execute with a Java 17+ JDK:

```bash
javac DemoQ75.java
java DemoQ75
```

```java
import java.util.*;
public class DemoQ075 {
    public static void main(String[] args) {
        List<Integer> numbers=new ArrayList<>(List.of(1,2,3,4));
        List<Integer> selected=numbers.stream().filter(n->n%2==0).toList();
        numbers.removeIf(n->n%2!=0); // mutate AFTER terminal operation
        System.out.println(selected); // [2, 4]
        System.out.println(numbers); // [2, 4]
    }
}
```

### Performance trade-offs
Defensive copies cost O(n) memory/time; source ownership or properly designed concurrent collections may avoid copies with weaker consistency.

### Production scenario
Do not delete invoice entities from the same List within a stream filter. Derive IDs first, then apply deletes in a separate transaction-aware phase.

### Interview traps
Using a synchronizedList does not automatically make stream traversal safe during concurrent writes; external locking or snapshots are still necessary.

### SDE II follow-up question
What if the source is ConcurrentHashMap.keySet() instead of ArrayList?

### Interview-ready explanation
Stream behavioral parameters must generally be non-interfering: they should not structurally modify the underlying stream source during traversal. Doing so can cause ConcurrentModificationException, nondeterministic output or other unsupported behavior depending on the source. A pipeline assumes a reasonably stable source for correct traversal and optimization. Mutating the source makes element boundaries and size unreliable.


---

## Q076. Compare Optional.orElse and orElseGet.

### What?
Optional.orElse(T) evaluates its argument eagerly before the orElse call, even when a value is present. Optional.orElseGet(Supplier) evaluates its supplier only when the Optional is empty.

### Why?
Eager fallback computation can cause extra database calls, object creation or unexpected side effects for a successful lookup.

### How it works internally
Java evaluates method arguments before invoking the method. A lambda supplied to orElseGet is passed without invoking its body; Optional invokes Supplier.get only for empty.

### Runnable Java example
Save this independent snippet as `DemoQ76.java` and execute with a Java 17+ JDK:

```bash
javac DemoQ76.java
java DemoQ76
```

```java
import java.util.*;
public class DemoQ076 {
    static String fallback(){System.out.println("called");return "default";}
    public static void main(String[] args) {
        Optional<String> value=Optional.of("present");
        System.out.println(value.orElse(fallback())); // prints called, then present
        System.out.println(value.orElseGet(DemoQ076::fallback)); // present, no called
    }
}
```

### Performance trade-offs
Use orElse for cheap constants or already-existing values; orElseGet for expensive or side-effectful fallback creation.

### Production scenario
An order lookup using orElse(repository.createDefaultOrder()) may write an unnecessary default entity. Use a supplier after verifying idempotency.

### Interview traps
orElseGet can receive a null supplier without immediately throwing if the Optional is present; don't rely on this unusual behavior.

### SDE II follow-up question
When is orElseThrow(Supplier) more appropriate than inventing a default?

### Interview-ready explanation
Optional.orElse(T) evaluates its argument eagerly before the orElse call, even when a value is present. Optional.orElseGet(Supplier) evaluates its supplier only when the Optional is empty. Eager fallback computation can cause extra database calls, object creation or unexpected side effects for a successful lookup.


---

## Q077. Why should Optional generally not be used as an entity field?

### What?
Optional is primarily a return-type signal of possible absence, not a universal replacement for nullable fields. For domain entities, plain value fields plus explicit validation or domain-specific types often work better.

### Why?
ORM frameworks, JSON binding, persistence mapping, bean validation and serialization often expect declared value types and stable constructors; Optional entity fields can create awkward mapping and interoperability.

### How it works internally
Optional is a final value-based class with map/flatMap/orElse patterns. It is not Serializable and shouldn't be relied on for identity-based synchronization. Use Optional for API return types, not as a replacement for every field, parameter or collection.

### Runnable Java example
Save this independent snippet as `DemoQ77.java` and execute with a Java 17+ JDK:

```bash
javac DemoQ77.java
java DemoQ77
```

```java
import java.util.*;
public class DemoQ077 {
    record Invoice(String id, String reference) {}
    static Optional<Invoice> find(String id) {
        return "INV-1".equals(id)
            ? Optional.of(new Invoice(id, "REF-1"))
            : Optional.empty();
    }
    public static void main(String[] args) {
        String ref=find("INV-1").map(Invoice::reference).orElse("missing");
        System.out.println(ref); // REF-1
    }
}
```

### Performance trade-offs
Excess Optional wrapping in hot DTO graphs can add complexity and sometimes allocations; ordinary nullability checks may be clearer for entities.

### Production scenario
A Spring Data repository may return Optional<Invoice>, while the JPA Invoice entity stores a nullable plain String reference or a validated non-null domain field.

### Interview traps
Optional itself may be null in poorly written APIs, defeating its purpose. Avoid Optional.get without a presence check.

### SDE II follow-up question
How would you represent 'absent', 'explicitly null' and 'present' in a PATCH API?

### Interview-ready explanation
Optional is primarily a return-type signal of possible absence, not a universal replacement for nullable fields. For domain entities, plain value fields plus explicit validation or domain-specific types often work better. ORM frameworks, JSON binding, persistence mapping, bean validation and serialization often expect declared value types and stable constructors; Optional entity fields can create awkward mapping and interoperability.


---

## Q078. How do primitive streams reduce boxing?

### What?
IntStream, LongStream and DoubleStream operate on primitive values rather than boxed Integer/Long/Double objects. They provide operations like sum, average and summaryStatistics without obligatory wrapper allocation per element.

### Why?
Large numeric aggregations such as document counts, latency samples or quantities can avoid boxing overhead and GC pressure.

### How it works internally
mapToInt/mapToLong/mapToDouble converts reference streams to primitive streams; boxed() converts back to references. Primitive stream specializations support numerical reductions and optional primitives.

### Runnable Java example
Save this independent snippet as `DemoQ78.java` and execute with a Java 17+ JDK:

```bash
javac DemoQ78.java
java DemoQ78
```

```java
import java.util.*;
import java.util.stream.*;
public class DemoQ078 {
    record Line(int quantity, long unitPrice) {}
    public static void main(String[] args) {
        List<Line> lines=List.of(new Line(2,10),new Line(3,20));
        long total=lines.stream().mapToLong(l->l.quantity()*l.unitPrice()).sum();
        long boxed=LongStream.range(0,3).boxed().count();
        System.out.println(total); // 80
        System.out.println(boxed); // 3
    }
}
```

### Performance trade-offs
Less boxing can improve throughput and memory usage, though data source layout and lambda complexity still dominate many workloads. Use JMH or allocation profiling for strong claims.

### Production scenario
Use mapToLong for counting and integer-cent totals when range is safe; monetary sums needing currency scale or rounding may require BigDecimal.

### Interview traps
Primitive specialization does not prevent overflow. int multiplication occurs before widening unless one operand is cast/widened.

### SDE II follow-up question
How do you handle overflow with Math.multiplyExact and reduce?

### Interview-ready explanation
IntStream, LongStream and DoubleStream operate on primitive values rather than boxed Integer/Long/Double objects. They provide operations like sum, average and summaryStatistics without obligatory wrapper allocation per element. Large numeric aggregations such as document counts, latency samples or quantities can avoid boxing overhead and GC pressure.


---

## Q079. Compare Collectors.toList, toUnmodifiableList and Stream.toList.

### What?
Collectors.toList() accumulates stream elements into a List without specifying the concrete type or mutability. Collectors.toUnmodifiableList() (Java 10+) makes an unmodifiable list and rejects nulls. Stream.toList() (Java 16+) returns an unmodifiable list and permits nulls.

### Why?
API choices influence mutation assumptions, null handling and compatibility across Java versions.

### How it works internally
Collectors.toList may currently return ArrayList but does not guarantee it. toUnmodifiableList uses an unmodifiable collector finisher. Stream.toList is a terminal operation with an unmodifiable result; its identity and implementation type are unspecified.

### Runnable Java example
Save this independent snippet as `DemoQ79.java` and execute with a Java 17+ JDK:

```bash
javac DemoQ79.java
java DemoQ79
```

```java
import java.util.*;
import java.util.stream.*;
public class DemoQ079 {
    public static void main(String[] args) {
        List<String> base=Stream.of("a","b").collect(Collectors.toList());
        List<String> immutable=Stream.of("a","b").collect(Collectors.toUnmodifiableList());
        List<String> modern=Stream.of("a",null).toList();
        System.out.println(base); // [a, b]
        System.out.println(modern); // [a, null]
        try { immutable.add("c"); }
        catch(UnsupportedOperationException e){System.out.println("unmodifiable");}
    }
}
```

### Performance trade-offs
Stream.toList may exploit source size/stream internals for fewer allocations, but do not assume universal speed differences. Select by semantics before micro-optimizing.

### Production scenario
Returning Stream.toList from a service intentionally prevents callers from appending; if a caller must mutate, construct a new ArrayList explicitly.

### Interview traps
Don't promise Collectors.toList returns a modifiable ArrayList. Stream.toList is unavailable in Java 8.

### SDE II follow-up question
Which method permits null elements, and how would you write Java 8-compatible code that guarantees a mutable list?

### Interview-ready explanation
Collectors.toList() accumulates stream elements into a List without specifying the concrete type or mutability. Collectors.toUnmodifiableList() (Java 10+) makes an unmodifiable list and rejects nulls. Stream.toList() (Java 16+) returns an unmodifiable list and permits nulls. API choices influence mutation assumptions, null handling and compatibility across Java versions.


## SDE II practical exercises

1. **Stream debugging:** Write a pipeline with `filter`, `map`, `peek`, `limit` and `findFirst`. Predict exactly which stages must run and identify which side effects are not guaranteed.
2. **Invoice aggregation:** Given `Invoice(tenantId, status, amount)`, implement grouping by tenant, sum amounts, resolve duplicate keys by version and return an immutable summary.
3. **Collectors:** Build a custom collector that accumulates per-tenant validation warnings; demonstrate the supplier/accumulator/combiner/finisher and test a parallel run.
4. **Parallel safety:** Compare sequential and parallel grouping for 100,000 entries with JMH or a careful repeatable benchmark; explain CPU saturation, allocation and contention rather than just elapsed time.
5. **Functional API:** Create a rule engine using `Predicate<Invoice>`, `Function<Invoice,ValidationResult>`, and composed rules. Inject a Supplier only where fallback work should be lazy.
6. **Java 8 compatibility:** Rewrite code using `Stream.toList` and `mapMulti` into Java 8-compatible equivalents; describe mutability/null differences.
7. **Mock interview:** Explain why a mutating `reduce` may fail in parallel; implement the correct `collect` alternative.

**Completion rubric:** Score each response 0–4 for correctness, internals, code, production trade-offs and follow-ups. Check items in [QUESTIONS.md](../QUESTIONS.md) after demonstrating understanding, not merely reading this chapter.

## Technical references
- [Java SE 8 Stream package](https://docs.oracle.com/javase/8/docs/api/java/util/stream/package-summary.html)
- [Java SE 8 Stream](https://docs.oracle.com/javase/8/docs/api/java/util/stream/Stream.html)
- [Java SE 8 Collector](https://docs.oracle.com/javase/8/docs/api/java/util/stream/Collector.html)
- [Java SE 8 Collectors](https://docs.oracle.com/javase/8/docs/api/java/util/stream/Collectors.html)
- [Java SE 8 Functional Interfaces](https://docs.oracle.com/javase/8/docs/api/java/util/function/package-summary.html)
- [Java SE 25 Stream](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/stream/Stream.html)
- [JLS 25 Lambda Expressions](https://docs.oracle.com/javase/specs/jls/se25/html/jls-15.html#jls-15.27)
