# Chapter 06 — JVM Internals, Garbage Collection & Java Performance (SDE II)

**Q115–Q134 · 20 deep Q&A explanations · independent Java 17+ examples · HotSpot diagnostics across Java 8–25**

> This chapter separates **Java specification guarantees** from **HotSpot implementation choices**. JVM collectors, flags and diagnostic command support depend on JDK version and vendor. Samples are instructional and **have not been executed under CI**; GC scheduling, weak-reference clearing and JIT decisions are deliberately nondeterministic. Some commands attach to a live process and can trigger safepoints, pauses, substantial disk use or sensitive data dumps. Use only in authorized environments.

[Handbook README](../README.md) · [263-question checklist](../QUESTIONS.md) · [Chapter 05](05-java-concurrency-memory-model.md)

## What you should be able to explain

- Follow Java source through bytecode verification, class loading, interpreter, JIT, deoptimization and machine code.
- Distinguish heap, metaspace, code cache, Java/native stacks, direct buffers and container RSS.
- Explain roots, graph tracing, reference strengths, generations and pause behavior without assuming one collector fits all.
- Diagnose **heap leak vs high allocation vs native memory growth vs JVM monitor contention vs database row locks**.
- Use JFR, jcmd, GC logs and thread/heap dumps responsibly while safeguarding sensitive business payloads.
- Prove performance gains with reproducible experiments and production-level latency, throughput and correctness metrics.

## Question index

- Q115. Explain JVM, JRE, JDK and bytecode execution.
- Q116. What are heap, thread stacks, metaspace and native memory?
- Q117. What are loading, linking and initialization?
- Q118. How does parent delegation work and when can it differ?
- Q119. What causes ClassNotFoundException versus NoClassDefFoundError?
- Q120. How do JIT compilation, inlining and escape analysis affect performance?
- Q121. What is a safepoint?
- Q122. What are GC roots and how is reachability determined?
- Q123. Compare strong, soft, weak and phantom references.
- Q124. How do generational collectors exploit object lifetime?
- Q125. Compare Serial, Parallel, G1 and ZGC trade-offs.
- Q126. What is a stop-the-world pause?
- Q127. How can a Java program leak memory despite GC?
- Q128. How do OutOfMemoryError and StackOverflowError differ?
- Q129. Why can container RSS exceed Java heap usage?
- Q130. How do you investigate sudden memory growth without existing dashboards?
- Q131. How do jcmd, JFR, heap dumps and thread dumps complement each other?
- Q132. How do you distinguish blocked, waiting and runnable threads in a dump?
- Q133. What would cause excessive allocation and GC pressure?
- Q134. How would you validate a latency optimization without misleading microbenchmarks?

## Q115. Explain JVM, JRE, JDK and bytecode execution.

### What?
The JVM is the execution engine for class-file bytecode; the JRE is the runtime environment (historical distribution term); the JDK supplies development tools such as javac, jcmd and jfr plus runtime components.

### Why?
Separating compilation from execution provides portability: a class file targeted to a supported Java version can run on compatible JVMs across platforms.

### How the JVM implements it
javac parses/type-checks sources and writes class files; the JVM loads/verifies/links classes and runs bytecode using an interpreter plus runtime compilation in HotSpot. The JDK 9+ modular runtime image means a separately installed JRE is not always packaged.

### Runnable Java example
Save as `DemoQ115.java`, then run `javac DemoQ115.java && java DemoQ115` with a JDK 17+ shell (or execute commands on separate lines). Each snippet is independent.

```java
public class DemoQ115 {
  public static void main(String[] args) {
    System.out.println(System.getProperty("java.version"));
    System.out.println(System.getProperty("java.vm.name"));
    System.out.println(DemoQ115.class.getName());
  }
}
```

### Practical JVM diagnostics
Commands below are illustrative; replace `<pid>` with a real Java PID and use the appropriate shell. Attach operations may require the same effective OS user and some commands need HotSpot/JDK support or startup flags. **Do not run disruptive commands on production without authorization.**

```bash
javac --release 17 DemoQ115.java
javap -c -v DemoQ115 | head -45
java DemoQ115
```

### Performance trade-offs
Interpreter startup may be quick, while adaptive JIT needs profiling/warm-up; compiled code can be invalidated by changing type assumptions.

### Production incident scenario
A Spring Boot service compiled with --release 17 cannot run on a Java 11 JVM: bytecode major-version mismatch.

### SDE II interview traps
Java source-version, --release API compatibility, JVM bytecode version and framework support are separate concerns.

### Follow-up question
How do class verification and JIT compilation interact, and what causes UnsupportedClassVersionError?

### Interview-ready summary
The JVM is the execution engine for class-file bytecode; the JRE is the runtime environment (historical distribution term); the JDK supplies development tools such as javac, jcmd and jfr plus runtime components. Separating compilation from execution provides portability: a class file targeted to a supported Java version can run on compatible JVMs across platforms.

---

## Q116. What are heap, thread stacks, metaspace and native memory?

### What?
The Java heap holds ordinary object allocations; each Java thread has a private JVM stack of frames for calls and local variables; HotSpot metaspace stores class metadata in native memory. JVM processes also use code cache, direct buffers, thread stacks and other native allocations.

### Why?
A 1-GB heap cap does not imply 1-GB process memory: a container can be OOM-killed despite unused Java heap.

### How the JVM implements it
The JVM specification abstracts runtime data areas; precise mappings are implementation-specific. Java heap GC reclaims unreachable objects, while class unloading can reclaim class-loader metadata when its loader becomes unreachable. DirectByteBuffer and JNI allocations add off-heap pressure.

### Runnable Java example
Save as `DemoQ116.java`, then run `javac DemoQ116.java && java DemoQ116` with a JDK 17+ shell (or execute commands on separate lines). Each snippet is independent.

```java
import java.lang.management.*;
public class DemoQ116 {
  public static void main(String[] args) {
    MemoryMXBean m=ManagementFactory.getMemoryMXBean();
    System.out.println("heap="+m.getHeapMemoryUsage().getUsed());
    System.out.println("nonHeap="+m.getNonHeapMemoryUsage().getUsed());
    System.out.println("threads="+ManagementFactory.getThreadMXBean().getThreadCount());
  }
}
```

### Practical JVM diagnostics
Commands below are illustrative; replace `<pid>` with a real Java PID and use the appropriate shell. Attach operations may require the same effective OS user and some commands need HotSpot/JDK support or startup flags. **Do not run disruptive commands on production without authorization.**

```bash
jcmd <pid> GC.heap_info
jcmd <pid> VM.native_memory summary # requires NMT enabled at startup
jcmd <pid> Thread.print
```

### Performance trade-offs
More threads increase native stack reservation/commit, and large direct buffers raise RSS independent of live heap.

### Production incident scenario
A document service uses 600 MB heap plus 400 MB direct buffers and hundreds of thread stacks, breaching a 1-GB cgroup limit.

