# Chapter 05 — Java Multithreading, Concurrency and the Memory Model (SDE II)

**Q080–Q114 · 35 detailed interview answers · runnable standalone examples · Java 8–25 concepts, with JDK 21+ required for virtual-thread demos.**

> **Versioning:** Most snippets target JDK 17; Q112–Q114 use JDK 21 virtual-thread APIs. Examples are intended as independent runnable files, not one combined Java file. They have not yet been compiled in CI. Output order in concurrent examples may differ from run to run. Explanations distinguish language-level JMM guarantees from common JVM implementation strategies.

[Handbook README](../README.md) · [Full question checklist](../QUESTIONS.md) · [Chapter 04](04-java-functional-programming-streams.md)

## How to study this chapter
1. Sketch each happens-before edge and identify which state is shared.
2. State the invariant that must remain atomic, then explain how visibility and ordering are enforced.
3. Trace threads, locks, queue depth, interruption and failure paths before running code.
4. For async work, distinguish task submission, execution thread, completion, timeouts and cancellation.
5. For production, quantify CPU cores, executor pool size, queue size, downstream capacity and p99 latency.

## Question index
- Q080. What is a happens-before relationship and how does it establish visibility?
- Q081. Distinguish atomicity, visibility and ordering.
- Q082. Why is volatile increment not atomic?
- Q083. How does synchronized establish mutual exclusion and visibility?
- Q084. What differs between locking an instance and locking its Class?
- Q085. What is reentrancy and why does it matter?
- Q086. Compare synchronized, ReentrantLock and StampedLock.
- Q087. What are the risks of optimistic reads with StampedLock?
- Q088. How do wait, notify and notifyAll interact with monitor ownership?
- Q089. Why should wait be used inside a condition loop?
- Q090. Compare sleep, wait, join and park.
- Q091. How do you handle InterruptedException correctly?
- Q092. What are deadlock, livelock and starvation?
- Q093. How do you prevent lock-order inversion?
- Q094. How do CAS and AtomicInteger work? What is the ABA problem?
- Q095. When is LongAdder preferable to AtomicLong?
- Q096. What makes double-checked locking safe with volatile?
- Q097. How do final fields contribute to safe publication?
- Q098. What is false sharing?
- Q099. How do ThreadLocal values leak in pooled threads?
- Q100. How do CountDownLatch, CyclicBarrier, Phaser and Semaphore differ?
- Q101. How do BlockingQueue implementations differ in capacity and ordering?
- Q102. How does ThreadPoolExecutor decide whether to queue or create a worker?
- Q103. What happens with an unbounded queue and maximumPoolSize?
- Q104. Compare AbortPolicy and CallerRunsPolicy.
- Q105. How do you size pools for CPU work versus blocking I/O?
- Q106. How do Future.get and CompletableFuture.join differ?
- Q107. Compare thenApply, thenCompose and thenCombine.
- Q108. Compare handle, exceptionally and whenComplete.
- Q109. How do you add deadlines and cancel work safely?
- Q110. Which executor runs async CompletableFuture stages by default?
- Q111. How do ForkJoinPool work stealing and managed blocking work?
- Q112. How do virtual threads differ from platform threads?
- Q113. Why should virtual threads not be pooled for reuse?
- Q114. How would you limit concurrent database requests with virtual threads?

## Q080. What is a happens-before relationship and how does it establish visibility?

### What?
Happens-before is the Java Memory Model (JMM) ordering relation: if A happens-before B, B must observe effects of A as constrained by the memory model. Program order, monitor unlock→subsequent lock, volatile write→subsequent read, thread start and successful join establish edges; transitivity connects them.

### Why?
Without a visibility edge, a worker may legally observe stale state despite another thread finishing an assignment. Synchronization establishes visibility, not just exclusion.

### How it works internally (JMM/JVM)
JVM and CPU may reorder instructions where the observable behavior remains JMM-compliant. A volatile publication writes ordinary fields before a volatile flag; reading that flag creates an edge for the preceding ordinary writes. This is not a promise of immediate wall-clock execution or fairness.

### Runnable Java example
**Works on JDK 17+ (also most examples on Java 8).** Save this snippet as `DemoQ80.java`, then:

```bash
javac DemoQ80.java
java DemoQ80
```

```java
public class DemoQ080 {
  static class Shared { int payload; volatile boolean ready; }
  public static void main(String[] args) throws Exception {
    Shared s = new Shared();
    Thread writer = new Thread(() -> { s.payload = 42; s.ready = true; });
    writer.start();
    writer.join();
    if (s.ready) System.out.println(s.payload); // 42
  }
}
```

### Performance and engineering trade-offs
Synchronization adds barriers/coordination; use the cheapest correct protocol, not arbitrary sleeps.

### Production scenario
A service worker must see its initialized configuration before processing queued invoices.

### Interview traps
volatile makes a reference visible, but does not make mutations of its referenced Map atomic.

### SDE II follow-up question
Does submitting a task to ExecutorService and calling Future.get create visibility edges?

### Interview-ready answer
Happens-before is the Java Memory Model (JMM) ordering relation: if A happens-before B, B must observe effects of A as constrained by the memory model. Program order, monitor unlock→subsequent lock, volatile write→subsequent read, thread start and successful join establish edges; transitivity connects them. Without a visibility edge, a worker may legally observe stale state despite another thread finishing an assignment. Synchronization establishes visibility, not just exclusion.


---

## Q081. Distinguish atomicity, visibility and ordering.

### What?
Atomicity means a multi-step operation appears indivisible; visibility means another thread sees writes; ordering means observations respect required sequencing. These properties are separate.

### Why?
A visible integer can still lose increments, and an atomic increment alone does not make an unrelated multi-field invariant transactional.

### How it works internally (JMM/JVM)
volatile provides visibility and ordering for accesses to that field, but count++ reads, adds, and writes separately. synchronized can combine exclusive access and memory effects; AtomicInteger offers a linearizable single-variable update.

### Runnable Java example
**Works on JDK 17+ (also most examples on Java 8).** Save this snippet as `DemoQ81.java`, then:

```bash
javac DemoQ81.java
java DemoQ81
```

```java
import java.util.concurrent.atomic.AtomicInteger;
public class DemoQ081 {
  static volatile int visible; // not a safe counter
  static final AtomicInteger count = new AtomicInteger();
  public static void main(String[] args) throws Exception {
    Thread a = new Thread(() -> { for(int i=0;i<1000;i++) count.incrementAndGet(); });
    Thread b = new Thread(() -> { for(int i=0;i<1000;i++) count.incrementAndGet(); });
    a.start(); b.start(); a.join(); b.join();
    System.out.println(count.get()); // 2000
  }
}
```

### Performance and engineering trade-offs
An AtomicInteger may contend heavily; coordinated changes to several fields require a broader protocol.

### Production scenario
Invoice balances and counts must be updated together, not just made volatile.

### Interview traps
Thread-safe individual collections do not make multi-collection operations atomic.

### SDE II follow-up question
How would you update both account balance and ledger entries consistently?

### Interview-ready answer
Atomicity means a multi-step operation appears indivisible; visibility means another thread sees writes; ordering means observations respect required sequencing. These properties are separate. A visible integer can still lose increments, and an atomic increment alone does not make an unrelated multi-field invariant transactional.


---

## Q082. Why is volatile increment not atomic?

### What?
A volatile increment is not atomic: count++ consists of read, arithmetic and write. Two threads may read the same old value and overwrite each other's work.

### Why?
The volatile memory semantics ensure visibility of each access, not an indivisible read-modify-write operation.

### How it works internally (JMM/JVM)
Use synchronized for a critical section or AtomicInteger.incrementAndGet (normally implemented using CAS or equivalent CPU/JVM intrinsics). LongAdder can reduce write contention when exact instantaneous reads are less critical.

### Runnable Java example
**Works on JDK 17+ (also most examples on Java 8).** Save this snippet as `DemoQ82.java`, then:

```bash
javac DemoQ82.java
java DemoQ82
```

```java
import java.util.concurrent.atomic.*;
public class DemoQ082 {
  static volatile int unsafe;
  static final AtomicInteger safe = new AtomicInteger();
  public static void main(String[] args) throws Exception {
    Runnable r = () -> { for(int i=0;i<10000;i++){unsafe++;safe.incrementAndGet();} };
    Thread a=new Thread(r),b=new Thread(r);
    a.start();b.start();a.join();b.join();
    System.out.println("safe="+safe.get()); // 20000
    System.out.println("unsafe="+unsafe); // may be less than 20000
  }
}
```

### Performance and engineering trade-offs
AtomicInteger provides a linearizable counter; synchronized can protect a broader invariant but imposes lock contention.

### Production scenario
Kafka consumer metrics can lose increments with volatile; use AtomicLong/LongAdder.

### Interview traps
Do not prove a race is absent by observing the correct total a few times.

### SDE II follow-up question
How does CAS retry when two threads compete for the same old value?

### Interview-ready answer
A volatile increment is not atomic: count++ consists of read, arithmetic and write. Two threads may read the same old value and overwrite each other's work. The volatile memory semantics ensure visibility of each access, not an indivisible read-modify-write operation.


---

## Q083. How does synchronized establish mutual exclusion and visibility?

