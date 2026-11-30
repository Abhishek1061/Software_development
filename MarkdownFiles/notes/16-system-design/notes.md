# Stage 17 — System Design and Interview Mastery

## A repeatable design interview method

1. **Clarify requirements:** users, core actions, data, scope, exclusions, and expected failure behavior.
2. **Quantify non-functional needs:** availability, latency, consistency, privacy, durability, and cost.
3. **Estimate scale:** users, requests/second, read/write ratio, data growth, payload size, peak factor.
4. **Define API and data model:** key resources, access patterns, constraints, and ownership.
5. **Draw the simplest viable architecture:** client, service, database, cache, queue, external systems.
6. **Walk through critical flows:** normal request, failure, retry, and concurrent updates.
7. **Identify bottlenecks and single points of failure.**
8. **Discuss trade-offs and evolution:** what is needed now versus a later scale threshold.

Do not jump immediately to a fashionable technology. State assumptions and invite correction.

## Capacity estimation

Use round numbers and make assumptions explicit. For example:

```text
average requests/second = daily requests / 86,400
peak requests/second = average × assumed peak factor
storage = records/day × average bytes/record × retention days
```

Add index/replication overhead where relevant. Exact arithmetic is less important than showing a plausible order of magnitude and using it to justify choices.

## Architecture components

- **Load balancer:** distributes traffic and health-checks instances.
- **API gateway:** edge routing and selected shared policies; avoid embedding all business logic.
- **Database replication:** copies data for availability/read scaling; replication lag can affect reads.
- **Sharding:** partitions data across nodes; increases scale but adds routing, rebalancing, and cross-shard query complexity.
- **Cache:** lowers repeated read latency/load; requires freshness and failure policy.
- **CDN:** caches static or cacheable content near users; respect authorization and cache-control semantics.
- **Message broker:** buffers and decouples work; introduces delivery/ordering and replay considerations.
- **Rate limiter:** constrains usage by identity/resource/time window; define fairness and distributed coordination needs.
- **Consistent hashing:** maps keys to nodes while limiting remapping as membership changes; replicas and hotspots still need consideration.

## Consistency, availability, CAP

CAP theorem concerns behavior during a network partition: a distributed system cannot guarantee both a single consistent view and successful availability for every request under partition. It does not mean every database simply chooses two properties at all times. Many systems make operation-specific trade-offs and use replication/consistency models.

Replication can improve availability and read throughput but introduces lag and conflict policy. Strong consistency may increase latency or reduce availability during some failures; eventual consistency allows temporary divergence that converges under stated assumptions.

## Failure handling and backpressure

Design timeouts at every network boundary. Retries need bounded attempts, exponential backoff/jitter, and idempotent operations. Use circuit breakers and bulkheads to limit cascading failures. Define behavior for database/cache/broker outages and degraded modes.

**Backpressure** prevents producers from overwhelming downstream consumers: bound queues, reject or shed low-priority load, slow producers, and expose queue lag. An unbounded queue converts overload into memory exhaustion and delayed failure.

## Production debugging

For memory leak, deadlock, connection pool exhaustion, or latency:

1. Establish impact and time window.
2. Check dashboards, logs, traces, deployments, and dependency health.
3. Form a hypothesis based on evidence.
4. Capture relevant thread/heap/GC/database diagnostics safely.
5. Mitigate user impact, then investigate root cause.
6. Add a regression test, alert, or runbook to prevent recurrence.

Do not blindly restart, increase pool sizes, or add cache without evidence; these can hide or worsen the cause.

## Low-level design (LLD)

Identify actors, use cases, invariants, entities/value objects, interfaces, state transitions, and concurrency requirements. Choose patterns only where they clarify variability. Discuss API signatures, failure cases, and tests.

### Parking lot

Model parking lot, floors, spots, vehicle types, ticket, and payment. Define allocation policy (compatible spot, nearest/first available), entry/exit behavior, concurrent spot assignment, lost-ticket policy, and pricing rules. A database uniqueness/locking strategy must prevent double assignment.

### Rate limiter

Choose fixed window, sliding window/log, token bucket, or leaky bucket based on burst and fairness requirements. Define key (user/API key/IP), limit/window, distributed state, clock behavior, and rejection response. Token bucket permits controlled bursts while bounding average rate.

## High-level design scenarios

### URL shortener

Requirements: create short code, redirect, expiration/custom aliases, analytics, abuse controls. Use a unique key mapping to destination, cache hot redirects, generate collision-safe IDs, and protect against malicious destinations. Consider redirect latency, durability, and analytics as asynchronous events.

### Notification system

Accept requests, validate preferences/consent, enqueue, route by channel, retry transient provider failures, and dead-letter permanent failures. Use idempotency/deduplication and user rate limits. Track delivery state without claiming provider acceptance equals user receipt.

### Employee management at enterprise scale

Define tenancy, roles, data ownership, audit, search, retention, and availability. Keep employee records in a relational source of truth; index only authorized searchable fields; use events for downstream reporting with eventual consistency; apply tenant-aware access checks and audit sensitive changes.

### E-commerce order / ride-sharing

Identify state machine and invariants first. For orders, address inventory reservation, payment authorization/capture, idempotency, and compensating actions. For ride-sharing, consider location ingestion, freshness, geo-indexing, matching latency, privacy, and regional failure. Avoid one global transaction across services.

## Interview questions

### How do you start a system design interview?

**How to tackle:** Clarify before proposing technologies.