### SDE II interview traps
Do not say every object always physically resides on heap: escape analysis may eliminate an allocation; don't conflate reserved virtual memory and RSS.

### Follow-up question
How would you distinguish heap growth from native-memory growth in a container?

### Interview-ready summary
The Java heap holds ordinary object allocations; each Java thread has a private JVM stack of frames for calls and local variables; HotSpot metaspace stores class metadata in native memory. JVM processes also use code cache, direct buffers, thread stacks and other native allocations. A 1-GB heap cap does not imply 1-GB process memory: a container can be OOM-killed despite unused Java heap.

---

## Q117. What are loading, linking and initialization?

### What?
Class lifecycle has loading (locate class bytes/create Class), linking (verify, prepare static storage, optionally resolve symbolic references) and initialization (execute class initialization logic).

### Why?
Static initialization failures and unexpected class-loading latency often occur during upgrades, plugin loading and first-traffic cold starts.

### How the JVM implements it
Verification checks bytecode constraints; preparation assigns default values to static fields; resolution of references may be lazy. On first active use, initialized superclasses are processed first and <clinit> runs static field initializers/blocks in textual order. Java's rules govern when initialization occurs.

### Runnable Java example
Save as `DemoQ117.java`, then run `javac DemoQ117.java && java DemoQ117` with a JDK 17+ shell (or execute commands on separate lines). Each snippet is independent.

```java
public class DemoQ117 {
  static class Item {
    static { System.out.println("initialized"); }
    static int number=42;
  }
  public static void main(String[] args) throws Exception {
    Class.forName(Item.class.getName(),false,Item.class.getClassLoader());
    System.out.println("loaded");
    System.out.println(Item.number); // initializes now
  }
}
```

### Practical JVM diagnostics
Commands below are illustrative; replace `<pid>` with a real Java PID and use the appropriate shell. Attach operations may require the same effective OS user and some commands need HotSpot/JDK support or startup flags. **Do not run disruptive commands on production without authorization.**

```bash
java -Xlog:class+load=info DemoQ117 # HotSpot JDK 9+
javap -c -p DemoQ117
```

### Performance trade-offs
Class loading consumes metadata and startup time; eager initialization shifts latency to startup at the cost of memory/time.

### Production incident scenario
A lazy-created Spring component triggers a missing runtime class only on the first matching request.

### SDE II interview traps
Getting a Class object or loading a class does not always initialize it; compile-time constant reads can avoid initialization.

### Follow-up question
How do Class.forName(name, false, loader) and Class.forName(name) differ?

### Interview-ready summary
Class lifecycle has loading (locate class bytes/create Class), linking (verify, prepare static storage, optionally resolve symbolic references) and initialization (execute class initialization logic). Static initialization failures and unexpected class-loading latency often occur during upgrades, plugin loading and first-traffic cold starts.

---

## Q118. How does parent delegation work and when can it differ?

### What?
Parent delegation means a typical class loader checks whether a class is already loaded, asks its parent to load it, and only then attempts to define it itself. The bootstrap loader ultimately resolves core JDK classes.

### Why?
Delegation limits accidental shadowing of core classes and enables shared identities, but app servers and plugin frameworks sometimes need isolation.

### How the JVM implements it
Each class identity is the binary name plus its defining loader. Child-first strategies can exist for application isolation; Java modules, service loading and context class loaders complicate the simple tree. Multiple loaders can load identical bytecode into incompatible Class identities.

### Runnable Java example
Save as `DemoQ118.java`, then run `javac DemoQ118.java && java DemoQ118` with a JDK 17+ shell (or execute commands on separate lines). Each snippet is independent.

```java
public class DemoQ118 {
  public static void main(String[] args) {
    System.out.println(String.class.getClassLoader()); // typically null (bootstrap)
    System.out.println(DemoQ118.class.getClassLoader());
    System.out.println(Thread.currentThread().getContextClassLoader());
  }
}
```

### Practical JVM diagnostics
Commands below are illustrative; replace `<pid>` with a real Java PID and use the appropriate shell. Attach operations may require the same effective OS user and some commands need HotSpot/JDK support or startup flags. **Do not run disruptive commands on production without authorization.**

```bash
jcmd <pid> VM.classloader_stats
java -Xlog:class+load=info DemoQ118
```

### Performance trade-offs
Duplicate libraries/classloaders inflate metaspace and can complicate casts; class loader churn may prevent unloading.

### Production incident scenario
A modular app loads two versions of an SDK in separate plugin classloaders, causing apparent ClassCastException between same-named classes.

### SDE II interview traps
Do not claim delegation is immutable law: custom ClassLoader.loadClass can change strategy, subject to protected platform classes and constraints.

### Follow-up question
Why can com.example.Event loaded by two class loaders fail a cast despite matching names?

### Interview-ready summary
Parent delegation means a typical class loader checks whether a class is already loaded, asks its parent to load it, and only then attempts to define it itself. The bootstrap loader ultimately resolves core JDK classes. Delegation limits accidental shadowing of core classes and enables shared identities, but app servers and plugin frameworks sometimes need isolation.

---

## Q119. What causes ClassNotFoundException versus NoClassDefFoundError?

### What?
ClassNotFoundException is a checked exception often thrown by explicit dynamic class lookup when requested class bytes cannot be found. NoClassDefFoundError is a LinkageError when the VM cannot define/load a class needed by already-compiled code, including failure after initialization.

### Why?
They indicate distinct deployment and lifecycle failure paths; catching both indiscriminately hides classpath/version issues.

### How the JVM implements it
Class.forName or ClassLoader.loadClass throws CNFE for a missing name. Bytecode referencing a missing dependency can trigger NCDFE. An earlier ExceptionInInitializerError may cause subsequent initialization attempts to fail with NCDFE ('Could not initialize class').

### Runnable Java example
Save as `DemoQ119.java`, then run `javac DemoQ119.java && java DemoQ119` with a JDK 17+ shell (or execute commands on separate lines). Each snippet is independent.

```java
public class DemoQ119 {
  public static void main(String[] args) {
    try { Class.forName("not.present.SomeType"); }
    catch(ClassNotFoundException e){ System.out.println(e.getClass().getSimpleName()); }
  }
}
```

### Practical JVM diagnostics
Commands below are illustrative; replace `<pid>` with a real Java PID and use the appropriate shell. Attach operations may require the same effective OS user and some commands need HotSpot/JDK support or startup flags. **Do not run disruptive commands on production without authorization.**

```bash
java -Xlog:class+load=info DemoQ119
jdeps -summary myapp.jar
```

### Performance trade-offs
Neither is usually recoverable with retries; fix packaging, versions or bad static initialization. Debug classload logs and first/root exception.

### Production incident scenario
A service runs locally but in production a transitive SDK jar is absent: the first API call fails with NCDFE rather than an application-level validation error.

### SDE II interview traps
NoClassDefFoundError does not always mean class file is physically missing; failed initialization is a classic trap.

### Follow-up question
What root cause would you seek when logs contain 'Could not initialize class'?