### What?
A synchronized block acquires an object's monitor, allowing at most one thread to own it at a time. A monitor unlock happens-before every subsequent lock of that same monitor.

### Why?
Mutual exclusion protects compound invariants; acquisition/release also establishes the necessary memory visibility.

### How it works internally (JMM/JVM)
The JVM implements monitor enter/exit and may optimize locking; exact lock states are version-specific. Exceptions release a monitor automatically as a synchronized block unwinds. Only code locking the same monitor participates in that exclusion.

### Runnable Java example
**Works on JDK 17+ (also most examples on Java 8).** Save this snippet as `DemoQ83.java`, then:

```bash
javac DemoQ83.java
java DemoQ83
```

```java
public class DemoQ083 {
  private int inventory = 2;
  synchronized boolean reserve() {
    if (inventory == 0) return false;
    inventory--;
    return true;
  }
  public static void main(String[] args) throws Exception {
    DemoQ083 service=new DemoQ083();
    Thread a=new Thread(() -> System.out.println(service.reserve()));
    Thread b=new Thread(() -> System.out.println(service.reserve()));
    a.start();b.start();a.join();b.join();
    System.out.println(service.inventory); // 0
  }
}
```

### Performance and engineering trade-offs
Coarse-grained locks reduce concurrency; prefer short sections and never perform slow network requests while holding a lock.

### Production scenario
Protect a local inventory counter plus reservation status update as one critical section.

### Interview traps
synchronized(this) and synchronized(other) do not coordinate unless they identify the same monitor.

### SDE II follow-up question
What happens when synchronized method calls another synchronized method on the same instance?

### Interview-ready answer
A synchronized block acquires an object's monitor, allowing at most one thread to own it at a time. A monitor unlock happens-before every subsequent lock of that same monitor. Mutual exclusion protects compound invariants; acquisition/release also establishes the necessary memory visibility.


---

## Q084. What differs between locking an instance and locking its Class?

### What?
An instance synchronized method locks the receiver (this). A static synchronized method locks the Class object for the declaring class. These are different monitors.

### Why?
Confusing lock identities creates false confidence that a static counter and instance state are mutually protected.

### How it works internally (JMM/JVM)
There can be multiple instance monitors but only one Class object per class loader and class identity. Explicit synchronized(lock) uses exactly that lock object. Locking on public Class objects or interned Strings may interact with unrelated code.

### Runnable Java example
**Works on JDK 17+ (also most examples on Java 8).** Save this snippet as `DemoQ84.java`, then:

```bash
javac DemoQ84.java
java DemoQ84
```

```java
public class DemoQ084 {
  static synchronized void classLock() { System.out.println("class"); }
  synchronized void instanceLock() { System.out.println("instance"); }
  public static void main(String[] args) {
    DemoQ084 a=new DemoQ084(), b=new DemoQ084();
    a.instanceLock(); b.instanceLock();
    DemoQ084.classLock();
    System.out.println(DemoQ084.class != a); // true
  }
}
```

### Performance and engineering trade-offs
Using one class monitor serializes all callers; instance locks enable independent services to progress.

### Production scenario
A singleton service's instance lock may be enough locally, but it does not coordinate separate JVM replicas.

### Interview traps
Class-level synchronization is neither a database lock nor a distributed mutex.

### SDE II follow-up question
Do static synchronized methods on two different classes exclude each other?

### Interview-ready answer
An instance synchronized method locks the receiver (this). A static synchronized method locks the Class object for the declaring class. These are different monitors. Confusing lock identities creates false confidence that a static counter and instance state are mutually protected.


---

## Q085. What is reentrancy and why does it matter?

### What?
A reentrant lock permits the thread already holding a lock to acquire it again, tracking nested acquisition depth.

### Why?
Object methods frequently call other synchronized methods on the same object; non-reentrant locking would self-deadlock.

### How it works internally (JMM/JVM)
Java intrinsic monitors and ReentrantLock are reentrant. For ReentrantLock, each successful lock() must be matched by unlock() (usually finally); tryLock can fail without acquiring.

### Runnable Java example
**Works on JDK 17+ (also most examples on Java 8).** Save this snippet as `DemoQ85.java`, then:

```bash
javac DemoQ85.java
java DemoQ85
```

```java
import java.util.concurrent.locks.*;
public class DemoQ085 {
  static final ReentrantLock lock=new ReentrantLock();
  static void inner(){lock.lock();try{System.out.println(lock.getHoldCount());}finally{lock.unlock();}}
  public static void main(String[] args){
    lock.lock();try{inner();}finally{lock.unlock();}
  }
}
```

### Performance and engineering trade-offs
Reentrancy avoids self-deadlock, but deep nested locking can still worsen contention and obscure design.

### Production scenario
A reservation method synchronizes and calls another synchronized validation routine safely.

### Interview traps
Reentrancy does not mean two different threads may enter simultaneously.

### SDE II follow-up question
Can a reentrant lock prevent deadlocks involving several locks?

### Interview-ready answer
A reentrant lock permits the thread already holding a lock to acquire it again, tracking nested acquisition depth. Object methods frequently call other synchronized methods on the same object; non-reentrant locking would self-deadlock.


---

## Q086. Compare synchronized, ReentrantLock and StampedLock.

### What?
synchronized offers a simple lexical monitor with automatic release. ReentrantLock supports interruptible/timed acquisition, fairness options and Conditions. StampedLock supports exclusive write, read, and optimistic read stamps, but is not reentrant.

### Why?
Choose a lock for required semantics, not because it sounds more advanced.

### How it works internally (JMM/JVM)
synchronized uses monitor enter/exit; ReentrantLock normally builds on AbstractQueuedSynchronizer; StampedLock tracks state and stamps, where optimistic reads must be validated. StampedLock stamps are not ownership tokens and should be handled carefully.

### Runnable Java example
**Works on JDK 17+ (also most examples on Java 8).** Save this snippet as `DemoQ86.java`, then:

```bash
javac DemoQ86.java
java DemoQ86
```

```java
import java.util.concurrent.locks.*;
public class DemoQ086 {
  static final ReentrantLock lock=new ReentrantLock();
  public static void main(String[] args) {
    if(lock.tryLock()){
      try{System.out.println("critical section");}
      finally{lock.unlock();}
    }
  }
}
```

### Performance and engineering trade-offs
TryLock/timeouts improve responsiveness under contention; optimistic reads can reduce read overhead but are easy to misuse. Fair locks may reduce throughput.

### Production scenario
A shared mutable cache index may benefit from a ReentrantReadWriteLock or StampedLock only after measurement.

### Interview traps
StampedLock cannot safely be used like a reentrant monitor; attempting to reacquire may deadlock.

### SDE II follow-up question
Which locking API supports interruptible lock acquisition?

### Interview-ready answer
synchronized offers a simple lexical monitor with automatic release. ReentrantLock supports interruptible/timed acquisition, fairness options and Conditions. StampedLock supports exclusive write, read, and optimistic read stamps, but is not reentrant. Choose a lock for required semantics, not because it sounds more advanced.


---

## Q087. What are the risks of optimistic reads with StampedLock?

### What?
A StampedLock optimistic read is not a lock; writers can modify fields during the read. Reading inconsistent combinations before validate can break invariants or cause exceptions.

### Why?
Optimistic read should only snapshot fields that are safe to inspect while a writer mutates them, then verify the stamp.

### How it works internally (JMM/JVM)
Call tryOptimisticRead, copy primitive/reference fields, validate(stamp), and if validation fails acquire readLock and reread. Never traverse a mutable object graph that may be structurally modified before validation. StampedLock is non-reentrant and writer starvation is possible under some patterns.

### Runnable Java example
**Works on JDK 17+ (also most examples on Java 8).** Save this snippet as `DemoQ87.java`, then:

```bash
javac DemoQ87.java
java DemoQ87
```

```java
import java.util.concurrent.locks.*;
public class DemoQ087 {
  static final StampedLock sl=new StampedLock();
  static int x=2,y=3;
  static int sum(){
    long stamp=sl.tryOptimisticRead(); int a=x,b=y;
    if(!sl.validate(stamp)){
      stamp=sl.readLock();
      try{a=x;b=y;}finally{sl.unlockRead(stamp);}
    }
    return a+b;
  }
  public static void main(String[] args){System.out.println(sum());}
}
```

### Performance and engineering trade-offs
For very short read-side scalar snapshots, optimism can save locking. Under write contention repeated validation failures remove the benefit.

### Production scenario
Read two related pricing coordinates without exposing half-updated state to downstream calculations.

### Interview traps
validate after unsafe dereference doesn't undo an exception or invalid pointer traversal.

### SDE II follow-up question
When should you prefer immutable snapshots over StampedLock?

### Interview-ready answer
A StampedLock optimistic read is not a lock; writers can modify fields during the read. Reading inconsistent combinations before validate can break invariants or cause exceptions. Optimistic read should only snapshot fields that are safe to inspect while a writer mutates them, then verify the stamp.


---

## Q088. How do wait, notify and notifyAll interact with monitor ownership?

### What?
Object.wait releases that object's monitor and suspends the caller until notification, interruption, timeout or a spurious wakeup. notify wakes one arbitrary waiter and notifyAll wakes all waiters on that monitor.

### Why?
Wait/notify provides a low-level condition protocol, but misuse causes lost signals and threads stuck forever.

