# Java Backend Interview Preparation Notes (Day 1 to Current)

## Current Project
**Employee Management System**

---

## Application Architecture

```text
Client (Postman / Angular)
           |
           v
      Controller
           |
           v
        Service
           |
           v
      Repository
           |
           v
   Spring Data JPA
           |
           v
       Hibernate
           |
           v
       Database
```

---

# Phase 1: Core CRUD & Layered Architecture

## Entity

```java
@Entity
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String name;
    private String email;
    private String department;
    private Double salary;
}
```

* **`@Entity`**: Maps a Java class to a database table.
* **`@Id`**: Represents the primary key.
* **`@GeneratedValue`**: Auto-generates primary key IDs.

## Repository

```java
@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Integer> {
}
```

Built-in methods available:
* `findAll()`
* `findById()`
* `save()`
* `deleteById()`
* `existsById()`

## Constructor Injection

```java
private final EmployeeRepository employeeRepository;

public EmployeeService(EmployeeRepository employeeRepository) {
    this.employeeRepository = employeeRepository;
}
```

**Benefits:**
* Easier unit testing (can pass mocks directly)
* Immutability (`final` fields)
* Recommended Spring Boot best practice

---

# Phase 2: DTOs, Validation & Exception Handling

## Data Transfer Objects (DTOs)

### Problem with Returning Entities Directly
Exposing `@Entity` classes directly in API responses can leak sensitive internal fields (like `password` or audit fields) and tightly couples your database schema to your public API contract.

### Request & Response DTOs
* **Request DTO (`EmployeeRequestDto`)**: Receives and validates incoming data from the client.
* **Response DTO (`EmployeeResponseDto`)**: Shapes and returns safe data back to the client.

### DTO Data Flow

```text
Incoming: JSON -> EmployeeRequestDto -> Employee Entity -> Database
Outgoing: Database -> Employee Entity -> EmployeeResponseDto -> JSON Response
```

### Reusable Mapper

```java
private EmployeeResponseDto mapToResponseDto(Employee employee) {
    EmployeeResponseDto dto = new EmployeeResponseDto();
    dto.setId(employee.getId());
    dto.setName(employee.getName());
    dto.setEmail(employee.getEmail());
    dto.setDepartment(employee.getDepartment());
    dto.setSalary(employee.getSalary());
    return dto;
}
```

---

## Validation (`spring-boot-starter-validation`)

```java
public class EmployeeRequestDto {

    @NotBlank
    private String name;

    @NotBlank
    @Email
    private String email;

    @NotBlank
    private String department;

    @NotNull
    @Positive
    private Double salary;
}
```

* **`@NotNull`**: Rejects `null`, allows `""`.
* **`@NotBlank`**: Rejects `null`, `""`, and whitespace `"   "`.
* **`@Email`**: Validates email format (`abc@gmail.com`).
* **`@Positive`**: Accepts values `> 0`, rejects `0` and negative numbers.
* **`@Valid`**: Placed in the Controller (`@Valid @RequestBody EmployeeRequestDto dto`) to trigger validation before the Service layer executes. If validation fails, `MethodArgumentNotValidException` is thrown.

---

## Exception Handling & `ResponseEntity`

### Custom Exception & `Optional`

```java
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
```

Always handle `Optional<Employee>` safely instead of calling `.get()`:

```java
Employee employee = employeeRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
```

### Global Exception Handler (`@ControllerAdvice`)

Centralizes error handling across all controllers and returns a standardized `ErrorResponse` DTO (`timestamp`, `status`, `message`):

```java
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFoundException(ResourceNotFoundException ex) {
        ErrorResponse errorResponse = new ErrorResponse(
                LocalDateTime.now().toString(),
                HttpStatus.NOT_FOUND.value(),
                ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(MethodArgumentNotValidException ex) {
        ErrorResponse errorResponse = new ErrorResponse(
                LocalDateTime.now().toString(),
                HttpStatus.BAD_REQUEST.value(),
                ex.getBindingResult().getFieldError().getDefaultMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }
}
```

### HTTP Status Codes via `ResponseEntity`
* **`200 OK`**: `ResponseEntity.ok(body)` (GET, PUT)
* **`201 CREATED`**: `ResponseEntity.status(HttpStatus.CREATED).body(body)` (POST)
* **`204 NO CONTENT`**: `ResponseEntity.noContent().build()` (DELETE)
* **`400 BAD REQUEST`**: Validation failures
* **`404 NOT FOUND`**: Missing resources
* **`500 INTERNAL SERVER ERROR`**: Unhandled server errors

---

# Phase 3: Pagination, Sorting, Filtering, Searching, Streams & Queries

## Pagination & Sorting

Avoid calling `findAll()` on large tables to prevent high memory usage and slow responses.

```java
public Page<EmployeeResponseDto> getAllEmployees(
        int page, int size, String sortBy, String direction) {

    Sort sort = direction.equalsIgnoreCase("desc")
            ? Sort.by(sortBy).descending()
            : Sort.by(sortBy).ascending();

    Pageable pageable = PageRequest.of(page, size, sort);
    Page<Employee> employeePage = employeeRepository.findAll(pageable);

    return employeePage.map(this::mapToResponseDto);
}
```

`Page<T>` provides metadata: `getContent()`, `getNumber()`, `getSize()`, `getTotalPages()`, `getTotalElements()`.

---

## Filtering & Searching (Derived Query Methods)

Spring Data JPA generates SQL automatically from repository method names:

| Method Signature | Approximate SQL | Purpose |
| :--- | :--- | :--- |
| `findByDepartmentName(String dept)` | `WHERE d.name = ?` | Single relationship-property filter |
| `findByDepartmentNameAndSalary(String dept, Double sal)` | `WHERE d.name = ? AND salary = ?` | Multiple conditions across relationship and salary |
| `findBySalaryGreaterThan(Double sal)` | `WHERE salary > ?` | Comparison filter |
| `findBySalaryBetween(Double min, Double max)` | `WHERE salary BETWEEN ? AND ?` | Range filter |
| `findByName(String name)` | `WHERE name = ?` | Exact search |
| `findByNameContaining(String name)` | `WHERE name LIKE '%?%'` | Partial search (e.g., `"Abhi"` matches `"Abhishek"`, `"Abhijit"`) |

Derived query names must follow the entity relationship path. Because `Employee.department` is a
`Department` entity, filtering by the department name uses `findByDepartmentName(...)`, not
`findByDepartment(...)`.

---

## Java Streams for Collection Processing

```java
List<EmployeeResponseDto> dtos = employeeRepository.findByDepartmentName(department)
        .stream()
        .filter(e -> e.getSalary() > 70000) // Remove unwanted records
        .map(this::mapToResponseDto)        // Transform Entity -> DTO
        .collect(Collectors.toList());
```

---

## JPQL vs. Native SQL

### JPQL (Java Persistence Query Language)
Operates on **Entity names and Java field names**, not database table/column names.

```java
@Query("SELECT e FROM Employee e WHERE e.department.name = :department")
List<Employee> getEmployeesByDepartment(@Param("department") String department);
```

### Native SQL
Operates directly on **database table names and column names**.

```java
@Query(
    value = """
        SELECT *
        FROM employee e
        JOIN department d ON d.id = e.department_id
        WHERE d.name = :department
    """,
    nativeQuery = true
)
List<Employee> findByNativeName(@Param("name") String name);
```

### When to Use Which?
1. **Derived Query**: Simple, readable queries with 1–2 conditions.
2. **JPQL**: Medium complexity, joins across entities, or avoiding overly long method names.
3. **Native SQL**: Complex SQL, database-specific features (window functions), or heavy performance tuning.

---

# Phase 4: JPA Relationships, Fetch Types & Cascade

## One-to-Many / Many-to-One

**Rule:** The **Many** side always owns and stores the **Foreign Key** (`department_id`).

### Parent Side (`Department`)

```java
@Entity
public class Department {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @JsonManagedReference
    @OneToMany(mappedBy = "department", fetch = FetchType.LAZY)
    private List<Employee> employees;
}
```

### Child Side (`Employee`)

```java
@Entity
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;

    @JsonBackReference
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private Department department;
}
```

## Preventing JSON Infinite Recursion
Without protection, serializing `Department` serializes `employees`, which serializes `department`, causing a `StackOverflowError`.
* **`@JsonManagedReference`**: Placed on the parent (`@OneToMany`) side — serialized normally.
* **`@JsonBackReference`**: Placed on the child (`@ManyToOne`) side — omitted during serialization to break the loop.

## DTO Refactor for Relationships
* `EmployeeRequestDto` accepts `private Long departmentId;` instead of a raw `String department`.
* Service fetches `Department` via `departmentService.getDepartmentById(dto.getDepartmentId())` and sets it on `Employee`.
* `EmployeeResponseDto` returns `private String departmentName;` mapped via `employee.getDepartment().getName()`.

---

## Fetch Types vs. Cascade Types

* **FetchType** controls **WHEN** related data is loaded from the database:
  * `FetchType.LAZY`: Loads relationship only when getter is accessed (e.g., `employee.getDepartment()`).
  * `FetchType.EAGER`: Loads relationship immediately with the main entity.
  * **JPA Defaults:** `@ManyToOne` defaults to `EAGER`; `@OneToMany` defaults to `LAZY`.
* **CascadeType** controls **WHAT** persistence actions propagate from parent to child:
  * `CascadeType.PERSIST`: Saving parent saves children.
  * `CascadeType.REMOVE`: Deleting parent deletes children.
  * `CascadeType.ALL`: Propagates all operations (`PERSIST`, `MERGE`, `REMOVE`, `REFRESH`, `DETACH`).

---

# Phase 5: Transaction Boundaries (Introduction Only)

`@Transactional` has now been applied at the service layer to define database operation boundaries:

```java
@Transactional
public EmployeeResponseDto createEmployee(EmployeeRequestDto employeeDto) {
    // Write operation
}

@Transactional(readOnly = true)
public EmployeeResponseDto getEmployeeById(Integer id) {
    // Read operation
}
```

The `readOnly = true` option communicates that a method should not modify data. It is useful for
read operations and can allow a persistence provider or database to optimize execution.

This basic usage is distinct from the deeper transaction topic. Not yet covered or concluded:

* Transaction propagation
* Isolation levels
* Checked versus unchecked rollback behavior
* JPA entity lifecycle states
* Dirty checking
* `LazyInitializationException`
* DTO projections and `JOIN FETCH`
* The N+1 query problem

Open-in-view is disabled in `application.properties` (`spring.jpa.open-in-view=false`) so lazy
relationships are not silently resolved during web-layer serialization.

---

## Current Checkpoint
* ✅ Phases 1–3 Complete
* ✅ Phase 4 Relationships, Fetch Types & Cascade Complete
* 🔄 Phase 5 Basic Service Transaction Boundaries In Progress
* ➡️ **Immediate Next Topic:** Propagation, Isolation, Commit/Rollback, Dirty Checking, `LazyInitializationException`, and the `N+1` Query Problem.