### Interview-ready summary
ClassNotFoundException is a checked exception often thrown by explicit dynamic class lookup when requested class bytes cannot be found. NoClassDefFoundError is a LinkageError when the VM cannot define/load a class needed by already-compiled code, including failure after initialization. They indicate distinct deployment and lifecycle failure paths; catching both indiscriminately hides classpath/version issues.

---

## Q120. How do JIT compilation, inlining and escape analysis affect performance?

### What?
JIT compilation turns hot bytecode into optimized machine code using runtime profiles. Inlining substitutes method bodies into callers; escape analysis identifies objects that do not escape a context and can enable allocation elimination or scalar replacement.

### Why?
Some Java operations that look expensive in source can be optimized; microbenchmarks must account for warm-up, compiler tiers and deoptimization.

### How the JVM implements it
HotSpot commonly starts in interpreter/C1 then optimizes hot paths with C2; speculative optimization is guarded by profile assumptions, and deoptimization falls back when assumptions change. Escape analysis works on compiler graphs and does not guarantee stack allocation of objects. Exact thresholds/tiers vary by implementation.

### Runnable Java example
Save as `DemoQ120.java`, then run `javac DemoQ120.java && java DemoQ120` with a JDK 17+ shell (or execute commands on separate lines). Each snippet is independent.

```java
public class DemoQ120 {
  static int compute(int x) { return x*x+1; }
  public static void main(String[] args) {
    long sum=0;for(int i=0;i<1_000_000;i++)sum+=compute(i);
    System.out.println(sum);
  }
}
```

### Practical JVM diagnostics
Commands below are illustrative; replace `<pid>` with a real Java PID and use the appropriate shell. Attach operations may require the same effective OS user and some commands need HotSpot/JDK support or startup flags. **Do not run disruptive commands on production without authorization.**

```bash
java -XX:+PrintCompilation DemoQ120 # HotSpot compiler activity
java -XX:+UnlockDiagnosticVMOptions -XX:+PrintInlining DemoQ120 # verbose HotSpot diagnostics
```

### Performance trade-offs
Inlining improves dispatch overhead but expands code; aggressive compilation consumes code cache/CPU and cold-start time.

### Production incident scenario
A large JSON pipeline allocates transient wrappers; allocation profiling plus JFR and JMH can determine whether boxing or array copies actually reach the heap.

### SDE II interview traps
Never equate escape analysis with moving all objects to the stack or assume inlining is guaranteed.

### Follow-up question
Why might a Java function become slower after a new class implementation is deployed?

### Interview-ready summary
JIT compilation turns hot bytecode into optimized machine code using runtime profiles. Inlining substitutes method bodies into callers; escape analysis identifies objects that do not escape a context and can enable allocation elimination or scalar replacement. Some Java operations that look expensive in source can be optimized; microbenchmarks must account for warm-up, compiler tiers and deoptimization.

---

## Q121. What is a safepoint?

### What?
A safepoint is a JVM-defined point where participating Java threads can be brought to a state safe for certain global runtime operations, such as some GC phases, code patching and diagnostics.

### Why?
A long time reaching safepoint can increase observed pause latency even when GC work itself is short.

### How the JVM implements it
HotSpot inserts/uses safepoint checks at suitable execution positions and uses handshakes for many thread-specific operations. Different collectors do much work concurrently, but some phases still coordinate at safepoints. The JVM may report 'time to safepoint' separately from the actual operation.

### Runnable Java example
Save as `DemoQ121.java`, then run `javac DemoQ121.java && java DemoQ121` with a JDK 17+ shell (or execute commands on separate lines). Each snippet is independent.

```java
public class DemoQ121 {
  public static void main(String[] args) {
    long start=System.nanoTime();
    for(int i=0;i<300_000;i++)Math.sqrt(i);
    System.out.println(System.nanoTime()-start);
  }
}
```

### Practical JVM diagnostics
Commands below are illustrative; replace `<pid>` with a real Java PID and use the appropriate shell. Attach operations may require the same effective OS user and some commands need HotSpot/JDK support or startup flags. **Do not run disruptive commands on production without authorization.**

```bash
java -Xlog:safepoint=info,gc*=info:file=safepoint-gc.log:time,uptime,level,tags DemoQ121
jcmd <pid> Thread.print
```

### Performance trade-offs
Safepoint coordination and diagnostic operations can affect p99 response time; measure rather than blaming all pauses on GC.

### Production incident scenario
An invoice API sees intermittent 200-ms spikes while CPU looks healthy; inspect safepoint and GC logs alongside request traces.

### SDE II interview traps
A safepoint is not synonymous with full GC and does not always stop every thread for all runtime operations.

### Follow-up question
How would you separate time-to-safepoint from GC pause duration?

### Interview-ready summary
A safepoint is a JVM-defined point where participating Java threads can be brought to a state safe for certain global runtime operations, such as some GC phases, code patching and diagnostics. A long time reaching safepoint can increase observed pause latency even when GC work itself is short.

---

## Q122. What are GC roots and how is reachability determined?

### What?
GC roots are references treated as starting points for tracing live objects, for example live thread stacks, static references, JNI global references and VM runtime roots. Objects reachable through strong reference paths from roots remain eligible to be kept.

### Why?
An object can be logically unused by business code yet retained by an unexpected root path (static cache, listener, thread-local).

### How the JVM implements it
Tracing collectors mark reachable objects starting from roots, possibly using barriers and concurrent algorithms. 'Reachable' must account for special reference-processing rules (soft, weak, phantom) and implementation details; shallow size differs from retained size (object graph owned by one dominator).

### Runnable Java example
Save as `DemoQ122.java`, then run `javac DemoQ122.java && java DemoQ122` with a JDK 17+ shell (or execute commands on separate lines). Each snippet is independent.

```java
import java.lang.ref.WeakReference;
public class DemoQ122 {
  static Object hold;
  public static void main(String[] args) {
    Object o=new byte[1024];
    WeakReference<Object> weak=new WeakReference<>(o);
    hold=o;o=null;
    System.out.println(weak.get()!=null); // true while strongly reachable via hold
    hold=null;
  }
}
```

### Practical JVM diagnostics
Commands below are illustrative; replace `<pid>` with a real Java PID and use the appropriate shell. Attach operations may require the same effective OS user and some commands need HotSpot/JDK support or startup flags. **Do not run disruptive commands on production without authorization.**

```bash
jcmd <pid> GC.class_histogram
jcmd <pid> GC.heap_dump filename=heap.hprof # potentially disruptive, sensitive file
```

### Performance trade-offs
The number/shape of roots and object graph affect scan/mark costs; clearing root paths is how leaks are fixed.

### Production incident scenario
A static map retains every invoice event after processing: dominator analysis identifies the cache as the retention root.

### SDE II interview traps
GC can reclaim cyclic graphs if unreachable; reference counting alone would not handle cycles.

### Follow-up question
How do you use a dominator tree and 'path to GC roots' in Eclipse MAT?