### How it works internally (JMM/JVM)
A thread must own the target monitor when calling wait/notify/notifyAll or gets IllegalMonitorStateException. After notification a waiter must re-acquire the monitor before returning from wait; notification does not transfer ownership directly.

### Runnable Java example
**Works on JDK 17+ (also most examples on Java 8).** Save this snippet as `DemoQ88.java`, then:

```bash
javac DemoQ88.java
java DemoQ88
```

```java
public class DemoQ088 {
  static final Object lock=new Object(); static boolean ready;
  public static void main(String[] args) throws Exception {
    Thread t=new Thread(() -> {
      synchronized(lock){while(!ready){try{lock.wait();}catch(InterruptedException e){Thread.currentThread().interrupt();return;}}
        System.out.println("ready");}
    });
    t.start();
    synchronized(lock){ready=true;lock.notifyAll();}
    t.join();
  }
}
```

### Performance and engineering trade-offs
Condition and BlockingQueue simplify protocols; notifyAll may cause extra wakeups but is often safer with multiple predicates.

### Production scenario
An older ActiveMQ integration may coordinate readiness with a wait/notify state machine; replace ad hoc mechanisms when possible.

### Interview traps
notify isn't a handoff, and calling notify before wait is not a persistent signal unless state captures the condition.

### SDE II follow-up question
Why must every wait be paired with a state predicate?

### Interview-ready answer
Object.wait releases that object's monitor and suspends the caller until notification, interruption, timeout or a spurious wakeup. notify wakes one arbitrary waiter and notifyAll wakes all waiters on that monitor. Wait/notify provides a low-level condition protocol, but misuse causes lost signals and threads stuck forever.


---

## Q089. Why should wait be used inside a condition loop?

### What?
Always use wait inside a while loop testing the condition. Waiting can end spuriously or because another waiter consumed the resource.

### Why?
A wakeup is a hint to re-evaluate state, not proof that a resource is available.

### How it works internally (JMM/JVM)
The monitor enforces atomic condition check plus wait transition. After being notified the thread must reacquire the lock, so other threads may have changed the predicate before it runs.

### Runnable Java example
**Works on JDK 17+ (also most examples on Java 8).** Save this snippet as `DemoQ89.java`, then:

```bash
javac DemoQ89.java
java DemoQ89
```

```java
public class DemoQ089 {
  static final Object lock=new Object();static boolean ready;
  public static void main(String[] args) throws Exception {
    Thread w=new Thread(() -> {synchronized(lock){
      while(!ready)try{lock.wait();}catch(InterruptedException e){Thread.currentThread().interrupt();return;}
      System.out.println("processed");
    }});
    w.start();synchronized(lock){ready=true;lock.notifyAll();}w.join();
  }
}
```

### Performance and engineering trade-offs
A while loop is inexpensive relative to correctness; use BlockingQueue for producer-consumer work when suitable.

### Production scenario
Multiple workers waiting for an invoice event must re-check whether the queue is actually nonempty.

### Interview traps
if(!ready) wait() is unsafe even if exactly one notify is expected.

### SDE II follow-up question
How can lost notifications occur when checks and waits use different locks?

### Interview-ready answer
Always use wait inside a while loop testing the condition. Waiting can end spuriously or because another waiter consumed the resource. A wakeup is a hint to re-evaluate state, not proof that a resource is available.


---

## Q090. Compare sleep, wait, join and park.

### What?
Thread.sleep pauses the current thread for at least a requested time but does not release held monitors. Object.wait releases the specified monitor while waiting. Thread.join waits for a thread to terminate. LockSupport.park blocks using a one-bit permit mechanism.

### Why?
They solve different waiting problems: delays, condition synchronization, lifecycle coordination, and building custom synchronizers.

### How it works internally (JMM/JVM)
sleep/join are interruptible; wait requires monitor ownership and reacquisition; park can return for many reasons and does not automatically release locks. park/unpark typically underpin low-level synchronization frameworks.

### Runnable Java example
**Works on JDK 17+ (also most examples on Java 8).** Save this snippet as `DemoQ90.java`, then:

```bash
javac DemoQ90.java
java DemoQ90
```

```java
import java.util.concurrent.locks.LockSupport;
public class DemoQ090 {
  public static void main(String[] args) throws Exception {
    Thread worker=new Thread(() -> {LockSupport.park();System.out.println("unparked");});
    worker.start();LockSupport.unpark(worker);worker.join();
  }
}
```

### Performance and engineering trade-offs
Busy sleeping wastes response time; use condition-based signaling or scheduler/queue APIs.

### Production scenario
A worker shutdown uses join; bounded workflow waiting should use Future.get(timeout), not arbitrary Thread.sleep loops.

### Interview traps
sleep is not a synchronization memory barrier. park can also wake spuriously and must be used in a predicate loop.

### SDE II follow-up question
Does Thread.join establish happens-before for a completed worker?

### Interview-ready answer
Thread.sleep pauses the current thread for at least a requested time but does not release held monitors. Object.wait releases the specified monitor while waiting. Thread.join waits for a thread to terminate. LockSupport.park blocks using a one-bit permit mechanism. They solve different waiting problems: delays, condition synchronization, lifecycle coordination, and building custom synchronizers.


---

## Q091. How do you handle InterruptedException correctly?

### What?
Interruption is a cooperative cancellation request, not a forced thread kill. Blocking methods often throw InterruptedException and clear the interrupt status.

### Why?
Swallowing interruption prevents pool shutdown, deadline cancellation and reliable graceful termination.

### How it works internally (JMM/JVM)
If the method can propagate, declare throws InterruptedException. Otherwise restore status with Thread.currentThread().interrupt() and stop or return. Avoid loops that continue after repeated interrupts. Some I/O libraries use their own interruption semantics.

### Runnable Java example
**Works on JDK 17+ (also most examples on Java 8).** Save this snippet as `DemoQ91.java`, then:

```bash
javac DemoQ91.java
java DemoQ91
```

```java
import java.util.concurrent.*;
public class DemoQ091 {
  public static void main(String[] args) throws Exception {
    Thread w=new Thread(() -> {
      try{new ArrayBlockingQueue<Integer>(1).take();}
      catch(InterruptedException e){Thread.currentThread().interrupt();System.out.println("cancelled");}
    });
    w.start();w.interrupt();w.join();
  }
}
```

### Performance and engineering trade-offs
Proper cancellation avoids thread leaks and frees slots; careless interruption during multi-step state changes requires cleanup and compensation.

### Production scenario
A consumer receives shutdown while waiting on a queue; it should stop accepting work and finish/rollback safely.

### Interview traps
Never log-and-ignore InterruptedException. Catch-and-restore is not a license to continue blocking indefinitely.

### SDE II follow-up question
Why is restoration needed after InterruptedException is caught?

### Interview-ready answer
Interruption is a cooperative cancellation request, not a forced thread kill. Blocking methods often throw InterruptedException and clear the interrupt status. Swallowing interruption prevents pool shutdown, deadline cancellation and reliable graceful termination.


---

## Q092. What are deadlock, livelock and starvation?

### What?
Deadlock means tasks wait forever on each other's held resources; livelock means they keep acting but make no progress; starvation means one task is perpetually denied scheduling or resources.

### Why?
Thread contention incidents need diagnosis by type: adding retries can transform deadlock into livelock, and unfair locking can starve low-priority requests.

### How it works internally (JMM/JVM)
Deadlock commonly requires mutual exclusion, hold-and-wait, no preemption and a wait cycle. Avoid cycles via total lock order, timed acquisition or eliminating nested locks. Detect Java monitor deadlock with ThreadMXBean and thread dumps.

### Runnable Java example
**Works on JDK 17+ (also most examples on Java 8).** Save this snippet as `DemoQ92.java`, then:

```bash
javac DemoQ92.java
java DemoQ92
```

```java
import java.util.concurrent.locks.*;
public class DemoQ092 {
  public static void main(String[] args){
    ReentrantLock lock=new ReentrantLock();
    if(lock.tryLock())try{System.out.println("progress");}finally{lock.unlock();}
    // Timed lock attempts and ordering can prevent indefinite waits.
  }
}
```

### Performance and engineering trade-offs
Deadlock yields zero throughput; livelock consumes CPU; starvation yields severe tail latency and fairness issues.

### Production scenario
Two transaction paths lock invoice and audit rows in reverse order, creating database deadlock; fix lock order and transaction boundaries.

### Interview traps
An application deadlock, database row lock wait, or blocked network read are not interchangeable diagnoses.

### SDE II follow-up question
How would you distinguish deadlock from slow database calls in a thread dump?

### Interview-ready answer
Deadlock means tasks wait forever on each other's held resources; livelock means they keep acting but make no progress; starvation means one task is perpetually denied scheduling or resources. Thread contention incidents need diagnosis by type: adding retries can transform deadlock into livelock, and unfair locking can starve low-priority requests.


---

## Q093. How do you prevent lock-order inversion?

### What?
Lock-order inversion occurs when separate code paths acquire the same locks in opposite order, enabling a cycle.

### Why?
A globally agreed acquisition order breaks cyclic waiting and allows independent components to share locks predictably.

### How it works internally (JMM/JVM)
Give resources a total ordering (e.g., numeric account IDs) and always acquire in ascending order, release in reverse. Resolve equal IDs explicitly; avoid using unstable hashCode values as a total order.

