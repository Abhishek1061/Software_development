# Stage 9 — Core Software Engineering Practices

## Design principles

- **Single Responsibility (SRP):** a module should have one coherent reason to change.
- **Open/Closed (OCP):** extend behavior without repeatedly editing stable core logic, where practical.
- **Liskov Substitution (LSP):** implementations must honor the expectations of their abstraction.
- **Interface Segregation (ISP):** clients should not depend on methods they do not use.
- **Dependency Inversion (DIP):** high-level policy should depend on abstractions rather than low-level implementation details.
- **DRY:** avoid duplicated knowledge; duplication is about repeated change-sensitive rules, not every similar line.
- **YAGNI:** do not add speculative features or abstractions before there is a real need.

These are decision aids, not laws to maximize abstraction. Prefer simple cohesive code and change it when evidence shows a design pressure.

## Clean design and refactoring

A cohesive class owns a clear responsibility; a method should communicate one operation. Use names that expose intent, limit mutable state, and keep error handling near the layer that can respond meaningfully.

Code smells (long methods, duplicated rules, large conditionals, feature envy, primitive obsession) signal a question, not an automatic rewrite. Refactoring changes internal structure while preserving externally observable behavior. Establish characterization tests before risky refactoring; make small changes and rerun tests.

## Patterns in context

### Strategy

Encapsulates interchangeable algorithms behind an interface.

```java
interface EmployeeSortPolicy {
    Comparator<Employee> comparator();
}
```

Useful when multiple real policies vary; excessive for one trivial branch.

### Factory

Centralizes object creation when construction varies or is complex. Avoid a factory that merely renames a constructor.

### Builder

Makes construction of objects with many optional parameters readable. Prefer records/constructors for simple values.

### Singleton

One shared instance. Spring singleton bean scope is one bean instance per application context, not a GoF singleton guaranteed across all class loaders/processes. Avoid global mutable singleton state.

### Observer

One publisher notifies interested subscribers. Useful for event-driven decoupling; account for ordering, failures, and synchronous versus asynchronous execution.

### Decorator

Wraps an object to add behavior while preserving its interface, such as metrics or retries. Ensure wrapping order and repeated side effects are understood.

### Repository and service

A repository abstracts persistence operations. A service coordinates use cases, business rules, and transaction boundaries. Avoid generic repository abstractions that hide useful database capabilities or duplicate Spring Data without benefit.

## Exceptions, API versions, and mappers

Design exceptions around meaningful recovery/mapping decisions. Translate infrastructure exceptions at a suitable boundary; preserve causes internally and return safe public error details.

API versioning is a compatibility policy. Additive optional fields are often compatible, while removing/renaming fields or changing semantics can be breaking. Keep version migration explicit and time-bounded.

Mappers convert between API, domain, and persistence shapes. Keep mapping logic testable and visible. Use generated mapping libraries only when they reduce real repetition without hiding important transformations.

## Interview questions

### Explain SOLID with an example.

**How to tackle:** Use one principle in a concrete design and mention trade-offs; avoid listing acronyms only.

**Answer:** For example, if an employee service has several export formats, SRP suggests keeping persistence/business operations separate from export formatting. Strategy can isolate interchangeable exporters. I would only introduce that abstraction when multiple formats or change reasons exist; SOLID guides cohesion rather than requiring a class per method.

### What is the difference between refactoring and rewriting?

**How to tackle:** Discuss behavior preservation and risk.

**Answer:** Refactoring changes internal structure while keeping external behavior the same, usually in small test-backed steps. Rewriting replaces implementation and risks losing undocumented behavior. I choose refactoring for incremental improvement and use a rewrite only when constraints justify the additional migration and parity risk.

### When would you use Strategy?

**How to tackle:** Identify varying algorithm and stable contract.

**Answer:** I use Strategy when multiple algorithms share a contract and can be selected independently, such as different pricing or export policies. It makes extension and testing clearer. For one tiny conditional with no likely variation, a strategy hierarchy is unnecessary complexity.

### Explain dependency inversion.

**How to tackle:** Distinguish source-level dependency from runtime wiring.

**Answer:** High-level policy should depend on a stable abstraction rather than concrete low-level detail. Runtime dependency injection supplies an implementation. For example, a service can depend on a notification port rather than directly constructing an SMTP client, allowing tests and alternate adapters.

### How do you refactor safely?

**How to tackle:** Mention baseline, incremental changes, and observable behavior.

**Answer:** I first identify expected behavior and add or run tests that capture it. Then I make one small structural change at a time, run focused tests, and review the diff. If behavior changes intentionally, I document and test that change separately from the refactor.

## Visual model: introduce a Strategy only when behavior varies

```mermaid
flowchart LR
    C[Controller] --> S[Employee service]
    S --> P[Sort policy interface]
    P --> N[Name sort strategy]
    P --> D[Department sort strategy]
    P --> H[Hire-date sort strategy]
```

The service depends on a stable policy rather than knowing every algorithm's details. If the application has only one sort option, a strategy interface may add more files without adding value.

## Integration walkthrough: refactor filtering without changing behavior

1. Record current behavior with focused tests: allowed filters, default sort, invalid sort, empty result, and pagination.
2. Find duplicated rules and identify whether they represent the same business knowledge or only similar syntax.
3. Extract one cohesive method or strategy behind a small interface only if there are multiple real variants.
4. Keep HTTP parsing in the controller, use-case decisions in the service, and query construction in the repository.
5. Run tests after each small change and compare API responses before/after.
6. Review whether the abstraction reduced coupling or merely moved code; remove speculative abstractions.
7. Document intentional contract changes separately from behavior-preserving refactoring.

## Real-world analogy

SOLID is like designing a service desk so that changing the payment provider does not require rewriting employee search. A design pattern is a reusable layout for a recurring problem, not a feature to add just because the name is familiar. YAGNI asks whether the extra machinery solves a current problem.

### Further reading

- [Refactoring Guru — Design Patterns](https://refactoring.guru/design-patterns)
- [Martin Fowler — Refactoring](https://martinfowler.com/books/refactoring.html)
- [Martin Fowler — Code Smells](https://martinfowler.com/bliki/CodeSmell.html)
- [SOLID principles overview (Microsoft Learn)](https://learn.microsoft.com/en-us/dotnet/architecture/modern-web-apps-azure/architectural-principles) — general design concepts, examples use .NET
- [Effective Java — book details](https://www.oreilly.com/library/view/effective-java/9780134686097/) — Java-specific object and API design reference
