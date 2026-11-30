# Stages 3 and 7 — Transactions and Hibernate Internals

## What a transaction guarantees

A transaction groups operations into one logical unit. ACID describes the intended guarantees:

- **Atomicity:** all work commits or none does.
- **Consistency:** constraints and business invariants remain valid.
- **Isolation:** concurrent operations do not observe invalid intermediate states, according to the chosen isolation level.
- **Durability:** committed data survives process or machine failure, subject to the database's durability configuration.

## Spring `@Transactional`

Put a transaction around a service-level business operation, not around an entire web request by default.

```java
@Service
public class EmployeeService {
    private final EmployeeRepository employees;
    private final DepartmentRepository departments;

    public EmployeeService(EmployeeRepository employees,
                           DepartmentRepository departments) {
        this.employees = employees;
        this.departments = departments;
    }

    @Transactional
    public EmployeeResponse create(EmployeeRequest request) {
        Department department = departments.findById(request.departmentId())
            .orElseThrow(() -> new ResourceNotFoundException("Department not found"));
        Employee employee = new Employee(request.name(), request.email(), department);
        return EmployeeMapper.toResponse(employees.save(employee));
    }

    @Transactional(readOnly = true)
    public EmployeeResponse get(long id) {
        return employees.findById(id)
            .map(EmployeeMapper::toResponse)
            .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));
    }
}
```

Spring usually applies transactions using AOP proxies. Calls entering through the proxy start, join, or configure a transaction. Self-invocation (`this.otherTransactionalMethod()`) bypasses the proxy; moving the operation to another bean or placing the boundary on the externally invoked method is generally clearer.

### Commit, flush, and rollback

- **Commit** makes the transaction's changes durable according to database guarantees.
- **Flush** synchronizes pending persistence-context changes to the database; it is not a commit.
- Spring's default rollback rules roll back for unchecked `RuntimeException` and `Error`, but not for checked exceptions.
- Configure `rollbackFor` when checked failures must roll back; avoid catching an exception and silently returning success.
- A transaction may be marked rollback-only even if an exception is later caught, causing an unexpected rollback at commit.

```java
@Transactional(rollbackFor = IOException.class)
public void importEmployees() throws IOException {
    // Changes and the checked failure belong to the same unit of work.
}
```

### Propagation

- `REQUIRED` (default): join the current transaction or create one.
- `REQUIRES_NEW`: suspend the current transaction and create an independent transaction. The inner operation can commit even if the outer one later rolls back.
- `SUPPORTS`: join if one exists, otherwise run without one.
- `MANDATORY`: require an existing transaction.
- `NOT_SUPPORTED`: suspend an existing transaction and run without one.
- `NEVER`: fail if a transaction exists.
- `NESTED`: use a savepoint where supported by the transaction manager/database.

Use `REQUIRED` for most business operations. `REQUIRES_NEW` has real independent-commit semantics and may require another database connection; it is not a general “stronger transaction” setting.

### Isolation and concurrent anomalies

The database and transaction manager determine actual support and defaults. Common levels:

- `READ_UNCOMMITTED`: may allow dirty reads.
- `READ_COMMITTED`: reads committed data; repeated reads may see changes committed by other transactions.
- `REPEATABLE_READ`: protects repeated reads of a row in database-specific ways; phantom behavior varies by implementation.
- `SERIALIZABLE`: strongest serial-like behavior, potentially with reduced concurrency or retryable serialization failures.

Anomalies include dirty reads (reading uncommitted changes), non-repeatable reads (same row changes between reads), phantom reads (new matching rows appear), and lost updates (a stale write overwrites a concurrent write). Isolation names do not guarantee identical implementation across vendors. Choose an isolation level based on a specific invariant, database semantics, and measured need.

```java
@Transactional(isolation = Isolation.READ_COMMITTED)
public void updateEmployee(long id) { /* ... */ }
```

## JPA entity state and persistence context

An entity transitions through:

- **Transient/new:** created in Java, not yet managed.
- **Managed:** tracked by the current persistence context.
- **Detached:** was managed but is no longer tracked by that context.
- **Removed:** managed and scheduled for deletion.