### Runnable Java example
**Works on JDK 17+ (also most examples on Java 8).** Save this snippet as `DemoQ93.java`, then:

```bash
javac DemoQ93.java
java DemoQ93
```

```java
public class DemoQ093 {
  static final Object first=new Object(),second=new Object();
  static void transfer(){synchronized(first){synchronized(second){System.out.println("transfer");}}}
  public static void main(String[] args){transfer();}
}
```

### Performance and engineering trade-offs
Ordering may reduce concurrency for some workloads but protects availability; lock striping and optimistic database concurrency may scale better.

### Production scenario
Moving money between two accounts must lock source and destination consistently even when transfers reverse direction.

### Interview traps
Nested synchronized calls from unknown libraries can introduce hidden lock ordering risks.

### SDE II follow-up question
How would you handle equal ordering keys for distinct objects?

### Interview-ready answer
Lock-order inversion occurs when separate code paths acquire the same locks in opposite order, enabling a cycle. A globally agreed acquisition order breaks cyclic waiting and allows independent components to share locks predictably.


---

## Q094. How do CAS and AtomicInteger work? What is the ABA problem?

### What?
Compare-and-set (CAS) atomically compares an expected value with current state and swaps to a new value only if they match. AtomicInteger uses this or equivalent atomic machinery. ABA means state changes A→B→A, so a subsequent CAS sees A and misses the intervening change.

### Why?
CAS enables nonblocking single-value algorithms but is not a substitute for a multi-variable consistency protocol.

### How it works internally (JMM/JVM)
Modern Java exposes VarHandle/atomic operations, while OpenJDK implementations use platform atomic primitives. A CAS loop retries on contention. Stamp/version pairs (AtomicStampedReference) can detect certain ABA scenarios. A CAS failure can arise from interference; weakCompareAndSet may allow spurious failures.

### Runnable Java example
**Works on JDK 17+ (also most examples on Java 8).** Save this snippet as `DemoQ94.java`, then:

```bash
javac DemoQ94.java
java DemoQ94
```

```java
import java.util.concurrent.atomic.*;
public class DemoQ094 {
  public static void main(String[] args){
    AtomicInteger counter=new AtomicInteger(1);
    System.out.println(counter.compareAndSet(1,2)); // true
    System.out.println(counter.getAndIncrement()); // 2
    AtomicStampedReference<String> state=new AtomicStampedReference<>("A",0);
    state.compareAndSet("A","B",0,1);
    System.out.println(state.getStamp()); // 1
  }
}
```

### Performance and engineering trade-offs
Under low contention CAS often scales; heavy contention causes repeated retries. LongAdder can distribute writes.

### Production scenario
Implement a lock-free sequence generator or counter; use DB uniqueness/transactions for business-wide idempotency.

### Interview traps
The correct CAS semantics still require thinking about memory ordering and compound state. AtomicInteger doesn't make a set of related values atomic.

### SDE II follow-up question
Where does ABA matter in lock-free stack removal?

### Interview-ready answer
Compare-and-set (CAS) atomically compares an expected value with current state and swaps to a new value only if they match. AtomicInteger uses this or equivalent atomic machinery. ABA means state changes A→B→A, so a subsequent CAS sees A and misses the intervening change. CAS enables nonblocking single-value algorithms but is not a substitute for a multi-variable consistency protocol.


---

## Q095. When is LongAdder preferable to AtomicLong?

### What?
AtomicLong keeps a single linearizable long, while LongAdder spreads hot updates across multiple cells under contention and computes sum across them.

### Why?
Very high-volume counters benefit from reducing contention on one memory location, provided an approximate concurrent snapshot is acceptable.

### How it works internally (JMM/JVM)
LongAdder starts with base and expands into striped cells after contention; sum aggregates cells. It is not an atomic snapshot in the presence of concurrent writes. reset and sumThenReset require care when writers are active.

### Runnable Java example
**Works on JDK 17+ (also most examples on Java 8).** Save this snippet as `DemoQ95.java`, then:

```bash
javac DemoQ95.java
java DemoQ95
```

```java
import java.util.concurrent.atomic.*;
public class DemoQ095 {
  public static void main(String[] args){
    LongAdder metrics=new LongAdder();
    metrics.increment();metrics.add(4);
    System.out.println(metrics.sum()); // 5
    AtomicLong ids=new AtomicLong(100);
    System.out.println(ids.incrementAndGet()); // 101
  }
}
```

### Performance and engineering trade-offs
LongAdder usually wins with many contended increments, but uses more memory and sum is O(number of cells). AtomicLong is preferable for sequence IDs and exact read-modify-write decisions.

### Production scenario
Use LongAdder for requests-processed metrics, AtomicLong for monotonically assigned local IDs.

### Interview traps
Never use LongAdder.sum as a strictly atomic admission-control threshold under concurrent writes.

### SDE II follow-up question
Why is LongAdder unsuitable for generating unique sequential invoice numbers?

### Interview-ready answer
AtomicLong keeps a single linearizable long, while LongAdder spreads hot updates across multiple cells under contention and computes sum across them. Very high-volume counters benefit from reducing contention on one memory location, provided an approximate concurrent snapshot is acceptable.


---

## Q096. What makes double-checked locking safe with volatile?

### What?
Double-checked locking lazily creates a singleton while avoiding synchronization on every later access. The singleton field must be volatile in the usual Java implementation.

### Why?
Without proper publication, another thread could observe a reference before the constructor's effects are safely visible.

### How it works internally (JMM/JVM)
First read volatile; if null enter synchronized; read again to handle contenders; initialize; publish via volatile write. The second check prevents duplicate construction. Simpler alternatives are holder-class idiom or eager initialization.

### Runnable Java example
**Works on JDK 17+ (also most examples on Java 8).** Save this snippet as `DemoQ96.java`, then:

```bash
javac DemoQ96.java
java DemoQ96
```

```java
public class DemoQ096 {
  private static volatile DemoQ096 instance;
  private DemoQ096(){}
  static DemoQ096 get(){
    DemoQ096 local=instance;
    if(local==null){synchronized(DemoQ096.class){
      local=instance;
      if(local==null)instance=local=new DemoQ096();
    }}
    return local;
  }
  public static void main(String[] args){System.out.println(get()==get());}
}
```

### Performance and engineering trade-offs
One volatile read on the fast path; complexity is often unnecessary unless initialization is expensive and truly lazy.

### Production scenario
Lazy-initialize a local, immutable metadata parser configuration, but never confuse a JVM singleton with a cluster-wide singleton.

### Interview traps
Do not implement DCL on a non-volatile field. Constructor must not leak this to other threads.

### SDE II follow-up question
What properties make the initialization-on-demand holder idiom thread-safe?

### Interview-ready answer
Double-checked locking lazily creates a singleton while avoiding synchronization on every later access. The singleton field must be volatile in the usual Java implementation. Without proper publication, another thread could observe a reference before the constructor's effects are safely visible.


---

## Q097. How do final fields contribute to safe publication?

### What?
Final fields gain special initialization safety guarantees when set correctly in the constructor and the object reference does not escape during construction. After construction, other threads can observe the correctly initialized final field values even without an ordinary data race publication edge, subject to JMM rules.

### Why?
Immutability plus safe construction reduces accidental stale-state bugs in configuration and value objects.

### How it works internally (JMM/JVM)
The final-field freeze happens when constructor ends. It provides rules extending to objects reachable through final references in limited ways, but does not make mutable referenced collections thread-safe or guarantee other non-final fields are visible. Prefer explicit safe publication as well.

### Runnable Java example
**Works on JDK 17+ (also most examples on Java 8).** Save this snippet as `DemoQ97.java`, then:

```bash
javac DemoQ97.java
java DemoQ97
```

```java
import java.util.*;
public class DemoQ097 {
  static final class Config {
    final String name;final List<String> countries;
    Config(String n,List<String> c){name=n;countries=List.copyOf(c);}
  }
  public static void main(String[] args){
    Config c=new Config("invoice",List.of("IN"));
    System.out.println(c.countries);
  }
}
```

### Performance and engineering trade-offs
Immutable state often removes lock needs on readers; mutable nested objects still need copying/synchronization.

### Production scenario
A read-only invoice configuration with final fields can safely serve many threads once published correctly.

### Interview traps
final reference does not imply deep immutability. Avoid allowing this to escape from a constructor.

### SDE II follow-up question
Does a final List field make changes to that List automatically visible?

### Interview-ready answer
Final fields gain special initialization safety guarantees when set correctly in the constructor and the object reference does not escape during construction. After construction, other threads can observe the correctly initialized final field values even without an ordinary data race publication edge, subject to JMM rules. Immutability plus safe construction reduces accidental stale-state bugs in configuration and value objects.


---

## Q098. What is false sharing?

### What?
False sharing occurs when independent hot variables share a CPU cache line, so writes by separate cores invalidate each other's cache-line ownership even though the variables are logically unrelated.

### Why?
Throughput can collapse due to cache-coherence traffic rather than Java lock contention.

### How it works internally (JMM/JVM)
Cache-line coherence operates at cache-line granularity. JVM object layouts, padding and CPU cache-line sizes vary. @Contended exists as a JDK-internal/performance-oriented facility with access/configuration restrictions; prefer structural isolation and measurement.