**Answer:** I ask about core user flows, scale, latency/availability, consistency, data retention, security, and constraints. I state assumptions, estimate order of magnitude, then draw a simple design and refine it against the highest-risk flow.

### Explain CAP theorem.

**How to tackle:** Anchor on network partition and avoid the simplistic “pick two always” slogan.

**Answer:** During a network partition, a distributed data system cannot guarantee both a single consistent response and successful availability for every request. Systems make trade-offs by operation and use case; CAP is specifically about partition behavior, not a universal static ranking of databases.

### When would you shard a database?

**How to tackle:** Explain scaling trigger and the operational cost.

**Answer:** When a single database node cannot meet measured storage or throughput needs and simpler vertical scaling, indexing, caching, or read replicas are insufficient. Sharding distributes data but complicates routing, rebalancing, transactions, and cross-shard queries, so I delay it until evidence justifies it.

### How do you prevent a retry storm?

**How to tackle:** Combine retry budget, jitter, timeout, circuit breaker, and load shedding.

**Answer:** Use bounded retries with exponential backoff and jitter, an end-to-end deadline, and retries only for safe/idempotent operations. A circuit breaker, bulkhead, and rate limit constrain pressure. During overload, shed work rather than allowing every caller to retry indefinitely.

### What is backpressure?

**How to tackle:** Explain producer/consumer rate mismatch and bounded response.

**Answer:** Backpressure is a mechanism for controlling work when producers generate data faster than consumers can handle it. Bound queues, slow producers, reject or prioritize work, and expose lag. Without it, queues can grow until memory and latency fail.

### How do you design for cache/database failure?

**How to tackle:** State source of truth, fallback limits, and overload behavior.

**Answer:** The database remains the source of truth; cache failure should trigger a controlled fallback only if the database can handle the extra load. Use timeouts, bulkheads, and possibly degraded responses, and prevent a thundering herd. For database failure, define which reads/writes may fail fast or use a durable queue rather than silently accepting inconsistent writes.

### How do you approach production latency?

**How to tackle:** Trace one request and measure stages.

**Answer:** First determine whether latency is broad or isolated and inspect percentiles, errors, traces, and recent changes. Break down time across application, database, network, and queue. Form a testable hypothesis, mitigate impact, validate the fix under representative load, and add an alert or regression test.

## Visual model: employee management at enterprise scale

```mermaid
flowchart LR
    Web[Angular / API clients] --> Edge[Load balancer / API gateway]
    Edge --> API[Spring application instances]
    API --> Auth[Identity provider / policy checks]
    API --> DB[(Relational source of truth)]
    API --> Cache[(Optional cache)]
    DB --> Outbox[Transactional outbox]
    Outbox --> Broker[Message broker]
    Broker --> Search[Search/reporting projection]
    API --> Obs[Logs, metrics, traces]
    DB --> Obs
    Broker --> Obs
```

This is a candidate evolved design, not the starting design. Begin with the simplest application and database that meet requirements; add gateway, cache, outbox, search projection, or service boundaries only when scale, ownership, or latency evidence justifies them.

## Worked design: employee directory

### 1. Clarify

Ask: Is it one organization or multi-tenant? How many employees? Which fields are searchable? Are updates immediately visible? What are availability, latency, audit, privacy, and retention requirements? Can search be eventually consistent?

### 2. State assumptions and estimate

If there are 100,000 employees and mostly reads, a single relational database with appropriate indexes and pagination may be enough. Estimate average and peak traffic from actual assumptions; avoid inventing scale that forces premature sharding.

### 3. Define contract and data

Use employee ID as stable identity; enforce unique email within the correct tenant scope. Paginate list/search results, bound filters, and define authorization for every record. Keep audit history for sensitive field changes if required.

### 4. Draw a minimal design

```text
Client -> Spring API -> authentication/authorization -> relational DB
                    -> structured logs/metrics/traces
```

Add a cache for repeated stable lookups only after profiling. Add an asynchronous search projection only if relational search no longer meets measured needs; make its freshness and repair/rebuild behavior explicit.

### 5. Walk failures

- Database unavailable: fail writes clearly; do not claim success. Define safe read/degraded mode if allowed.
- Duplicate update: database uniqueness constraint and conflict response.
- Stale write: optimistic version check and conflict response.
- Cache unavailable: bounded fallback to database only if capacity permits.
- Event delivery delayed: primary employee write remains committed; downstream projection is stale and monitored by lag.
- Unauthorized tenant request: deny at service/resource boundary and log safe audit context.

## Design vocabulary

| Term | Meaning |
| --- | --- |
| SLO | Target reliability/latency objective over a time window. |
| Tail latency | Slow end of the request-time distribution, often p95/p99. |
| Replication lag | Delay before a replica reflects source writes. |
| Hot key | A disproportionately popular cache/data key creating a bottleneck. |
| Availability zone | Isolated failure domain within a cloud region. |
| Idempotency | Repeating an operation does not repeat its intended state effect. |
| Backpressure | Mechanism limiting work when downstream capacity is lower than incoming demand. |
| RTO/RPO | Recovery time objective / acceptable recovery point data loss. |

### Further reading

- [Google SRE Book](https://sre.google/sre-book/table-of-contents/)
- [AWS Architecture Center](https://aws.amazon.com/architecture/)
- [Azure Architecture Center](https://learn.microsoft.com/azure/architecture/)
- [Google Cloud Architecture Framework](https://cloud.google.com/architecture/framework)
- [Martin Kleppmann — Designing Data-Intensive Applications](https://dataintensive.net/)
- [The Twelve-Factor App](https://12factor.net/)