### Interview-ready summary
GC roots are references treated as starting points for tracing live objects, for example live thread stacks, static references, JNI global references and VM runtime roots. Objects reachable through strong reference paths from roots remain eligible to be kept. An object can be logically unused by business code yet retained by an unexpected root path (static cache, listener, thread-local).

---

## Q123. Compare strong, soft, weak and phantom references.

### What?
Strong references normally keep an object alive; SoftReference objects may be cleared based on memory demand; WeakReference does not keep the referent strongly alive; PhantomReference.get always returns null and supports post-reachability notification via a ReferenceQueue.

### Why?
Reference types serve distinct lifetime policies: weak-key metadata, legacy memory-sensitive caches and non-owning cleanup tracking.

### How the JVM implements it
Collectors process reference objects according to reachability and queue semantics. Soft-reference clearing is not deterministic; Cleaner is often more ergonomic than manually using phantom references. A reference queue provides notification, not a guaranteed finalizer timing.

### Runnable Java example
Save as `DemoQ123.java`, then run `javac DemoQ123.java && java DemoQ123` with a JDK 17+ shell (or execute commands on separate lines). Each snippet is independent.

```java
import java.lang.ref.*;
public class DemoQ123 {
  public static void main(String[] args) {
    Object value=new Object();
    ReferenceQueue<Object> queue=new ReferenceQueue<>();
    WeakReference<Object> w=new WeakReference<>(value,queue);
    System.out.println(w.get()!=null);
    value=null;
    System.out.println("Clearing is GC-dependent: "+(w.get()==null));
  }
}
```

### Practical JVM diagnostics
Commands below are illustrative; replace `<pid>` with a real Java PID and use the appropriate shell. Attach operations may require the same effective OS user and some commands need HotSpot/JDK support or startup flags. **Do not run disruptive commands on production without authorization.**

```bash
java -Xlog:gc+ref*=debug DemoQ123 # HotSpot logging availability varies by tag/version
```

### Performance trade-offs
Weak caches have unpredictable misses; modern bounded caches with explicit policies often outperform SoftReference-based caches.

### Production incident scenario
Attach optional metadata to a model object via WeakHashMap, but use an explicit expiration/size policy for invoice payload caches.

### SDE II interview traps
System.gc is merely a request; never write a correctness test expecting a weak reference to clear immediately.

### Follow-up question
Why is a WeakHashMap value that points back to its key a memory leak?

### Interview-ready summary
Strong references normally keep an object alive; SoftReference objects may be cleared based on memory demand; WeakReference does not keep the referent strongly alive; PhantomReference.get always returns null and supports post-reachability notification via a ReferenceQueue. Reference types serve distinct lifetime policies: weak-key metadata, legacy memory-sensitive caches and non-owning cleanup tracking.

---

## Q124. How do generational collectors exploit object lifetime?

### What?
Generational collectors exploit the observed weak generational hypothesis: many objects die soon after allocation. Younger regions can be collected more frequently while surviving objects age into older regions.

### Why?
Most request DTOs, intermediate JSON nodes and temporary Strings are short-lived, so collecting them without repeatedly scanning every long-lived object reduces work.

### How the JVM implements it
Write barriers/card tables or remembered sets record references from older objects into young regions so young collections remain correct. Objects may age and be promoted; allocation failure, fragmentation or old-generation pressure can trigger heavier cycles. Exact region/generation design varies by collector.

### Runnable Java example
Save as `DemoQ124.java`, then run `javac DemoQ124.java && java DemoQ124` with a JDK 17+ shell (or execute commands on separate lines). Each snippet is independent.

```java
import java.util.*;
public class DemoQ124 {
  public static void main(String[] args) {
    long sum=0;
    for(int i=0;i<100_000;i++){
      byte[] temporary=new byte[256];
      temporary[0]=(byte)i;sum+=temporary[0];
    }
    System.out.println(sum);
  }
}
```

### Practical JVM diagnostics
Commands below are illustrative; replace `<pid>` with a real Java PID and use the appropriate shell. Attach operations may require the same effective OS user and some commands need HotSpot/JDK support or startup flags. **Do not run disruptive commands on production without authorization.**

```bash
java -Xms64m -Xmx64m -Xlog:gc*:file=gc.log:time,uptime,level,tags DemoQ124
```

### Performance trade-offs
A large young generation may reduce minor collection frequency but lengthen some pauses; promoting too quickly increases old heap pressure.

### Production incident scenario
An invoice transformation producing millions of short-lived byte arrays generates frequent young collections; allocation reduction can beat heap-size tuning.

### SDE II interview traps
Not every collector in every Java version has the same generational layout; Java 24+ ZGC is generational-only.

### Follow-up question
What is a remembered set and why can old-to-young pointers not be ignored?

### Interview-ready summary
Generational collectors exploit the observed weak generational hypothesis: many objects die soon after allocation. Younger regions can be collected more frequently while surviving objects age into older regions. Most request DTOs, intermediate JSON nodes and temporary Strings are short-lived, so collecting them without repeatedly scanning every long-lived object reduces work.

---

## Q125. Compare Serial, Parallel, G1 and ZGC trade-offs.

### What?
Serial GC prioritizes simplicity and low overhead with largely stop-the-world work. Parallel GC optimizes throughput via multiple GC workers. G1 partitions the heap into regions and targets predictable pauses using concurrent marking plus evacuation. ZGC uses highly concurrent relocation/marking for very short pauses at the cost of barriers/overheads.

### Why?
No collector is universally best: choose between throughput, p99 pause goals, CPU budget, memory footprint and allocation patterns.

### How the JVM implements it
On modern HotSpot, G1 is a common server default. ZGC is generational-only from JDK 24 after removal of non-generational mode (JEP 490); Java 21 offered generational mode separately. Exact defaults and supported flags vary by release/vendor.

### Runnable Java example
Save as `DemoQ125.java`, then run `javac DemoQ125.java && java DemoQ125` with a JDK 17+ shell (or execute commands on separate lines). Each snippet is independent.

```java
import java.lang.management.*;
public class DemoQ125 {
  public static void main(String[] args) {
    for(GarbageCollectorMXBean gc:ManagementFactory.getGarbageCollectorMXBeans())
      System.out.println(gc.getName()+": count="+gc.getCollectionCount());
  }
}
```

### Practical JVM diagnostics
Commands below are illustrative; replace `<pid>` with a real Java PID and use the appropriate shell. Attach operations may require the same effective OS user and some commands need HotSpot/JDK support or startup flags. **Do not run disruptive commands on production without authorization.**

```bash
java -XX:+UseG1GC -Xlog:gc*:file=g1.log:time,uptime,level,tags DemoQ125
java -XX:+UseZGC -Xlog:gc*:file=zgc.log:time,uptime,level,tags DemoQ125 # requires supported JDK/OS
```

### Performance trade-offs
Serial suits small heaps/limited cores; Parallel often maximizes throughput; G1 balances latency and throughput; ZGC aims for low pauses with CPU/memory costs. Test under realistic load.