### Runnable Java example
**Works on JDK 17+ (also most examples on Java 8).** Save this snippet as `DemoQ98.java`, then:

```bash
javac DemoQ98.java
java DemoQ98
```

```java
import java.util.concurrent.atomic.*;
public class DemoQ098 {
  static final class Counters {
    final LongAdder a=new LongAdder(), b=new LongAdder();
  }
  public static void main(String[] args){
    Counters c=new Counters();c.a.increment();c.b.increment();
    System.out.println(c.a.sum()+c.b.sum()); // 2
  }
}
```

### Performance and engineering trade-offs
Padding increases memory use; Java counters such as LongAdder intentionally reduce contention and related coherence effects. Profile with JFR/perf counters where available.

### Production scenario
A high-cardinality metrics service exhibits CPU saturation with minimal lock blocking because threads update adjacent counters.

### Interview traps
A benchmark showing slow counters is not proof of false sharing; check layout, memory traffic, JIT effects and NUMA.

### SDE II follow-up question
How would you design a reproducible JMH false-sharing benchmark?

### Interview-ready answer
False sharing occurs when independent hot variables share a CPU cache line, so writes by separate cores invalidate each other's cache-line ownership even though the variables are logically unrelated. Throughput can collapse due to cache-coherence traffic rather than Java lock contention.


---

## Q099. How do ThreadLocal values leak in pooled threads?

### What?
ThreadLocal associates a value with a specific Thread, not with a request. Pool threads outlive requests, so stale values may persist across unrelated tasks or retain large object graphs.

### Why?
Missing remove() can leak tenant context, authentication details or memory between tasks on a reused worker thread.

### How it works internally (JMM/JVM)
Each thread stores thread-local entries; weak references to ThreadLocal keys do not guarantee prompt removal of strongly held values. try/finally cleanup is essential. ThreadLocal does not automatically propagate to unrelated executor threads; virtual-thread/ScopedValue semantics differ.

### Runnable Java example
**Works on JDK 17+ (also most examples on Java 8).** Save this snippet as `DemoQ99.java`, then:

```bash
javac DemoQ99.java
java DemoQ99
```

```java
import java.util.concurrent.*;
public class DemoQ099 {
  static final ThreadLocal<String> tenant=new ThreadLocal<>();
  public static void main(String[] args) throws Exception{
    ExecutorService pool=Executors.newSingleThreadExecutor();
    try{
      System.out.println(pool.submit(() -> {
        tenant.set("A");try{return tenant.get();}finally{tenant.remove();}
      }).get()); // A
    }finally{pool.shutdown();}
  }
}
```

### Performance and engineering trade-offs
Per-thread storage can avoid shared coordination but consumes memory proportional to live threads and retained context.

### Production scenario
An MDC or tenant ID set for one invoice request must be cleared at the end of the processing task.

### Interview traps
InheritableThreadLocal isn't a general-purpose request context propagation mechanism in reused pools.

### SDE II follow-up question
What happens if a task sets ThreadLocal and throws before remove?

### Interview-ready answer
ThreadLocal associates a value with a specific Thread, not with a request. Pool threads outlive requests, so stale values may persist across unrelated tasks or retain large object graphs. Missing remove() can leak tenant context, authentication details or memory between tasks on a reused worker thread.


---

## Q100. How do CountDownLatch, CyclicBarrier, Phaser and Semaphore differ?

### What?
CountDownLatch is one-shot and waits for a count to reach zero; CyclicBarrier coordinates a fixed group over reusable phases; Phaser supports dynamic participant registration and phases; Semaphore controls a number of concurrent permits.

### Why?
Pick the coordination primitive matching one-time startup, reusable stages, dynamic workers or resource limits.

### How it works internally (JMM/JVM)
Latch.await establishes relevant memory effects after countDown, barrier.await coordinates parties and optional barrier action, Phaser advances after arrivals, Semaphore acquire/release establishes permit-based control. Semaphore is not an ownership lock; permits can be released by a different thread.

### Runnable Java example
**Works on JDK 17+ (also most examples on Java 8).** Save this snippet as `DemoQ100.java`, then:

```bash
javac DemoQ100.java
java DemoQ100
```

```java
import java.util.concurrent.*;
public class DemoQ100 {
  public static void main(String[] args) throws Exception {
    CountDownLatch done=new CountDownLatch(1);
    Thread worker=new Thread(() -> {System.out.println("ready");done.countDown();});
    worker.start();done.await();worker.join();
    Semaphore slots=new Semaphore(2);
    slots.acquire();try{System.out.println(slots.availablePermits());}finally{slots.release();}
  }
}
```

### Performance and engineering trade-offs
Barriers can stall if participants fail, requiring timeout/reset policies; semaphores bound scarce work but can reduce throughput.

### Production scenario
Start a batch only when three dependencies finish (latch); limit concurrent government API calls (semaphore).

### Interview traps
CyclicBarrier is not a replacement for one-shot latch; Semaphore permits must be released exactly once per successful acquisition.

### SDE II follow-up question
How would you implement dynamic batch workers using Phaser?

### Interview-ready answer
CountDownLatch is one-shot and waits for a count to reach zero; CyclicBarrier coordinates a fixed group over reusable phases; Phaser supports dynamic participant registration and phases; Semaphore controls a number of concurrent permits. Pick the coordination primitive matching one-time startup, reusable stages, dynamic workers or resource limits.


---

## Q101. How do BlockingQueue implementations differ in capacity and ordering?

### What?
BlockingQueue offers thread-safe operations that wait for capacity or data. ArrayBlockingQueue is bounded and FIFO; LinkedBlockingQueue can be bounded or effectively enormous if no capacity is supplied; PriorityBlockingQueue orders by priority and is unbounded; SynchronousQueue hands off directly without storage.

### Why?
Queue choice controls memory pressure, ordering, backpressure and fairness of producer-consumer pipelines.

### How it works internally (JMM/JVM)
put/take block, offer/poll can be nonblocking or timed. ArrayBlockingQueue uses a ring buffer; LinkedBlockingQueue uses nodes; PriorityBlockingQueue maintains a heap. Queue capacity is independent of thread pool worker count.

### Runnable Java example
**Works on JDK 17+ (also most examples on Java 8).** Save this snippet as `DemoQ101.java`, then:

```bash
javac DemoQ101.java
java DemoQ101
```

```java
import java.util.concurrent.*;
public class DemoQ101 {
  public static void main(String[] args) throws Exception {
    BlockingQueue<String> q=new ArrayBlockingQueue<>(1);
    System.out.println(q.offer("invoice")); // true
    System.out.println(q.offer("overflow")); // false
    System.out.println(q.take()); // invoice
  }
}
```

### Performance and engineering trade-offs
Bounded queues protect heap but propagate latency/backpressure. Unbounded queues may accumulate work indefinitely; priority ordering can starve low-priority tasks.

### Production scenario
Large invoice payloads need a bounded work queue and documented rejection/timeout behavior.

### Interview traps
A PriorityBlockingQueue doesn't become bounded merely because it implements BlockingQueue.

### SDE II follow-up question
How do you implement a shutdown signal without losing queued messages?

### Interview-ready answer
BlockingQueue offers thread-safe operations that wait for capacity or data. ArrayBlockingQueue is bounded and FIFO; LinkedBlockingQueue can be bounded or effectively enormous if no capacity is supplied; PriorityBlockingQueue orders by priority and is unbounded; SynchronousQueue hands off directly without storage. Queue choice controls memory pressure, ordering, backpressure and fairness of producer-consumer pipelines.


---

## Q102. How does ThreadPoolExecutor decide whether to queue or create a worker?

### What?
ThreadPoolExecutor scheduling generally proceeds: if running workers < corePoolSize, start worker; else offer task to queue; if queue refuses and running workers < maximumPoolSize, start noncore worker; else reject.

### Why?
This explains why raising maximumPoolSize may do nothing when queue is unbounded.

### How it works internally (JMM/JVM)
The worker count is tracked atomically in the executor's control state, and workers pull tasks from the work queue. coreThreadTimeOut changes core-worker retirement; keepAliveTime governs idle noncore workers. Exact timing is race-dependent.

### Runnable Java example
**Works on JDK 17+ (also most examples on Java 8).** Save this snippet as `DemoQ102.java`, then:

```bash
javac DemoQ102.java
java DemoQ102
```

```java
import java.util.concurrent.*;
public class DemoQ102 {
  public static void main(String[] args) throws Exception {
    ThreadPoolExecutor p=new ThreadPoolExecutor(1,2,1,TimeUnit.SECONDS,
        new ArrayBlockingQueue<>(1),new ThreadPoolExecutor.AbortPolicy());
    try{p.execute(() -> System.out.println("task"));}
    finally{p.shutdown();p.awaitTermination(2,TimeUnit.SECONDS);}
  }
}
```

### Performance and engineering trade-offs
A bounded queue with maxPoolSize prevents unbounded backlog but introduces rejection that callers must handle.

### Production scenario
For invoice processors, use measured queue capacity and rejection counters rather than blindly increasing threads.

### Interview traps
A task rejected by execute may not ever run; submit wraps tasks in FutureTask but uses the same execute admission rules.

