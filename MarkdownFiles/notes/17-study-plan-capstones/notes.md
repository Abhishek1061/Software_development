# Study Plan, Milestones, and Final Review

This section follows the daily, weekly, 20-week, and 30-day plans in the [master roadmap](../../java_full_stack_software_engineering_master_roadmap.md). Treat the schedule as adjustable; preserve deliberate practice, testing, recall, and rest rather than rushing through a calendar.

## Study method for every topic

1. State the problem the concept solves.
2. Read the corresponding stage notes and identify purpose, inputs/outputs, failure modes, and trade-offs.
3. Write a small example and explain it without copying.
4. Apply one focused change to the Employee Management project.
5. Add a focused test or observable behavior check.
6. Review what failed, record a concise explanation, and practice interview answers aloud.

Do not mark a topic complete merely because the application compiles. Explain it, implement it, debug a failure, discuss trade-offs, and prove behavior with tests.

## Daily template

- **45–60 minutes — concept:** learn one concept, write purpose/input/output/failure/trade-off notes.
- **90–120 minutes — implementation:** make one focused project change.
- **30–45 minutes — verification:** add/run the smallest relevant test; fix failures before moving on.
- **15–30 minutes — recall:** summarize without notes and record unresolved questions.

## Weekly template

| Day | Focus | Evidence to produce |
| --- | --- | --- |
| Monday | Concept and baseline | Identify the current behavior and test/measurement |
| Tuesday | Implementation | One focused code change |
| Wednesday | Edge cases | Invalid input, failure, empty, and not-found paths |
| Thursday | Integration | Connect required layers and verify end-to-end behavior |
| Friday | Interview preparation | Five to ten spoken answers and confidence rating |
| Saturday | Project milestone | Test run, review, and recorded remaining work |
| Sunday | Rest/light revision | Revisit weak concepts; plan the next week |

## 20-week learning plan

### Weeks 1–2: Transactions and Hibernate

- **Week 1:** Monday transaction proxy and `@Transactional`; Tuesday `REQUIRED` and read-only; Wednesday ACID/isolation; Thursday commit/rollback; Friday checked versus unchecked rollback; Saturday transaction tests and rollback scenario; Sunday review.
- **Week 2:** Monday entity states; Tuesday dirty checking; Wednesday lazy/eager loading; Thursday open-in-view and lazy initialization failure; Friday DTO projections and `JOIN FETCH`; Saturday detect/fix N+1; Sunday ten interview answers.
- **Exit evidence:** rollback tests, one verified fetch plan, and ability to explain persistence-context behavior.

### Week 3: Java core and JVM

- Monday classes/encapsulation/interfaces; Tuesday collections/generics; Wednesday enums/exceptions; Thursday streams/lambdas/Optional; Friday heap/stack/GC; Saturday refactor and improve exception handling; Sunday Java interview review.
- **Exit evidence:** explain identity/equality, checked exceptions, mutable hash keys, and a stack trace.

### Weeks 4–5: HTTP, API contracts, and testing

- **Week 4:** Monday HTTP/status codes; Tuesday resource design; Wednesday PUT/PATCH/DELETE/idempotency; Thursday CORS/error response; Friday OpenAPI; Saturday document/improve API; Sunday API test checklist.
- **Week 5:** Monday JUnit lifecycle/assertions; Tuesday Mockito; Wednesday service unit tests; Thursday MVC/MockMvc; Friday validation/exception tests; Saturday integration flows; Sunday full suite.
- **Exit evidence:** documented endpoint contract plus focused unit, MVC, and integration tests.

### Weeks 6–7: SQL and database engineering

- **Week 6:** Monday ER model; Tuesday normalization; Wednesday joins/grouping/subqueries/window functions; Thursday constraints; Friday PostgreSQL/MySQL; Saturday move from H2; Sunday compare database behavior.
- **Week 7:** Monday indexes; Tuesday `EXPLAIN`; Wednesday locks/deadlocks; Thursday migration tool; Friday additive migration; Saturday small benchmark; Sunday document decisions.
- **Exit evidence:** persistent relational database, versioned schema migrations, and a reasoned index/query plan.

### Weeks 8–9: SOLID and patterns