### Production incident scenario
A high-throughput offline batch may use Parallel; a latency-sensitive invoice API compares G1 and ZGC using end-to-end p99 and CPU.

### SDE II interview traps
Do not equate 'ZGC concurrent' with zero pauses; collector support and flags differ across Java 17, 21, 24 and 25.

### Follow-up question
How would you select a collector for a service with a 100-ms p99 SLO and a 2-GB cgroup limit?

### Interview-ready summary
Serial GC prioritizes simplicity and low overhead with largely stop-the-world work. Parallel GC optimizes throughput via multiple GC workers. G1 partitions the heap into regions and targets predictable pauses using concurrent marking plus evacuation. ZGC uses highly concurrent relocation/marking for very short pauses at the cost of barriers/overheads. No collector is universally best: choose between throughput, p99 pause goals, CPU budget, memory footprint and allocation patterns.

---

## Q126. What is a stop-the-world pause?

### What?
Stop-the-world (STW) means application threads are paused for a VM operation. Many collectors combine concurrent phases with short pauses; some phases of garbage collection necessarily coordinate threads.

### Why?
Even a 20-ms pause can matter in a 50-ms API latency budget; p99 can worsen without high CPU.

### How the JVM implements it
HotSpot records GC pause reasons and durations with unified logs. G1 evacuation pauses are STW; concurrent marking and some cleanup operate with application work. ZGC reduces pause work but does not eliminate coordination entirely.

### Runnable Java example
Save as `DemoQ126.java`, then run `javac DemoQ126.java && java DemoQ126` with a JDK 17+ shell (or execute commands on separate lines). Each snippet is independent.

```java
import java.lang.management.*;
public class DemoQ126 {
  public static void main(String[] args) {
    for(GarbageCollectorMXBean b:ManagementFactory.getGarbageCollectorMXBeans())
      System.out.println(b.getName()+" "+b.getCollectionTime()+"ms");
  }
}
```

### Practical JVM diagnostics
Commands below are illustrative; replace `<pid>` with a real Java PID and use the appropriate shell. Attach operations may require the same effective OS user and some commands need HotSpot/JDK support or startup flags. **Do not run disruptive commands on production without authorization.**

```bash
java -Xlog:gc*,safepoint:file=pauses.log:time,uptime,level,tags DemoQ126
jcmd <pid> JFR.start name=latency settings=profile duration=60s filename=latency.jfr
```

### Performance trade-offs
Trading throughput for shorter pauses can increase CPU or memory needs; compare total pause time and request impact, not a single GC duration.

### Production incident scenario
An invoice endpoint has latency spikes correlating with 'Pause Young' lines. Check queue wait and downstream timing before attributing all spikes to GC.

### SDE II interview traps
High total GC time, long individual pauses and time-to-safepoint are different metrics.

### Follow-up question
How do you correlate GC pause timestamps with service p99 latency traces?

### Interview-ready summary
Stop-the-world (STW) means application threads are paused for a VM operation. Many collectors combine concurrent phases with short pauses; some phases of garbage collection necessarily coordinate threads. Even a 20-ms pause can matter in a 50-ms API latency budget; p99 can worsen without high CPU.

---

## Q127. How can a Java program leak memory despite GC?

### What?
A Java memory leak means memory remains reachable but is no longer usefully required; GC cannot free it because references still exist. Typical roots are static maps, unbounded queues, listeners, ThreadLocals and unclosed classloaders.

### Why?
Heap growth after every request often signals retention, not insufficient heap size or collector selection.

### How the JVM implements it
Compare live-set occupancy after GC across intervals, take heap dumps/histograms, find largest retained-size dominators and inspect GC-root paths. A growing cache may be intentional; correlate growth with key cardinality and retention policy.

### Runnable Java example
Save as `DemoQ127.java`, then run `javac DemoQ127.java && java DemoQ127` with a JDK 17+ shell (or execute commands on separate lines). Each snippet is independent.

```java
import java.util.*;
public class DemoQ127 {
  private static final List<byte[]> leak=new ArrayList<>();
  public static void main(String[] args) {
    for(int i=0;i<100;i++)leak.add(new byte[1024]);
    System.out.println("retained arrays="+leak.size());
    leak.clear();
  }
}
```

### Practical JVM diagnostics
Commands below are illustrative; replace `<pid>` with a real Java PID and use the appropriate shell. Attach operations may require the same effective OS user and some commands need HotSpot/JDK support or startup flags. **Do not run disruptive commands on production without authorization.**

```bash
jcmd <pid> GC.class_histogram
jcmd <pid> GC.heap_dump filename=retained.hprof
# Analyze dominators and paths to GC roots with Eclipse MAT or JDK tools
```

### Performance trade-offs
Increasing -Xmx delays failure without fixing an unbounded cache. Heap dumps can trigger significant I/O/pause and contain sensitive payloads.

### Production incident scenario
A DLQ retry buffer retains whole 5-MB JSON messages indefinitely after errors; bound by item count/bytes and externalize large payloads.

### SDE II interview traps
Not all steadily rising RSS is a Java heap leak; native buffers, allocator fragmentation and retained committed heap differ.

### Follow-up question
How would you prove a ConcurrentHashMap is retaining obsolete invoice entries?

### Interview-ready summary
A Java memory leak means memory remains reachable but is no longer usefully required; GC cannot free it because references still exist. Typical roots are static maps, unbounded queues, listeners, ThreadLocals and unclosed classloaders. Heap growth after every request often signals retention, not insufficient heap size or collector selection.

---

## Q128. How do OutOfMemoryError and StackOverflowError differ?

### What?
OutOfMemoryError indicates a JVM resource allocation request could not be satisfied (heap space, metaspace, direct buffers, native thread creation, GC overhead or other limits). StackOverflowError usually indicates a thread exceeds available stack depth, commonly due to runaway recursion.

### Why?
Different error messages imply different diagnostics; blindly increasing heap cannot fix recursive call cycles or native thread exhaustion.

### How the JVM implements it
Heap allocation checks may throw Java heap space OOME, class metadata exhaustion can produce Metaspace OOME, and deep recursion grows stack frames until overflow. Fatal resource exhaustion can impair logging and handling.

### Runnable Java example
Save as `DemoQ128.java`, then run `javac DemoQ128.java && java DemoQ128` with a JDK 17+ shell (or execute commands on separate lines). Each snippet is independent.

```java
public class DemoQ128 {
  static int recurse(int n){return n==0?0:1+recurse(n-1);}
  public static void main(String[] args) {
    System.out.println(recurse(10)); // 10
    // Very deep recursion can overflow the thread stack.
  }
}
```

### Practical JVM diagnostics
Commands below are illustrative; replace `<pid>` with a real Java PID and use the appropriate shell. Attach operations may require the same effective OS user and some commands need HotSpot/JDK support or startup flags. **Do not run disruptive commands on production without authorization.**

