# Stage 2 — Data Queries and JPA Relationships

## Query methods

Spring Data can derive queries from repository method names, for example `findByNameContainingIgnoreCase`. Use derived queries when their meaning remains readable. Use JPQL for object-model queries that need explicit joins or conditions. Use native SQL when database-specific SQL or a feature unavailable in JPQL is justified; native queries increase database coupling.

```java
Page<Employee> findByDepartmentNameIgnoreCase(
    String departmentName, Pageable pageable);
```

JPQL refers to entity and property names, not table and column names:

```java
@Query("select e from Employee e where e.salary >= :minimum")
List<Employee> findAtOrAbove(@Param("minimum") BigDecimal minimum);
```

## Pagination and sorting

`Pageable` packages page number, size, and sorting. A `Page<T>` includes total-count metadata and often triggers a count query; a `Slice<T>` can avoid total-count work when only “has next” is needed.

```java
Pageable pageable = PageRequest.of(
    page, size, Sort.by(Sort.Direction.ASC, "name"));
Page<Employee> result = repository.findAll(pageable);
```

Validate page sizes and sort fields at the API boundary. Never concatenate untrusted input into SQL or JPQL. Large offsets can become costly; keyset pagination may be appropriate for deep, sequential browsing.

## Filtering, streams, and DTO mapping

Keep filtering in the database when it materially reduces rows returned. Streams are useful for in-memory transformation, such as converting a page's entities to response DTOs. Avoid loading an unbounded table into memory and filtering it in Java.

```java
Page<EmployeeResponse> response = employees.map(EmployeeMapper::toResponse);
```

## Relationship mapping

A relational foreign key belongs in a table. In a one-to-many / many-to-one relationship, the `@ManyToOne` side normally owns the foreign key.

```java
// Employee owns department_id.
@ManyToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "department_id", nullable = false)
private Department department;

// Department is the inverse side.
@OneToMany(mappedBy = "department")
private List<Employee> employees = new ArrayList<>();
```

- `mappedBy` points to the owning-side Java property; it is not a column name.
- Keep both sides consistent in helper methods when the in-memory graph needs both directions.
- Use `FetchType.LAZY` intentionally and load relationships required for a response within the service transaction.
- `cascade` propagates selected entity operations. Use it only when the child lifecycle truly belongs to the parent. Cascade is not the same as database `ON DELETE CASCADE`.
- Orphan removal deletes a child removed from a parent's collection; use it only when removal means deletion.

## JSON and entity relationships

Returning bidirectional entities directly can cause recursion and accidental data exposure. DTO mapping is generally clearer than relying on Jackson relationship annotations. If entity serialization is unavoidable, understand `@JsonManagedReference` / `@JsonBackReference` or identity-based serialization, but do not use JSON annotations to hide a broken API boundary.

## Common mistakes

- Assuming a derived method's property path matches a database column name.
- Applying pagination to a collection fetch join without checking generated SQL and provider behavior.
- Choosing eager relationships to “fix” a missing-data bug; this can load far more than needed.
- Cascading remove from a parent that should not own child deletion.
- Treating Java streams as a substitute for database filtering.

## Employee Management practice

Add a paged employee search by department and name. Confirm that page and sort parameters are bounded. Return a DTO with the department name, and observe SQL to confirm the query does not create an N+1 pattern.

## Interview questions

### What is the owning side of a JPA relationship?

**How to tackle:** Connect ORM ownership to the foreign-key update.

**Answer:** The owning side is the mapping that controls the relationship's foreign-key update. In a typical `Employee` many-to-one `Department` mapping, `Employee.department` owns `department_id`; the inverse `Department.employees` uses `mappedBy = "department"`. Updating only the inverse collection may not persist the association as expected.

### What does `mappedBy` mean?

**How to tackle:** Clarify that it names the Java association property on the owning side.

**Answer:** `mappedBy` declares that this association is inverse and points to the property that owns the relationship. In `Department.employees`, `mappedBy = "department"` refers to `Employee.department`, not the `department_id` database column.

