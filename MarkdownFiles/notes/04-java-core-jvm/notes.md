# Stage 4 — Java Core and JVM Foundations

## Types, objects, and equality

Primitive variables hold primitive values; reference variables hold references to objects. `==` compares primitive values or reference identity. `equals` expresses logical equality when a type overrides it. The `equals`/`hashCode` contract requires equal objects to have equal hash codes; unequal objects may still collide.

When overriding equality, preserve reflexive, symmetric, transitive, consistent behavior and return false for null. Use stable equality fields in hash-based collections. Mutable fields used in `hashCode` can make an object effectively unreachable in a `HashSet` after mutation.

`toString()` should aid diagnosis and must not expose secrets or huge/cyclic object graphs.

## Encapsulation, inheritance, and polymorphism

- **Encapsulation:** protect invariants through a controlled API.
- **Interface:** a behavioral contract; types can implement multiple interfaces.
- **Abstract class:** can share state and implementation while leaving some behavior abstract; Java classes have one direct superclass.
- **Polymorphism:** a caller works through an abstraction while the runtime dispatches to an implementation.
- Prefer composition when “has-a” reuse is more accurate than “is-a” inheritance.

## Collections

- `List`: ordered sequence, allows duplicates; `ArrayList` is a common default with fast indexed reads.
- `Set`: unique elements according to equality; `HashSet` is unordered on iteration, `LinkedHashSet` preserves insertion order, `TreeSet` sorts.
- `Map`: key/value lookup; `HashMap` average constant-time lookup with suitable hashing, `LinkedHashMap` preserves order, `TreeMap` sorts keys.
- `Queue` / `Deque`: head/tail processing; `ArrayDeque` is a common stack/queue implementation.

Choose by required ordering, lookup, insertion/removal pattern, uniqueness, concurrency, and memory needs. `LinkedList` is not automatically faster for frequent middle operations because finding the position is linear.

## Generics

Generics provide compile-time type safety and reusable abstractions:

```java
List<String> names = new ArrayList<>();
```

`List<Integer>` is not a subtype of `List<Number>` (invariance). Use bounded wildcards for APIs that consume or produce values: **PECS** — producer extends, consumer super.

```java
static <T> void copy(List<? extends T> source, List<? super T> target) {
    target.addAll(source);
}
```

Java implements generics mainly through type erasure; many parameterized type details are not available at runtime, and primitives need wrapper types.

## Exceptions

- Checked exceptions must be declared or handled; unchecked exceptions derive from `RuntimeException`.
- Use checked exceptions when callers can reasonably recover and the API benefits from forcing handling; use unchecked exceptions for programming errors and many application/domain failures.
- Create specific exception types when they express meaningful handling decisions.
- Preserve the cause when translating exceptions.
- Use try-with-resources for `AutoCloseable`.
- Do not catch `Exception` broadly and silently continue.

## Lambdas, streams, and `Optional`

A lambda is a concise implementation of a functional interface. Streams describe a pipeline (`filter`, `map`, `sorted`, terminal operation); they do not store data and should generally avoid side effects.

```java
List<String> names = employees.stream()
    .filter(Employee::isActive)
    .map(Employee::getName)
    .toList();
```

Use loops where mutation, complex control flow, checked exceptions, or debugging is clearer. Streams are not automatically faster. `Optional` is most useful as a return type expressing possible absence; avoid using it for every field or parameter.

## Date and time

Use `java.time` types: `Instant` for a moment on the UTC timeline, `LocalDate` for a calendar date, `LocalDateTime` for a local wall-clock date/time without zone, and `ZonedDateTime` when zone rules matter. Avoid representing date/time as arbitrary strings or using legacy mutable `Date`/`Calendar` for new code.

## JVM memory and garbage collection

- **Heap:** object allocation area, managed by garbage collection.
- **Thread stack:** method frames and local variables per thread.
- **Metaspace:** class metadata (implementation-specific JVM memory area).
- Garbage collection reclaims unreachable objects; it does not guarantee immediate cleanup or prevent memory leaks caused by retaining references.
- Tune only after gathering heap, GC, allocation, and latency evidence. A memory leak in a managed language often means unwanted objects remain reachable.

## Basic concurrency

Each thread has its own stack; shared mutable objects require safe coordination. A **race condition** is behavior dependent on timing. `synchronized` provides mutual exclusion and visibility; `volatile` provides visibility/order guarantees for a variable but not atomic compound operations such as `count++`.

Prefer high-level utilities (`ExecutorService`, concurrent collections, locks, atomics) over hand-built thread management. Design for ownership, immutability, bounded thread pools, cancellation, and shutdown. Avoid blocking indefinitely and do not assume threads share transaction context automatically.

## Interview questions

### `==` versus `equals()`?

**How to tackle:** Distinguish primitives from references, then state the logical-equality contract.

**Answer:** For primitives, `==` compares values; for references, it compares whether both references point to the same object. `equals()` can be overridden to compare logical state. For example, two separately constructed value objects may be equal by `equals()` but not identical by `==`.

### Why must `equals()` and `hashCode()` be consistent?

**How to tackle:** Connect the contract to hash-based lookup.

