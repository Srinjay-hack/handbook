# Chapter 11 — Java Code-Output Tracing & Hands-On Coding (SDE II)

**Q229–Q248 · 20 detailed answers · Java 17+ · JUnit 5 test project**

[Handbook README](../README.md) · [Questions](../QUESTIONS.md) · [Chapter 10](10-messaging-distributed-security.md)

## How to use

Q229–Q238: predict results before reading explanations. Pay attention to compile-time vs runtime method resolution, value equality, mutable key identity and exception/stream control flow.

Q239–Q248: discuss a baseline/brute-force approach, its limitations, then implement the correct approach with error handling and concurrency invariants. Complexity, trace, traps and follow-up are provided. The [runnable Java test suite](../examples/ch11-java-coding/README.md) implements Q229–Q246 and Q248 as independent callable methods and tests. For Q247 the already-published [Spring REST sample](../examples/ch08-spring-boot/README.md) contains MockMvc tests.

**Boundaries:** The sample TTL cache is process-local and lazily expires on get or explicit cleanup, not a production bounded/weighted cache; inventory uses an AtomicInteger local to one JVM; the local idempotency inbox is not a database substitute. For robust multi-replica behavior use DB constraints and broker integration tests.

## Question directory
- Q229. Predict dispatch for Parent p = new Child() when both declare instance and static methods with identical signatures.
- Q230. Predict overload selection for f(Object), f(String) and f(null).
- Q231. Predict whether an override declaring a broader checked exception compiles.
- Q232. Predict equality for two new String objects and their interned values.
- Q233. Predict equality for boxed 127 and 128; explain why relying on identity is wrong.
- Q234. Predict the result when a mutable HashMap key is modified after put.
- Q235. Predict what happens when Arrays.asList receives add versus set.
- Q236. Predict what happens when a stream is consumed twice.
- Q237. Predict when Optional.orElse invokes an expensive fallback.
- Q238. Predict the return value when try returns 1 and finally returns 2.
- Q239. Implement a generic linked list with insert and delete by position.
- Q240. Implement an immutable invoice DTO with defensive copies.
- Q241. Implement a thread-safe TTL cache and discuss cleanup.
- Q242. Implement alternating odd/even printing with two threads.
- Q243. Implement a bounded producer-consumer queue with graceful shutdown.
- Q244. Implement an atomic inventory reservation and test concurrent requests.
- Q245. Use streams to find first unique character, group employees by department and find second distinct salary.
- Q246. Implement a custom collector or gatherer and explain its constraints.
- Q247. Build a Spring REST endpoint with validation, exception mapping and integration tests.
- Q248. Implement an idempotent consumer and test duplicate delivery.

## Q229. Predict dispatch for Parent p = new Child() when both declare instance and static methods with identical signatures.

### Predicted output and explanation
Method overriding uses the runtime object's class for instance methods; static methods are hidden and selected using the reference's compile-time type.

### Why and how
Java resolves the invocation signature at compile time; invokevirtual dispatches to the Child override, whereas invokestatic selects Parent when called through Parent reference.

### Code-output drill

```java
class Parent { String instance(){return "P-instance";} static String stat(){return "P-static";} }
class Child extends Parent { @Override String instance(){return "C-instance";} static String stat(){return "C-static";} }
Parent p=new Child();
System.out.println(p.instance()+" "+p.stat()); // C-instance P-static
```

### Expected output and trace
Parent.instance / Child.instance => Child.instance; Parent.static / Child.static => Parent.static.

### Time and space complexity
O(1) dispatch (implementation may inline); O(1) space.

### Common interview mistakes
Confusing static hiding with overriding in a polymorphic service hierarchy.

### Follow-up question
What happens if a Child overload takes String but Parent method takes Object?

### Practical test
See the [Chapter 11 JUnit project](../examples/ch11-java-coding/README.md) for executable tests of this behavior or its implementation.

---

## Q230. Predict overload selection for f(Object), f(String) and f(null).

### Predicted output and explanation
Overload resolution occurs at compile time using applicable and most-specific signatures. For f(Object), f(String), f(null), the null literal picks String because String is more specific.

### Why and how
A null literal is convertible to any reference type, but String <: Object; an Object-typed variable containing null calls f(Object).

### Code-output drill

```java
static String f(Object o){return "Object";} static String f(String s){return "String";}
System.out.println(f(null)); // String
Object obj=null; System.out.println(f(obj)); // Object
```

### Expected output and trace
`f(null)` chooses `f(String)`; `Object x=null; f(x)` chooses `f(Object)`. Adding `f(Integer)` makes the uncast `f(null)` ambiguous.

### Time and space complexity
O(1) selection at compile time; runtime dispatch after the signature is fixed.

### Common interview mistakes
Overloaded APIs surprise callers when inferred generic types or typed nulls differ.