### SDE II follow-up question
Why does a pool of core=2 max=10 with an unbounded queue usually run only two workers?

### Interview-ready answer
ThreadPoolExecutor scheduling generally proceeds: if running workers < corePoolSize, start worker; else offer task to queue; if queue refuses and running workers < maximumPoolSize, start noncore worker; else reject. This explains why raising maximumPoolSize may do nothing when queue is unbounded.


---

## Q103. What happens with an unbounded queue and maximumPoolSize?

### What?
With an unbounded queue such as default LinkedBlockingQueue and nonzero core workers, work is normally queued after corePoolSize rather than causing growth toward maximumPoolSize. Backlog can grow until memory is exhausted.

### Why?
Engineers often increase maxPoolSize during an incident yet see no extra workers and worsening queue delays.

### How it works internally (JMM/JVM)
When offer succeeds, ThreadPoolExecutor doesn't need a noncore worker. LinkedBlockingQueue default capacity is Integer.MAX_VALUE, which is functionally unbounded for operational purposes. Use bounded capacity and explicit rejection/backpressure.

### Runnable Java example
**Works on JDK 17+ (also most examples on Java 8).** Save this snippet as `DemoQ103.java`, then:

```bash
javac DemoQ103.java
java DemoQ103
```

```java
import java.util.concurrent.*;
public class DemoQ103 {
  public static void main(String[] args) {
    ThreadPoolExecutor p=new ThreadPoolExecutor(1,10,30,TimeUnit.SECONDS,
        new LinkedBlockingQueue<Runnable>());
    try{System.out.println(p.getMaximumPoolSize());}finally{p.shutdown();}
    // During normal backlog, new tasks queue once 1 core worker is occupied.
  }
}
```

### Performance and engineering trade-offs
Memory growth and request tail latency can be more dangerous than CPU saturation; bounded queues create an explicit overload signal.

### Production scenario
A document-processing service receives 100K jobs while two workers block on an external API; queued payloads exhaust heap.

### Interview traps
Do not describe maxPoolSize as ignored for all queues; behavior depends on queue admission.

### SDE II follow-up question
What configuration allows the pool to grow beyond the core size?

### Interview-ready answer
With an unbounded queue such as default LinkedBlockingQueue and nonzero core workers, work is normally queued after corePoolSize rather than causing growth toward maximumPoolSize. Backlog can grow until memory is exhausted. Engineers often increase maxPoolSize during an incident yet see no extra workers and worsening queue delays.


---

## Q104. Compare AbortPolicy and CallerRunsPolicy.

### What?
AbortPolicy rejects overflow by throwing RejectedExecutionException. CallerRunsPolicy executes the rejected task in the submitting thread when the executor is not shut down, creating synchronous pressure on producers.

### Why?
The chosen policy determines failure semantics and whether overload propagates back to callers.

### How it works internally (JMM/JVM)
When a bounded pool and queue are full, the rejection handler runs. CallerRuns can execute arbitrarily slow business tasks in an HTTP or message-consumer thread and changes latency/acknowledgment timing. If executor is shut down, CallerRuns discards the task by specification.

### Runnable Java example
**Works on JDK 17+ (also most examples on Java 8).** Save this snippet as `DemoQ104.java`, then:

```bash
javac DemoQ104.java
java DemoQ104
```

```java
import java.util.concurrent.*;
public class DemoQ104 {
  public static void main(String[] args) throws Exception {
    ThreadPoolExecutor p=new ThreadPoolExecutor(1,1,0,TimeUnit.SECONDS,
      new ArrayBlockingQueue<>(1),new ThreadPoolExecutor.CallerRunsPolicy());
    CountDownLatch gate=new CountDownLatch(1);
    try{
      p.execute(() -> {try{gate.await();}catch(InterruptedException e){Thread.currentThread().interrupt();}});
      p.execute(() -> {});
      p.execute(() -> System.out.println("caller: "+Thread.currentThread().getName()));
    }finally{gate.countDown();p.shutdown();p.awaitTermination(2,TimeUnit.SECONDS);}
  }
}
```

### Performance and engineering trade-offs
CallerRuns provides implicit throttling but can saturate the upstream request path; Abort exposes overload for explicit handling and retry.

### Production scenario
For Kafka consumers, CallerRuns may slow polling and trigger rebalance; for APIs, map Abort to a controlled 503/429 when appropriate.

### Interview traps
CallerRuns doesn't guarantee execution after shutdown; rejecting tasks may need durable recovery.

### SDE II follow-up question
How would you implement a safe custom rejection policy with metrics?

### Interview-ready answer
AbortPolicy rejects overflow by throwing RejectedExecutionException. CallerRunsPolicy executes the rejected task in the submitting thread when the executor is not shut down, creating synchronous pressure on producers. The chosen policy determines failure semantics and whether overload propagates back to callers.


---

## Q105. How do you size pools for CPU work versus blocking I/O?

### What?
CPU-bound tasks generally scale near available processor cores; blocking I/O tasks can benefit from more threads because much execution time is spent waiting. A first-order estimate for blocking threads is cores × (1 + wait/compute), but is not a universal sizing rule.

### Why?
Oversized pools waste memory and worsen context switches; undersized pools create queues, while database/server capacity may be a tighter bottleneck.

### How it works internally (JMM/JVM)
Measure CPU utilization, runnable/blocked states, task service time, queue wait, downstream latency and p95/p99. Use Little's Law L=λW to relate concurrency and latency. Account for container CPU quotas and concurrent downstream limits; tune under load.

### Runnable Java example
**Works on JDK 17+ (also most examples on Java 8).** Save this snippet as `DemoQ105.java`, then:

```bash
javac DemoQ105.java
java DemoQ105
```

```java
import java.util.concurrent.*;
public class DemoQ105 {
  public static void main(String[] args) throws Exception {
    int cpus=Runtime.getRuntime().availableProcessors();
    int workers=Math.max(1,cpus);
    ExecutorService pool=Executors.newFixedThreadPool(workers);
    try{System.out.println(pool.submit(() -> 42).get());}
    finally{pool.shutdown();}
  }
}
```

### Performance and engineering trade-offs
More threads rarely fix a saturated DB pool; use bounded queues, per-service limits, cancellation and pressure metrics.

### Production scenario
Government API integration waits on network I/O; the external rate limit and JDBC connection count determine safe concurrency.

### Interview traps
Do not use number of CPU cores × 2 as an unquestioned rule for every I/O executor.

### SDE II follow-up question
How would you tune a pool when CPU is 30% but DB connections are exhausted?

### Interview-ready answer
CPU-bound tasks generally scale near available processor cores; blocking I/O tasks can benefit from more threads because much execution time is spent waiting. A first-order estimate for blocking threads is cores × (1 + wait/compute), but is not a universal sizing rule. Oversized pools waste memory and worsen context switches; undersized pools create queues, while database/server capacity may be a tighter bottleneck.


---

## Q106. How do Future.get and CompletableFuture.join differ?

### What?
Future.get blocks until completion and reports task exceptions through checked ExecutionException plus InterruptedException; CompletableFuture.join throws unchecked CompletionException for exceptional completion and does not declare InterruptedException.

### Why?
Exception unwrapping and interrupt semantics affect service boundaries, retries and cancellation.

### How it works internally (JMM/JVM)
Future.get(timeout) also throws TimeoutException; join has no timeout overload, though orTimeout can complete a CompletableFuture exceptionally. join is not an 'async' operation: it still waits. CompletionException usually wraps the cause; CancellationException may propagate directly.

### Runnable Java example
**Works on JDK 17+ (also most examples on Java 8).** Save this snippet as `DemoQ106.java`, then:

```bash
javac DemoQ106.java
java DemoQ106
```

```java
import java.util.concurrent.*;
public class DemoQ106 {
  public static void main(String[] args) throws Exception {
    CompletableFuture<Integer> result=CompletableFuture.completedFuture(10);
    System.out.println(result.get()); // 10
    System.out.println(result.join()); // 10
    try{CompletableFuture.<Integer>failedFuture(new IllegalStateException("bad")).join();}
    catch(CompletionException e){System.out.println(e.getCause().getMessage());}
  }
}
```

### Performance and engineering trade-offs
Blocking inside a limited executor can create thread starvation. Prefer composing async stages where possible.

### Production scenario
When collecting async invoice validation results, use controlled waits and map causes into retryable/permanent errors.

### Interview traps
Calling get/join does not automatically cancel the underlying work when an HTTP request times out.

### SDE II follow-up question
How do get and join handle an interrupted waiting thread?

### Interview-ready answer
Future.get blocks until completion and reports task exceptions through checked ExecutionException plus InterruptedException; CompletableFuture.join throws unchecked CompletionException for exceptional completion and does not declare InterruptedException. Exception unwrapping and interrupt semantics affect service boundaries, retries and cancellation.


---

## Q107. Compare thenApply, thenCompose and thenCombine.

### What?
thenApply transforms T→U synchronously with a function; thenCompose flattens T→CompletionStage<U>; thenCombine waits for two independent stages and combines their results.

### Why?
Choosing compose prevents nested futures, while combine models independent calls that can run concurrently.

### How it works internally (JMM/JVM)
Non-async dependent actions may run on a thread completing the prior stage or registering the action. Async variants use a default or supplied Executor. Completion propagates exceptionally unless handled.