- **Week 8:** Monday SOLID; Tuesday code smells/refactoring; Wednesday cohesive methods/naming; Thursday Strategy; Friday Factory/Builder; Saturday apply a useful pattern; Sunday before/after review.
- **Week 9:** Monday Observer/Decorator; Tuesday repository/service boundaries; Wednesday API versioning; Thursday response/error design; Friday remove duplication; Saturday tests/review; Sunday explain pattern trade-offs.
- **Exit evidence:** test-backed refactor and patterns used only where they improve clarity.

### Weeks 10–11: Angular integration

- **Week 10:** Monday TypeScript/standalone components; Tuesday templates/communication; Wednesday services/DI; Thursday reactive forms; Friday routing/guards; Saturday employee/department lists; Sunday UI state review.
- **Week 11:** Monday `HttpClient`; Tuesday Observables/RxJS; Wednesday interceptors; Thursday pagination/sorting; Friday loading/errors; Saturday CRUD flows; Sunday frontend/backend walkthrough.
- **Exit evidence:** frontend CRUD with validation, pagination, and explicit success/error states.

### Weeks 12–13: Security and observability

- **Week 12:** Monday authentication/authorization; Tuesday filter chain; Wednesday password hashing; Thursday JWT/refresh tokens; Friday roles/method security; Saturday secure endpoints; Sunday failure-case review.
- **Week 13:** Monday logging facade/backend; Tuesday structured logs/MDC; Wednesday correlation IDs; Thursday Actuator/health; Friday Micrometer/Prometheus; Saturday metrics/trace context; Sunday investigate simulated failure.
- **Exit evidence:** server-enforced access control and usable logs/health/metrics with no secret leakage.

### Weeks 14–15: Caching and microservices

- **Week 14:** Monday Spring Cache; Tuesday invalidation; Wednesday Redis; Thursday TTL/consistency; Friday async/CompletableFuture; Saturday add and measure cache; Sunday behavior review.
- **Week 15:** Monday domain boundaries; Tuesday gateway/discovery; Wednesday HTTP client; Thursday resilience; Friday Kafka/RabbitMQ; Saturday simulate a bounded context or failure; Sunday document consistency.
- **Exit evidence:** measured cache behavior and a clear failure/consistency design. Do not split services just for appearance.

### Weeks 16–17: Docker, CI/CD, and cloud

- **Week 16:** Monday container concepts; Tuesday multi-stage Dockerfile; Wednesday Compose; Thursday configuration/secrets; Friday CI workflow; Saturday container stack; Sunday review.
- **Week 17:** Monday Kubernetes; Tuesday deployments/services; Wednesday config/secrets; Thursday managed database; Friday cloud deployment; Saturday verify health; Sunday rollback/monitoring notes.
- **Exit evidence:** reproducible build/test/container/deployment process with health verification.

### Weeks 18–19: AI and system design

- **Week 18:** Monday Spring AI/client; Tuesday prompts/structured output; Wednesday tool calling; Thursday security/human approval; Friday embeddings/vector stores; Saturday small RAG or summary feature; Sunday prompt-injection review.
- **Week 19:** Monday LLD; Tuesday parking lot/rate limiter; Wednesday HLD; Thursday URL shortener/notification design; Friday employee system at scale; Saturday diagrams/data flows; Sunday timed mock.
- **Exit evidence:** validated AI boundaries and a design justified by requirements and trade-offs.

### Week 20: Consolidation

- Monday Java/SQL/HTTP; Tuesday Spring/JPA/transactions; Wednesday testing/security; Thursday observability/caching/microservices; Friday timed mock; Saturday complete project demonstration; Sunday identify five weakest areas.
- **Exit evidence:** explain the project architecture, demonstrate a working flow, and present an improvement plan.

## First 30-day accelerated plan

- **Days 1–7:** propagation and rollback; ten Hibernate/transaction notes; transaction tests.
- **Days 8–14:** collections/exceptions; HTTP/REST; API contract and OpenAPI.
- **Days 15–21:** JUnit/Mockito; service tests; controller validation and exception tests.
- **Days 22–30:** PostgreSQL; migrations; one schema migration; logs/correlation ID; end-to-end app check.