### Follow-up question
How can `(String)null` disambiguate `f(null)` when f(String) and f(Integer) both exist?

### Practical test
See the [Chapter 11 JUnit project](../examples/ch11-java-coding/README.md) for executable tests of this behavior or its implementation.

---

## Q231. Predict whether an override declaring a broader checked exception compiles.

### Predicted output and explanation
An overriding method cannot introduce broader checked exceptions than an overridden method's declaration permits. Unchecked exceptions are unrestricted by this rule.

### Why and how
A caller compiled against Parent's method must not suddenly be forced to handle a checked exception solely because dispatch reached Child.

### Code-output drill

```java
class Parent { void read() throws java.io.IOException {} }
class Child extends Parent {
  @Override void read() throws java.io.FileNotFoundException {} // valid
}
// INVALID: @Override void read() throws Exception {} // compile-time error
```

### Expected output and trace
Compiler rejects Child.doWork() throws Exception when Parent.doWork() throws IOException; narrower FileNotFoundException is allowed. Constructors follow separate rules.

### Time and space complexity
Compile-time rule; no runtime overhead.

### Common interview mistakes
Changing public method exception contracts breaks subclass compatibility.

### Follow-up question
Can an override remove a checked exception entirely? Can it throw RuntimeException?

### Practical test
See the [Chapter 11 JUnit project](../examples/ch11-java-coding/README.md) for executable tests of this behavior or its implementation.

---

## Q232. Predict equality for two new String objects and their interned values.

### Predicted output and explanation
Two distinct objects created with new String("invoice") are not identical under ==, but equals compares character values. intern returns the pooled canonical reference.

### Why and how
`==` for objects checks identity; interning canonicalizes equal strings.

### Code-output drill

```java
String a=new String("invoice"), b=new String("invoice");
System.out.println(a==b); // false
System.out.println(a.equals(b)); // true
System.out.println(a.intern()==b.intern()); // true
```

### Expected output and trace
Two new Strings: == false, equals true; `a.intern()==b.intern()` true. The literal may be the same pooled reference.

### Time and space complexity
String equals generally O(n), hashing cached after computation; interning trades pool memory/lifetime.

### Common interview mistakes
Never use identity comparisons for invoice IDs or authorization values.

### Follow-up question
Does compile-time `` concatenation of constants reuse interned literals?

### Practical test
See the [Chapter 11 JUnit project](../examples/ch11-java-coding/README.md) for executable tests of this behavior or its implementation.

---

## Q233. Predict equality for boxed 127 and 128; explain why relying on identity is wrong.

### Predicted output and explanation
Autoboxing Integer.valueOf caches at least -128..127. Integer 127 variables boxed separately usually share the same cached object, while values beyond the guaranteed range may or may not share objects.

### Why and how
Integer cache implementations may cache larger ranges, so `Integer a=128,b=128; a==b` is not portable numeric equality.

### Code-output drill

```java
Integer a=127,b=127,c=128,d=128;
System.out.println(a==b); // true
System.out.println(c.equals(d)); // true
System.out.println(c==d); // implementation-dependent; don't assert
```

### Expected output and trace
`127==127` boxed references is true; `128==128` boxed references is unspecified across JVMs/config; `equals` compares numeric values. Unboxing null throws NPE.

### Time and space complexity
Numerical equals O(1); wrapper boxing may allocate beyond cache.

### Common interview mistakes
Works in tests for small order status codes then fails for bigger transaction IDs.

### Follow-up question
Why does comparing Integer to int with == behave differently?

### Practical test
See the [Chapter 11 JUnit project](../examples/ch11-java-coding/README.md) for executable tests of this behavior or its implementation.

---

## Q234. Predict the result when a mutable HashMap key is modified after put.

### Predicted output and explanation
HashMap stores a key using the hash observed at insertion; changing hash/equals-relevant fields later can make lookup search a different bucket.

### Why and how
Map does not rehash entries when users mutate key objects.

### Code-output drill

```java
class Key {int id; Key(int x){id=x;} public int hashCode(){return id;}
  public boolean equals(Object o){return o instanceof Key k && k.id==id;}}
Key k=new Key(1); Map<Key,String> m=new HashMap<>();m.put(k,"value");
k.id=2; System.out.println(m.get(k)); // null with default capacity
System.out.println(m.size()); // 1
```

### Expected output and trace
With capacity typically 16, mutate an int ID from 1 to 2; `get(sameKey)` can return null even though size remains 1. Rebuild with immutable keys.

### Time and space complexity
Expected O(1) lookup with stable hashes; mutation can silently break invariants.

### Common interview mistakes
A composite tenant/invoice key must be immutable throughout its lifetime.

### Follow-up question
What if the mutated hash maps to the same bucket by coincidence?

### Practical test
See the [Chapter 11 JUnit project](../examples/ch11-java-coding/README.md) for executable tests of this behavior or its implementation.

