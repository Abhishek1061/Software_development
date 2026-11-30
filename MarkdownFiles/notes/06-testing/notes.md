# Stage 6 — Testing Fundamentals

## Test levels and scope

- **Unit test:** tests a small unit in isolation, commonly a service with mocked collaborators.
- **Slice test:** loads a focused Spring layer, such as MVC via `@WebMvcTest` or persistence slices.
- **Integration test:** verifies collaborating components, often with a real application context and database.
- **End-to-end test:** exercises a user-visible flow across deployed or near-production components.

Choose the smallest test that provides confidence for the behavior. A large number of context-starting tests can be slow and brittle.

## JUnit 5

Common lifecycle annotations include `@Test`, `@BeforeEach`, `@AfterEach`, and `@ParameterizedTest`. Assertions should make the expected behavior and failure clear. Use parameterized tests for a meaningful set of input/output cases, not simply to compress unrelated tests.

Arrange–Act–Assert:

```java
@Test
void missingEmployeeRaisesNotFound() {
    when(repository.findById(99L)).thenReturn(Optional.empty());

    assertThrows(ResourceNotFoundException.class,
        () -> service.getEmployee(99L));

    verify(repository).findById(99L);
}
```

## Mockito

- A **mock** is a test double whose interactions can be configured and verified.
- A **stub** supplies a response for a call.
- `when(...).thenReturn(...)` configures a result.
- `thenThrow(...)` configures failure.
- `verify(...)` checks an interaction when that interaction is part of the behavior.
- `@InjectMocks` asks Mockito to inject mocks into a test subject; explicit construction is often clearer for simple classes.

Avoid overspecifying implementation calls. Test externally meaningful outcomes and interactions only when they matter, such as verifying an external payment is not sent after validation fails.

## Spring MVC and MockMvc

`@WebMvcTest` loads MVC components without the full application. MockMvc sends simulated HTTP requests through Spring MVC routing, binding, validation, and exception handling.

Test:

- status and response body;
- request validation;
- missing-resource mapping;
- serialization and headers;
- authorization rules if included in the slice.

## Spring Boot integration tests

`@SpringBootTest` loads a broad application context and is appropriate when wiring or real component interaction is the subject. It is slower than a unit test. Isolate test data and external dependencies. Testcontainers can run real database/broker images in disposable containers when Docker and project dependencies support it; it improves fidelity but adds runtime/environment cost.

## Isolation and cleanup

Tests should be deterministic and independent. Avoid relying on execution order, current time, shared mutable fixtures, or production-like external services. Use transactions/rollback where suitable, explicit cleanup, unique test data, and controlled clocks where timing is part of behavior.

## Testing transactions and persistence

A test annotated `@Transactional` may roll back at the end, but that can hide commit-time behavior. Flush when needed to surface SQL/constraint errors; clear the persistence context before verifying database state so the assertion does not read only from the first-level cache.

## Interview questions

### Unit versus integration test?

**How to tackle:** Compare scope, dependencies, speed, and confidence.

**Answer:** A unit test isolates one unit and is fast, useful for business branches. An integration test verifies real components working together, such as Spring wiring and database mappings, and gives more integration confidence at higher cost. I use both for distinct risks rather than replacing one with the other.

### What makes a good test?

**How to tackle:** Discuss behavior, determinism, readability, and diagnostic value.

**Answer:** A good test has a clear behavior-oriented name, controlled inputs, a meaningful assertion, and repeatable results. It fails for the defect it is meant to catch and gives a useful message without depending on incidental implementation details.

### Mock or real database?

**How to tackle:** Match the test double to the risk.

**Answer:** Mock a repository when testing service decisions in isolation. Use a real test database or Testcontainers when validating SQL, mappings, constraints, or database-specific behavior. A mock cannot prove the generated query or schema works.

### Why use Arrange–Act–Assert?

**How to tackle:** Explain how the structure improves comprehension.

**Answer:** It separates setup, the operation under test, and the expected outcome. This makes the test's purpose easier to review and failures easier to diagnose. The structure is a guideline, not a reason to create large or repetitive setup.

### Why might a transactional test miss a database problem?

**How to tackle:** Mention test rollback and deferred SQL/flush.

**Answer:** A test transaction may roll back automatically, and JPA can defer SQL until flush or commit. A test may therefore pass without executing a constraint-violating statement. Explicitly flush and verify behavior against the intended database when commit-time behavior matters.

### What is the test pyramid?

**How to tackle:** Describe a balance rather than an absolute ratio.

**Answer:** It is a strategy to have many fast focused tests, fewer integration tests, and a smaller number of end-to-end tests. The rationale is that broad tests are slower and harder to diagnose. The exact ratio depends on system risks and architecture.

## Visual model: choose a test by the risk

```mermaid
flowchart BT
    U[Unit: service decisions, fast, mocked collaborators]
    S[Slice: Spring MVC/JPA boundary]
    I[Integration: real wiring and database behavior]
    E[End-to-end: user-visible system flow]
    U --> S --> I --> E
```

The pyramid is a guide to feedback cost, not a required test-count formula. Use a test at the narrowest level that can prove the behavior.

## Integration walkthrough for Employee Management

1. **Service unit test:** instantiate `EmployeeService` with mocked repositories; test a successful mapping, missing resource, and validation/domain rule. Do not start Spring for plain business logic.
2. **MVC slice:** use `@WebMvcTest(EmployeeController.class)` and MockMvc; mock the service; verify JSON binding, `@Valid`, HTTP status, and global error response.
3. **Persistence integration:** use the project database or a disposable Testcontainers PostgreSQL instance; save/query entities and verify relationship mappings, constraints, and generated queries.
4. **Full application integration:** use `@SpringBootTest` for selected wiring/workflow tests, not for every method.
5. Keep fixtures deterministic; isolate data with rollback or cleanup. If testing commit behavior, force a flush and verify in a fresh persistence context/transaction.
6. Run targeted tests first (`mvn -Dtest=... test`), then the complete Maven suite before a release.

## Real-world analogy

A unit test checks one component on a workbench. A slice test checks one department's assembly line. An integration test checks that the pieces fit together. An end-to-end test checks that a real user can complete the whole process. Each catches a different class of defect; no one level proves everything.

### Further reading

- [JUnit 5 User Guide](https://junit.org/junit5/docs/current/user-guide/)
- [Mockito documentation](https://javadoc.io/doc/org.mockito/mockito-core/latest/org/mockito/Mockito.html)
- [Spring Boot — Testing](https://docs.spring.io/spring-boot/reference/testing/index.html)
- [Spring Framework — MockMvc](https://docs.spring.io/spring-framework/reference/testing/mockmvc.html)
- [Testcontainers documentation](https://java.testcontainers.org/)
