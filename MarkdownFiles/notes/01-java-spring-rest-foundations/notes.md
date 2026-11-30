# Stage 1 — Java, Spring Boot, and REST Foundations

## What this stage is about

Build a small HTTP application whose responsibilities are separated cleanly: the controller handles HTTP, the service implements application rules, the repository accesses persistence, and entities model persisted state. DTOs define the public API shape.

## Java building blocks

- A **class** defines state and behavior; an **object** is an instance of a class.
- A **field** stores object state. A **constructor** establishes initial state.
- **Encapsulation** keeps state changes behind methods and invariants.
- A **package** groups related types and provides a namespace.
- Prefer constructor injection for required dependencies: dependencies are explicit, can be `final`, and are easy to replace in tests.

```java
@Service
public class DepartmentService {
    private final DepartmentRepository repository;

    public DepartmentService(DepartmentRepository repository) {
        this.repository = repository;
    }
}
```

## Spring Boot and dependency injection

Spring Boot configures an application from its dependencies and configuration. It creates and manages application objects called **beans**. Dependency injection supplies a bean's dependencies instead of requiring it to construct them itself.

- `@SpringBootApplication` enables component scanning and auto-configuration.
- `@RestController` marks a controller whose return values are written as response bodies.
- `@Service` communicates application/business responsibility.
- `@Repository` marks persistence responsibility and participates in persistence exception translation.
- Constructor injection is preferred over field injection for required dependencies.

Auto-configuration is conditional convenience, not magic: inspect the dependency tree, application properties, and startup logs when behavior is unexpected.

## Layered request flow

```text
HTTP client -> Controller -> Service -> Repository -> JPA/Hibernate -> Database
HTTP client <- JSON response <- DTO <- Service <- Entity <- Database
```

- **Controller:** maps HTTP input/output, status, headers, and request validation.
- **Service:** coordinates business operations and transaction boundaries.
- **Repository:** expresses persistence operations.
- **Entity:** persistence model managed by JPA.
- Keep business rules out of controllers and SQL details out of controllers.

## Spring Data JPA CRUD

`JpaRepository<Entity, IdType>` provides common operations such as `save`, `findById`, `findAll`, and `delete`. `findById` returns `Optional<T>` because a row may not exist; handle that explicitly.

```java
Employee employee = repository.findById(id)
    .orElseThrow(() -> new ResourceNotFoundException("Employee not found: " + id));
```

`@Entity` marks a JPA entity, `@Id` identifies its primary key, and `@GeneratedValue` configures ID generation. The Java type of an ID should match the database model and repository generic type.

## DTOs, mapping, and validation

An entity represents persistence; a **DTO** represents data crossing an application boundary. Separate request and response DTOs to avoid exposing persistence details, accepting client-controlled IDs/relations accidentally, or making API compatibility depend on schema changes.

```java
public record EmployeeRequest(
    @NotBlank String name,
    @Email @NotBlank String email,
    @Positive BigDecimal salary,
    @NotNull Long departmentId
) {}
```

Place `@Valid` on a controller argument to trigger Bean Validation:

```java
@PostMapping
public ResponseEntity<EmployeeResponse> create(@Valid @RequestBody EmployeeRequest request) {
    EmployeeResponse created = service.create(request);
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
}
```

Map deliberately between request DTO, entity, and response DTO. Do not bind arbitrary client JSON directly onto a persistence entity.

## HTTP responses and exception handling

Use HTTP status codes to describe the outcome: `200 OK` for a successful response with content, `201 Created` for successful creation, `204 No Content` for success without a body, `400 Bad Request` for invalid input, `404 Not Found` for absent resources, and `500 Internal Server Error` for unexpected server faults.

`@ControllerAdvice` with `@ExceptionHandler` centralizes exception-to-HTTP mapping. Return a consistent error representation without leaking stack traces, SQL, or secrets. Resource absence is usually represented by a specific domain exception and mapped to 404.

## Common mistakes

- Returning JPA entities directly and accidentally exposing fields or relationships.
- Putting business logic in a controller or returning a success response after a failed operation.
- Calling `Optional.get()` without checking presence.
- Returning 200 for every outcome.
- Using field injection, making dependencies less explicit and harder to test.
- Treating validation as a replacement for database constraints.

## Employee Management practice

Trace one create request through controller, DTO validation, service, repository, entity persistence, and response mapping. Add one invalid-input test and one not-found test. Be able to explain what each layer owns.