---

## Q235. Predict what happens when Arrays.asList receives add versus set.

### Predicted output and explanation
Arrays.asList returns a fixed-size List backed by an array. `set` replaces an element and updates the source array, while `add` changes size and throws UnsupportedOperationException.

### Why and how
API permits element replacement but prohibits structural resize because the underlying array length is fixed.

### Code-output drill

```java
String[] a={"a","b"}; List<String> list=Arrays.asList(a);
list.set(0,"x");System.out.println(a[0]); // x
try{list.add("c");}catch(UnsupportedOperationException e){System.out.println("unsupported");}
```

### Expected output and trace
`Arrays.asList` is not `ArrayList`; modifications via set/array reflect on both sides.

### Time and space complexity
set O(1), add unsupported; no deep immutability.

### Common interview mistakes
Callers incorrectly expect an array-backed list to be appendable.

### Follow-up question
What does Arrays.asList(new int[]{1,2}) produce?

### Practical test
See the [Chapter 11 JUnit project](../examples/ch11-java-coding/README.md) for executable tests of this behavior or its implementation.

---

## Q236. Predict what happens when a stream is consumed twice.

### Predicted output and explanation
A Stream is a single-use traversal object: once a terminal operation consumes it, another terminal operation or reuse is illegal.

### Why and how
Streams contain stateful pipeline lifecycle, not reusable collection data.

### Code-output drill

```java
Stream<Integer> s=Stream.of(1,2,3);System.out.println(s.count()); // 3
try{s.findFirst();}catch(IllegalStateException e){System.out.println("consumed");}
```

### Expected output and trace
Create fresh streams from the source collection for different terminal operations. A second terminal operation throws IllegalStateException.

### Time and space complexity
Stream construction inexpensive; repeated full traversal O(n) each.

### Common interview mistakes
Never store Stream as a cached DTO field intended for repeated reads.

### Follow-up question
Is a stream reusable after findFirst short-circuits?

### Practical test
See the [Chapter 11 JUnit project](../examples/ch11-java-coding/README.md) for executable tests of this behavior or its implementation.

---

## Q237. Predict when Optional.orElse invokes an expensive fallback.

### Predicted output and explanation
Optional.orElse evaluates its argument eagerly before invocation, even when Optional is present; orElseGet evaluates Supplier.get only on empty.

### Why and how
Avoid hidden expensive fallback DB calls on the successful path.

### Code-output drill

```java
static String fallback(){System.out.println("expensive");return "default";}
System.out.println(Optional.of("present").orElse(fallback())); // expensive, present
System.out.println(Optional.of("present").orElseGet(()->fallback())); // present
```

### Expected output and trace
Java evaluates `expensive()` as a method argument before `orElse`; supplier lambda is deferred until required.

### Time and space complexity
Eager computation can dominate latency; both result retrievals O(1) excluding fallback.

### Common interview mistakes
An invoice lookup accidentally creates default invoice in database even though target exists.

### Follow-up question
What is difference between orElseThrow supplier and orElseGet?

### Practical test
See the [Chapter 11 JUnit project](../examples/ch11-java-coding/README.md) for executable tests of this behavior or its implementation.

---

## Q238. Predict the return value when try returns 1 and finally returns 2.

### Predicted output and explanation
Finally executes as a try exits normally or abruptly; if finally itself returns, that return suppresses the pending return or exception.

### Why and how
A return inside finally hides bugs and violates error propagation expectations.

### Code-output drill

```java
static int answer(){try{return 1;}finally{return 2;}}
System.out.println(answer()); // 2
```

### Expected output and trace
`try { return 1; } finally { return 2; }` returns 2. Never return from finally; use try-with-resources.

### Time and space complexity
O(1); semantic hazard, not a performance feature.

### Common interview mistakes
Cleanup code should not overwrite failed invoice processing with a success result.

### Follow-up question
What if finally throws during a pending exception? What are suppressed exceptions?

### Practical test
See the [Chapter 11 JUnit project](../examples/ch11-java-coding/README.md) for executable tests of this behavior or its implementation.

---

## Q239. Implement a generic linked list with insert and delete by position.

### Approach and correctness
Implement a generic singly linked list with head, size, insert(index,value), delete(index), get(index) and bounds checks. For an interview, start with nodes and pointer rewiring, then optimize with a tail pointer only if required.

### Why and how
A linked list demonstrates ownership of nodes, positional traversal, generics and edge cases at head/tail.

### Algorithm / implementation

The complete Java 17 implementation is from [`Q239LinkedList.java`](../examples/ch11-java-coding/src/main/java/dev/handbook/coding/Q239LinkedList.java) (run in the [Chapter 11 Maven lab](../examples/ch11-java-coding/README.md)).