```bash
java -Xss512k DemoQ128
java -XX:+HeapDumpOnOutOfMemoryError -XX:HeapDumpPath=/secure/dumps -Xmx512m MyService
```

### Performance trade-offs
Increase stack size only after fixing recursion or proving legitimate depth; isolate and fail fast after catastrophic memory faults where needed.

### Production incident scenario
A recursive parent-child JSON serializer cycles forever and triggers StackOverflowError, while an unbounded queue causes heap OOME.

### SDE II interview traps
An OOME is not always due to heap; 'unable to create native thread' points outside normal object heap.

### Follow-up question
What difference do you expect between java.lang.OutOfMemoryError: Java heap space and Direct buffer memory?

### Interview-ready summary
OutOfMemoryError indicates a JVM resource allocation request could not be satisfied (heap space, metaspace, direct buffers, native thread creation, GC overhead or other limits). StackOverflowError usually indicates a thread exceeds available stack depth, commonly due to runaway recursion. Different error messages imply different diagnostics; blindly increasing heap cannot fix recursive call cycles or native thread exhaustion.

---

## Q129. Why can container RSS exceed Java heap usage?

### What?
RSS (resident set size) measures resident process memory, not Java live heap. It can include committed heap, metaspace, thread stacks, JIT code cache, direct buffers, libc/native allocations and mapped pages.

### Why?
Kubernetes can kill a JVM that reports healthy heap occupancy if total memory exceeds its cgroup limit.

### How the JVM implements it
-Xmx constrains max heap but other areas are separately managed. Native Memory Tracking can attribute HotSpot native usage when enabled from startup; it does not fully track third-party native allocations or every JDK library allocation. Compare committed/reserved NMT metrics with OS RSS carefully.

### Runnable Java example
Save as `DemoQ129.java`, then run `javac DemoQ129.java && java DemoQ129` with a JDK 17+ shell (or execute commands on separate lines). Each snippet is independent.

```java
import java.lang.management.*;
public class DemoQ129 {
  public static void main(String[] args) {
    Runtime r=Runtime.getRuntime();
    System.out.println("max heap="+r.maxMemory());
    System.out.println("allocated heap="+r.totalMemory());
    System.out.println("free in allocated heap="+r.freeMemory());
  }
}
```

### Practical JVM diagnostics
Commands below are illustrative; replace `<pid>` with a real Java PID and use the appropriate shell. Attach operations may require the same effective OS user and some commands need HotSpot/JDK support or startup flags. **Do not run disruptive commands on production without authorization.**

```bash
java -XX:NativeMemoryTracking=summary -Xmx512m DemoQ129
jcmd <pid> VM.native_memory summary
cat /sys/fs/cgroup/memory.current 2>/dev/null # cgroup v2 Linux, path varies
```

### Performance trade-offs
Lowering heap may worsen GC; increasing it may crowd native memory. Right-size heap with headroom for peak thread/native/direct usage.

### Production incident scenario
A 1.5-GB container with -Xmx1400m gets OOMKilled after Netty direct buffers and thread stacks grow.

### SDE II interview traps
NMT reserved virtual memory is not RSS; committed NMT is not identical to RSS either.

### Follow-up question
How would you investigate a container OOMKill without a Java heap OOME?

### Interview-ready summary
RSS (resident set size) measures resident process memory, not Java live heap. It can include committed heap, metaspace, thread stacks, JIT code cache, direct buffers, libc/native allocations and mapped pages. Kubernetes can kill a JVM that reports healthy heap occupancy if total memory exceeds its cgroup limit.

---

## Q130. How do you investigate sudden memory growth without existing dashboards?

### What?
Start with containment and evidence: confirm process/cgroup memory growth, GC activity, traffic and recent deploys, then classify heap-retention versus native-memory versus queue growth. Take small, low-impact samples before heap dumps.

### Why?
During an incident, high-impact diagnostics can worsen an already fragile process; a reproducible sequence reduces guesswork.

### How the JVM implements it
Record java -version and VM flags, use jcmd VM.command_line, GC.heap_info, GC.class_histogram, Thread.print, JFR and cgroup events where available. NMT requires startup enablement. Compare histograms across time and observe post-GC baseline; use heap dump only with space, privacy and pause planning.

### Runnable Java example
Save as `DemoQ130.java`, then run `javac DemoQ130.java && java DemoQ130` with a JDK 17+ shell (or execute commands on separate lines). Each snippet is independent.

```java
import java.lang.management.*;
public class DemoQ130 {
  public static void main(String[] args) {
    Runtime r=Runtime.getRuntime();
    System.out.println("uptime(ms)="+ManagementFactory.getRuntimeMXBean().getUptime());
    System.out.println("heap used="+ManagementFactory.getMemoryMXBean().getHeapMemoryUsage().getUsed());
  }
}
```

### Practical JVM diagnostics
Commands below are illustrative; replace `<pid>` with a real Java PID and use the appropriate shell. Attach operations may require the same effective OS user and some commands need HotSpot/JDK support or startup flags. **Do not run disruptive commands on production without authorization.**

```bash
jcmd -l
jcmd <pid> VM.command_line
jcmd <pid> GC.heap_info
jcmd <pid> GC.class_histogram
jcmd <pid> Thread.print
jcmd <pid> JFR.start name=incident settings=default duration=60s filename=incident.jfr
```

### Performance trade-offs
Histograms and JFR can be cheaper than full dumps but still add overhead; heap dump files can be comparable to heap size and contain personal data.

### Production incident scenario
An ActiveOrders backend container starts growing memory after a TIM event burst: inspect queue depths, retained event payloads, thread count and DB wait times.

### SDE II interview traps
Do not force System.gc repeatedly in production or jump straight to an OOME dump without sufficient disk/memory headroom.

### Follow-up question
What is your first five-minute investigation when you have only shell access to a Java container?

### Interview-ready summary
Start with containment and evidence: confirm process/cgroup memory growth, GC activity, traffic and recent deploys, then classify heap-retention versus native-memory versus queue growth. Take small, low-impact samples before heap dumps. During an incident, high-impact diagnostics can worsen an already fragile process; a reproducible sequence reduces guesswork.

---

## Q131. How do jcmd, JFR, heap dumps and thread dumps complement each other?

### What?
jcmd issues targeted JVM diagnostic commands; JFR records time-series events including CPU, allocation, GC and blocking; heap dumps capture an object graph; thread dumps capture thread state and stacks at a point in time.

### Why?
They answer different questions: who retained memory, where CPU went, whether threads block, and when pauses occurred.

### How the JVM implements it
JFR samples/events reveal allocation hot spots and timing; heap dump dominators identify retained data; thread dumps show lock owners/waiters; jcmd orchestrates all and can inspect VM configuration. Correlate dumps/recordings to the same timeline and pod/PID.

### Runnable Java example
Save as `DemoQ131.java`, then run `javac DemoQ131.java && java DemoQ131` with a JDK 17+ shell (or execute commands on separate lines). Each snippet is independent.