### When would you use JPQL versus native SQL?

**How to tackle:** Compare abstraction, portability, and capability.

**Answer:** JPQL is expressed in terms of entities and is usually more portable across databases. Native SQL gives direct access to vendor-specific features or highly tuned queries but ties the code more closely to a database. I start with derived queries or JPQL and use native SQL when there's a measured or functional reason.

### What is the difference between `Page` and `Slice`?

**How to tackle:** Focus on total-count metadata and its cost.

**Answer:** `Page` carries total elements/pages, which commonly requires a count query. `Slice` only indicates whether another slice exists, avoiding the total count when the UI does not need it. The choice should reflect the client's pagination needs and query cost.

### Why is lazy loading commonly preferred?

**How to tackle:** Mention deferred work and the need for explicit fetch plans.

**Answer:** Lazy loading avoids loading relationships that an operation does not use, reducing unnecessary database and memory work. It also requires relationships to be fetched while the persistence context is available. The solution is an explicit query/fetch plan or DTO, not indiscriminately switching everything to eager.

### What does cascade mean in JPA?

**How to tackle:** Distinguish entity-operation propagation from database constraints.

**Answer:** Cascade propagates certain entity lifecycle operations from one associated entity to another, such as persisting a new child with its parent. It should reflect lifecycle ownership. It is not the same as a database cascade constraint and should not be enabled broadly by default.

## Real-world flow: list employees with department names

The employee list screen needs 25 rows, sorted by name, and a department label. The database should return only the requested page, and the response should not trigger one department query per row.

```mermaid
flowchart LR
    UI[Employee list screen] -->|page, size, sort| C[REST controller]
    C --> S[Service]
    S --> Q[Repository query with fetch plan]
    Q -->|bounded SQL result| DB[(Database)]
    DB --> Q
    Q --> DTO[Map page to response DTOs]
    DTO --> UI
```

### Integrate queries and relationships

1. Decide the response fields and filters from the UI use case; do not start with `findAll()` on an unbounded table.
2. Accept page, size, sort, and filter parameters in the controller. Validate maximum page size and allowlist sort fields.
3. Pass `Pageable` and filters to a repository method. Use a derived query for simple conditions, JPQL for explicit entity queries, or native SQL only for a clear need.
4. Choose a fetch plan for the response: projection/DTO query for lists, `JOIN FETCH` or `@EntityGraph` for a specific entity read.
5. Map to DTOs inside the service boundary and preserve page metadata.
6. Inspect generated SQL for query count and pagination behavior; specifically test multiple employees referencing departments.
7. Add database constraints for foreign keys and uniqueness even if request validation already checks input.

### Real-world analogy

A foreign key is like an order form referring to an existing customer number: the database refuses a reference to a nonexistent customer. `mappedBy` is like saying “this side describes the relationship, but the employee row is where the department number is recorded.” A fetch plan is an order pick-list: fetch only the fields/relations needed for this screen.

### Important terms

| Term | Meaning |
| --- | --- |
| Cardinality | How many rows can relate: one-to-one, one-to-many, many-to-many. |
| Owning side | JPA association that controls the foreign-key update. |
| Derived query | Repository query generated from a method name. |
| JPQL | Query language over entities and their properties, not physical table names. |
| Projection | Query result containing selected fields rather than a full entity graph. |
| N+1 | One collection query followed by one query per returned row for a relationship. |
| Keyset pagination | Continue after a stable last-seen key instead of skipping a large offset. |

### Further reading

- [Spring Data JPA Reference](https://docs.spring.io/spring-data/jpa/reference/)
- [Spring Data JPA — Query Methods](https://docs.spring.io/spring-data/jpa/reference/jpa/query-methods.html)
- [Hibernate ORM User Guide](https://docs.jboss.org/hibernate/orm/current/userguide/html_single/Hibernate_User_Guide.html)
- [Jakarta Persistence specification](https://jakarta.ee/specifications/persistence/)
- [PostgreSQL — Constraints](https://www.postgresql.org/docs/current/ddl-constraints.html)