```java
package dev.handbook.coding;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.*;
import java.util.stream.*;
/** Independent coding exercise Q239. */
public final class Q239LinkedList {
  private Q239LinkedList(){}
public static final class Linked<T> {
    private static final class Node<T>{T value;Node<T> next;Node(T v,Node<T> n){value=v;next=n;}}
    private Node<T> head;private int size;
    public int size(){return size;}
    public void insert(int index,T value){
      if(index<0||index>size)throw new IndexOutOfBoundsException(index);
      if(index==0)head=new Node<>(value,head);
      else{Node<T> previous=node(index-1);previous.next=new Node<>(value,previous.next);}
      size++;
    }
    public T delete(int index){
      if(index<0||index>=size)throw new IndexOutOfBoundsException(index);
      T deleted;
      if(index==0){deleted=head.value;head=head.next;}
      else{Node<T> prev=node(index-1);deleted=prev.next.value;prev.next=prev.next.next;}
      size--;return deleted;
    }
    public T get(int index){return node(index).value;}
    private Node<T> node(int i){
      if(i<0||i>=size)throw new IndexOutOfBoundsException(i);
      Node<T> n=head;while(i-->0)n=n.next;return n;
    }
  }
}
```

### Dry run / trace
Insert at index 0 rewires head; otherwise traverse to predecessor and insert new node. Delete at index 0 removes head; otherwise bridge predecessor to successor. Keep size correct for all paths.

### Time and space complexity
Insert/delete at head O(1), arbitrary index O(n), get O(n), space O(n) nodes.

### Common interview mistakes
Linked lists are rarely faster than ArrayList for random positional edits: finding a node dominates.

### Follow-up question
How would a tail pointer change append performance, and how would you reverse the list in place?

### Practical test
See the [Chapter 11 JUnit project](../examples/ch11-java-coding/README.md) for executable tests of this behavior or its implementation.

---

## Q240. Implement an immutable invoice DTO with defensive copies.

### Approach and correctness
An immutable invoice DTO must not expose mutable nested state through constructor arguments or accessors. A final record with immutable line records and List.copyOf gives a practical defensive snapshot.

### Why and how
Thread-safe sharing of inbound invoice data prevents accidental corruption by another service.

### Algorithm / implementation

The complete Java 17 implementation is from [`Q240ImmutableDto.java`](../examples/ch11-java-coding/src/main/java/dev/handbook/coding/Q240ImmutableDto.java) (run in the [Chapter 11 Maven lab](../examples/ch11-java-coding/README.md)).

```java
package dev.handbook.coding;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.*;
import java.util.stream.*;
/** Independent coding exercise Q240. */
public final class Q240ImmutableDto {
  private Q240ImmutableDto(){}
public record Line(String sku,long cents){}
  public record InvoiceDto(String id,List<Line> lines){
    public InvoiceDto{
      Objects.requireNonNull(id);if(id.isBlank())throw new IllegalArgumentException("id");
      lines=List.copyOf(lines);
    }
  }
}
```

### Dry run / trace
Validate constructor parameters and copy nested mutable members. Immutable records are shallow by default: if Line holds a mutable array or Date, copy them too.

### Time and space complexity
Construction O(n) for list copy; reads O(1) list reference and no synchronization.

### Common interview mistakes
Cache an invoice snapshot across threads without subsequent request mutations altering its contents.

### Follow-up question
How would you make the DTO deeply immutable if a line contained a mutable byte array?

### Practical test
See the [Chapter 11 JUnit project](../examples/ch11-java-coding/README.md) for executable tests of this behavior or its implementation.

---

## Q241. Implement a thread-safe TTL cache and discuss cleanup.

### Approach and correctness
A thread-safe TTL cache stores expiration time with each value and replaces expired entries atomically. `ConcurrentHashMap.compute` enables one-key coordination; cleanup may be lazy or scheduled.

### Why and how
A cache needs defined expiration, stale-read policy, max capacity and failure handling instead of being a forever-growing map.

### Algorithm / implementation

The complete Java 17 implementation is from [`Q241TtlCache.java`](../examples/ch11-java-coding/src/main/java/dev/handbook/coding/Q241TtlCache.java) (run in the [Chapter 11 Maven lab](../examples/ch11-java-coding/README.md)).