## Interview questions

### Why use a layered architecture?

**How to tackle:** Name the responsibility boundary, then explain the testability and change-isolation benefit. Mention that layers should not become ceremony.

**Answer:** Controllers translate HTTP; services coordinate business rules; repositories handle persistence. This separation makes business behavior testable without HTTP or a database and avoids coupling the API directly to persistence. I keep the architecture as small as the application needs rather than creating layers with no responsibility.

### What is dependency injection, and why prefer constructor injection?

**How to tackle:** Contrast who constructs dependencies, then state constructor injection's practical guarantees.

**Answer:** Dependency injection lets the container provide a class's collaborators. Constructor injection makes required dependencies explicit, supports immutable `final` fields, and allows plain unit tests to instantiate the class with fakes or mocks. It also fails fast if a required dependency is missing.

### Why use DTOs instead of returning entities?

**How to tackle:** Cover API stability, exposure, and persistence coupling.

**Answer:** DTOs define the data contract independently from the database model. They prevent accidental exposure of internal fields and control which values clients may submit. They also let the persistence model evolve without requiring the same API change.

### What does `@Valid` do?

**How to tackle:** Explain where validation occurs and what happens on failure.

**Answer:** `@Valid` asks Spring MVC to validate the bound request object using its Bean Validation constraints. If constraints fail, Spring raises a validation exception that can be translated centrally into a 400 response. It validates input shape and rules, but database constraints are still needed for integrity under concurrent writes.

### How should a missing resource be handled?

**How to tackle:** Describe explicit optional handling and API mapping.

**Answer:** Treat absence as an expected domain outcome: use `orElseThrow` with a specific not-found exception, then map it centrally to HTTP 404. This avoids unsafe `Optional.get()` and keeps controller error behavior consistent.

### What does Spring Data JPA provide?

**How to tackle:** Separate repository abstraction from the ORM.

**Answer:** Spring Data JPA creates repository implementations for common persistence operations and derived queries. JPA defines the persistence API and mapping model; Hibernate is commonly the JPA provider that performs ORM work. Spring Data reduces boilerplate but does not remove the need to understand SQL or query behavior.

## Real-world flow: register a new employee

Imagine HR submits a new employee form. The browser sends JSON; the application validates the request, checks the department, stores the record, and returns a safe representation.

```mermaid
sequenceDiagram
    actor HR as HR user
    participant UI as Web client
    participant C as EmployeeController
    participant S as EmployeeService
    participant R as EmployeeRepository
    participant DB as Relational database
    HR->>UI: Submit employee form
    UI->>C: POST /api/v1/employees (JSON)
    C->>C: Bind DTO and validate
    C->>S: create(request)
    S->>R: Load department and save employee
    R->>DB: SQL operations
    DB-->>R: Persisted row
    R-->>S: Employee entity
    S-->>C: Employee response DTO
    C-->>UI: 201 Created + JSON
```

### Integrate this into the project

1. Define a request DTO containing only client-writable values; use a department ID rather than accepting a nested entity.
2. Add constraints to that DTO and put `@Valid` on the controller body parameter.
3. Keep the route thin: delegate to a service and return the documented status code.
4. In the service, load the department explicitly and throw a not-found exception if it is absent.
5. Construct/update the entity and save it through the repository; map the result to a response DTO.
6. Map expected errors centrally, then test invalid input, missing department, successful creation, and response fields.
7. Verify by sending the HTTP request and checking both the response and persisted database row.

### Important terms in context

| Term | Plain-language meaning |
| --- | --- |
| Bean | An object whose lifecycle and dependencies are managed by Spring. |
| Dependency injection | Supplying an object's collaborators instead of constructing them inside it. |
| DTO | A deliberately shaped object used to transfer data across an application boundary. |
| Entity | A Java object mapped to persisted relational data. |
| ORM | Object-relational mapping; maps objects and relationships to tables and SQL. |
| Validation boundary | The point where untrusted input is checked before application rules use it. |
| Exception translation | Converting an internal failure into a stable API error contract. |

### Further reading

- [dev.java — Java learning tutorials](https://dev.java/learn/)
- [Spring Boot Reference](https://docs.spring.io/spring-boot/reference/)
- [Spring Framework — Dependency Injection](https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-collaborators.html)
- [Spring Data JPA Reference](https://docs.spring.io/spring-data/jpa/reference/)
- [Jakarta Bean Validation specification](https://jakarta.ee/specifications/bean-validation/)
