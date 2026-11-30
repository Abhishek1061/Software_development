# Stage 8 — Database Engineering and SQL Mastery

## Relational modeling

An ER model identifies entities, attributes, relationships, and cardinality. A primary key uniquely identifies a row. A foreign key enforces a reference to another row. Unique, not-null, check, and foreign-key constraints make important invariants enforceable at the database boundary.

Typical relationship patterns:

- **One-to-one:** foreign key with a unique constraint, or shared primary key.
- **One-to-many / many-to-one:** foreign key on the many-side table.
- **Many-to-many:** join table with foreign keys, usually a composite or surrogate primary key.

Use explicit constraints and name them consistently so violations can be understood and migrations are manageable.

## Normalization and denormalization

- **1NF:** each cell holds a single value at the chosen model level; rows are identifiable.
- **2NF:** non-key attributes depend on the whole candidate key (relevant for composite keys).
- **3NF:** non-key attributes depend on the key, not on other non-key attributes.

Normalization reduces update anomalies and duplicated facts. Denormalization intentionally duplicates or precomputes data to improve a measured read path, at the cost of more complex writes and consistency. It should be supported by profiling and an explicit consistency strategy.

## SQL query fundamentals

```sql
SELECT d.name, COUNT(e.id) AS employee_count
FROM department d
LEFT JOIN employee e ON e.department_id = d.id
GROUP BY d.id, d.name
HAVING COUNT(e.id) >= 1
ORDER BY employee_count DESC;
```

- `INNER JOIN` returns matching row pairs.
- `LEFT JOIN` retains left-side rows with nulls for missing right-side matches.
- `GROUP BY` aggregates rows; `HAVING` filters groups after aggregation.
- Subqueries can express membership, scalar values, or derived relations.
- Window functions calculate across related rows without collapsing them, e.g. `ROW_NUMBER() OVER (PARTITION BY department_id ORDER BY salary DESC)`.

Use parameters for values; never build SQL by concatenating untrusted input. Dynamic sort identifiers need an allowlist because SQL parameters generally bind values, not identifiers.

## Indexes and query plans

A B-tree index supports ordered lookups and ranges in common relational databases. Composite index column order matters: a `(department_id, name)` index is generally useful for filtering by the leading `department_id`, but is not equivalent to `(name, department_id)`.

Indexes can reduce reads but consume storage and add write/maintenance overhead. They can be ineffective for low-selectivity columns or queries that do not match index ordering. Use `EXPLAIN` (and where safe/available, actual execution plans) to examine scans, joins, row estimates, and index choices. Do not add indexes based only on column names.

## Constraints, locking, and transactions

The database is the final integrity boundary when multiple clients or app instances write concurrently. Application validation improves feedback, but cannot eliminate races such as two requests passing a pre-check before either inserts.

Isolation, row locks, optimistic version columns, and unique constraints address different concurrency risks. Deadlocks occur when transactions wait on each other's locks; databases select a victim to abort. Keep transactions short, acquire rows in consistent order, index lock-sensitive predicates, and retry only failures known to be safe to retry.

## Schema migration

Flyway and Liquibase version schema changes as reviewed, repeatable deployment steps. Prefer additive changes:

1. Add a nullable column or new table.
2. Deploy code that can handle old and new representations.
3. Backfill data safely.
4. Add stronger constraints after data is ready.
5. Remove obsolete schema only after old code no longer uses it.

This expand/contract approach supports rolling deployments and reduces downtime risk. Application rollback does not always mean a database migration can be reversed safely.

## Employee Management practice

Model employee/department constraints, move to PostgreSQL for realistic behavior, create a Flyway migration, add a relevant index, and compare `EXPLAIN` output before and after. Keep a test for a database constraint, not just Java validation.

## Interview questions

### Why normalize a database?

**How to tackle:** Start with anomalies and explain the trade-off.

**Answer:** Normalization stores each fact in a suitable place to reduce duplication and insertion/update/deletion anomalies. It improves integrity and maintainability. Denormalization can be appropriate for a proven read-performance need, but creates duplicated state that must be kept consistent.

### What is a composite index and why does order matter?

**How to tackle:** Discuss ordered keys and the leftmost prefix, while qualifying by vendor and query plan.

