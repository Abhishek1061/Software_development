# Stage 13 — Caching and Performance

## Measure before optimizing

Start from an observable symptom and profile it. Break latency into database, application, network, queueing, and client time. Establish a baseline, reproduce with representative load/data, change one likely cause, and compare. Avoid optimizing from intuition alone.

## Spring Cache annotations

- `@Cacheable`: read cache first; compute and store on a miss.
- `@CachePut`: always execute the method and update the cache.
- `@CacheEvict`: remove an entry, commonly after a mutation.

```java
@Cacheable(cacheNames = "departments", key = "#id")
public DepartmentResponse findDepartment(long id) { /* ... */ }

@CacheEvict(cacheNames = "departments", key = "#result.id")
public DepartmentResponse updateDepartment(DepartmentRequest request) { /* ... */ }
```

Check annotation key expressions and result availability for the framework version. Cache only data whose correctness can tolerate the chosen staleness. Invalidation is a correctness problem, not merely a performance detail.

## Cache-aside, TTL, and Redis

In cache-aside, the application checks the cache, loads from the database on a miss, then populates the cache. Writes update the source of truth and invalidate/update cache according to policy.

- **TTL:** expires an entry after a duration; limits staleness but can cause synchronized expiry and cache stampedes.
- **Local cache:** fast and process-local; instances can diverge.
- **Distributed cache (Redis):** shared across app instances; adds network latency, operations, serialization, and failure modes.

Plan for cache misses, evictions, Redis outage, stale values, serialization compatibility, hot keys, and stampedes. A cache should not become the only copy of critical data unless explicitly designed as a data store.

## Async work and thread pools

`@Async` and `CompletableFuture` can run work concurrently, but do not make a task faster by themselves. Define bounded executor queues, thread counts, rejection behavior, timeouts, exception handling, context propagation, and shutdown. Avoid unbounded threads/queues and never block the request thread waiting on work that could be composed asynchronously.

```java
CompletableFuture<Result> result =
    CompletableFuture.supplyAsync(this::compute, boundedExecutor);
```

CPU-bound tasks need a different sizing strategy than I/O-bound tasks. Concurrency must be limited to protect databases and downstream services.

## JVM and connection pool performance

Profile allocations, heap usage, garbage collection pauses, thread counts, and CPU. A leak often means references remain reachable. Tune GC only after diagnosing workload and collector behavior.

Database connection pools cap concurrent connections; pool exhaustion shows up as acquisition waits/timeouts and rising request latency. Increasing pool size without checking database capacity can worsen overload. Bound request concurrency and review query time/transaction duration.

## Practice and interview questions

1. Cache department reads; evict/update on every relevant mutation and verify cache behavior.
2. Measure database query count and endpoint latency before/after fixing N+1.
3. Use a profiler to find an allocation or slow method rather than guessing.

### What is cache-aside?

**How to tackle:** Explain read miss, population, writes, and consistency.

**Answer:** The application reads from cache first, loads from the source on a miss, then stores the result. Writes go to the source of truth and invalidate or update cache. It is simple but requires a stale-data and invalidation policy.

### Why is cache invalidation hard?

**How to tackle:** Discuss all update paths, races, and staleness.

**Answer:** Every change path must keep cached copies consistent, including concurrent writes, multiple application instances, and failures between database and cache operations. TTL bounds staleness but does not guarantee immediate consistency. The policy should match the business tolerance.

### Local cache versus Redis?

**How to tackle:** Compare latency and shared consistency to operational cost.

**Answer:** A local cache is very fast and simple but each instance has separate state and can disagree. Redis is shared across instances and can support richer patterns, but adds network latency, availability dependencies, serialization, and operational work. I choose from access patterns and consistency requirements.

### What causes connection pool exhaustion?

**How to tackle:** Connect demand and connection holding time to pool capacity.

**Answer:** Slow queries, long transactions, leaked connections, or too much concurrent work can keep connections checked out longer than the pool can supply them. I inspect acquisition latency, active/idle counts, query and transaction duration, then address the cause before increasing pool size.

### When should you use `@Async`?

**How to tackle:** Explain independent work and operational limits.

**Answer:** Use asynchronous execution when work can proceed independently from the caller and the user experience benefits from not waiting. Define bounded concurrency, failure/retry behavior, timeouts, and context propagation. It is not appropriate for work whose result must be committed atomically with the request's database transaction.

## Visual model: cache-aside employee lookup

```mermaid
sequenceDiagram
    participant C as Controller/service
    participant Cache as Redis cache
    participant DB as Database
    C->>Cache: GET department:42
    alt cache hit
        Cache-->>C: Cached department DTO
    else cache miss
        Cache-->>C: Missing
        C->>DB: SELECT department 42
        DB-->>C: Department row
        C->>Cache: SET value with TTL
        C-->>C: Return result
    end
```

On updates, invalidate or replace the relevant cache entry after the database write succeeds. Decide what happens if cache invalidation fails; stale data may remain until TTL expires.

## Integration walkthrough: add Redis caching carefully

1. Identify a read-heavy, repeatable query and measure database latency/query volume first.
2. Select data with an acceptable staleness window; do not cache authorization decisions or highly sensitive data without explicit design.
3. Add Spring Cache and a Redis client compatible with the project's Spring Boot version; configure connection settings outside source control.
4. Define cache names, stable keys, serialization format, and TTL. Avoid Java native serialization as an implicit long-term data contract.
5. Apply `@Cacheable` to the read path and `@CacheEvict`/`@CachePut` to all relevant mutations. Review proxy/self-invocation behavior for cache annotations too.
6. Test cache hit, miss, update invalidation, expiration, and Redis-unavailable behavior.
7. Measure hit rate, Redis latency, database load, and stale-data incidents before deciding if the cache is beneficial.
8. Add bounds for local cache size or distributed key growth; plan for cold starts and cache stampedes.

## Real-world analogy

A cache is a nearby copy of a library's popular books. It saves a trip to the archive, but the copy can be old or missing. A TTL is a scheduled refresh, and invalidation is recalling copies when the source changes. The database remains the source of truth unless the system deliberately chooses otherwise.

### Further reading

- [Spring Framework — Cache Abstraction](https://docs.spring.io/spring-framework/reference/integration/cache.html)
- [Spring Data Redis Reference](https://docs.spring.io/spring-data/redis/reference/)
- [Redis Documentation](https://redis.io/docs/latest/)
- [Java `CompletableFuture` API](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/CompletableFuture.html)
- [Spring Framework — Task Execution and Scheduling](https://docs.spring.io/spring-framework/reference/integration/scheduling.html)