**Answer:** `HashMap` and `HashSet` use a hash to find a bucket and then equality to identify an element. Equal objects must have equal hash codes or lookup can fail. If hash-relevant mutable state changes after insertion, the object can be stored in a bucket that no longer matches its computed hash.

### `ArrayList` versus `LinkedList`?

**How to tackle:** Compare actual operations rather than naming a universal winner.

**Answer:** `ArrayList` offers fast indexed access and good cache locality, with amortized constant-time append. `LinkedList` has constant-time insertion/removal only when the node position is already known, but index traversal is linear and it has per-node memory overhead. `ArrayList` is usually the better default.

### What are generics and type erasure?

**How to tackle:** Explain compile-time safety and runtime implementation.

**Answer:** Generics let the compiler enforce relationships between types and avoid many casts, as in `List<String>`. Java mostly erases generic type parameters from runtime representation, so `List<String>` and `List<Integer>` are not distinct runtime classes and some generic type information cannot be inspected directly.

### Checked versus unchecked exceptions?

**How to tackle:** Explain compiler enforcement and API design trade-off.

**Answer:** Checked exceptions must be caught or declared; unchecked exceptions do not. Checked exceptions can force callers to acknowledge recoverable failure, but can create noisy APIs when recovery is not meaningful. I choose based on whether callers can take a useful action and preserve causes when translating failures.

### What is the difference between `map` and `flatMap`?

**How to tackle:** Show nested output versus flattening.

**Answer:** `map` transforms each element into one value. If that transformation returns a stream or optional, `map` creates nested structure; `flatMap` transforms and flattens it. For example, mapping words to streams of characters then using `flatMap` yields one character stream.

### Does `volatile` make `count++` thread-safe?

**How to tackle:** Break the operation into read/modify/write.

**Answer:** No. `volatile` makes reads and writes visible and constrains ordering, but increment is multiple operations and can lose updates. Use `AtomicInteger`, a lock, or another suitable synchronization strategy.

### Stack versus heap?

**How to tackle:** Explain typical ownership and avoid overclaiming language-level allocation guarantees.

**Answer:** Each thread has a stack for active method frames and local execution state; objects are generally allocated on the heap and reclaimed by the garbage collector. JVM optimizations can change physical allocation details, but the conceptual distinction helps reason about lifetime and per-thread state.

## Visual model: request data through Java layers

```mermaid
flowchart TD
    JSON[Untrusted JSON] --> DTO[Typed request DTO]
    DTO --> SERVICE[Service applies rules]
    SERVICE --> ENTITY[Managed Employee entity]
    ENTITY --> COLLECTION[Collections hold/query objects]
    COLLECTION --> RESPONSE[Response DTO]
    subgraph JVM
      STACK[Thread stack: method frames/local references]
      HEAP[Heap: objects reachable by references]
      GC[Garbage collector: reclaims unreachable objects]
    end
    SERVICE -. uses .-> STACK
    ENTITY -. allocated conceptually in .-> HEAP
    GC -. can reclaim only if unreachable .-> HEAP
```

The heap/stack drawing is a teaching model. The JVM may optimize allocation; reason about object reachability and thread ownership rather than assuming every local reference is physically stored exactly as drawn.

## Practical project integration

1. Select one existing service method and describe its input, output, absence/error cases, and invariants.
2. Use a typed DTO and `BigDecimal` for monetary values; avoid floating-point `double` for exact currency.
3. Use a `List` when order/duplicates matter, a `Set` for equality-based uniqueness, or a `Map` for key lookup. Do not select a collection merely because an interview answer says one is faster.
4. If comparing employees by value, define equality carefully. For JPA entities, be cautious with generated IDs, proxies, and mutable fields; do not casually use all entity fields in `equals`/`hashCode`.
5. Use streams for clear transformations (entity page to DTOs), but keep database filtering in the repository and prefer a normal loop for complex control flow.
6. Represent dates with the correct `java.time` type; use `Instant` for a globally ordered event timestamp and `LocalDate` for a birthday/business date.
7. If adding background work, use a bounded managed executor, define errors/timeouts/shutdown behavior, and avoid shared mutable state unless synchronization is deliberate.
8. Add tests for equality/collection behavior, null/invalid handling, and any concurrency invariant you introduce.

## Real-world problem: duplicate employee emails

Suppose two HR users create the same email at nearly the same time. Checking `existsByEmail` first is not sufficient: both requests can observe “not present.” Put a unique constraint in the database, handle the resulting conflict, and use the pre-check only for a friendlier common-case message. This illustrates the difference between Java-level control flow and an atomic persistence invariant.

### Further reading

- [dev.java — Java tutorials](https://dev.java/learn/)
- [dev.java — Collections and Streams](https://dev.java/learn/api/collections-and-streams/collections-framework/)
- [Java SE API documentation](https://docs.oracle.com/en/java/javase/)
- [Java Language Specification](https://docs.oracle.com/javase/specs/)
- [Java Virtual Machine Specification](https://docs.oracle.com/javase/specs/jvms/se21/html/)
- [Java Concurrency Tutorial](https://docs.oracle.com/javase/tutorial/essential/concurrency/)
