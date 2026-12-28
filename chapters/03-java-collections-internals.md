# Chapter 03 — Java Collections Internals (SDE II)

**Q036–Q059 · 24 in-depth answers · Java 17+ executable examples**

Read each topic as a code-review and performance interview, not a memorization exercise. **Contract vs implementation:** Many HashMap/ConcurrentHashMap details below describe common OpenJDK 8+ implementations, not guarantees of the Java Collections API. The code examples are independent and use Java 17 syntax/libraries; they have not been executed by an automated test suite.

[Handbook README](../README.md) · [263-question checklist](../QUESTIONS.md) · [Chapter 02](02-core-java-object-model-strings-exceptions-generics.md)

## Learning objectives
- Trace hash computation, collision resolution, resize, key equality, tree bins and mutable-key failures.
- Choose appropriate lists, maps, sets, stacks, heaps and queues using algorithmic and memory trade-offs.
- Distinguish fail-fast, snapshot and weakly consistent iterators; reason about concurrent mutation.
- Design an LRU cache and bounded producer-consumer pipeline with clear concurrency guarantees.
- Explain the differences between Java 7 and Java 8+ ConcurrentHashMap without claiming the algorithm is completely lock-free.

## Contents
- [Q36 — Trace HashMap put from hash calculation through bucket selection and insertion.](#q36-trace-hashmap-put-from-hash-calculation-through-bucket-selection-and-insertion)
- [Q37 — Why does HashMap use power-of-two capacities in common OpenJDK implementations?](#q37-why-does-hashmap-use-poweroftwo-capacities-in-common-openjdk-implementations)
- [Q38 — How do load factor, threshold and resizing interact?](#q38-how-do-load-factor-threshold-and-resizing-interact)
- [Q39 — When can a collision chain become a tree bin, and why does capacity matter?](#q39-when-can-a-collision-chain-become-a-tree-bin-and-why-does-capacity-matter)
- [Q40 — What happens when a key's hash-relevant field changes after insertion?](#q40-what-happens-when-a-keys-hashrelevant-field-changes-after-insertion)
- [Q41 — How does HashSet use hashing to enforce uniqueness?](#q41-how-does-hashset-use-hashing-to-enforce-uniqueness)
- [Q42 — Why does TreeSet treat compare(a,b)==0 as duplicate?](#q42-why-does-treeset-treat-compareab0-as-duplicate)
- [Q43 — How does LinkedHashMap maintain insertion or access order?](#q43-how-does-linkedhashmap-maintain-insertion-or-access-order)
- [Q44 — Compare ArrayList growth and LinkedList traversal costs.](#q44-compare-arraylist-growth-and-linkedlist-traversal-costs)
- [Q45 — Why is ArrayDeque generally preferred to Stack for LIFO operations?](#q45-why-is-arraydeque-generally-preferred-to-stack-for-lifo-operations)
- [Q46 — How does PriorityQueue maintain heap order, and is iteration sorted?](#q46-how-does-priorityqueue-maintain-heap-order-and-is-iteration-sorted)
- [Q47 — What is the difference between Iterator.remove and collection.remove during iteration?](#q47-what-is-the-difference-between-iteratorremove-and-collectionremove-during-iteration)
- [Q48 — Why is fail-fast detection not a concurrency guarantee?](#q48-why-is-failfast-detection-not-a-concurrency-guarantee)
- [Q49 — Compare unmodifiable views, immutable copies and fixed-size Arrays.asList.](#q49-compare-unmodifiable-views-immutable-copies-and-fixedsize-arraysaslist)
- [Q50 — How does ConcurrentHashMap differ from synchronizedMap?](#q50-how-does-concurrenthashmap-differ-from-synchronizedmap)
- [Q51 — How did ConcurrentHashMap change between Java 7 and Java 8?](#q51-how-did-concurrenthashmap-change-between-java-7-and-java-8)
- [Q52 — How do computeIfAbsent and putIfAbsent support atomic per-key operations?](#q52-how-do-computeifabsent-and-putifabsent-support-atomic-perkey-operations)
- [Q53 — Why does ConcurrentHashMap reject null keys and values?](#q53-why-does-concurrenthashmap-reject-null-keys-and-values)
- [Q54 — What is weakly consistent iteration?](#q54-what-is-weakly-consistent-iteration)
- [Q55 — When is CopyOnWriteArrayList appropriate?](#q55-when-is-copyonwritearraylist-appropriate)
- [Q56 — Compare blocking, concurrent and ordinary queues.](#q56-compare-blocking-concurrent-and-ordinary-queues)
- [Q57 — How would you implement a bounded LRU cache with eviction?](#q57-how-would-you-implement-a-bounded-lru-cache-with-eviction)
- [Q58 — When is WeakHashMap useful, and what can prevent key collection?](#q58-when-is-weakhashmap-useful-and-what-can-prevent-key-collection)
- [Q59 — How would you choose between HashMap, TreeMap and EnumMap?](#q59-how-would-you-choose-between-hashmap-treemap-and-enummap)

## Q036. Trace HashMap put from hash calculation through bucket selection and insertion.

### What?
HashMap stores entries in a table of buckets. In common OpenJDK 8+ implementations, put computes a spread hash, chooses a bucket, and inserts, replaces, or traverses a bin.

### Why?
Understanding collisions explains unexpected CPU costs, key immutability requirements, and how idempotency maps work.

### How it works internally
A non-null key's hashCode is mixed with high bits; index is (capacity-1)&hash for power-of-two tables. If bucket is empty, insert. Otherwise compare hash then key equality; replace a matching entry or append/tree-insert. After a new mapping, check threshold and resize. Null keys use a dedicated zero-hash path. Source implementation details vary by release.

### Runnable Java example
Save as `DemoQ36.java` and execute with a Java 17+ JDK:

```bash
javac DemoQ36.java
java DemoQ36
```

```java
import java.util.*;
public class DemoQ036 {
  static final class Key {
    final int id; Key(int id){this.id=id;}
    public int hashCode(){return 42;}
    public boolean equals(Object o){return o instanceof Key && ((Key)o).id==id;}
  }
  public static void main(String[] args){
    Map<Key,String> m=new HashMap<>();
    m.put(new Key(1),"first"); m.put(new Key(2),"second");
    System.out.println(m.put(new Key(1),"updated")); // first
    System.out.println(m.get(new Key(2))); // second
    System.out.println(m.size()); // 2
  }
}
```

### Complexity & performance trade-offs
Average get/put O(1) with good dispersion; collision-heavy bins degrade, although balanced tree bins can offer O(log n) lookup under conditions. Resize costs O(n).

### Production scenario
Invoice deduplication maps need immutable, equality-consistent keys; collisions do not mean duplicate invoices.

### Interview traps
The HashMap contract does not guarantee exact threshold/tree internals or iteration order. hashCode alone never establishes key equality.

### SDE II follow-up question
What is the role of equals after a hash collision? How does put behave for a null key?

### Interview-ready summary
HashMap stores entries in a table of buckets. In common OpenJDK 8+ implementations, put computes a spread hash, chooses a bucket, and inserts, replaces, or traverses a bin. Understanding collisions explains unexpected CPU costs, key immutability requirements, and how idempotency maps work.

---

## Q037. Why does HashMap use power-of-two capacities in common OpenJDK implementations?

### What?
OpenJDK HashMap ordinarily rounds capacities to powers of two, allowing fast bit-mask bucket indexing.

### Why?
Bit masking avoids division and lets resize redistribute entries efficiently.

### How it works internally
With capacity 16, index = hash & 15. Doubling to 32 adds one significant index bit; entries from old bucket i can stay at i or move to i+16 based on that bit. Hash spreading mitigates poor high-bit/low-bit distributions.

### Runnable Java example
Save as `DemoQ37.java` and execute with a Java 17+ JDK:

```bash
javac DemoQ37.java
java DemoQ37
```

```java
public class DemoQ037 {
  public static void main(String[] args){
    int hash=0b10101, oldCap=16, newCap=32;
    System.out.println(hash & (oldCap-1)); // 5
    System.out.println(hash & (newCap-1)); // 21
    System.out.println((hash & oldCap)!=0); // true
  }
}
```

### Complexity & performance trade-offs
Masking is cheap; it does not rescue pathological hashCode implementations. Memory usage grows in capacity steps.

### Production scenario
Capacity planning for a high-volume request cache reduces growth spikes without changing application semantics.

### Interview traps
HashMap's capacity is not its size. Do not assume user constructor initialCapacity is always the exact allocated table length.

### SDE II follow-up question
Why does doubling capacity allow splitting a bucket into just two index destinations?

### Interview-ready summary
OpenJDK HashMap ordinarily rounds capacities to powers of two, allowing fast bit-mask bucket indexing. Bit masking avoids division and lets resize redistribute entries efficiently.

---

## Q038. How do load factor, threshold and resizing interact?

### What?
Load factor is a target ratio of mappings to table capacity; threshold is approximately capacity × loadFactor. A new mapping crossing the threshold generally triggers growth.

### Why?
Lower load factors trade memory for shorter average collision chains; higher load factors conserve memory but can increase lookup work.

### How it works internally
Default load factor is 0.75 in classic HashMap. The table typically resizes by doubling, redistributing existing mappings. Pre-sizing avoids repeated resizing; the actual behavior is implementation-dependent.

### Runnable Java example
Save as `DemoQ38.java` and execute with a Java 17+ JDK:

```bash
javac DemoQ38.java
java DemoQ38
```

```java
import java.util.*;
public class DemoQ038 {
  public static void main(String[] args){
    Map<Integer,String> m=new HashMap<>(32,0.75f);
    for(int i=0;i<20;i++) m.put(i,"v"+i);
    System.out.println(m.size()); // 20
    System.out.println(m.get(19)); // v19
  }
}
```

### Complexity & performance trade-offs
Average O(1) accesses; a resize O(n) spike can affect p99 latency. Using an oversized table wastes memory and can make iteration slower.

### Production scenario
A batch process expecting 200K unique document IDs should set a sensible initial capacity to reduce burst-time rehashing.

### Interview traps
There is no public HashMap API to inspect its internal table threshold portably. Constructor capacity is not a strict maximum.

### SDE II follow-up question
What is the cost of setting loadFactor to 0.25 versus 1.0?

### Interview-ready summary
Load factor is a target ratio of mappings to table capacity; threshold is approximately capacity × loadFactor. A new mapping crossing the threshold generally triggers growth. Lower load factors trade memory for shorter average collision chains; higher load factors conserve memory but can increase lookup work.

---

## Q039. When can a collision chain become a tree bin, and why does capacity matter?

### What?
Heavily collided HashMap buckets can be treeified into balanced red-black tree bins instead of remaining linked lists.

### Why?
Tree bins reduce worst-case collision attack impact and help with poor hash distributions.

### How it works internally
In OpenJDK 8+, treeification is considered near 8 nodes, with a minimum table capacity of 64; below that threshold, resizing is favored. Tree bins may convert back to lists near a smaller count. These constants are implementation choices, not Java Map guarantees.

### Runnable Java example
Save as `DemoQ39.java` and execute with a Java 17+ JDK:

```bash
javac DemoQ39.java
java DemoQ39
```

```java
import java.util.*;
public class DemoQ039 {
  static class K {
    final int n; K(int n){this.n=n;}
    public int hashCode(){return 1;}
    public boolean equals(Object o){return o instanceof K && ((K)o).n==n;}
  }
  public static void main(String[] args){
    Map<K,Integer> m=new HashMap<>(64);
    for(int i=0;i<20;i++)m.put(new K(i),i);
    System.out.println(m.get(new K(17))); // 17
  }
}
```

### Complexity & performance trade-offs
Tree operations can approach O(log n) for sufficiently distinguishable keys; hash attacks, tie-breaking and implementation behavior complicate absolute bounds.

### Production scenario
Untrusted external IDs with adversarial hashes can inflate request latency; hashing quality and admission controls still matter.

### Interview traps
A program cannot portably verify treeification from public Map methods. Do not claim 8 colliding entries always create a tree.

### SDE II follow-up question
Why is the minimum capacity check useful? What happens when collision count drops?

### Interview-ready summary
Heavily collided HashMap buckets can be treeified into balanced red-black tree bins instead of remaining linked lists. Tree bins reduce worst-case collision attack impact and help with poor hash distributions.

---

## Q040. What happens when a key's hash-relevant field changes after insertion?

### What?
Mutating a key field used by equals or hashCode after insertion can make the stored entry unreachable by an apparently identical lookup key.

### Why?
HashMap associates entry placement with a hash computed at insertion; a later changed hash can select a different bucket.

### How it works internally
hashCode and equals should remain stable for the entire period a key participates in a hash-based collection. In-place mutation does not cause automatic reindexing.

### Runnable Java example
Save as `DemoQ40.java` and execute with a Java 17+ JDK:

```bash
javac DemoQ40.java
java DemoQ40
```

```java
import java.util.*;
public class DemoQ040 {
  static class Key {
    int id; Key(int id){this.id=id;}
    public int hashCode(){return id;}
    public boolean equals(Object o){return o instanceof Key && ((Key)o).id==id;}
  }
  public static void main(String[] args){
    Key k=new Key(1); Map<Key,String> m=new HashMap<>();
    m.put(k,"invoice"); k.id=2;
    System.out.println(m.get(k)); // usually null in this example
    System.out.println(m.size()); // still 1
  }
}
```

### Complexity & performance trade-offs
Repairing a corrupt mapping can require scanning/reconstructing the map; stable immutable keys keep ordinary lookup near O(1).

### Production scenario
Never use a mutable order status as part of a HashMap key for persisted event deduplication.

### Interview traps
An identical bucket by coincidence may still permit retrieval; the actual bug is violating stability, not a guarantee of null in every mutation.

### SDE II follow-up question
How would you model an immutable composite key for tenantId plus invoiceId?

### Interview-ready summary
Mutating a key field used by equals or hashCode after insertion can make the stored entry unreachable by an apparently identical lookup key. HashMap associates entry placement with a hash computed at insertion; a later changed hash can select a different bucket.

---

## Q041. How does HashSet use hashing to enforce uniqueness?

### What?
HashSet is a Set backed by a HashMap in common OpenJDK implementations. Every added element is mapped to an internal placeholder value.

### Why?
This reuses hash indexing, equality and resizing to offer unique membership checks.

### How it works internally
add returns true when no equal key was already present. The hash is used for candidate lookup, equals for uniqueness. HashSet allows at most one null element, has no stable iteration order, and is not thread-safe.

### Runnable Java example
Save as `DemoQ41.java` and execute with a Java 17+ JDK:

```bash
javac DemoQ41.java
java DemoQ41
```

```java
import java.util.*;
public class DemoQ041 {
  public static void main(String[] args){
    Set<String> s=new HashSet<>();
    System.out.println(s.add("INV-1")); // true
    System.out.println(s.add(new String("INV-1"))); // false
    s.add(null); System.out.println(s.contains(null)); // true
  }
}
```

### Complexity & performance trade-offs
Expected add/contains/remove O(1); memory overhead includes map buckets/entries.

### Production scenario
An in-memory unique invoice reference set removes duplicates in a bounded batch, but distributed idempotency needs durable persistence.

### Interview traps
HashSet is not ordered; use LinkedHashSet for insertion-order iteration.

### SDE II follow-up question
What happens when equals is overridden but hashCode is not?

### Interview-ready summary
HashSet is a Set backed by a HashMap in common OpenJDK implementations. Every added element is mapped to an internal placeholder value. This reuses hash indexing, equality and resizing to offer unique membership checks.

---

## Q042. Why does TreeSet treat compare(a,b)==0 as duplicate?

### What?
TreeSet typically uses a TreeMap and a Comparator or natural ordering. It treats compare(a,b)==0 as the same set element.

### Why?
Sorted sets define uniqueness according to ordering equivalence rather than necessarily Object.equals.

### How it works internally
The sorted tree walks left/right using comparator outcomes; zero means an existing key. If comparator is inconsistent with equals, TreeSet still works as a sorted set but its equality semantics differ from a general Set's expectations.

### Runnable Java example
Save as `DemoQ42.java` and execute with a Java 17+ JDK:

```bash
javac DemoQ42.java
java DemoQ42
```

```java
import java.util.*;
public class DemoQ042 {
  public static void main(String[] args){
    Set<String> s=new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
    s.add("ABC"); System.out.println(s.add("abc")); // false
    System.out.println(s); // [ABC]
  }
}
```

### Complexity & performance trade-offs
Add/remove/contains O(log n), with ordered navigation and range views.

### Production scenario
Sort unique customer labels case-insensitively, but do not confuse it with case-sensitive legal identity keys.

### Interview traps
Comparator equality must be intentionally aligned with domain identity. Null acceptance is comparator-dependent.

### SDE II follow-up question
Why might HashSet size and TreeSet size differ for the same elements?

### Interview-ready summary
TreeSet typically uses a TreeMap and a Comparator or natural ordering. It treats compare(a,b)==0 as the same set element. Sorted sets define uniqueness according to ordering equivalence rather than necessarily Object.equals.

---

## Q043. How does LinkedHashMap maintain insertion or access order?

### What?
LinkedHashMap maintains a doubly linked iteration order on top of a hash table: insertion order by default or access order when configured.

### Why?
It offers predictable iteration and a convenient foundation for a simple least-recently-used cache.

### How it works internally
Entry nodes link predecessor and successor. In access-order mode, successful get and certain update operations move the entry toward the recent end. removeEldestEntry can evict after a new insertion.

### Runnable Java example
Save as `DemoQ43.java` and execute with a Java 17+ JDK:

```bash
javac DemoQ43.java
java DemoQ43
```

```java
import java.util.*;
public class DemoQ043 {
  public static void main(String[] args){
    Map<Integer,String> m=new LinkedHashMap<>(16,0.75f,true);
    m.put(1,"a");m.put(2,"b");m.put(3,"c");m.get(1);
    System.out.println(m.keySet()); // [2, 3, 1]
  }
}
```

### Complexity & performance trade-offs
Expected O(1) mapping operations and O(n) predictable iteration; additional per-entry pointers use memory. Not inherently thread-safe.

### Production scenario
Use an access-order map for a bounded local request metadata cache; synchronize it when accessed by multiple threads.

### Interview traps
Calling get can structurally modify access-order iteration and invalidate a fail-fast iterator.

### SDE II follow-up question
How would you implement both eviction and thread safety without blocking reads unnecessarily?

### Interview-ready summary
LinkedHashMap maintains a doubly linked iteration order on top of a hash table: insertion order by default or access order when configured. It offers predictable iteration and a convenient foundation for a simple least-recently-used cache.

---

## Q044. Compare ArrayList growth and LinkedList traversal costs.

### What?
ArrayList stores references in a resizable array; LinkedList stores nodes with links to neighbors.

### Why?
Random access and cache locality usually favor ArrayList, while known-position linked insertion/removal can be cheap when an iterator/node position is already available.

### How it works internally
ArrayList get uses indexed access; insert/remove in the middle shifts elements. LinkedList get traverses from an end; its ListIterator supports local insertions without shifting an array. ArrayList capacity growth is an implementation detail.

### Runnable Java example
Save as `DemoQ44.java` and execute with a Java 17+ JDK:

```bash
javac DemoQ44.java
java DemoQ44
```

```java
import java.util.*;
public class DemoQ044 {
  public static void main(String[] args){
    List<Integer> array=new ArrayList<>(List.of(1,3));
    array.add(1,2);
    LinkedList<Integer> linked=new LinkedList<>(List.of(1,3));
    ListIterator<Integer> it=linked.listIterator(1); it.add(2);
    System.out.println(array); // [1, 2, 3]
    System.out.println(linked); // [1, 2, 3]
  }
}
```

### Complexity & performance trade-offs
ArrayList get O(1), append amortized O(1), middle insert O(n). LinkedList get O(n), insertion at known iterator position O(1), but locating that position O(n). LinkedList has higher allocation and pointer overhead.

### Production scenario
For frequently read invoice line-items with occasional edits, ArrayList is often simpler and faster; benchmark actual workloads.

### Interview traps
Do not automatically select LinkedList for frequent middle inserts if each insert requires a linear search.

### SDE II follow-up question
How does CPU cache locality affect these two structures?

### Interview-ready summary
ArrayList stores references in a resizable array; LinkedList stores nodes with links to neighbors. Random access and cache locality usually favor ArrayList, while known-position linked insertion/removal can be cheap when an iterator/node position is already available.

---

## Q045. Why is ArrayDeque generally preferred to Stack for LIFO operations?

### What?
ArrayDeque is a resizable-array Deque supporting push/pop/peek and add/remove at both ends; legacy Stack extends synchronized Vector.

### Why?
ArrayDeque avoids Stack's dated API and unnecessary synchronization for single-threaded usage.

### How it works internally
A circular buffer tracks head/tail; adding and removing from ends are amortized constant time. It disallows null, which keeps null useful as an empty-result sentinel.

### Runnable Java example
Save as `DemoQ45.java` and execute with a Java 17+ JDK:

```bash
javac DemoQ45.java
java DemoQ45
```

```java
import java.util.*;
public class DemoQ045 {
  public static void main(String[] args){
    Deque<String> stack=new ArrayDeque<>();
    stack.push("a");stack.push("b");
    System.out.println(stack.pop()); // b
    System.out.println(stack.peek()); // a
  }
}
```

### Complexity & performance trade-offs
Amortized O(1) end operations, occasional O(n) resize; not thread-safe. Use concurrent or blocking deque for multi-threaded producers/consumers.

### Production scenario
Expression parsing, DFS and rollback actions can use ArrayDeque as an efficient local stack.

### Interview traps
Do not use ArrayDeque concurrently without external coordination; it cannot hold null.

### SDE II follow-up question
When would LinkedBlockingDeque be a better alternative?

### Interview-ready summary
ArrayDeque is a resizable-array Deque supporting push/pop/peek and add/remove at both ends; legacy Stack extends synchronized Vector. ArrayDeque avoids Stack's dated API and unnecessary synchronization for single-threaded usage.

---

## Q046. How does PriorityQueue maintain heap order, and is iteration sorted?

### What?
PriorityQueue implements a priority heap (typically a binary min-heap), not a fully sorted list.

### Why?
It efficiently returns the least element according to comparator or natural order without sorting all elements after each insertion.

### How it works internally
offer sifts a new element upward; poll removes the root, moves the tail to the root and sifts downward. The iterator exposes heap storage order rather than sorted order.

### Runnable Java example
Save as `DemoQ46.java` and execute with a Java 17+ JDK:

```bash
javac DemoQ46.java
java DemoQ46
```

```java
import java.util.*;
public class DemoQ046 {
  public static void main(String[] args){
    Queue<Integer> q=new PriorityQueue<>(List.of(5,1,4,2));
    while(!q.isEmpty())System.out.print(q.poll()+" "); // 1 2 4 5
  }
}
```

### Complexity & performance trade-offs
offer/poll O(log n), peek O(1), arbitrary contains/remove(Object) O(n). No thread safety; PriorityBlockingQueue is unbounded and concurrent.

### Production scenario
Dispatch next retry by earliest eligible timestamp; pair with bounded queues and cancellation for production scheduling.

### Interview traps
Iterating q does not sort it; do not mutate priority fields while an item is in the heap.

### SDE II follow-up question
What data structure would you choose for frequently changing priorities?

### Interview-ready summary
PriorityQueue implements a priority heap (typically a binary min-heap), not a fully sorted list. It efficiently returns the least element according to comparator or natural order without sorting all elements after each insertion.

---

## Q047. What is the difference between Iterator.remove and collection.remove during iteration?

### What?
Iterator.remove removes the element most recently returned by next using the iterator's coordination protocol. Direct collection mutation during iteration often causes fail-fast detection.

### Why?
The iterator must maintain a consistent cursor and expected modification state.

### How it works internally
A typical ArrayList iterator records a modification counter; its own remove delegates safely and refreshes expected state. Calling list.remove directly changes the structure without updating the iterator's expectation.

### Runnable Java example
Save as `DemoQ47.java` and execute with a Java 17+ JDK:

```bash
javac DemoQ47.java
java DemoQ47
```

```java
import java.util.*;
public class DemoQ047 {
  public static void main(String[] args){
    List<Integer> a=new ArrayList<>(List.of(1,2,3,4));
    Iterator<Integer> it=a.iterator();
    while(it.hasNext()) if(it.next()%2==0)it.remove();
    System.out.println(a); // [1, 3]
    a.removeIf(x->x==3); System.out.println(a); // [1]
  }
}
```

### Complexity & performance trade-offs
ArrayList iterator remove can shift O(n) elements. For bulk filtering, removeIf can be clearer and may be optimized.

### Production scenario
Remove stale in-memory orders during batch validation without inducing ConcurrentModificationException.

### Interview traps
Iterator.remove may be unsupported by a particular collection. A concurrent iterator's behavior differs from ArrayList's.

### SDE II follow-up question
How would you remove elements from CopyOnWriteArrayList while iterating?

### Interview-ready summary
Iterator.remove removes the element most recently returned by next using the iterator's coordination protocol. Direct collection mutation during iteration often causes fail-fast detection. The iterator must maintain a consistent cursor and expected modification state.

---

## Q048. Why is fail-fast detection not a concurrency guarantee?

### What?
Fail-fast iterators attempt to detect structural modifications outside their supported mechanism and may throw ConcurrentModificationException.

### Why?
They catch some programming mistakes early; they were never designed as a synchronization strategy.

### How it works internally
Common implementations compare a stored expected modification count with the current count. The check is best-effort, particularly in unsynchronized concurrent access.

### Runnable Java example
Save as `DemoQ48.java` and execute with a Java 17+ JDK:

```bash
javac DemoQ48.java
java DemoQ48
```

```java
import java.util.*;
public class DemoQ048 {
  public static void main(String[] args){
    List<Integer> a=new ArrayList<>(List.of(1,2));
    Iterator<Integer> it=a.iterator(); a.add(3);
    try { System.out.println(it.next()); }
    catch(ConcurrentModificationException ex){System.out.println("detected");}
  }
}
```

### Complexity & performance trade-offs
Checks are low overhead; correctness of concurrent access requires explicit synchronization or concurrent data structures.

### Production scenario
A production incident where a shared ArrayList is read while another thread mutates it must be fixed with ownership/locking, not by catching CME.

### Interview traps
Absence of CME does not prove thread safety. The fail-fast guarantee is explicitly best-effort.

### SDE II follow-up question
How does ConcurrentHashMap iteration differ?

### Interview-ready summary
Fail-fast iterators attempt to detect structural modifications outside their supported mechanism and may throw ConcurrentModificationException. They catch some programming mistakes early; they were never designed as a synchronization strategy.

---

## Q049. Compare unmodifiable views, immutable copies and fixed-size Arrays.asList.

### What?
An unmodifiable view refuses direct mutations but can reflect changes to its backing collection; List.copyOf creates an unmodifiable copy of elements (shallow); Arrays.asList is a fixed-size list backed by an array.

### Why?
Choosing the wrong mechanism can leak mutable request state into supposedly stable application configuration.

### How it works internally
Collections.unmodifiableList wraps a source; List.copyOf generally snapshots element references; Arrays.asList supports set but not add/remove, and updates may reflect in the original array.

### Runnable Java example
Save as `DemoQ49.java` and execute with a Java 17+ JDK:

```bash
javac DemoQ49.java
java DemoQ49
```

```java
import java.util.*;
public class DemoQ049 {
  public static void main(String[] args){
    List<String> base=new ArrayList<>(List.of("a"));
    List<String> view=Collections.unmodifiableList(base);
    List<String> copy=List.copyOf(base);
    base.add("b");
    System.out.println(view); // [a, b]
    System.out.println(copy); // [a]
    String[] raw={"x","y"};
    List<String> fixed=Arrays.asList(raw); fixed.set(0,"z");
    System.out.println(raw[0]); // z
  }
}
```

### Complexity & performance trade-offs
View creation is cheap O(1); defensive copying generally costs O(n) references/memory; Arrays.asList creates a small fixed-size view.

### Production scenario
Use defensive copies for immutable Spring configuration snapshots; unmodifiable view alone doesn't protect against changes to the original object.

### Interview traps
Neither a view nor a shallow immutable copy freezes mutable elements. List.copyOf rejects nulls.

### SDE II follow-up question
How is Collections.singletonList different from Arrays.asList?

### Interview-ready summary
An unmodifiable view refuses direct mutations but can reflect changes to its backing collection; List.copyOf creates an unmodifiable copy of elements (shallow); Arrays.asList is a fixed-size list backed by an array. Choosing the wrong mechanism can leak mutable request state into supposedly stable application configuration.

---

## Q050. How does ConcurrentHashMap differ from synchronizedMap?

### What?
Collections.synchronizedMap wraps operations with a shared monitor; ConcurrentHashMap supports high-concurrency operations through finer-grained synchronization and nonblocking reads where practical.

### Why?
A single global lock can limit throughput under contention; concurrent maps offer atomic per-key operations and weakly consistent iteration.

### How it works internally
synchronizedMap individual methods acquire its mutex, but compound actions still require external synchronization. ConcurrentHashMap uses CAS and synchronization on bins/updates in common OpenJDK versions, not one global monitor.

### Runnable Java example
Save as `DemoQ50.java` and execute with a Java 17+ JDK:

```bash
javac DemoQ50.java
java DemoQ50
```

```java
import java.util.*;
import java.util.concurrent.*;
public class DemoQ050 {
  public static void main(String[] args){
    Map<String,Integer> sync=Collections.synchronizedMap(new HashMap<>());
    ConcurrentHashMap<String,Integer> concurrent=new ConcurrentHashMap<>();
    concurrent.merge("invoice",1,Integer::sum);
    concurrent.merge("invoice",1,Integer::sum);
    System.out.println(concurrent.get("invoice")); // 2
    synchronized(sync){for(Map.Entry<String,Integer> e:sync.entrySet())System.out.println(e);}
  }
}
```

### Complexity & performance trade-offs
Both can be effective for small workloads; ConcurrentHashMap scales better with independent keys. Contention, key skew and compute function duration still matter.

### Production scenario
High-throughput invoice counters can use atomic merge; a synchronized map may be sufficient for a low-traffic admin lookup.

### Interview traps
ConcurrentHashMap isn't a drop-in replacement for a Map that requires null keys, total-operation atomicity, or snapshot iteration.

### SDE II follow-up question
Why does containsKey followed by put remain a race even on ConcurrentHashMap?

### Interview-ready summary
Collections.synchronizedMap wraps operations with a shared monitor; ConcurrentHashMap supports high-concurrency operations through finer-grained synchronization and nonblocking reads where practical. A single global lock can limit throughput under contention; concurrent maps offer atomic per-key operations and weakly consistent iteration.

---

## Q051. How did ConcurrentHashMap change between Java 7 and Java 8?

### What?
Java 7 ConcurrentHashMap commonly used segmented locking; Java 8 redesigned it around a table of bins with CAS for certain insertions and synchronization for bin mutations.

### Why?
The redesign improves granularity and supports integrated operations such as compute and tree bins.

### How it works internally
Java 7's Segment[] partitions the map for locking. Java 8+ commonly uses volatile/CAS table access, synchronized bin-head updates, cooperative resizing and tree bins; readers do not take the old Segment lock. These are OpenJDK implementation details, not portable API behavior.

### Runnable Java example
Save as `DemoQ51.java` and execute with a Java 17+ JDK:

```bash
javac DemoQ51.java
java DemoQ51
```

```java
import java.util.concurrent.*;
public class DemoQ051 {
  public static void main(String[] args){
    ConcurrentHashMap<Integer,String> m=new ConcurrentHashMap<>(16,0.75f,8);
    m.put(1,"a");m.putIfAbsent(1,"b");
    System.out.println(m.get(1)); // a
    System.out.println(m.mappingCount()); // 1
  }
}
```

### Complexity & performance trade-offs
Both provide expected scalable operations; concurrencyLevel is primarily a sizing hint in modern versions rather than a number of fixed segments.

### Production scenario
When migrating Java 7 services to 17/21, remove assumptions about Segment locks and profile current JDK implementations.

### Interview traps
Never say Java 8 ConcurrentHashMap is completely lock-free: updates may acquire per-bin synchronization.

### SDE II follow-up question
What does concurrencyLevel mean in current ConcurrentHashMap constructors?

### Interview-ready summary
Java 7 ConcurrentHashMap commonly used segmented locking; Java 8 redesigned it around a table of bins with CAS for certain insertions and synchronization for bin mutations. The redesign improves granularity and supports integrated operations such as compute and tree bins.

---

## Q052. How do computeIfAbsent and putIfAbsent support atomic per-key operations?

### What?
putIfAbsent atomically installs a value when the key is absent (or mapped to null in Map implementations that permit null). computeIfAbsent atomically computes and inserts for an absent key in concurrent-map implementations such as ConcurrentHashMap.

### Why?
These operations avoid the racy 'if (!containsKey) put' check-then-act pattern.

### How it works internally
ConcurrentHashMap coordinates computation for a key; its mapping function is invoked at most once for a given absent mapping during that atomic invocation, although later calls may rerun it if no mapping was installed. Computations should be short and must not recursively update the map in ways that violate the API.

### Runnable Java example
Save as `DemoQ52.java` and execute with a Java 17+ JDK:

```bash
javac DemoQ52.java
java DemoQ52
```

```java
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
public class DemoQ052 {
  public static void main(String[] args){
    ConcurrentHashMap<String,AtomicInteger> m=new ConcurrentHashMap<>();
    m.computeIfAbsent("tenant",k->new AtomicInteger()).incrementAndGet();
    m.computeIfAbsent("tenant",k->new AtomicInteger()).incrementAndGet();
    System.out.println(m.get("tenant").get()); // 2
    System.out.println(m.putIfAbsent("tenant",new AtomicInteger(99)).get()); // 2
  }
}
```

### Complexity & performance trade-offs
Atomic updates reduce correctness risk; expensive mapping functions can block contending updates for the same bin/key. Use CompletableFuture memoization carefully for long work.

### Production scenario
Initialize an in-memory per-tenant counter once while processing concurrent event callbacks.

### Interview traps
computeIfAbsent provides atomic map initialization, not automatically atomic mutations on a mutable returned value. Never perform blocking external calls inside the mapping function.

### SDE II follow-up question
How would you expire a cached CompletableFuture after failure?

### Interview-ready summary
putIfAbsent atomically installs a value when the key is absent (or mapped to null in Map implementations that permit null). computeIfAbsent atomically computes and inserts for an absent key in concurrent-map implementations such as ConcurrentHashMap. These operations avoid the racy 'if (!containsKey) put' check-then-act pattern.

---

## Q053. Why does ConcurrentHashMap reject null keys and values?

### What?
ConcurrentHashMap forbids null keys and values. Null from get unambiguously indicates no mapping at the moment of lookup.

### Why?
In concurrent access, treating null as either 'present with null value' or 'absent' makes race-safe APIs like putIfAbsent and compute difficult to define.

### How it works internally
The map throws NullPointerException for attempts to store null keys or values, and many methods interpret null returns as absence. Use Optional at API boundaries or an explicit sentinel if the domain needs a distinct 'known missing' state.

### Runnable Java example
Save as `DemoQ53.java` and execute with a Java 17+ JDK:

```bash
javac DemoQ53.java
java DemoQ53
```

```java
import java.util.concurrent.*;
public class DemoQ053 {
  public static void main(String[] args){
    ConcurrentHashMap<String,String> m=new ConcurrentHashMap<>();
    System.out.println(m.get("missing")); // null: absent
    try { m.put("key",null); }
    catch(NullPointerException e){System.out.println("null rejected");}
  }
}
```

### Complexity & performance trade-offs
Avoiding null ambiguity simplifies concurrency contracts; explicit sentinel values add domain complexity and should be documented.

### Production scenario
Cache negative lookup results using an explicit NotFound marker rather than null to distinguish cached absence from a miss.

### Interview traps
HashMap permits one null key and many null values; ConcurrentHashMap does not. get()==null isn't proof a value never existed.

### SDE II follow-up question
How would you distinguish a transient cache miss from a cached not-found response?

### Interview-ready summary
ConcurrentHashMap forbids null keys and values. Null from get unambiguously indicates no mapping at the moment of lookup. In concurrent access, treating null as either 'present with null value' or 'absent' makes race-safe APIs like putIfAbsent and compute difficult to define.

---

## Q054. What is weakly consistent iteration?

### What?
A weakly consistent iterator supports concurrent modifications without promising a single point-in-time snapshot. It may reflect some, all, or none of changes made after iterator creation.

### Why?
Concurrent traversals can proceed without long-running global locks.

### How it works internally
ConcurrentHashMap's iterators traverse its concurrent table and tolerate resizing and updates; they don't throw fail-fast CME for ordinary concurrent map changes.

### Runnable Java example
Save as `DemoQ54.java` and execute with a Java 17+ JDK:

```bash
javac DemoQ54.java
java DemoQ54
```

```java
import java.util.*;
import java.util.concurrent.*;
public class DemoQ054 {
  public static void main(String[] args){
    ConcurrentHashMap<Integer,String> m=new ConcurrentHashMap<>();
    m.put(1,"a");m.put(2,"b");
    Iterator<Integer> it=m.keySet().iterator();
    m.put(3,"c");
    while(it.hasNext())System.out.println(it.next()); // may include 3
  }
}
```

### Complexity & performance trade-offs
Iteration is scalable but not transactionally consistent. Use a stable copy or database snapshot when exact reconciliation is required.

### Production scenario
Live metrics dashboards can tolerate approximate concurrent enumeration; invoice settlement reconciliation generally cannot.

### Interview traps
Do not write deterministic assertions about whether newly inserted elements appear during an ongoing traversal.

### SDE II follow-up question
How could you produce a consistent export from a concurrently changing dataset?

### Interview-ready summary
A weakly consistent iterator supports concurrent modifications without promising a single point-in-time snapshot. It may reflect some, all, or none of changes made after iterator creation. Concurrent traversals can proceed without long-running global locks.

---

## Q055. When is CopyOnWriteArrayList appropriate?

### What?
CopyOnWriteArrayList replaces its internal array on writes and provides snapshot-based iterators.

### Why?
Read-mostly collections can iterate without interference from concurrent writers, accepting expensive mutations.

### How it works internally
A write operation coordinates replacement and publishes a fresh array. Existing iterators retain the earlier array snapshot and do not support iterator.remove.

### Runnable Java example
Save as `DemoQ55.java` and execute with a Java 17+ JDK:

```bash
javac DemoQ55.java
java DemoQ55
```

```java
import java.util.*;
import java.util.concurrent.*;
public class DemoQ055 {
  public static void main(String[] args){
    CopyOnWriteArrayList<String> list=new CopyOnWriteArrayList<>(List.of("a"));
    Iterator<String> snapshot=list.iterator(); list.add("b");
    while(snapshot.hasNext())System.out.print(snapshot.next()); // a
    System.out.println(" / "+list); // / [a, b]
  }
}
```

### Complexity & performance trade-offs
Reads and iteration are efficient and snapshot-stable; add/remove require O(n) copying and allocate memory. Poor choice for frequent writes or huge collections.

### Production scenario
A mostly static callback registry updated occasionally works well with copy-on-write; an event queue receiving thousands of updates per second does not.

### Interview traps
Iterator.remove is unsupported; snapshot iterator does not observe later writes even though they are visible to new iterators.

### SDE II follow-up question
Compare COW snapshots with ConcurrentHashMap weakly consistent iterators.

### Interview-ready summary
CopyOnWriteArrayList replaces its internal array on writes and provides snapshot-based iterators. Read-mostly collections can iterate without interference from concurrent writers, accepting expensive mutations.

---

## Q056. Compare blocking, concurrent and ordinary queues.

### What?
Ordinary Queue implementations such as ArrayDeque have no thread-safety guarantee; concurrent queues support safe multi-thread access; blocking queues add wait/timeout operations and often capacity bounds.

### Why?
Producer-consumer designs require deliberate overflow, blocking and shutdown semantics, not just FIFO ordering.

### How it works internally
ConcurrentLinkedQueue uses nonblocking linked-node algorithms; ArrayBlockingQueue uses a fixed-capacity array and locking/conditions; LinkedBlockingQueue can be bounded by constructor capacity; PriorityBlockingQueue orders by priority and is logically unbounded.

### Runnable Java example
Save as `DemoQ56.java` and execute with a Java 17+ JDK:

```bash
javac DemoQ56.java
java DemoQ56
```

```java
import java.util.concurrent.*;
public class DemoQ056 {
  public static void main(String[] args) throws InterruptedException {
    BlockingQueue<String> q=new ArrayBlockingQueue<>(1);
    System.out.println(q.offer("first")); // true
    System.out.println(q.offer("second")); // false: full
    System.out.println(q.take()); // first
  }
}
```

### Complexity & performance trade-offs
Offer/poll are often efficient; blocking coordinates load but may add scheduling overhead. Bounded queues provide backpressure and cap memory usage.

### Production scenario
A document-consumer pipeline needs a bounded queue to stop large-file bursts from exhausting heap. Use a defined shutdown signal and interruption handling.

### Interview traps
PriorityBlockingQueue does not enforce a fixed capacity even though it implements BlockingQueue.

### SDE II follow-up question
What is the difference between put, offer, take and poll(timeout)?

### Interview-ready summary
Ordinary Queue implementations such as ArrayDeque have no thread-safety guarantee; concurrent queues support safe multi-thread access; blocking queues add wait/timeout operations and often capacity bounds. Producer-consumer designs require deliberate overflow, blocking and shutdown semantics, not just FIFO ordering.

---

## Q057. How would you implement a bounded LRU cache with eviction?

### What?
An LRU cache evicts the least recently accessed entry when capacity is exceeded; LinkedHashMap in access-order mode makes a small bounded implementation straightforward.

### Why?
Cold entries are replaced by hot entries while lookup remains efficient on average.

### How it works internally
LinkedHashMap tracks access order; overriding removeEldestEntry evicts once a new entry pushes size over limit. Since access-order get can mutate links, thread-safe use must protect both reads and writes.

### Runnable Java example
Save as `DemoQ57.java` and execute with a Java 17+ JDK:

```bash
javac DemoQ57.java
java DemoQ57
```

```java
import java.util.*;
public class DemoQ057 {
  static class LRU<K,V> extends LinkedHashMap<K,V> {
    private final int limit;
    LRU(int n){super(16,0.75f,true);if(n<1)throw new IllegalArgumentException();limit=n;}
    protected boolean removeEldestEntry(Map.Entry<K,V> e){return size()>limit;}
  }
  public static void main(String[] args){
    Map<Integer,String> m=Collections.synchronizedMap(new LRU<Integer,String>(2));
    m.put(1,"a");m.put(2,"b");m.get(1);m.put(3,"c");
    System.out.println(m.keySet()); // [1, 3]
  }
}
```

### Complexity & performance trade-offs
Expected O(1) get/put/evict and O(capacity) memory. A global synchronized cache is simple but may bottleneck; production caches add TTL, weight, loading and metrics.

### Production scenario
A local metadata cache can use LRU, but distributed correctness and invalidation require broader architecture than this example.

### Interview traps
LinkedHashMap isn't inherently concurrent; a synchronized wrapper locks operations but compound iterations must still synchronize on the wrapper.

### SDE II follow-up question
How do you avoid a cache stampede and handle per-entry TTL?

### Interview-ready summary
An LRU cache evicts the least recently accessed entry when capacity is exceeded; LinkedHashMap in access-order mode makes a small bounded implementation straightforward. Cold entries are replaced by hot entries while lookup remains efficient on average.

---

## Q058. When is WeakHashMap useful, and what can prevent key collection?

### What?
WeakHashMap holds keys weakly so mappings may disappear when a key is no longer strongly reachable elsewhere.

### Why?
It can attach auxiliary metadata to objects without extending their lifetime solely through the map's key references.

### How it works internally
Garbage collection discovers weakly reachable keys, clears weak references and the map eventually expunges stale entries. Values are strongly held by the map and may themselves retain the key, preventing key reclamation.

### Runnable Java example
Save as `DemoQ58.java` and execute with a Java 17+ JDK:

```bash
javac DemoQ58.java
java DemoQ58
```

```java
import java.util.*;
public class DemoQ058 {
  public static void main(String[] args){
    WeakHashMap<Object,String> m=new WeakHashMap<>();
    Object key=new Object(); m.put(key,"metadata");
    System.out.println(m.get(key)); // metadata
    key=null;
    System.out.println("Size after GC is not deterministic: "+m.size());
  }
}
```

### Complexity & performance trade-offs
Operations are generally expected O(1), but GC timing and stale entry cleanup make size/visibility nondeterministic.

### Production scenario
Associate derived UI metadata with transient in-memory objects. Do not use WeakHashMap for a business cache requiring guaranteed retention.

### Interview traps
Never assert a key vanishes immediately after System.gc; GC is not guaranteed. Value->key strong references can defeat weak-key reclamation.

### SDE II follow-up question
Why can a WeakHashMap<String,String> with interned string keys keep keys unexpectedly?

### Interview-ready summary
WeakHashMap holds keys weakly so mappings may disappear when a key is no longer strongly reachable elsewhere. It can attach auxiliary metadata to objects without extending their lifetime solely through the map's key references.

---

## Q059. How would you choose between HashMap, TreeMap and EnumMap?

### What?
HashMap provides expected O(1) key lookup without ordering. TreeMap gives sorted keys and navigable range queries O(log n). EnumMap specializes keys from one enum type with compact array-backed storage.

### Why?
Data structure choice should follow required ordering, key domain, concurrency and latency constraints.

### How it works internally
HashMap hashes arbitrary objects; TreeMap compares keys using Comparator/natural ordering and supports firstKey/subMap; EnumMap indexes enum ordinal positions internally in typical implementations and iterates enum order.

### Runnable Java example
Save as `DemoQ59.java` and execute with a Java 17+ JDK:

```bash
javac DemoQ59.java
java DemoQ59
```

```java
import java.util.*;
public class DemoQ059 {
  enum State { NEW, SENT, FAILED }
  public static void main(String[] args){
    Map<String,Integer> byId=new HashMap<>();byId.put("A",1);
    NavigableMap<Integer,String> byTime=new TreeMap<>();
    byTime.put(100,"older");byTime.put(200,"newer");
    EnumMap<State,Integer> byState=new EnumMap<>(State.class);
    byState.put(State.NEW,3);
    System.out.println(byTime.firstEntry()); // 100=older
    System.out.println(byState.get(State.NEW)); // 3
    System.out.println(byId.get("A")); // 1
  }
}
```

### Complexity & performance trade-offs
HashMap expected O(1) and extra hash-entry overhead; TreeMap O(log n) with tree nodes; EnumMap generally very efficient O(1) enum lookup and compact storage.

### Production scenario
Use EnumMap for invoice state counters; TreeMap for bounded time-range queries; HashMap for fast correlation-ID lookup.

### Interview traps
TreeMap comparator must be consistent with intended equality; EnumMap rejects null keys and only accepts one enum key type.

### SDE II follow-up question
What would you choose if the map must be both sorted and concurrently updated?

### Interview-ready summary
HashMap provides expected O(1) key lookup without ordering. TreeMap gives sorted keys and navigable range queries O(log n). EnumMap specializes keys from one enum type with compact array-backed storage. Data structure choice should follow required ordering, key domain, concurrency and latency constraints.

## Applied SDE II exercises

1. **HashMap whiteboard:** draw 16 buckets, insert three deliberately colliding keys, describe equality checks, then double capacity and show where each entry could move.
2. **Broken key production bug:** implement a mutable `InvoiceKey`, insert it into HashMap/HashSet, mutate the tenant ID, observe failed retrieval, then replace with an immutable record.
3. **Performance lab:** create a microbenchmark using JMH (not a naive `System.nanoTime` loop) for ArrayList random reads, LinkedList iteration and HashMap with uniform versus collided hashes. Report variance and GC/allocation metrics.
4. **Iterator safety:** compare ArrayList's fail-fast check, CopyOnWriteArrayList's snapshot and ConcurrentHashMap's weakly consistent iteration. Predict which updates can appear; do not assert a deterministic outcome for weak consistency.
5. **Thread-safe local LRU:** add synchronization to every access (including access-order gets), bound capacity, and test eviction order; discuss contention and when to adopt Caffeine.
6. **Backpressure:** use ArrayBlockingQueue to connect a producer and consumer with bounded capacity, graceful shutdown, interruption-aware cancellation and metrics on queue depth.
7. **Map selection:** choose and defend HashMap, TreeMap, EnumMap and ConcurrentHashMap for invoice correlations, audit time ranges, workflow state counters and tenant-wide concurrency.

## Mock interview rubric

For each question score **0** (cannot explain), **1** (surface-level), **2** (correct contract), **3** (accurate internals and complexity), or **4** (production trade-offs, edge cases and clear code). Aim for 3+ on P0 topics, and explain when a fact is JDK-specific. Track study completion in [QUESTIONS.md](../QUESTIONS.md); don't mark it complete solely because this answer exists.

## References
- [Java SE 25 Map API](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/Map.html)
- [HashMap API](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/HashMap.html)
- [LinkedHashMap API](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/LinkedHashMap.html)
- [ConcurrentHashMap API](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/ConcurrentHashMap.html)
- [CopyOnWriteArrayList API](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/CopyOnWriteArrayList.html)
- [BlockingQueue API](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/BlockingQueue.html)
- [OpenJDK 8 HashMap implementation](https://github.com/openjdk/jdk8u/blob/master/jdk/src/share/classes/java/util/HashMap.java)
- [OpenJDK 8 ConcurrentHashMap implementation](https://github.com/openjdk/jdk8u/blob/master/jdk/src/share/classes/java/util/concurrent/ConcurrentHashMap.java)