```java
package dev.handbook.coding;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.*;
import java.util.stream.*;
/** Independent coding exercise Q241. */
public final class Q241TtlCache {
  private Q241TtlCache(){}
public static final class TtlCache<K,V> {
    private record Entry<V>(V value,long deadline){}
    private final ConcurrentHashMap<K,Entry<V>> map=new ConcurrentHashMap<>();
    private final long ttlNanos;
    public TtlCache(Duration ttl){
      Objects.requireNonNull(ttl);
      if(ttl.isZero()||ttl.isNegative()||ttl.compareTo(Duration.ofDays(1))>0)
        throw new IllegalArgumentException("ttl must be >0 and <=1 day");
      ttlNanos=ttl.toNanos();
    }
    public void put(K key,V value){map.put(Objects.requireNonNull(key),
      new Entry<>(Objects.requireNonNull(value),System.nanoTime()+ttlNanos));}
    public V get(K key){
      Entry<V> v=map.computeIfPresent(key,(k,old)->
        System.nanoTime()-old.deadline>=0?null:old);
      return v==null?null:v.value;
    }
    public void cleanup(){map.entrySet().removeIf(e->System.nanoTime()-e.getValue().deadline>=0);}
    public int size(){return map.size();}
  }
}
```

### Dry run / trace
Store monotonic deadline `System.nanoTime` and compare via subtraction within safe range; use compute per key, not check-then-put. Lazy eviction occurs on access; optional periodic sweep frees idle expired keys. Bound size and avoid blocking slow loaders inside compute in production.

### Time and space complexity
Get usually O(1); compute serializes same-key work. Full cleanup O(n), scheduled sweep may pause; no capacity bound means memory growth despite TTL until cleanup.

### Common interview mistakes
Metadata cache for invoice config expires entries without a data race between competing lookups.

### Follow-up question
How would you prevent a cache stampede and bound cache memory without synchronizing all loads?

### Practical test
See the [Chapter 11 JUnit project](../examples/ch11-java-coding/README.md) for executable tests of this behavior or its implementation.

---

## Q242. Implement alternating odd/even printing with two threads.

### Approach and correctness
Two threads print 1..N alternately by sharing next counter and a lock/Condition. Each waits in a while loop for its turn and signals the other after advancing.

### Why and how
The problem tests coordination, spurious wakeups, missed signals and termination.

### Algorithm / implementation

The complete Java 17 implementation is from [`Q242Alternation.java`](../examples/ch11-java-coding/src/main/java/dev/handbook/coding/Q242Alternation.java) (run in the [Chapter 11 Maven lab](../examples/ch11-java-coding/README.md)).

```java
package dev.handbook.coding;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.*;
import java.util.stream.*;
/** Independent coding exercise Q242. */
public final class Q242Alternation {
  private Q242Alternation(){}
public static List<Integer> alternating(int max) throws InterruptedException {
    if(max<0)throw new IllegalArgumentException();
    Object lock=new Object();int[] next={1};List<Integer> result=new ArrayList<>();
    Thread odd=new Thread(()->printParity(lock,next,result,max,1));
    Thread even=new Thread(()->printParity(lock,next,result,max,0));
    odd.start();even.start();odd.join();even.join();return result;
  }
  private static void printParity(Object lock,int[] next,List<Integer> out,int max,int parity){
    synchronized(lock){
      while(true){
        while(next[0]<=max&&next[0]%2!=parity)
          try{lock.wait();}catch(InterruptedException e){
            Thread.currentThread().interrupt();lock.notifyAll();return;
          }
        if(next[0]>max){lock.notifyAll();return;}
        out.add(next[0]++);lock.notifyAll();
      }
    }
  }
}
```

### Dry run / trace
Use synchronized lock with `while(next<=max && parity wrong) wait();` then print/add value, increment, notifyAll. Both parties must exit and wake other when done.

### Time and space complexity
Each value incurs O(1) lock handoff; total O(n) work, O(n) captured output, O(1) state.

### Common interview mistakes
Use clear condition protocols instead of sleep-based polling in worker scheduling.

### Follow-up question
How would you implement odd/even coordination using two semaphores instead of wait/notify?

### Practical test
See the [Chapter 11 JUnit project](../examples/ch11-java-coding/README.md) for executable tests of this behavior or its implementation.

---

## Q243. Implement a bounded producer-consumer queue with graceful shutdown.

### Approach and correctness
A bounded producer-consumer queue enforces a maximum capacity and graceful shutdown. Implement via ArrayBlockingQueue plus a close flag/coordination; for a single consumer a poison-pill protocol is simple but must guarantee insertion.

### Why and how
Bounded storage applies backpressure; graceful shutdown must not silently discard accepted work.

### Algorithm / implementation

The complete Java 17 implementation is from [`Q243ProducerConsumer.java`](../examples/ch11-java-coding/src/main/java/dev/handbook/coding/Q243ProducerConsumer.java) (run in the [Chapter 11 Maven lab](../examples/ch11-java-coding/README.md)).