```java
import java.lang.management.*;
public class DemoQ131 {
  public static void main(String[] args) {
    for(ThreadInfo t:ManagementFactory.getThreadMXBean().dumpAllThreads(false,false))
      if(t.getThreadName().equals("main"))
        System.out.println(t.getThreadName()+" "+t.getThreadState());
  }
}
```

### Practical JVM diagnostics
Commands below are illustrative; replace `<pid>` with a real Java PID and use the appropriate shell. Attach operations may require the same effective OS user and some commands need HotSpot/JDK support or startup flags. **Do not run disruptive commands on production without authorization.**

```bash
jcmd <pid> JFR.start name=profile settings=profile duration=120s filename=profile.jfr
jcmd <pid> Thread.print -l
jcmd <pid> GC.heap_dump filename=heap.hprof
jfr summary profile.jfr
```

### Performance trade-offs
JFR default profiles are relatively low overhead; heap dumps are more disruptive and sensitive. Some jcmd operations demand attach permissions and may cause safepoints.

### Production incident scenario
To investigate 500-ms invoice latency, combine JFR lock/GC events and three thread dumps with JDBC pool and DB wait metrics.

### SDE II interview traps
A thread dump alone cannot prove a memory leak; a heap histogram alone cannot locate which code allocates fastest.

### Follow-up question
Which artifact would you choose for allocation rate versus retained heap?

### Interview-ready summary
jcmd issues targeted JVM diagnostic commands; JFR records time-series events including CPU, allocation, GC and blocking; heap dumps capture an object graph; thread dumps capture thread state and stacks at a point in time. They answer different questions: who retained memory, where CPU went, whether threads block, and when pauses occurred.

---

## Q132. How do you distinguish blocked, waiting and runnable threads in a dump?

### What?
RUNNABLE means eligible to run or executing in the JVM's thread-state model; BLOCKED means waiting to enter a Java monitor; WAITING/TIMED_WAITING cover Object.wait, Thread.join, parking and timed waiting. Native I/O can appear RUNNABLE despite being OS-blocked.

### Why?
Diagnosis depends on stack traces and lock ownership, not simply treating all RUNNABLE threads as CPU-consuming.

### How the JVM implements it
Thread dumps name monitors and owners when available; repeated dumps show whether state changes. For database row locks, Java threads may be in a JDBC socket read (RUNNABLE) while the database reports blocked SQL sessions. Correlate JDBC pool metrics, DB lock tables and tracing.

### Runnable Java example
Save as `DemoQ132.java`, then run `javac DemoQ132.java && java DemoQ132` with a JDK 17+ shell (or execute commands on separate lines). Each snippet is independent.

```java
import java.lang.management.*;
public class DemoQ132 {
  public static void main(String[] args) {
    Thread.currentThread().setName("diagnostic-main");
    ThreadInfo t=ManagementFactory.getThreadMXBean()
      .getThreadInfo(Thread.currentThread().getId());
    System.out.println(t.getThreadName()+" "+t.getThreadState()); // RUNNABLE
  }
}
```

### Practical JVM diagnostics
Commands below are illustrative; replace `<pid>` with a real Java PID and use the appropriate shell. Attach operations may require the same effective OS user and some commands need HotSpot/JDK support or startup flags. **Do not run disruptive commands on production without authorization.**

```bash
jcmd <pid> Thread.print -l
jcmd <pid> JFR.start name=locks settings=profile duration=60s filename=locks.jfr
# Correlate with database session waits and active SQL
```

### Performance trade-offs
Too many blocked threads can indicate lock contention; an idle pool mostly WAITING is normal. Samples across time are more informative than one dump.

### Production incident scenario
During row-lock contention from TIM events, JDBC client threads wait for the database despite not showing BLOCKED on a Java monitor.

### SDE II interview traps
BLOCKED is not synonymous with 'blocked by the database'; a socket read may report RUNNABLE.

### Follow-up question
How do you identify JVM monitor contention versus JDBC row-lock waits?

### Interview-ready summary
RUNNABLE means eligible to run or executing in the JVM's thread-state model; BLOCKED means waiting to enter a Java monitor; WAITING/TIMED_WAITING cover Object.wait, Thread.join, parking and timed waiting. Native I/O can appear RUNNABLE despite being OS-blocked. Diagnosis depends on stack traces and lock ownership, not simply treating all RUNNABLE threads as CPU-consuming.

---

## Q133. What would cause excessive allocation and GC pressure?

### What?
Excess allocation creates frequent young collections and can lead to promotion pressure, CPU overhead and tail-latency variance. Common causes: repeated parsing, String concatenation, boxing, temporary lists, large byte arrays and per-request serialization trees.

### Why?
A service may have no leak and still spend much time allocating and collecting short-lived objects.

### How the JVM implements it
Profile allocation rate by type/stack in JFR or allocation profiler, inspect GC logs, identify high-churn paths, then reduce unnecessary intermediates. Escape analysis may eliminate some allocations, so measurement matters. Streaming parsers and buffer reuse can reduce pressure but introduce lifetime/concurrency hazards.

### Runnable Java example
Save as `DemoQ133.java`, then run `javac DemoQ133.java && java DemoQ133` with a JDK 17+ shell (or execute commands on separate lines). Each snippet is independent.

```java
import java.util.*;
public class DemoQ133 {
  public static void main(String[] args) {
    long sum=0;
    for(int i=0;i<100_000;i++){
      String s="INV-"+i;
      sum+=s.length();
    }
    System.out.println(sum);
  }
}
```

### Practical JVM diagnostics
Commands below are illustrative; replace `<pid>` with a real Java PID and use the appropriate shell. Attach operations may require the same effective OS user and some commands need HotSpot/JDK support or startup flags. **Do not run disruptive commands on production without authorization.**

```bash
java -Xlog:gc*:file=alloc-gc.log:time,uptime,level,tags DemoQ133
jcmd <pid> JFR.start name=alloc settings=profile duration=60s filename=alloc.jfr
jfr print --events jdk.ObjectAllocationSample alloc.jfr
```

### Performance trade-offs
Pooling cheap objects can worsen retention and synchronization; optimize large allocations and high-frequency hot paths first.

### Production incident scenario
Summarizing 5-MB JSON using repeated full-string copies can create large allocation bursts even when used heap returns to baseline.

### SDE II interview traps
High GC frequency does not prove a memory leak. Increasing -Xmx might mask churn instead of solving it.

### Follow-up question
What evidence would convince you to replace a JSON tree parser with streaming parsing?

### Interview-ready summary
Excess allocation creates frequent young collections and can lead to promotion pressure, CPU overhead and tail-latency variance. Common causes: repeated parsing, String concatenation, boxing, temporary lists, large byte arrays and per-request serialization trees. A service may have no leak and still spend much time allocating and collecting short-lived objects.

---

## Q134. How would you validate a latency optimization without misleading microbenchmarks?