### Runnable Java example
**Works on JDK 17+ (also most examples on Java 8).** Save this snippet as `DemoQ107.java`, then:

```bash
javac DemoQ107.java
java DemoQ107
```

```java
import java.util.concurrent.*;
public class DemoQ107 {
  public static void main(String[] args) {
    CompletableFuture<Integer> start=CompletableFuture.completedFuture(3);
    System.out.println(start.thenApply(x->x*2).join()); // 6
    System.out.println(start.thenCompose(x->CompletableFuture.completedFuture(x*3)).join()); // 9
    System.out.println(start.thenCombine(CompletableFuture.completedFuture(4),Integer::sum).join()); // 7
  }
}
```

### Performance and engineering trade-offs
Composing avoids thread-blocking joins; combine can reduce critical path for independent I/O while increasing concurrent load.

### Production scenario
Validate a document then call an external registry with thenCompose; combine independent tax and customer data lookups via thenCombine.

### Interview traps
thenApply returning CompletableFuture produces CompletableFuture<CompletableFuture<T>>.

### SDE II follow-up question
When must you provide a dedicated Executor for async stages?

### Interview-ready answer
thenApply transforms T→U synchronously with a function; thenCompose flattens T→CompletionStage<U>; thenCombine waits for two independent stages and combines their results. Choosing compose prevents nested futures, while combine models independent calls that can run concurrently.


---

## Q108. Compare handle, exceptionally and whenComplete.

### What?
exceptionally recovers only from exceptional completion; handle observes success or failure and produces a replacement result in either case; whenComplete observes both outcomes but ordinarily preserves the prior result or failure.

### Why?
They implement different operational policies: recover with fallback, normalize an outcome, or instrument without modifying it.

### How it works internally (JMM/JVM)
CompletionStage stages receive either value or throwable depending on method. A new exception thrown by callback may replace or accompany earlier failures according to API semantics. Keep logging side effects isolated.

### Runnable Java example
**Works on JDK 17+ (also most examples on Java 8).** Save this snippet as `DemoQ108.java`, then:

```bash
javac DemoQ108.java
java DemoQ108
```

```java
import java.util.concurrent.*;
public class DemoQ108 {
  public static void main(String[] args) {
    CompletableFuture<String> f=CompletableFuture.failedFuture(new IllegalStateException("offline"));
    System.out.println(f.exceptionally(e->"fallback").join()); // fallback
    System.out.println(f.handle((v,e)->e==null?v:"failed").join()); // failed
    f.whenComplete((v,e)->System.out.println(e!=null)); // true
  }
}
```

### Performance and engineering trade-offs
Handlers add stages and possible exception paths; unexpected fallbacks may conceal real production failures.

### Production scenario
Use whenComplete for latency/error telemetry and exceptionally for an intentional cached fallback on a known transient failure.

### Interview traps
An exceptionally callback that returns a default invoice may incorrectly treat permanent validation failures as successful submissions.

### SDE II follow-up question
How would you unwrap CompletionException and preserve an original root cause?

### Interview-ready answer
exceptionally recovers only from exceptional completion; handle observes success or failure and produces a replacement result in either case; whenComplete observes both outcomes but ordinarily preserves the prior result or failure. They implement different operational policies: recover with fallback, normalize an outcome, or instrument without modifying it.


---

## Q109. How do you add deadlines and cancel work safely?

### What?
A deadline is an absolute time budget for a whole operation; a timeout is often a per-wait limit. Cancellation is cooperative: an API marking a Future cancelled does not necessarily stop remote or underlying computations.

### Why?
Without propagated deadlines, requests can time out at the edge but continue consuming DB connections and HTTP client resources.

### How it works internally (JMM/JVM)
Use a monotonic clock for elapsed-time budgets (System.nanoTime), pass remaining time to each blocking operation, use Future.get(timeout) for bounded waits, and cancel/interrupt where supported. CompletableFuture.orTimeout completes the future exceptionally but does not guarantee interruption of underlying work; library/client timeouts must also be configured.

### Runnable Java example
**Works on JDK 17+ (also most examples on Java 8).** Save this snippet as `DemoQ109.java`, then:

```bash
javac DemoQ109.java
java DemoQ109
```

```java
import java.util.concurrent.*;
public class DemoQ109 {
  public static void main(String[] args) {
    ExecutorService pool=Executors.newSingleThreadExecutor();
    try{
      Future<String> work=pool.submit(() -> "ok");
      System.out.println(work.get(1,TimeUnit.SECONDS)); // ok
    }catch(Exception e){System.out.println(e);}
    finally{pool.shutdownNow();}
  }
}
```

### Performance and engineering trade-offs
Short timeouts can increase retries and load; enforce end-to-end budgets with idempotency, jittered retries and observability.

### Production scenario
A 2-second invoice API deadline must constrain DB acquisition, government API request and retries, not give each 2 seconds independently.

### Interview traps
Calling CompletableFuture.cancel(true) does not imply interruption of its running computation by contract.

### SDE II follow-up question
How should an HTTP client and JDBC driver receive the remaining deadline?

### Interview-ready answer
A deadline is an absolute time budget for a whole operation; a timeout is often a per-wait limit. Cancellation is cooperative: an API marking a Future cancelled does not necessarily stop remote or underlying computations. Without propagated deadlines, requests can time out at the edge but continue consuming DB connections and HTTP client resources.


---

## Q110. Which executor runs async CompletableFuture stages by default?

### What?
Async CompletableFuture operations without an explicit Executor generally use ForkJoinPool.commonPool(), subject to a documented fallback when the common pool has insufficient parallelism. Non-async stages may execute on a completing or registration thread.

### Why?
Using the common pool for blocking API or database work can starve unrelated tasks in the JVM.

### How it works internally (JMM/JVM)
supplyAsync/thenApplyAsync schedule through the default asynchronous execution facility unless given an Executor. CompletableFuture's policy and executor selection are API details; non-async stages are not guaranteed a particular thread.

### Runnable Java example
**Works on JDK 17+ (also most examples on Java 8).** Save this snippet as `DemoQ110.java`, then:

```bash
javac DemoQ110.java
java DemoQ110
```

```java
import java.util.concurrent.*;
public class DemoQ110 {
  public static void main(String[] args) {
    ExecutorService pool=Executors.newFixedThreadPool(2);
    try{
      System.out.println(CompletableFuture.supplyAsync(
        ()->Thread.currentThread().getName(),pool).join());
    }finally{pool.shutdown();}
  }
}
```

### Performance and engineering trade-offs
Dedicated bounded executors protect isolation, queueing, metrics and downstream concurrency; common pool is often suitable for small CPU-bound tasks.

### Production scenario
Government API integration should use an explicitly configured Executor and client limits, not unbounded common-pool work.

### Interview traps
The suffix Async does not guarantee a new OS thread per action; it schedules on an Executor.

### SDE II follow-up question
Why could thenApply run on the thread that completes an earlier Future?

### Interview-ready answer
Async CompletableFuture operations without an explicit Executor generally use ForkJoinPool.commonPool(), subject to a documented fallback when the common pool has insufficient parallelism. Non-async stages may execute on a completing or registration thread. Using the common pool for blocking API or database work can starve unrelated tasks in the JVM.


---

## Q111. How do ForkJoinPool work stealing and managed blocking work?

### What?
ForkJoinPool uses worker-local deques and work stealing so idle workers can take work from others. It is designed for recursively split, CPU-oriented tasks; managedBlock signals potentially blocking work so the pool may compensate with workers.

### Why?
Unmanaged blocking wastes scarce workers and can stall unrelated fork/join computations.

### How it works internally (JMM/JVM)
ForkJoinTask.fork schedules subtasks; join waits for completion while the runtime helps execute available work. ForkJoinPool.managedBlock accepts a ManagedBlocker whose isReleasable/block methods describe blocking; exact compensation is limited by pool settings and implementation.

### Runnable Java example
**Works on JDK 17+ (also most examples on Java 8).** Save this snippet as `DemoQ111.java`, then:

```bash
javac DemoQ111.java
java DemoQ111
```

```java
import java.util.concurrent.*;
public class DemoQ111 extends RecursiveTask<Integer> {
  final int from,to;
  DemoQ111(int f,int t){from=f;to=t;}
  protected Integer compute(){
    if(to-from<=1000){int sum=0;for(int i=from;i<to;i++)sum+=i;return sum;}
    int mid=(from+to)/2;
    DemoQ111 left=new DemoQ111(from,mid);left.fork();
    int right=new DemoQ111(mid,to).compute();
    return left.join()+right;
  }
  public static void main(String[] args){
    System.out.println(ForkJoinPool.commonPool().invoke(new DemoQ111(0,100))); // 4950
  }
}
```

### Performance and engineering trade-offs
Fine-grained tasks incur overhead; coarse tasks reduce parallelism. ManagedBlock is a specialized API, not a reason to perform arbitrary blocking on the common pool.

### Production scenario
Parsing multiple large independent document chunks could benefit from work stealing; waiting on slow external government APIs needs separate I/O coordination.

### Interview traps
Work stealing is not automatic prevention of deadlocks caused by mutually waiting tasks.

### SDE II follow-up question
When would a fixed CPU pool outperform ForkJoinPool?