```java
package dev.handbook.coding;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.*;
import java.util.stream.*;
/** Independent coding exercise Q243. */
public final class Q243ProducerConsumer {
  private Q243ProducerConsumer(){}
public static List<Integer> producerConsumer(List<Integer> values) throws InterruptedException {
    BlockingQueue<Integer> queue=new ArrayBlockingQueue<>(2);
    int poison=Integer.MIN_VALUE;
    if(values.contains(poison))throw new IllegalArgumentException("sentinel reserved");
    List<Integer> output=new ArrayList<>();
    Thread producer=new Thread(()->{
      try {for(int value:values)queue.put(value);queue.put(poison);}
      catch(InterruptedException e){Thread.currentThread().interrupt();}
    });
    Thread consumer=new Thread(()->{
      try {while(true){int value=queue.take();if(value==poison)return;output.add(value);}}
      catch(InterruptedException e){Thread.currentThread().interrupt();}
    });
    consumer.start();producer.start();producer.join();consumer.join();return output;
  }
}
```

### Dry run / trace
For one consumer and one producer, producer offers/puts items, then puts a sentinel; consumer takes until sentinel and drains accepted items. Multiple producers/consumers need per-consumer stop signals or a more robust lifecycle protocol.

### Time and space complexity
put/take O(1) amortized; blocking can lower throughput under backpressure but caps memory O(capacity).

### Common interview mistakes
A document pipeline must stop consuming new invoices while finishing accepted ones and acknowledging only after durable persistence.

### Follow-up question
How do you shut down N consumers without dropping any accepted in-flight items?

### Practical test
See the [Chapter 11 JUnit project](../examples/ch11-java-coding/README.md) for executable tests of this behavior or its implementation.

---

## Q244. Implement an atomic inventory reservation and test concurrent requests.

### Approach and correctness
Atomic inventory reservation checks availability and decrements as one indivisible operation. A CAS loop on AtomicInteger works for a single JVM; distributed reservations require a DB conditional update/unique constraint.

### Why and how
Concurrent requests must not reserve more stock than exists.

### Algorithm / implementation

The complete Java 17 implementation is from [`Q244Inventory.java`](../examples/ch11-java-coding/src/main/java/dev/handbook/coding/Q244Inventory.java) (run in the [Chapter 11 Maven lab](../examples/ch11-java-coding/README.md)).

```java
package dev.handbook.coding;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.*;
import java.util.stream.*;
/** Independent coding exercise Q244. */
public final class Q244Inventory {
  private Q244Inventory(){}
public static final class Inventory {
    private final AtomicInteger remaining;
    public Inventory(int quantity){if(quantity<0)throw new IllegalArgumentException();
      remaining=new AtomicInteger(quantity);}
    public boolean reserve(){
      while(true){int old=remaining.get();if(old==0)return false;
        if(remaining.compareAndSet(old,old-1))return true;}
    }
    public int remaining(){return remaining.get();}
  }
}
```

### Dry run / trace
Repeat reading stock, check >0, compareAndSet(old,old-1) until successful. DB equivalent UPDATE inventory SET stock=stock-1 WHERE sku=? AND stock>0 returns affected row count; this is cluster-safe when run against an authoritative database.

### Time and space complexity
CAS expected O(1) under low contention, retries under contention; row locks serialize DB updates but guarantee correctness.

### Common interview mistakes
Multiple request handlers reserve final invoice-related inventory unit; only one succeeds.

### Follow-up question
How can you atomically reserve quantities across warehouses or replicas using a database?

### Practical test
See the [Chapter 11 JUnit project](../examples/ch11-java-coding/README.md) for executable tests of this behavior or its implementation.

---

## Q245. Use streams to find first unique character, group employees by department and find second distinct salary.

### Approach and correctness
Combine three interview patterns: first non-repeating character via LinkedHashMap frequency, grouping employees by department via groupingBy, and second distinct highest salary via distinct/sorted/skip.

### Why and how
These test stable encounter order, downstream collectors and distinction between distinct salary versus second employee.

### Algorithm / implementation

The complete Java 17 implementation is from [`Q245Streams.java`](../examples/ch11-java-coding/src/main/java/dev/handbook/coding/Q245Streams.java) (run in the [Chapter 11 Maven lab](../examples/ch11-java-coding/README.md)).

```java
package dev.handbook.coding;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.*;
import java.util.stream.*;
/** Independent coding exercise Q245. */
public final class Q245Streams {
  private Q245Streams(){}
public record Employee(String dept,int salary){}
  public static OptionalInt firstUnique(String text) {
    Map<Integer,Long> frequencies=text.codePoints().boxed().collect(
      Collectors.groupingBy(Function.identity(),LinkedHashMap::new,Collectors.counting()));
    return frequencies.entrySet().stream().filter(e->e.getValue()==1)
      .mapToInt(Map.Entry::getKey).findFirst();
  }
  public static Map<String,Long> byDept(List<Employee> employees) {
    return employees.stream().collect(Collectors.groupingBy(Employee::dept,Collectors.counting()));
  }
  public static OptionalInt secondDistinctSalary(List<Employee> employees) {
    return employees.stream().mapToInt(Employee::salary).distinct().boxed()
      .sorted(Comparator.reverseOrder()).skip(1).mapToInt(Integer::intValue).findFirst();
  }
  public static OptionalInt secondDistinctSalaryLinear(List<Employee> employees){
    Integer first=null,second=null;
    for(Employee e:employees){
      int s=e.salary();
      if(first==null||s>first){
        if(first!=null&&!first.equals(s))second=first;
        first=s;
      }else if(s!=first&&(second==null||s>second))second=s;
    }
    return second==null?OptionalInt.empty():OptionalInt.of(second);
  }
}
```