### What?
Validate optimizations using representative workloads and repeated, controlled measurements. Separate microbenchmarks for isolated code paths from integration/load tests for end-to-end latency and correctness.

### Why?
A benchmark can report a 50% faster helper yet the service p99 remains unchanged because DB lock waits dominate.

### How the JVM implements it
For microbenchmarks use JMH with warm-ups, independent forks, steady state, Blackhole/observable results, and appropriate profilers; control inputs and allocation. For service validation capture before/after throughput, error rate, CPU, GC, queue wait and p50/p95/p99 under same concurrency and traffic mix; use canary rollout and rollbacks. Avoid observer effects and compare distributions.

### Runnable Java example
Save as `DemoQ134.java`, then run `javac DemoQ134.java && java DemoQ134` with a JDK 17+ shell (or execute commands on separate lines). Each snippet is independent.

```java
import java.util.*;
public class DemoQ134 {
  static long sum(int[] values){long r=0;for(int v:values)r+=v;return r;}
  public static void main(String[] args){
    int[] data=new int[10000];Arrays.fill(data,3);
    long checksum=0;
    for(int i=0;i<100;i++)checksum+=sum(data);
    System.out.println(checksum); // observable checksum, not a benchmark
  }
}
```

### Practical JVM diagnostics
Commands below are illustrative; replace `<pid>` with a real Java PID and use the appropriate shell. Attach operations may require the same effective OS user and some commands need HotSpot/JDK support or startup flags. **Do not run disruptive commands on production without authorization.**

```bash
java DemoQ134
# Use JMH for reliable microbenchmarks; benchmark code above is only a correctness harness.
```

### Performance trade-offs
Optimize the critical path rather than the largest-looking function; remove contention only after ensuring no race or data correctness regression.

### Production incident scenario
After changing Kafka consumer partitioning, rerun production-like load and check duplicate invoice handling, DLQ, throughput, p99 and DB row locks.

### SDE II interview traps
System.nanoTime around one loop is not robust evidence: dead-code elimination, warm-up, GC and biased input distributions distort results.

### Follow-up question
How would you design an A/B load test for a 35% consumer-latency reduction claim?

### Interview-ready summary
Validate optimizations using representative workloads and repeated, controlled measurements. Separate microbenchmarks for isolated code paths from integration/load tests for end-to-end latency and correctness. A benchmark can report a 50% faster helper yet the service p99 remains unchanged because DB lock waits dominate.

## Diagnostic runbook: production checklist

1. **Identify the target:** process ID, JDK vendor/version, JVM flags, pod/container limit, uptime and recent release. Preserve a baseline before changing flags.
2. **Safety first:** obtain incident authorization and disk space; heap dumps/JFR may capture credentials, invoices or personal data. Apply retention/access controls; avoid forcing full GC as a reflex.
3. **Classify the symptom:** RSS vs heap used after GC, GC rate/pause distribution, thread count, direct buffers, metaspace and JVM/native metrics; record application traffic and queue length.
4. **Low-impact snapshots:** `jcmd <pid> VM.command_line`, `GC.heap_info`, `Thread.print`; select JFR profiles for CPU/allocation/locking. `GC.class_histogram` can be costly; read command help first.
5. **Deeper diagnosis:** NMT summary (only if enabled at launch), heap dump with storage/headroom planning, repeated thread dumps and database lock information.
6. **Root cause test:** prove retained root paths or allocation call sites, distinguish Java monitor locks from JDBC row-lock waits, and correlate timings with request traces.
7. **Fix and verify:** bound queues/caches, close or release resources, optimize allocation or collector only when evidence warrants it; load test p95/p99, error rates, memory baseline, CPU and throughput.
8. **Rollback and document:** save metrics and hypothesis, explicitly separate confirmed observations from hypotheses.

## Safe baseline commands (HotSpot; access and JVM versions vary)

```bash
jcmd -l
jcmd <pid> VM.command_line
jcmd <pid> GC.heap_info
jcmd <pid> Thread.print
jcmd <pid> JFR.start name=baseline settings=default duration=60s filename=baseline.jfr
jfr summary baseline.jfr
# NMT must be enabled at JVM launch with -XX:NativeMemoryTracking=summary
jcmd <pid> VM.native_memory summary
# Higher-impact / sensitive: plan capacity, pauses, access and retention first
jcmd <pid> GC.heap_dump filename=/secure/heap.hprof
```

**Java 24/25 note:** ZGC's non-generational mode was removed in Java 24 (JEP 490); modern ZGC is generational. Do not carry old `-XX:+ZGenerational` tuning advice blindly across versions.

## Practical SDE II assignments

1. **Class loading:** demonstrate a loaded but uninitialized nested class and identify the first active use.
2. **Heap vs RSS:** run a container-constrained application, sample cgroup memory and heap info, and explain gaps without equating NMT reserved size with RSS.
3. **GC comparisons:** run the same representative workload on G1, Parallel and ZGC where supported; report allocation rate, GC pause percentiles, CPU and throughput.
4. **Leak detection:** build a bounded/unbounded cache example, inspect two histograms and a heap dump, and trace dominators to GC roots.
5. **Blocking diagnosis:** gather repeated thread dumps during artificially contended synchronization and during simulated JDBC delays; explain why Thread.State.BLOCKED is not DB row-lock evidence.
6. **Allocation profiling:** collect JFR allocation and GC events for JSON transform workloads; separate short-lived churn from retained heap.
7. **JMH:** write a microbenchmark for building JSON/strings and validate the change in an end-to-end HTTP load test, including CPU, p50/p95/p99 and correctness.
8. **Incident debrief:** reproduce an ActiveOrders event burst with database row-lock contention, event backlog and container memory limits. Propose mitigations for each layer and a rollback plan.

## Authoritative sources

- [Java SE 25 JVM Specification](https://docs.oracle.com/javase/specs/jvms/se25/html/index.html)
- [Oracle Java SE 25 Diagnostic Tools](https://docs.oracle.com/en/java/javase/25/troubleshoot/diagnostic-tools.html)
- [Oracle jcmd reference](https://docs.oracle.com/en/java/javase/25/docs/specs/man/jcmd.html)
- [Oracle Native Memory Tracking documentation](https://docs.oracle.com/en/java/javase/25/vm/native-memory-tracking.html)
- [Oracle memory-leak troubleshooting](https://docs.oracle.com/en/java/javase/25/troubleshoot/troubleshooting-memory-leaks.html)
- [OpenJDK JEP 490: Remove Non-Generational ZGC](https://openjdk.org/jeps/490)
- [Java ManagementFactory API](https://docs.oracle.com/en/java/javase/25/docs/api/java.management/java/lang/management/ManagementFactory.html)

## Progress and evaluation

Each answer should earn 0–4 points: **0** unknown; **1** vocabulary; **2** correct mechanism; **3** example and diagnostic plan; **4** version-aware trade-offs, verified hypothesis and production-safe recovery. Check Q115–Q134 in QUESTIONS.md only after successfully explaining and applying the concepts, not just because this chapter is published.