**Answer:** A composite index stores multiple key columns in a defined order. Queries that constrain leading columns can generally use it effectively, so `(department_id, name)` and `(name, department_id)` serve different access patterns. I choose ordering from real predicates and verify the database's execution plan.

### Why use a database constraint if the application validates?

**How to tackle:** Mention concurrency, multiple writers, and invariant ownership.

**Answer:** Application validation gives a useful early error, but concurrent requests or other applications can bypass it. A unique or foreign-key constraint is enforced atomically by the database and protects integrity for all writers. The application should translate expected constraint failures into an appropriate response.

### What does `EXPLAIN` tell you?

**How to tackle:** Name plan operators and compare estimated vs actual evidence.

**Answer:** It shows the optimizer's planned operations, such as scans, joins, and index usage, and often row/cost estimates. Actual-plan tools can reveal estimate errors and runtime behavior. I use it with representative data and query latency rather than assuming an index is being used.

### What is a safe database migration strategy?

**How to tackle:** Explain compatibility across versions and phased changes.

**Answer:** Use version-controlled migrations and prefer expand/contract: add compatible schema first, deploy code that supports it, backfill, then enforce or remove old fields in a later release. This prevents a rolling deployment from having new code incompatible with old schema or vice versa.

### What is a deadlock?

**How to tackle:** Explain circular waiting and safe mitigation.

**Answer:** A deadlock is a cycle of transactions each holding a resource the other needs. The database typically aborts one transaction. I reduce risk by keeping transactions short, acquiring resources in a consistent order, using appropriate indexes, and retrying only idempotent work after a recognized deadlock.

## Visual model: safe schema evolution

```mermaid
flowchart LR
    A[Existing schema] --> B[Expand: add nullable column/table]
    B --> C[Deploy compatible application version]
    C --> D[Backfill and verify data]
    D --> E[Constrain: add NOT NULL/index/constraint]
    E --> F[Deploy code using new contract]
    F --> G[Contract: remove obsolete field later]
```

The order matters when old and new application versions can run at the same time during a rolling deployment.

## Integration walkthrough: H2 to PostgreSQL with migrations

1. Add the PostgreSQL JDBC driver and migration tool (Flyway or Liquibase) to the build.
2. Configure the datasource through environment-specific settings; keep credentials out of tracked files.
3. Create an initial migration that defines tables, primary/foreign keys, unique constraints, and indexes.
4. Configure the application to use migrations as the schema authority; avoid having Hibernate silently mutate production schemas.
5. Add migrations for future changes, one logical change per migration. Review SQL as application code.
6. Run migrations against a clean database in local development and CI. Test representative data and constraint violations.
7. For production, take backups, estimate lock/downtime impact, deploy compatible application code, and define recovery/roll-forward steps.
8. Compare query plans with representative PostgreSQL data; H2 compatibility is not proof of PostgreSQL behavior.

### Example additive migration

Adjust names and constraints to the actual schema. If existing rows may have null email values, validate and backfill them before making the column non-null.

```sql
-- Example Flyway migration: V2__constrain_employee_email.sql
CREATE UNIQUE INDEX uq_employee_email
    ON employee (email);

CREATE INDEX ix_employee_department_name
    ON employee (department_id, name);
```

The unique index enforces email uniqueness at the database boundary. The composite index is only an example: confirm that the application's filter/order pattern uses these leading columns and inspect the query plan before keeping it.

## Real-world problem: duplicate emails during concurrent signup

Two requests can both check that an email is unused and then try to insert it. The check is not atomic across the requests. A unique database constraint decides the winner reliably; the losing insert should be translated to a safe conflict response. This is a practical reason to make the database enforce invariants.

### Further reading

- [PostgreSQL Documentation](https://www.postgresql.org/docs/current/)
- [PostgreSQL — Constraints](https://www.postgresql.org/docs/current/ddl-constraints.html)
- [PostgreSQL — Indexes](https://www.postgresql.org/docs/current/indexes.html)
- [PostgreSQL — EXPLAIN](https://www.postgresql.org/docs/current/using-explain.html)
- [Flyway documentation](https://documentation.red-gate.com/flyway)
- [Liquibase documentation](https://docs.liquibase.com/)