### Dry run / trace
For first unique, count occurrences in insertion order and find entry with count 1. Group by dept and count/sum using collectors. Second distinct salary sort descending after distinct, then skip(1).

### Time and space complexity
First unique O(n) time O(k) chars; grouping O(n) expected; salary sorting O(n log n), space O(n). A TreeSet can also obtain second largest distinct in O(n log n).

### Common interview mistakes
Aggregate employee costs by department while avoiding duplicate salary tie mistakes.

### Follow-up question
Can you compute the second distinct salary in one pass while supporting Unicode code points?

### Practical test
See the [Chapter 11 JUnit project](../examples/ch11-java-coding/README.md) for executable tests of this behavior or its implementation.

---

## Q246. Implement a custom collector or gatherer and explain its constraints.

### Approach and correctness
A custom Collector defines supplier, accumulator, combiner and finisher. It must satisfy identity and associativity requirements under arbitrary partition merging.

### Why and how
Parallel collection correctness depends on the combiner and absence of shared mutable accumulator across worker partitions.

### Algorithm / implementation

The complete Java 17 implementation is from [`Q246Collector.java`](../examples/ch11-java-coding/src/main/java/dev/handbook/coding/Q246Collector.java) (run in the [Chapter 11 Maven lab](../examples/ch11-java-coding/README.md)).

```java
package dev.handbook.coding;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.*;
import java.util.stream.*;
/** Independent coding exercise Q246. */
public final class Q246Collector {
  private Q246Collector(){}
public static Collector<String,StringBuilder,String> joined(){
    return Collector.of(StringBuilder::new,
      (a,s)->{if(a.length()>0)a.append(",");a.append(s);},
      (a,b)->{if(b.length()>0){if(a.length()>0)a.append(",");a.append(b);}return a;},
      StringBuilder::toString);
  }
}
```

### Dry run / trace
Collector.of creates separate state per partial partition; combiner merges them. For string joining, delimiter boundaries must be handled so merging two nonempty StringBuilders inserts one delimiter.

### Time and space complexity
O(n) aggregate characters and expected O(n) total work in typical sequential use; merging may copy partial buffers; StringBuilder is not concurrent.

### Common interview mistakes
Aggregate validation errors from many invoices without mutating external state during stream processing.

### Follow-up question
Which Collector characteristics are safe for a mutable StringBuilder accumulator and why?

### Practical test
See the [Chapter 11 JUnit project](../examples/ch11-java-coding/README.md) for executable tests of this behavior or its implementation.

---

## Q247. Build a Spring REST endpoint with validation, exception mapping and integration tests.

### Approach and correctness
Build POST /api/invoices accepting an immutable, validated request, delegate to a constructor-injected service, map duplicate invoice to 409 and invalid input to 400, and test with MockMvc.

### Why and how
Separating HTTP contracts, domain logic and failures makes the API testable and prevents leaking internal exceptions.

### Algorithm / implementation

These are two **separate files** from the [Spring Boot Chapter 08 project](../examples/ch08-spring-boot/README.md); they depend on `InvoiceService`, `InvoiceResponse` and Spring dependencies in that project.

**`CreateInvoice.java`**

```java
package dev.handbook.invoice.api;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
public record CreateInvoice(@NotBlank String id,@Positive long amount) {}
```

**`InvoiceController.java`**

```java
package dev.handbook.invoice.api;
import dev.handbook.invoice.service.InvoiceService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {
  private final InvoiceService service;
  public InvoiceController(InvoiceService service){this.service=service;}
  @PostMapping
  public ResponseEntity<InvoiceResponse> create(@Valid @RequestBody CreateInvoice request){
    return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
  }
}
```

For exception mapping and MVC integration tests, see the linked Chapter 08 project.

### Dry run / trace
Spring DispatcherServlet selects controller, Jackson constructs record, Jakarta Bean Validation applies @NotBlank/@Positive, controller calls service, @RestControllerAdvice maps known domain failures to safe ProblemDetail.

### Time and space complexity
MVC request processing can block on database or outbound calls; measure p95 and connection-pool wait. Keep global exception mappings stable.

### Common interview mistakes
Invoice acceptance endpoint should return 201 with safe receipt and 409 on duplicate idempotency key.

### Follow-up question
How would you test validation, HTTP 409 mapping and persistence separately using MockMvc and integration tests?