The persistence context (Hibernate's first-level cache) holds one managed representation per entity identity within that context, tracks changes, and writes them on flush. It normally lives for the transaction in a service-oriented application.

### Dirty checking

Changing a managed entity is enough; Hibernate detects the change at flush/commit:

```java
@Transactional
public void rename(long id, String newName) {
    Employee employee = employees.findById(id).orElseThrow();
    employee.setName(newName);
    // Hibernate issues UPDATE during flush; calling save is not required for a managed entity.
}
```

`save` is useful for new or detached objects and for repository consistency, but it does not mean “commit now.” For a detached object, JPA merge copies state into a managed instance; the object returned from `save` may be that managed instance.

### First- and second-level cache

- The **first-level cache** is the persistence context; it is enabled and scoped to that context.
- The **second-level cache** is optional, shared by sessions within a persistence unit, and requires explicit provider/configuration choices. It is not automatically a source of truth for mutable data.
- Query caches are a separate provider feature. Cache invalidation and consistency must be considered.

## Fetching, open-in-view, and DTOs

`LAZY` defers relationship loading; `EAGER` requires eager availability but does not guarantee one SQL join. Prefer lazy mappings plus operation-specific fetch plans.

With `spring.jpa.open-in-view=false`, the persistence context is not kept open through response rendering. This surfaces accidental lazy access outside the service boundary and encourages DTO mapping.

`LazyInitializationException` occurs when code tries to initialize an unfetched proxy/collection after the persistence context closes. Solve by mapping to a DTO inside the transaction, using a projection, or explicitly fetching needed data. Re-enabling open-in-view can hide unplanned SQL and should not be the default fix.

### `JOIN FETCH` and entity graphs

```java
@Query("""
    select e from Employee e
    join fetch e.department
    where e.id = :id
    """)
Optional<Employee> findByIdWithDepartment(@Param("id") long id);
```

`@EntityGraph(attributePaths = "department")` provides another way to request a fetch plan. Be cautious with collection fetch joins plus pagination: joins multiply result rows and can produce incorrect or in-memory pagination depending on provider/version.

### DTO projections

Fetch only fields required by a read path, especially for list endpoints:

```java
public record EmployeeSummary(long id, String name, String departmentName) {}

@Query("""
    select new com.example.EmployeeSummary(e.id, e.name, d.name)
    from Employee e join e.department d
    """)
List<EmployeeSummary> findSummaries();
```

## N+1 queries

N+1 means one query loads a collection of parent rows and then one additional query per row loads a relationship. Detect it with SQL logging, Hibernate statistics, a profiler, or a test that counts statements. Fix the specific access path with a join fetch, entity graph, batch fetching, or projection; do not make every relation eager.

## Locking

- **Optimistic locking:** `@Version` detects conflicting updates and raises an optimistic-lock failure; callers may need to retry or report a conflict.
- **Pessimistic locking:** database locks rows, for example `PESSIMISTIC_WRITE`; this reduces concurrent access and can deadlock.
- Keep transactions short, acquire locks consistently, and handle deadlock/serialization failures deliberately.

## Employee Management exercises

1. Add an integration test proving a runtime exception rolls back an update.
2. Compare checked-exception behavior with and without `rollbackFor`.
3. Update a managed entity without `save`; verify the resulting SQL and persisted value.
4. Map employee and department data to a DTO inside the transaction with open-in-view disabled.
5. Observe list-query SQL, identify an N+1, and fix that query only.
6. Add a `@Version` field only if the project needs concurrent-update detection; test stale writes.

## Interview questions

### Where should `@Transactional` go?

**How to tackle:** Start from the business unit of work and mention proxy-based behavior.

**Answer:** Usually on public service operations that define a business unit of work. The controller handles HTTP and the repository handles persistence details. Spring commonly applies the annotation through a proxy, so self-invocation does not cross the proxy and does not apply a new transactional setting.

### What is the difference between flush and commit?

**How to tackle:** Explain synchronization versus final transaction outcome.

**Answer:** Flush sends pending persistence-context changes to the database within the current transaction. Commit completes the transaction. A flushed update can still be rolled back before commit.

### What are Spring's default rollback rules?

**How to tackle:** Name unchecked and checked cases, then the explicit override.

**Answer:** By default, Spring rolls back for `RuntimeException` and `Error`, not checked exceptions. `rollbackFor` can add checked exception types to rollback rules. I avoid swallowing an exception if the transaction should fail.

### What is propagation `REQUIRES_NEW` for?

**How to tackle:** Explain suspension and independent commit, then warn about consequences.

**Answer:** It suspends the current transaction and starts a separate one. The inner transaction can commit even if the outer transaction rolls back. That can be appropriate for independently durable audit work, but it changes business semantics and consumes additional resources.

### What is dirty checking?

**How to tackle:** Describe managed entity tracking and flush timing.

**Answer:** JPA providers track managed entity state in the persistence context. When a managed object's state changes, the provider detects the difference and issues SQL during flush, often at transaction commit. It avoids explicit update calls for every field change.

### What causes `LazyInitializationException`?

**How to tackle:** Explain proxy, persistence-context lifecycle, and a clean fix.

**Answer:** Code accesses an unfetched lazy association after its persistence context has closed. I load the required relationship inside the service transaction and return a DTO or use a query-specific fetch plan. I avoid turning every mapping eager or using open-in-view to hide the boundary.

### How do you find and solve N+1?

**How to tackle:** Give a measurable detection and targeted remedy.

**Answer:** I inspect SQL logs/statistics or a profiler and count statements for the relevant request. If one query loads N employees followed by N department selects, I use a fetch join, entity graph, batch fetching, or projection appropriate to that endpoint, then verify the statement count and result semantics.

### Optimistic versus pessimistic locking?

**How to tackle:** Compare conflict detection to prevention and state trade-offs.

**Answer:** Optimistic locking uses a version to detect that another transaction changed the row; it suits low-contention workflows and avoids holding locks during the read. Pessimistic locking acquires database locks and is useful when conflicts are likely and a critical section must be protected, but it reduces concurrency and raises deadlock risk.

### What does `readOnly = true` mean?

**How to tackle:** Separate an intent/optimization hint from an authorization guarantee.

**Answer:** It marks a transaction as read-oriented and can influence provider or database optimizations. It is not universally a hard guarantee that writes are rejected. I use it on read service methods for intent and behavior, not as a security boundary.

## Visual model: transaction and persistence context

```mermaid
sequenceDiagram
    actor Client
    participant C as Controller
    participant P as Spring transaction proxy
    participant S as Service
    participant PC as Persistence context
    participant DB as Database
    Client->>C: Update employee
    C->>P: Invoke service method
    P->>DB: Begin transaction
    P->>S: Run method
    S->>PC: Load managed Employee
    PC->>DB: SELECT
    S->>PC: Change employee.name
    Note over PC: Dirty checking records state change
    S-->>P: Return successfully
    P->>PC: Flush pending changes
    PC->>DB: UPDATE
    P->>DB: COMMIT
    P-->>C: Return result
```

If the service throws an unchecked exception before commit, the proxy requests rollback. If the entity was only changed in memory and no flush occurred, no update is committed. A flush can send SQL and still be rolled back; a commit is the transaction boundary.

## Real-world scenario: money transfer

A transfer debits one account and credits another. The invariant is that both updates happen together; a partial transfer is unacceptable.

```text
HTTP request
  -> validate amount and caller permission
  -> service transaction begins
  -> lock/check source and destination accounts
  -> debit source, credit destination
  -> persist transfer record
  -> commit all changes
       or rollback all changes on failure
```

This is a relational transaction inside one database. Sending email, charging an external payment provider, or publishing to a broker is not automatically part of the same database transaction. Use an outbox/saga or an explicit compensation workflow for cross-system work.

## Practical project integration walkthrough

1. Keep each create/update/delete business operation in a service method annotated `@Transactional`; mark read operations `readOnly = true`.
2. Load an existing entity inside the transaction, mutate the managed entity, and observe dirty checking. Do not rely on `save()` to mean commit.
3. Add an integration test that changes a value then throws an unchecked exception; query again in a separate transaction and prove the old value remains.
4. Repeat with a checked exception, then add `rollbackFor` and verify the change in behavior.
5. Use `flush()` and clear/reload in persistence tests when you must prove database behavior instead of reading the same first-level cached object.
6. Turn on SQL logging locally or use Hibernate statistics. Load a list with associated departments and count statements.
7. Fix only the observed access path with a DTO projection, fetch join, or entity graph. Keep `spring.jpa.open-in-view=false` and map DTOs before leaving the service transaction.
8. Add optimistic locking with `@Version` only when concurrent updates need detection; test stale writes and provide a conflict response.

## Real-world analogy and vocabulary

Think of a transaction like a bank transfer envelope: all ledger entries are checked and finalized together, or the envelope is discarded. The **persistence context** is Hibernate's working ledger for managed entities. **Dirty checking** compares the tracked state with the changed state. **Flush** sends pending entries to the database; **commit** makes the transaction final. **Isolation** controls what concurrent envelopes can observe.

### Further reading

- [Spring Framework — Transaction Management](https://docs.spring.io/spring-framework/reference/data-access/transaction.html)
- [Spring Framework — Declarative Transaction Management](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative.html)
- [Spring Data JPA Reference](https://docs.spring.io/spring-data/jpa/reference/)
- [Hibernate ORM User Guide](https://docs.jboss.org/hibernate/orm/current/userguide/html_single/Hibernate_User_Guide.html)
- [PostgreSQL — Transaction Isolation](https://www.postgresql.org/docs/current/transaction-iso.html)
- [Jakarta Persistence specification](https://jakarta.ee/specifications/persistence/)
