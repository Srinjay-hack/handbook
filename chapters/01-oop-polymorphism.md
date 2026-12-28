# Chapter 1 — OOP and runtime polymorphism

Status: 15 of 263 questions answered in this first installment. The remaining 248 are indexed in the original roadmap and are not yet answered. Examples are illustrative snippets, not a compiled project. Study each answer, predict the code behavior, and then explain it without notes.

[Original question bank and roadmap](https://chatgpt.com/space/page_00cb7ed983788191a58706f26ff7e1d0)

## Planned chapters

- [x] Q001–Q015: OOP and dispatch

- [ ] Q016–Q035: Object model, strings, exceptions and generics

- [ ] Q036–Q059: Collections

- [ ] Q060–Q079: Functional programming

- [ ] Q080–Q114: Concurrency

- [ ] Q115–Q134: JVM and GC

- [ ] Q135–Q158: Modern Java

- [ ] Q159–Q187: Spring

- [ ] Q188–Q208: Transactions and SQL

- [ ] Q209–Q228: Messaging and security

- [ ] Q229–Q248: Coding drills

- [ ] Q249–Q263: LLD

## Q001. How does JVM dynamic dispatch select an implementation?

**What and how:** Dynamic dispatch selects the most specific overriding instance method on the actual receiver. The compiler first resolves the signature using declared types; bytecode normally uses invokevirtual or invokeinterface. The JVM resolves the symbolic reference and selects the target based on the receiver class. Implementations may use dispatch tables or JIT inline caches; those are not language guarantees.

**Why / practical relevance:** It enables callers to depend on contracts rather than implementations. A payment service can accept Payment without knowing which provider is selected.

```java
class Payment { void pay() { System.out.println("base"); } }
class Card extends Payment { void pay() { System.out.println("card"); } }
// Payment p = new Card(); p.pay(); // card
```

**Interview traps:** A null receiver throws NPE. Static methods and fields are not dynamically dispatched. JIT devirtualization may inline a proven target without changing semantics.

**Follow-up:** How does overload resolution differ? What happens if the receiver is null?

**Interview-ready answer:** Dynamic dispatch selects the most specific overriding instance method on the actual receiver. It enables callers to depend on contracts rather than implementations.

## Q002. Can an override omit @Override, and what bug does the annotation catch?

**What and how:** Yes. @Override is a compile-time assertion, not the mechanism of overriding. A matching accessible instance method with compatible return type and throws clause overrides regardless of annotation.

**Why / practical relevance:** The annotation prevents silent signature mistakes and detects when a superclass API changes. It has source retention; runtime dispatch does not depend on it.

```java
class Parent { void process(String s) {} }
class Child extends Parent {
    void process(String s) {} // overrides
    void process(Object s) {} // overloads
    // @Override void proces(String s) {} // compile error
}
```

**Interview traps:** Always use @Override on intentional overrides. In Java 6+, it also works for implementing interface methods.

**Follow-up:** Can a static method use @Override? What if the parameter is Object instead of String?

**Interview-ready answer:** Yes. The annotation prevents silent signature mistakes and detects when a superclass API changes.

## Q003. Can a subclass overload rather than override an inherited method accidentally?

**What and how:** Overloading adds a distinct parameter signature; overriding replaces behavior for an inherited instance-method signature. Parameter narrowing is not overriding.

**Why / practical relevance:** A handler that accidentally overloads may never execute when invoked through the interface used by a framework.

```java
class Parent { void handle(Number n) { System.out.println("parent"); } }
class Child extends Parent { void handle(Integer n) { System.out.println("child"); } }
// Parent p = new Child(); p.handle(1); // parent
```

**Interview traps:** Return type alone cannot distinguish overloads. Generic erasure can cause name clashes.

**Follow-up:** What if Child also overrides handle(Number)?

**Interview-ready answer:** Overloading adds a distinct parameter signature; overriding replaces behavior for an inherited instance-method signature. A handler that accidentally overloads may never execute when invoked through the interface used by a framework..

## Q004. How do declared and runtime types affect overloaded calls?

**What and how:** The compiler chooses the overload using declared receiver and argument types, applicability phases and most-specific rules. Runtime dispatch then chooses the overriding implementation of that selected signature.

**Why / practical relevance:** Separating these stages makes APIs predictable and allows polymorphic implementations without dynamic overload selection.

```java
class Demo {
    static void f(Object x) { System.out.println("object"); }
    static void f(String x) { System.out.println("string"); }
    // Object x = "hi"; f(x); // object
    // f(null); // string
}
```

**Interview traps:** Unrelated overloads such as String and Integer make f(null) ambiguous. Widening, boxing and varargs participate in ordered applicability phases.

**Follow-up:** Why is f(long) preferred to f(Integer) for an int argument?

**Interview-ready answer:** The compiler chooses the overload using declared receiver and argument types, applicability phases and most-specific rules. Separating these stages makes APIs predictable and allows polymorphic implementations without dynamic overload selection..

## Q005. Can an override change return type, visibility or checked exceptions?

**What and how:** An overriding method may return a covariant reference subtype, widen visibility, and declare fewer or narrower checked exceptions. It cannot reduce visibility or broaden checked exceptions beyond the inherited contract.

**Why / practical relevance:** Callers compiled against the parent must still receive a compatible result and handle all permitted checked failures.

```java
class Parent { protected Number read() throws java.io.IOException { return 1; } }
class Child extends Parent {
    public Integer read() throws java.io.FileNotFoundException { return 2; }
}
```

**Interview traps:** Primitive return types must match. Unchecked exceptions are not constrained by the checked-exception rule. The compiler may generate bridge methods for covariant returns or generics.

**Follow-up:** Why would a broader checked exception break substitutability?

**Interview-ready answer:** An overriding method may return a covariant reference subtype, widen visibility, and declare fewer or narrower checked exceptions. Callers compiled against the parent must still receive a compatible result and handle all permitted checked failures..

## Q006. Why are static methods hidden rather than overridden?

**What and how:** Static methods belong to a class, not a receiver instance. A same-signature static method in a subclass hides the inherited static method; selection is based on compile-time type.

**Why / practical relevance:** Static utilities have no per-object behavior contract. Dynamic dispatch would be inconsistent with class-qualified calls.

```java
class A { static void f() { System.out.println("A"); } }
class B extends A { static void f() { System.out.println("B"); } }
// A a = new B(); a.f(); // A; prefer A.f()
```

**Interview traps:** A static method cannot hide an inherited instance method with the same signature, or vice versa.

**Follow-up:** What happens if both classes declare a field with the same name?

**Interview-ready answer:** Static methods belong to a class, not a receiver instance. Static utilities have no per-object behavior contract.

## Q007. Can private methods be overridden? What about package-private methods across packages?

**What and how:** Private methods are not inherited and cannot be overridden. A same-signature subclass method is independent. A package-private method is generally not accessible or overridable by a direct subclass in a different package; inheritance chains require careful analysis.

**Why / practical relevance:** Encapsulation prevents subclasses from replacing implementation details that are outside their contract.

```java
class A { private void f() {} void run() { f(); } }
class B extends A { public void f() {} }
// new B().run() invokes A.f()
```

**Interview traps:** Do not infer overriding from identical spelling. Accessibility, inheritance and signature all matter.

**Follow-up:** Can protected methods be overridden across packages?

**Interview-ready answer:** Private methods are not inherited and cannot be overridden. Encapsulation prevents subclasses from replacing implementation details that are outside their contract..

## Q008. What happens if a superclass constructor invokes an overridable method?

**What and how:** An overridable call in a superclass constructor can dispatch to the subclass before subclass field initializers run. Fields initially contain default values.

**Why / practical relevance:** This exposes partially initialized state and can violate invariants or publish an incomplete object.

```java
class A { A() { show(); } void show() {} }
class B extends A { int value = 42; void show() { System.out.println(value); } }
// new B(); // 0
```

**Interview traps:** Avoid calling overridable methods from constructors. Use private/final initialization helpers or a factory that calls behavior after construction.

**Follow-up:** Would making show final prevent the hazard?

**Interview-ready answer:** An overridable call in a superclass constructor can dispatch to the subclass before subclass field initializers run. This exposes partially initialized state and can violate invariants or publish an incomplete object..

## Q009. How do interface default methods resolve a diamond conflict?

**What and how:** Class implementations take precedence over interface defaults. Among interfaces, a more specific inherited default wins. Unrelated conflicting defaults require an explicit override.

**Why / practical relevance:** The rules preserve existing class behavior while allowing interfaces to evolve with default implementations.

```java
interface A { default void f() { System.out.println("A"); } }
interface B { default void f() { System.out.println("B"); } }
class C implements A, B { public void f() { A.super.f(); } }
```

**Interview traps:** An inherited abstract class declaration can require implementation rather than automatically choosing an interface default. Interface static methods are not inherited.

**Follow-up:** Can an interface default override Object.toString()?

**Interview-ready answer:** Class implementations take precedence over interface defaults. The rules preserve existing class behavior while allowing interfaces to evolve with default implementations..

## Q010. When should an abstract class be preferred over an interface?

**What and how:** Use an abstract class when related implementations genuinely share state, construction rules and protected behavior. Use an interface for a capability or contract that unrelated classes can implement.

**Why / practical relevance:** Interfaces permit multiple contracts and decouple clients; abstract classes can enforce common invariants but consume the single class-inheritance slot.

```java
interface Payment { void pay(); }
abstract class AuditedPayment implements Payment {
    protected final String id;
    AuditedPayment(String id) { this.id = id; }
}
```

**Interview traps:** Avoid inheritance solely for code reuse; composition often offers more flexible dependencies. Interfaces can have default behavior but not per-instance fields.

**Follow-up:** How would you model multiple payment providers with shared auditing?

**Interview-ready answer:** Use an abstract class when related implementations genuinely share state, construction rules and protected behavior. Interfaces permit multiple contracts and decouple clients; abstract classes can enforce common invariants but consume the single class-inheritance slot..

## Q011. Can an interface contain private, static and default methods?

**What and how:** Java 8 introduced default and static interface methods; Java 9 added private instance and private static helpers. Abstract methods are public unless a different permitted method form applies.

**Why / practical relevance:** Defaults support interface evolution; private helpers avoid duplicating code without expanding the public contract.

```java
interface Processor {
    default void run() { log(); }
    private void log() { System.out.println("run"); }
    static Processor create() { return new Processor() {}; }
}
```

**Interview traps:** Call static methods through the interface name. Private helpers cannot be overridden. Interface fields are public static final.

**Follow-up:** Can a functional interface contain default and static methods?

**Interview-ready answer:** Java 8 introduced default and static interface methods; Java 9 added private instance and private static helpers. Defaults support interface evolution; private helpers avoid duplicating code without expanding the public contract..

## Q012. How does composition improve testability compared with inheritance?

**What and how:** Composition delegates behavior to collaborators rather than inheriting implementation. Constructor injection makes dependencies explicit and replaceable.

**Why / practical relevance:** It reduces coupling to superclass internals and enables isolated tests with fakes or mocks.

```java
interface Gateway { void charge(); }
class Checkout {
    private final Gateway gateway;
    Checkout(Gateway gateway) { this.gateway = gateway; }
    void pay() { gateway.charge(); }
}
// Checkout test = new Checkout(() -> {});
```

**Interview traps:** Composition is not always superior: true subtype relationships with stable contracts can justify inheritance. Avoid excessive forwarding layers.

**Follow-up:** How do Strategy and Decorator use composition?

**Interview-ready answer:** Composition delegates behavior to collaborators rather than inheriting implementation. It reduces coupling to superclass internals and enables isolated tests with fakes or mocks..

## Q013. Explain LSP using an example where inheritance violates it.

**What and how:** Liskov substitution requires a subtype to preserve the observable contract of its supertype, including invariants, preconditions and postconditions.

**Why / practical relevance:** A caller should not need subtype-specific checks to use a valid implementation safely.

```java
interface Readable { byte[] read(); }
interface Writable extends Readable { void write(byte[] data); }
// A read-only file implements Readable, not Writable.
```

**Interview traps:** A read-only subtype of a contract promising writes violates the contract if it throws UnsupportedOperationException for valid writes. The exception is acceptable only if the original contract explicitly permits it.

**Follow-up:** How does LSP relate to checked exception restrictions?

**Interview-ready answer:** Liskov substitution requires a subtype to preserve the observable contract of its supertype, including invariants, preconditions and postconditions.. A caller should not need subtype-specific checks to use a valid implementation safely..

## Q014. How do final classes, sealed classes and records constrain inheritance?

**What and how:** A final class cannot be extended. A sealed class or interface restricts direct permitted subtypes; permitted subtypes declare final, sealed or non-sealed as applicable. Records are implicitly final and extend java.lang.Record.

**Why / practical relevance:** Finality protects invariants; sealing models closed alternatives and supports exhaustive pattern matching; records provide concise data carriers.

```java
sealed interface Result permits Success, Failure {}
record Success(String value) implements Result {}
record Failure(String reason) implements Result {}
```

**Interview traps:** Records are shallowly immutable, not deeply immutable. A mutable component still needs defensive copying. Sealed types have module/package constraints.

**Follow-up:** When would you prefer a sealed interface over an enum?

**Interview-ready answer:** A final class cannot be extended. Finality protects invariants; sealing models closed alternatives and supports exhaustive pattern matching; records provide concise data carriers..

## Q015. What is the initialization order of static blocks, instance blocks and constructors?

**What and how:** Class initialization occurs on active use, with superclass initialization before subclass initialization. For ordinary construction, fields first have default values, superclass construction precedes subclass instance initializers and field initializers in textual order, then the remaining subclass constructor body runs.

**Why / practical relevance:** The ordering explains default-value surprises and static initialization failures.

```java
class A {
    static { System.out.println("A static"); }
    { System.out.println("A instance"); }
    A() { System.out.println("A constructor"); }
}
class B extends A {
    static { System.out.println("B static"); }
    { System.out.println("B instance"); }
    B() { System.out.println("B constructor"); }
}
```

**Interview traps:** First new B prints A static, B static, A instance, A constructor, B instance, B constructor. Java 25 flexible constructor bodies permit restricted statements before explicit super/this calls; the ordinary example remains valid. Compile-time constants may not trigger class initialization.

**Follow-up:** What changes on a second new B? What if static initialization throws?

**Interview-ready answer:** Class initialization occurs on active use, with superclass initialization before subclass initialization. The ordering explains default-value surprises and static initialization failures..

## Technical references

[JLS 25 — Classes](https://docs.oracle.com/javase/specs/jls/se25/html/jls-8.html) · [Interfaces](https://docs.oracle.com/javase/specs/jls/se25/html/jls-9.html) · [Execution](https://docs.oracle.com/javase/specs/jls/se25/html/jls-12.html) · [Expressions](https://docs.oracle.com/javase/specs/jls/se25/html/jls-15.html) · [JEP 513: Flexible Constructor Bodies](https://openjdk.org/jeps/513)