### Practical test
See the already-published [Spring Boot Chapter 08 MVC project](../examples/ch08-spring-boot/README.md), including MockMvc validation and 201/400/409 tests.

---

## Q248. Implement an idempotent consumer and test duplicate delivery.

### Approach and correctness
An idempotent consumer uses a durable inbox with UNIQUE(consumer_name,event_id) inside the same DB transaction as the state transition. Local in-memory dedupe is only a learning model.

### Why and how
At-least-once brokers redeliver after crashes, offset failures and timeouts.

### Algorithm / implementation

The complete Java 17 implementation is from [`Q248Inbox.java`](../examples/ch11-java-coding/src/main/java/dev/handbook/coding/Q248Inbox.java) (run in the [Chapter 11 Maven lab](../examples/ch11-java-coding/README.md)).

```java
package dev.handbook.coding;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.*;
import java.util.stream.*;
/** Independent coding exercise Q248. */
public final class Q248Inbox {
  private Q248Inbox(){}
public static final class IdempotentInbox {
    private final ConcurrentHashMap<String,String> seen=new ConcurrentHashMap<>();
    public boolean process(String id,String payloadHash) {
      Objects.requireNonNull(id);Objects.requireNonNull(payloadHash);
      String old=seen.putIfAbsent(id,payloadHash);
      if(old!=null&&!old.equals(payloadHash))throw new IllegalArgumentException("conflicting payload");
      return old==null;
    }
  }
}
```

### Dry run / trace
Atomically insert event ID and apply change. On conflict, return already processed; when same ID has changed payload hash, reject. Commit DB before Kafka ACK. Outbox events coordinate follow-up publication.

### Time and space complexity
DB unique-index work trades throughput for crash-safe correctness; consider hash and retention strategy.

### Common interview mistakes
One government invoice callback may be delivered twice; state advances once even across replicas.

### Follow-up question
How would you inject a crash between DB commit and Kafka ACK to verify durable deduplication?

### Practical test
See the [Chapter 11 JUnit project](../examples/ch11-java-coding/README.md) for executable tests of this behavior or its implementation.


## Brute-force versus optimized approaches (select cases)

| Problem | Baseline | Better approach | Why |
| --- | --- | --- | --- |
| Q239 generic linked list | Convert to array/rebuild per edit O(n) memory | Pointer rewiring with head and predecessor | O(1) head insert/delete; O(n) positional search |
| Q241 TTL cache | Scan all entries on every read O(n) | ConcurrentHashMap per-key access and lazy expiration | Expected O(1) reads with periodic O(n) optional cleanup |
| Q242 odd/even | Busy-spin on shared boolean | Monitor wait/notifyAll with condition loop | No spin CPU, correct wakeups |
| Q243 producer-consumer | Unbounded LinkedList + sleeps | ArrayBlockingQueue with termination signal | Bounded memory and blocking backpressure |
| Q244 inventory | Check stock then decrement (race) | AtomicInteger CAS loop | Linearizable local reservation |
| Q245 first unique | For each character scan whole string O(n²) | One ordered frequency count O(n) | Preserves first occurrence and handles Unicode code points |
| Q245 second salary | Sort all salaries O(n log n) | Single-pass two-maximum tracker O(n) | Only top 2 distinct values needed |
| Q248 idempotency | containsKey then put (race) | Atomic putIfAbsent locally; DB UNIQUE + transaction for production | Prevent check-then-act races |

## Labs and interview scoring
1. Run all JUnit tests and explain every observed result; add a failing test before fixing each incorrect implementation.
2. Rewrite Q245 second-distinct-salary in O(n) without sorting; discuss ties and Integer.MIN_VALUE.
3. Extend Q241 cache with bounded capacity and scheduled eviction, then inspect concurrent race behavior.
4. Test Q243 graceful shutdown under a full queue and interrupted producer; compare poison pill vs explicit closure.
5. Stress Q244 with 100 threads against 10 units and prove exactly 10 successes; repeat with an actual database conditional UPDATE across two instances.
6. For Q248, implement PostgreSQL inbox + outbox + broker ACK recovery with Testcontainers; inject crash at DB commit/ACK boundary.
7. Test Spring validation responses for missing id, duplicate ID, invalid amount, malformed JSON and exception sanitization.

## References
- [Java SE 25 Language Specification: method invocation](https://docs.oracle.com/javase/specs/jls/se25/html/jls-15.html)
- [Java SE 25 HashMap](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/HashMap.html)
- [Java SE 25 Stream](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/stream/Stream.html)
- [Java SE 25 CompletableFuture and concurrency package](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/package-summary.html)
- [Spring MVC validation](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-validation.html)

**Verification policy:** GitHub storage verification does not mean successful Maven execution. The examples and tests are authored, but have not been run in CI. Questions in QUESTIONS.md remain unchecked until understood and practiced.