### Interview-ready answer
ForkJoinPool uses worker-local deques and work stealing so idle workers can take work from others. It is designed for recursively split, CPU-oriented tasks; managedBlock signals potentially blocking work so the pool may compensate with workers. Unmanaged blocking wastes scarce workers and can stall unrelated fork/join computations.


---

## Q112. How do virtual threads differ from platform threads?

### What?
Virtual threads (final in Java 21) are Java Thread instances scheduled by the JVM onto a smaller set of carrier platform threads. Platform threads generally correspond to OS-managed threads; virtual threads are cheap enough to create per task.

### Why?
They make thread-per-request blocking style practical for large numbers of waiting I/O tasks without allocating one OS thread per request.

### How it works internally (JMM/JVM)
A virtual thread typically unmounts from its carrier on supported blocking operations, letting another virtual thread run. CPU-bound work is still limited by cores, and not every native/blocking operation is equally friendly. Java 24 reduced monitor-related pinning under JEP 491; behavior differs by JDK.

### Runnable Java example
**Requires JDK 21+ for virtual threads.** Save this snippet as `DemoQ112.java`, then:

```bash
javac DemoQ112.java
java DemoQ112
```

```java
// Java 21+
import java.util.concurrent.*;
public class DemoQ112 {
  public static void main(String[] args) throws Exception {
    try(ExecutorService tasks=Executors.newVirtualThreadPerTaskExecutor()){
      Future<String> f=tasks.submit(() -> Thread.currentThread().isVirtual()?"virtual":"platform");
      System.out.println(f.get()); // virtual
    }
  }
}
```

### Performance and engineering trade-offs
Virtual threads improve scalability for high-concurrency blocking I/O, not single-task speed. Memory still grows with task state; DB pools and rate limits remain hard bounds.

### Production scenario
A government API submission service with thousands of slow HTTP waits can benefit, while a saturated database still cannot handle unlimited connections.

### Interview traps
Do not state all synchronized sections always pin virtual threads on every Java release. Java 21 and Java 24+ have important differences.

### SDE II follow-up question
How would you assess virtual-thread pinning using JFR on Java 21 vs Java 24?

### Interview-ready answer
Virtual threads (final in Java 21) are Java Thread instances scheduled by the JVM onto a smaller set of carrier platform threads. Platform threads generally correspond to OS-managed threads; virtual threads are cheap enough to create per task. They make thread-per-request blocking style practical for large numbers of waiting I/O tasks without allocating one OS thread per request.


---

## Q113. Why should virtual threads not be pooled for reuse?

### What?
Virtual threads are designed to be created for each task, not pooled and reused. Their low creation cost eliminates the need for a fixed inventory of reusable threads.

### Why?
Pooling virtual threads hides the true resource being limited, increases task queue complexity and forfeits simpler structured per-task lifecycle.

### How it works internally (JMM/JVM)
Executors.newVirtualThreadPerTaskExecutor creates a new virtual thread for every submitted task. Limit actual scarce resources with Semaphores, rate limits, backpressure queues or JDBC pool size, rather than limiting virtual-thread count itself.

### Runnable Java example
**Requires JDK 21+ for virtual threads.** Save this snippet as `DemoQ113.java`, then:

```bash
javac DemoQ113.java
java DemoQ113
```

```java
// Java 21+
import java.util.concurrent.*;
public class DemoQ113 {
  public static void main(String[] args) throws Exception {
    try(ExecutorService tasks=Executors.newVirtualThreadPerTaskExecutor()){
      Future<Integer> a=tasks.submit(()->1);
      Future<Integer> b=tasks.submit(()->2);
      System.out.println(a.get()+b.get()); // 3
    }
  }
}
```

### Performance and engineering trade-offs
Creating many waiting virtual threads is cheap relative to OS threads but not free: each needs metadata, stacks as needed, and request data.

### Production scenario
For invoice submissions, each request can run in a fresh virtual thread while a permit guards the 20-connection downstream DB pool.

### Interview traps
A Semaphore around whole virtual-thread creation effectively rebuilds a task pool unnecessarily; guard the scarce operation instead.

### SDE II follow-up question
What happens if you launch a million virtual threads that all retain 1 MB payloads?

### Interview-ready answer
Virtual threads are designed to be created for each task, not pooled and reused. Their low creation cost eliminates the need for a fixed inventory of reusable threads. Pooling virtual threads hides the true resource being limited, increases task queue complexity and forfeits simpler structured per-task lifecycle.


---

## Q114. How would you limit concurrent database requests with virtual threads?

### What?
Use a virtual thread per request but cap entry to the actual scarce resource (such as JDBC calls) with a Semaphore, connection pool or service-level limiter. Permits should surround only the DB operation and always release in finally.

### Why?
More virtual threads do not increase DB server throughput or available connections; uncontrolled concurrency moves queueing and memory pressure elsewhere.

### How it works internally (JMM/JVM)
Acquire a permit before the costly DB operation (possibly with timeout), honor cancellation and deadline, run the query, release in finally. A Semaphore only limits cooperating callers in one JVM; multi-replica system limits need a shared budget and database-side controls. Enforce transaction boundaries and pool sizing.

### Runnable Java example
**Requires JDK 21+ for virtual threads.** Save this snippet as `DemoQ114.java`, then:

```bash
javac DemoQ114.java
java DemoQ114
```

```java
// Java 21+
import java.util.*;
import java.util.concurrent.*;
public class DemoQ114 {
  static final Semaphore dbSlots=new Semaphore(2);
  static String query(int id) throws InterruptedException {
    dbSlots.acquire();
    try { Thread.sleep(10); return "invoice-"+id; } // stand-in for JDBC
    finally { dbSlots.release(); }
  }
  public static void main(String[] args) throws Exception {
    try(ExecutorService tasks=Executors.newVirtualThreadPerTaskExecutor()){
      List<Future<String>> results=new ArrayList<>();
      for(int i=0;i<5;i++){final int id=i;results.add(tasks.submit(()->query(id)));}
      for(Future<String> f:results)System.out.println(f.get());
    }
  }
}
```

### Performance and engineering trade-offs
The throughput limit is roughly concurrency/latency by Little's Law; tune limits from DB latency, lock waits, connection pool size and observed saturation.

### Production scenario
A Kafka-to-invoice service processes many tasks concurrently but permits only a bounded number of simultaneous JDBC operations to avoid row-lock storms.

### Interview traps
Never hold DB permits while doing HTTP calls, rendering or user input; do not confuse JVM semaphore with a distributed capacity limit.

### SDE II follow-up question
What monitoring would tell you to reduce permitted JDBC concurrency?

### Interview-ready answer
Use a virtual thread per request but cap entry to the actual scarce resource (such as JDBC calls) with a Semaphore, connection pool or service-level limiter. Permits should surround only the DB operation and always release in finally. More virtual threads do not increase DB server throughput or available connections; uncontrolled concurrency moves queueing and memory pressure elsewhere.


## SDE II practical labs
1. **JMM lab:** Demonstrate a safe volatile publication; compare with a broken unsynchronized flag while explicitly avoiding assumptions based on one observed run.
2. **Counter load test:** Measure volatile++ vs AtomicLong vs LongAdder with JMH and multiple threads; explain contention and correctness rather than timing alone.
3. **Deadlock triage:** Intentionally produce a two-lock cycle in a disposable test JVM, gather `jcmd Thread.print` or a thread dump, then fix by a total lock order.
4. **Producer-consumer service:** Implement graceful shutdown on bounded ArrayBlockingQueue, with metrics for queue wait, worker utilization, rejected work and interrupt handling.
5. **ThreadPoolExecutor overload:** Configure core=2/max=4/queue=2; predict task placement, rejection and CallerRuns effects. Repeat with unbounded queue and inspect actual worker count.
6. **CompletableFuture orchestration:** Compose two independent validations, enforce a shared timeout budget, map transient versus permanent exceptions and test that no underlying work is accidentally abandoned.
7. **Virtual-thread migration (JDK 21+):** Run N concurrent simulated I/O tasks, first with platform pool and then with virtual threads. Apply a Semaphore of 10 to emulate DB capacity; plot throughput and queue latency.
8. **Incident scenario:** Analyze database row-lock contention during a TIM-triggered ActiveOrders event burst. Separate JVM monitor contention, DB lock waits and executor backlog; propose experiments and safeguards.

## Mock interview evaluation
Use a 0–4 rubric: **0** unknown; **1** definition only; **2** correct mechanism; **3** correct mechanism plus runnable code and failure handling; **4** production constraints, profiling and trade-offs. Aim for 3+ on P0 topics. An answer is not marked learned in QUESTIONS.md just because it has been written here.

## Authoritative references
- [Java Language Specification §17 — Threads and Locks](https://docs.oracle.com/javase/specs/jls/se25/html/jls-17.html)
- [Java SE 25 Concurrency package](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/package-summary.html)
- [ThreadPoolExecutor](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/ThreadPoolExecutor.html)
- [CompletableFuture](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/CompletableFuture.html)
- [ConcurrentHashMap](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/ConcurrentHashMap.html)
- [StampedLock](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/locks/StampedLock.html)
- [JEP 444: Virtual Threads (Java 21)](https://openjdk.org/jeps/444)
- [JEP 491: Synchronize Virtual Threads without Pinning (Java 24)](https://openjdk.org/jeps/491)