The accelerated plan is a compressed review, not a substitute for understanding the longer sequence.

## Employee Management project milestones

### Milestone 1 — Reliable CRUD

- Employee/Department CRUD; DTOs; validation; consistent errors; transaction boundaries; service/controller tests.

### Milestone 2 — Production-like API

- Pagination/search/filter; PostgreSQL; Flyway or Liquibase; OpenAPI; structured logs/correlation IDs; Actuator.

### Milestone 3 — Full stack

- Angular screens; authentication/authorization; Redis only where measured/useful; Docker and CI/CD.

### Milestone 4 — Distributed/cloud

- Carefully chosen service boundary; messaging/resilience; cloud deployment; tracing/dashboards; documented failure scenarios.

## Friday progress review

Record:

| Week | Main topic | Code change | Test/measurement | Interview confidence (1–5) | Weak areas |
| --- | --- | --- | --- | --- | --- |
|  |  |  |  |  |  |

A successful week produces a documented concept, verifiable code change, test or behavior check, five interview explanations, and a clear unresolved-work list. If one item is missing, carry it forward intentionally rather than claiming completion.

## Final readiness checklist

- [ ] Can explain each stage in plain language and name its trade-offs.
- [ ] Can trace one request from Angular/client through Spring layers to the database.
- [ ] Can show tests for success, validation, absence, and important failure behavior.
- [ ] Can explain transactions, SQL/schema, security, and operational signals using project evidence.
- [ ] Can draw a simple system design, identify failure modes, and justify choices.
- [ ] Can demo the application and state what remains incomplete.

## Suggested project integration order

Follow dependencies so each addition has a working foundation:

```mermaid
flowchart TD
    CRUD[CRUD + DTOs + validation] --> TX[Transactions + Hibernate tests]
    TX --> DB[PostgreSQL + migrations]
    DB --> API[Documented/paginated API]
    API --> TEST[Unit + MVC + integration coverage]
    TEST --> UI[Angular integration]
    UI --> SEC[Authentication + authorization]
    SEC --> OBS[Logs + metrics + traces]
    OBS --> PERF[Measure, then cache/optimize]
    PERF --> DIST[Messaging/microservices only if justified]
    DIST --> DEPLOY[Container + CI/CD + cloud]
    DEPLOY --> AI[Optional bounded AI capability]
    DEPLOY --> DESIGN[System design and operational review]
```

At each arrow, keep the previous capability working and tested. For example, do not add Redis before recording a baseline, and do not split a service before identifying data ownership and consistency requirements.

## How to read external documentation effectively

1. Start with the concept or getting-started page linked in that stage's notes.
2. Confirm the docs match the version in the project's build files; framework APIs evolve.
3. Follow one tutorial end-to-end in a branch or isolated exercise.
4. Compare the tutorial's assumptions (database, auth, Java version, deployment) to this project before applying it.
5. Use reference docs to answer a concrete question and return to the project to verify behavior.
6. Prefer official project documentation for API behavior; use community articles as explanations, not as the final source of truth.

## Cross-stage technical term map

| Term | Plain-language reminder |
| --- | --- |
| API | A defined interface through which software systems communicate. |
| Contract | The documented, testable behavior callers can rely on. |
| Invariant | A condition that must remain true, such as unique email per tenant. |
| Boundary | A point where data, responsibility, or trust moves between components. |
| Adapter | A component translating one system's interface into another's. |
| Source of truth | The authoritative location for a piece of data. |
| Observability | Ability to infer internal behavior from outputs such as logs, metrics, and traces. |
| Idempotency | Repeated execution has the same intended effect as one execution. |
| Eventual consistency | Replicas/projections may be temporarily different but converge under stated conditions. |
| Trade-off | A deliberate choice that improves one quality while affecting another. |

### Further reading

- [Master roadmap](../../java_full_stack_software_engineering_master_roadmap.md)
- [Java learning portal](https://dev.java/learn/)
- [Spring Guides](https://spring.io/guides)
- [MDN Web Docs](https://developer.mozilla.org/)
- [OWASP Cheat Sheet Series](https://cheatsheetseries.owasp.org/)
