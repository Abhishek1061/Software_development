# Java Full-Stack Software Engineering Master Roadmap

## Purpose

This roadmap builds the skills required for a production-ready Java backend engineer and then expands into SQL, frontend integration, security, testing, observability, distributed systems, DevOps, cloud, AI, and system design.

The goal is not to finish topics quickly. The goal is to understand the reason for each tool, practice it in the Employee Management project, and retain enough knowledge to explain and debug it during interviews.

Companion topic notes, diagrams, integration walkthroughs, key terms, and interview practice are available in the [Java Full-Stack Learning Notes](./notes/README.md).

## Learning Rule

For every topic:

1. Learn the concept.
2. Write a small example.
3. Apply it to the Employee Management project.
4. Write a test.
5. Explain the topic without looking at notes.
6. Revisit it after learning the next related stage.

## How to Mark a Topic Complete

A topic is complete only when you can:

- Explain the concept and why it is needed.
- Implement it without copying the full solution.
- Debug a common failure.
- Explain its trade-offs.
- Write or update tests that prove it works.
- Describe it confidently in an interview.

Do not mark a topic complete only because the code compiles.

---

# Master Sequence

```text
Foundation
    ↓
Java Core and Engineering Basics
    ↓
HTTP, REST, and API Contracts
    ↓
Spring Boot Backend and DTOs
    ↓
JPA Relationships and Hibernate
    ↓
Transactions and Hibernate Internals
    ↓
JUnit, Mockito, and Test-Driven Development
    ↓
Database Engineering, SQL, and Schema Migrations
    ↓
SOLID Principles and Design Patterns
    ↓
Angular and API Integration
    ↓
Security and Identity
    ↓
Logging, Monitoring, and Observability
    ↓
Caching and Performance Engineering
    ↓
Microservices and Messaging
    ↓
Docker, CI/CD, and Cloud
    ↓
Enterprise AI and System Design
```

Important dependencies:

- Learn Java fundamentals before Spring Boot.
- Learn SQL and HTTP before advanced JPA and API design.
- Learn JPA relationships before transactions and Hibernate internals.
- Learn testing before major refactoring and microservices.
- Learn database, caching, and observability before distributed systems.
- Learn Docker and CI/CD before deploying microservices.

---

# Part 1: Verified Employee Management Progress

## Stage 1: Java, Spring Boot, and REST Foundations

Status: **Completed**

- [x] Java class, package, constructor, fields, getters, and setters
- [x] Layered architecture: Controller -> Service -> Repository -> Database
- [x] Spring Boot application startup
- [x] Dependency injection through constructors
- [x] `@RestController`, `@RequestMapping`, and HTTP mapping annotations
- [x] `@Entity`, `@Id`, and `@GeneratedValue`
- [x] Spring Data JPA repositories
- [x] CRUD operations
- [x] `ResponseEntity` and HTTP status codes
- [x] Request DTO and response DTO separation
- [x] DTO entity mapping
- [x] Bean Validation
- [x] Global exception handling
- [x] Safe `Optional` handling with `orElseThrow`

Current project capabilities:

- Create and retrieve employees and departments.
- Update and delete employees.
- Return employee data through DTOs.
- Validate request input.
- Return standardized validation and resource-not-found responses.

## Stage 2: Data Queries and JPA Relationships

Status: **Completed**

- [x] Pagination with `Pageable`, `PageRequest`, and `Page<T>`
- [x] Dynamic sorting with `Sort`
- [x] Derived query methods
- [x] Java streams and DTO transformation
- [x] Searching and filtering
- [x] JPQL queries
- [x] Native SQL queries
- [x] Department-to-Employee one-to-many relationship
- [x] Employee-to-Department many-to-one relationship
- [x] Foreign-key mapping with `@JoinColumn`
- [x] `@JsonManagedReference` and `@JsonBackReference`
- [x] Lazy relationship fetching
- [x] Cascade persistence behavior

Relationship rule:

- `Department` is the parent side.
- `Employee` owns the `department_id` foreign key.
- An employee request accepts a department ID.
- An employee response exposes a department name.

## Stage 3: Basic Transaction Usage

Status: **Introduced, not fully mastered**

- [x] `@Transactional` on write service methods
- [x] `@Transactional(readOnly = true)` on read service methods
- [x] Open-in-view disabled with `spring.jpa.open-in-view=false`
- [ ] Transaction propagation
- [ ] Transaction isolation levels
- [ ] Commit and rollback behavior
- [ ] Checked versus unchecked exception rollback
- [ ] JPA entity lifecycle states
- [ ] Dirty checking
- [ ] Lazy loading and `LazyInitializationException`
- [ ] DTO projections and `JOIN FETCH`
- [ ] N+1 query detection and prevention

Treat `@Transactional` annotations as introduced practice. The complete transaction and Hibernate internals stage still requires study.

---

# Part 2: Learning Stages

## Stage 4: Java Core and JVM Foundations

Status: **Next prerequisite**

Study:

- Primitive types and object types
- Classes, objects, constructors, and encapsulation
- Interfaces and abstract classes
- `equals()`, `hashCode()`, and `toString()`
- Collections: `List`, `Set`, `Map`, `Queue`
- Generics and bounded types
- Enums
- Exception hierarchy and custom exceptions
- Streams and lambda expressions
- Optional
- Time and date APIs
- Garbage collection overview
- Heap, stack, and method area
- Basic concurrency: threads, synchronization, and locks

Practice:

- Implement `equals()` and `hashCode()` on a data model.
- Replace loops with streams where they improve clarity.
- Create and handle a custom exception.
- Compare `ArrayList` and `LinkedList`.
- Compare `HashMap` and `TreeMap`.
- Debug a small null or concurrency problem.

Completion:

- Explain Java object identity versus equality.
- Explain checked and unchecked exceptions.
- Explain why mutable objects can be risky in collections.
- Read a stack trace and identify the root exception.

## Stage 5: HTTP and API Fundamentals

Study:

- HTTP request and response structure
- Methods: GET, POST, PUT, PATCH, DELETE
- Status codes: 200, 201, 204, 400, 404, 409, and 500
- Headers and content types
- Path variables and query parameters
- JSON serialization
- CORS
- Idempotency
- REST resource naming
- API versioning
- OpenAPI/Swagger
- Standardized error envelopes
- Pagination and filtering conventions
- Content negotiation

Practice:

- Design `/api/v1/employees` and `/api/v1/departments`.
- Separate valid, missing, conflicting, and server-error responses.
- Add OpenAPI documentation.
- Test each endpoint with HTTP requests.

Completion:

- Explain when to use PUT versus PATCH.
- Explain why delete should return 204 or 404 consistently.
- Explain idempotency and where it matters.
- Explain an API contract from an external client's perspective.

## Stage 6: Testing Fundamentals

Study:

- JUnit 5 test lifecycle
- Assertions and parameterized tests
- Arrange-Act-Assert
- Mockito mocks and stubs
- `@InjectMocks`
- `when(...)`, `thenThrow(...)`, and `verify(...)`
- `@WebMvcTest`
- MockMvc
- `@SpringBootTest`
- Test slices
- Test containers
- Test isolation
- Test data cleanup

Practice:

- Unit-test `EmployeeService`.
- Test success and resource-not-found cases.
- Test validation behavior with MockMvc.
- Test transaction-dependent behavior.
- Add an integration test for employee and department creation.

Completion:

- Unit tests verify one behavior without starting the full application.
- Slice tests focus on one Spring layer.
- Integration tests verify real component interaction.
- Test failures identify the broken behavior clearly.

## Stage 7: Transactions and Hibernate Internals

Study:

- `@Transactional` proxy behavior
- Required and Requires New propagation
- Read-only transactions
- Transaction isolation levels
- ACID properties
- Commit and rollback
- Checked and unchecked exception rollback
- Self-invocation transaction traps
- Transient, managed, detached, and removed entity states
- Dirty checking
- First-level and second-level cache
- Lazy and eager loading
- Open-session-in-view
- `LazyInitializationException`
- DTO projections
- `JOIN FETCH`
- `@EntityGraph`
- N+1 query detection

Practice:

- Add create/update/delete transaction tests.
- Observe SQL for lazy and eager loading.
- Replace a lazy-loading view dependency with DTO mapping.
- Write a `JOIN FETCH` query.
- Detect and fix an N+1 query.

Completion:

- Explain why transaction boundaries belong at the service layer.
- Explain when read-only is beneficial.
- Explain how dirty checking updates managed entities.
- Explain and demonstrate one N+1 fix.

## Stage 8: Database Engineering and SQL Mastery

Study:

- ER diagrams
- Primary and foreign keys
- One-to-one, one-to-many, and many-to-many relationships
- 1NF, 2NF, and 3NF
- Strategic denormalization
- Inner and outer joins
- `GROUP BY` and `HAVING`
- Subqueries
- Window functions
- Unique and check constraints
- B-tree indexes
- Composite indexes
- `EXPLAIN` execution plans
- Locking and isolation
- Transactions and deadlocks
- Flyway or Liquibase

Practice:

- Replace H2 with PostgreSQL or MySQL for learning.
- Normalize the department and employee model.
- Create an employee index and compare query plans.
- Add a database migration for a new column.
- Use constraints rather than only application validation.

Completion:

- Read a basic execution plan.
- Explain why an index can improve one query and hurt another.
- Implement an additive schema migration.
- Explain referential integrity.

## Stage 9: Core Software Engineering Practices

Study:

- SOLID principles
- DRY and YAGNI
- Clean method and class design
- Refactoring
- Code smells
- Strategy
- Factory
- Builder
- Singleton
- Observer
- Decorator
- Repository pattern in context
- Service abstraction
- Exception design
- API versioning
- Mappers and model conversion

Practice:

- Refactor one large controller or service.
- Extract a strategy for sorting or filtering.
- Remove code duplicated in employee operations.
- Write tests before and after the refactor.

Completion:

- Explain each SOLID principle.
- Explain the trade-off of a pattern instead of applying it automatically.
- Refactor code without changing observable behavior.

## Stage 10: Frontend Integration

Study:

- JavaScript and TypeScript fundamentals
- Angular standalone components
- Angular modules
- Components and templates
- Angular services
- Dependency injection
- Reactive forms
- Form validation
- `HttpClient`
- Observables and RxJS operators
- HTTP interceptors
- Routing and route guards
- Angular Material
- Loading and error states
- CORS
- Pagination and sorting UI

Practice:

- Build department and employee screens.
- Create an Angular service for the Spring API.
- Add create, edit, and delete flows.
- Display validation and not-found errors.
- Integrate server pagination.

Completion:

- Explain Angular dependency injection.
- Explain Observable subscription behavior.
- Handle loading, success, and error states.
- Run a complete frontend-to-backend flow.

## Stage 11: Application Security

Study:

- Authentication versus authorization
- Spring Security filter chain
- Password hashing
- `BCryptPasswordEncoder`
- Sessions and cookies
- JWT structure
- JWT validation
- Refresh tokens
- CSRF
- CORS
- Role-based authorization
- `@PreAuthorize`
- Method security
- OAuth2 and OpenID Connect
- Keycloak basics
- Secrets management

Practice:

- Secure employee endpoints.
- Create user and role entities.
- Restrict admin-only operations.
- Authenticate from Angular.
- Store a token safely and handle expiration.

Completion:

- Explain stateless authentication.
- Explain authorization by role and resource.
- Explain common security mistakes.
- Never log passwords or tokens.

## Stage 12: Logging and Observability

Study:

- SLF4J and Logback
- Structured logging
- Log levels
- Correlation IDs
- MDC
- Spring Boot Actuator
- Health indicators
- Micrometer
- Prometheus
- Grafana
- OpenTelemetry
- Zipkin or Jaeger
- Application Insights or ELK
- Alert design

Practice:

- Add request correlation IDs.
- Configure environment-specific log levels.
- Expose and protect health endpoints.
- Measure API latency and error rate.
- Trace a request across frontend and backend.

Completion:

- Explain how logs, metrics, and traces differ.
- Diagnose a slow endpoint using evidence.
- Design a useful alert rather than an alert for every event.

## Stage 13: Caching and Performance

Study:

- Spring Cache
- `@Cacheable`
- `@CachePut`
- `@CacheEvict`
- Cache-aside
- Cache invalidation
- Redis
- TTL
- Distributed versus local caching
- `@Async`
- CompletableFuture
- Thread pools
- JVM heap and garbage collection
- Profiling
- Connection pools

Practice:

- Cache department lookups.
- Add cache invalidation on updates.
- Configure Redis.
- Profile the application under load.
- Fix one slow query or one N+1 problem.

Completion:

- Explain cache consistency trade-offs.
- Choose an appropriate invalidation strategy.
- Identify connection pool exhaustion symptoms.
- Use profiling evidence instead of guessing.

## Stage 14: Microservices and Messaging

Prerequisites:

- Transactions
- Testing
- Security
- SQL
- Observability
- Docker

Study:

- Domain decomposition
- Service boundaries
- Bounded contexts
- API Gateway
- OpenFeign
- Service discovery
- Central configuration
- Circuit breakers
- Retry
- Bulkhead
- Rate limiting
- Timeout
- Saga basics
- Kafka fundamentals
- RabbitMQ fundamentals
- Producers and consumers
- Topics and partitions
- Consumer groups
- Dead-letter queues
- Event contracts
- Outbox pattern

Practice:

- Split employees and departments only after identifying real boundaries.
- Add an API gateway.
- Configure service discovery.
- Test service failure and retry behavior.
- Publish an employee-created event.

Completion:

- Explain why microservices add distributed-system cost.
- Choose synchronous or asynchronous communication.
- Handle partial failure.
- Explain an eventual-consistency flow.

## Stage 15: Docker, CI/CD, and Cloud

Study:

- Docker images and containers
- Dockerfiles
- Multi-stage builds
- Docker Compose
- Environment configuration
- Volumes
- Networks
- Kubernetes basics
- Pods and deployments
- Services
- ConfigMaps and secrets
- GitHub Actions or GitLab CI
- Build and test automation
- Container registries
- Azure or AWS fundamentals
- Managed databases
- Application monitoring

Practice:

- Containerize the Spring Boot application.
- Run application and database with Docker Compose.
- Build and test in GitHub Actions.
- Deploy to Azure App Service or Container Apps, or AWS ECS.
- Use a managed database.

Completion:

- Build a reproducible container.
- Explain the difference between image and container.
- Add automated test gates to CI.
- Deploy, verify health, and roll back a release.

## Stage 16: Enterprise AI Integration

Prerequisites:

- REST APIs
- Security
- Transactions
- Observability
- Prompt and output validation

Study:

- Spring AI
- ChatClient
- Prompt templates
- Structured outputs
- Model portability
- Tool calling
- Human approval
- Document ingestion
- Chunking
- Embeddings
- Vector databases
- Retrieval-Augmented Generation
- MCP fundamentals

Practice:

- Create a structured employee summary endpoint.
- Add a tool that retrieves employee data.
- Restrict tools and sensitive operations.
- Build a small retrieval-based knowledge assistant.

Completion:

- Explain prompt injection risks.
- Validate model output before using it.
- Avoid exposing secrets or unrestricted database access.
- Explain when RAG is useful and when it is not.

## Stage 17: System Design and Interview Mastery

Study:

- Low-level design
- High-level design
- Functional and non-functional requirements
- Capacity estimation
- Load balancing
- API gateway
- Replication and sharding
- Consistency and availability
- CAP theorem
- Consistent hashing
- CDN
- Rate limiting
- Message brokers
- Caching
- Database and cache failure handling
- Backpressure
- Production debugging

Practice scenarios:

- Parking lot
- Rate limiter
- Notification system
- URL shortener
- Employee management at enterprise scale
- E-commerce order system
- Ride-sharing system
- Multi-region API design

Completion:

- Define requirements and constraints before proposing technology.
- Draw simple architecture diagrams.
- Identify bottlenecks and single points of failure.
- Explain the trade-offs for each design decision.
- Debug memory leaks, deadlocks, connection pools, and latency problems.

---

# Recommended Employee Management Milestones

## Milestone 1: Reliable CRUD Application

- Complete Employee and Department CRUD.
- Separate DTOs from entities.
- Add validation and standardized errors.
- Add transaction boundaries.
- Add service and controller tests.

## Milestone 2: Production-Like API

- Add pagination, sorting, searching, and filtering.
- Add PostgreSQL.
- Add Flyway or Liquibase.
- Add OpenAPI.
- Add logging and correlation IDs.
- Add Actuator.

## Milestone 3: Full-Stack Application

- Add Angular employee and department screens.
- Handle authentication and authorization.
- Add Redis caching.
- Add CI/CD and Docker.

## Milestone 4: Distributed and Cloud Application

- Split one service boundary carefully.
- Add messaging and resilience.
- Deploy to the cloud.
- Add tracing and dashboards.
- Document architecture and failure scenarios.

---

# Learning Backlog by Priority

## Learn Immediately

1. Java Core
2. HTTP and REST
3. JUnit and Mockito
4. Transaction internals
5. SQL and database migrations

## Learn Before Angular

1. API contracts
2. OpenAPI
3. CORS
4. Standardized responses
5. Authentication basics

## Learn Before Microservices

1. Testing
2. Database transactions
3. Security
4. Observability
5. Docker
6. Caching
7. Fault tolerance

## Learn After Production Foundations

1. Kubernetes
2. Distributed tracing
3. Kafka
4. Cloud architecture
5. AI integration
6. High-level system design

---

# Daily and Weekly Study Plan

## Recommended Schedule

- **Study days:** Monday to Saturday
- **Rest or light review:** Sunday
- **Daily time:** 2.5 to 3.5 hours
- **Minimum consistent schedule:** 6 days per week
- **Recommended pace:** 20 to 24 weeks

Do not extend a topic for only passive reading. Move forward when the code and explanation are complete.

## Default Daily Template

### 45 to 60 minutes: Concept Review

- Read only the topic section needed for today.
- Create a short list of:
  - Purpose
  - Input
  - Output
  - Failure mode
  - Trade-off
- Write a small example if the topic does not already have one.

### 90 to 120 minutes: Implementation

- Make one focused change in the Employee Management project.
- Follow an existing pattern instead of copying many unrelated features.
- Use a short git commit for a meaningful checkpoint.
- Do not start more than one major feature in the same session.

### 30 to 45 minutes: Testing

- Add or update the smallest test covering the change.
- Run the smallest relevant Maven command.
- Fix compile failures before moving to the next topic.

### 15 to 30 minutes: Recall and Documentation

- Explain the topic in a personal summary.
- Update the Markdown notes with only verified code and conclusions.
- Record unresolved questions for the next study session.

## Weekly Template

### Monday: Concept and baseline

- Learn the week's main concept.
- Inspect the current code and identify the change needed.
- Write the test first when practical.

### Tuesday: Implementation

- Implement the core behavior.
- Keep the change isolated and connected to the project.

### Wednesday: Edge cases

- Test failure cases, invalid input, empty collections, and not-found behavior.
- Improve exception handling or validation.

### Thursday: Integration

- Connect the feature to the controller, service, repository, DTO, or database.
- Check behavior through HTTP or tests.

### Friday: Interview preparation

- Explain the week in plain language.
- Write 5 to 10 possible interview questions.
- Practice answering without opening the code.

### Saturday: Project milestone

- Complete one milestone checklist item.
- Run tests or the application.
- Review recent git changes.
- Record bugs and remaining work.

### Sunday: Recovery and revision

- Light review only.
- Revisit weak topics.
- Plan the next week.
- Do not add a new major topic while tired.

---

# 20-Week Learning Plan

The plan assumes 2.5 to 3.5 study hours per day.

## Weeks 1 to 2: Transaction and Hibernate Foundations

**Primary topic:** Stage 7

Week 1:

- Monday: Transaction proxy behavior and `@Transactional`.
- Tuesday: Required propagation and read-only transactions.
- Wednesday: Isolation levels and ACID.
- Thursday: Commit and rollback behavior.
- Friday: Checked and unchecked rollback exceptions.
- Saturday: Add transaction-focused tests and one rollback scenario.
- Sunday: Review and correct transaction notes.

Week 2:

- Monday: Transient, managed, detached, and removed entities.
- Tuesday: Dirty checking and JPA saves.
- Wednesday: Lazy and eager loading.
- Thursday: Open-in-view and `LazyInitializationException`.
- Friday: DTO projections and `JOIN FETCH`.
- Saturday: Identify and fix one N+1 query in the project.
- Sunday: Write 10 transaction/Hibernate interview answers.

**Exit condition:** You can explain transactions, rollback, entity state, dirty checking, and N+1.

## Week 3: Java Core and JVM Foundations

- Monday: Classes, encapsulation, interfaces, and object modeling.
- Tuesday: Collections and generics.
- Wednesday: Enums and exception design.
- Thursday: Streams, lambda expressions, and Optional.
- Friday: Heap, stack, and garbage collection basics.
- Saturday: Refactor one part of the project and improve exception handling.
- Sunday: Review Java interview fundamentals.

**Exit condition:** You can explain the Java code used in the project from the JVM and language levels.

## Weeks 4 to 5: HTTP, API Contracts, and Testing

Week 4:

- Monday: HTTP structure and status codes.
- Tuesday: REST resource and URL design.
- Wednesday: PUT, PATCH, DELETE, and idempotency.
- Thursday: CORS and standardized error responses.
- Friday: OpenAPI/Swagger documentation.
- Saturday: Improve and document the Employee Management API.
- Sunday: Create an API test checklist.

Week 5:

- Monday: JUnit 5 lifecycle and assertions.
- Tuesday: Mockito basics.
- Wednesday: Service unit tests.
- Thursday: `@WebMvcTest` and MockMvc.
- Friday: Validation and exception-handler tests.
- Saturday: Add integration tests for employee and department flows.
- Sunday: Run the complete test suite and fix failures.

**Exit condition:** Endpoints and validation have focused tests and an API contract.

## Weeks 6 to 7: SQL and Database Engineering

Week 6:

- Monday: ER model and relationship cardinality.
- Tuesday: Normalization and denormalization.
- Wednesday: Joins, grouping, subqueries, and window functions.
- Thursday: Constraints and referential integrity.
- Friday: PostgreSQL or MySQL setup.
- Saturday: Move the project database from H2 to PostgreSQL/MySQL.
- Sunday: Compare H2 and the new database.

Week 7:

- Monday: B-tree and composite indexes.
- Tuesday: Reading basic `EXPLAIN` plans.
- Wednesday: Locking and deadlocks.
- Thursday: Flyway or Liquibase.
- Friday: Create and apply an additive schema migration.
- Saturday: Load-test or benchmark a small query.
- Sunday: Document database decisions.

**Exit condition:** The project uses a persistent relational database and version-controlled migrations.

## Weeks 8 to 9: SOLID and Design Patterns

Week 8:

- Monday: SOLID principles.
- Tuesday: Refactoring and code smells.
- Wednesday: Naming and small cohesive methods.
- Thursday: Strategy pattern.
- Friday: Factory and Builder patterns.
- Saturday: Refactor sorting or filtering with a suitable pattern.
- Sunday: Write before-and-after notes.

Week 9:

- Monday: Observer and Decorator.
- Tuesday: Repository and service responsibilities.
- Wednesday: API versioning.
- Thursday: Response wrappers and error design.
- Friday: Remove duplicated service or DTO logic.
- Saturday: Run tests and review refactoring changes.
- Sunday: Explain two patterns and why they fit or do not fit.

**Exit condition:** The code is cohesive, and patterns are used to solve real problems rather than for display.

## Weeks 10 to 11: Angular Integration

Week 10:

- Monday: TypeScript and standalone components.
- Tuesday: Templates and component communication.
- Wednesday: Angular services and dependency injection.
- Thursday: Reactive forms.
- Friday: Routing and route guards.
- Saturday: Build department and employee list screens.
- Sunday: Review and polish UI state handling.

Week 11:

- Monday: `HttpClient` and API service.
- Tuesday: Observables and RxJS operators.
- Wednesday: Interceptors.
- Thursday: Pagination and sorting UI.
- Friday: Loading and error states.
- Saturday: Complete create, edit, and delete flows.
- Sunday: Run an end-to-end frontend/backend flow.

**Exit condition:** The Angular UI can perform full CRUD against the backend.

## Weeks 12 to 13: Security and Observability

Week 12:

- Monday: Authentication and authorization.
- Tuesday: Spring Security filter chain.
- Wednesday: Password hashing.
- Thursday: JWT and refresh tokens.
- Friday: Roles and `@PreAuthorize`.
- Saturday: Secure employee endpoints.
- Sunday: Review security failure cases.

Week 13:

- Monday: SLF4J and Logback.
- Tuesday: Structured logs and MDC.
- Wednesday: Correlation IDs.
- Thursday: Spring Actuator and health checks.
- Friday: Micrometer and Prometheus basics.
- Saturday: Add metrics and tracing context.
- Sunday: Investigate one simulated API failure.

**Exit condition:** The application has authentication, authorization, logs, health, metrics, and trace context.

## Weeks 14 to 15: Caching and Microservices

Week 14:

- Monday: Spring Cache.
- Tuesday: Cacheable data and invalidation.
- Wednesday: Redis.
- Thursday: TTL and cache consistency.
- Friday: `@Async` and CompletableFuture.
- Saturday: Add Redis caching to department lookups.
- Sunday: Measure cache behavior.

Week 15:

- Monday: Domain decomposition.
- Tuesday: API Gateway and service discovery.
- Wednesday: OpenFeign.
- Thursday: Circuit breaker and retry.
- Friday: Kafka or RabbitMQ fundamentals.
- Saturday: Split or simulate one bounded context.
- Sunday: Document failure and consistency behavior.

**Exit condition:** You understand distributed communication and have fixed or handled one partial failure.

## Weeks 16 to 17: Docker, CI/CD, and Cloud

Week 16:

- Monday: Docker concepts.
- Tuesday: Multi-stage Dockerfile.
- Wednesday: Docker Compose.
- Thursday: Environment profiles and secrets.
- Friday: GitHub Actions or GitLab CI.
- Saturday: Containerize and run the application stack.
- Sunday: Review image and deployment configuration.

Week 17:

- Monday: Kubernetes concepts.
- Tuesday: Deployments and Services.
- Wednesday: ConfigMaps and secrets.
- Thursday: Managed database.
- Friday: Cloud deployment.
- Saturday: Deploy and verify the application.
- Sunday: Document rollback and monitoring.

**Exit condition:** Builds, tests, containers, and deployment are reproducible.

## Weeks 18 to 19: AI Integration and System Design

Week 18:

- Monday: Spring AI and ChatClient.
- Tuesday: Prompt templates and structured outputs.
- Wednesday: Tool calling.
- Thursday: Security and human approval.
- Friday: Embeddings and vector databases.
- Saturday: Build a small RAG or employee-summary feature.
- Sunday: Review prompt injection and output validation.

Week 19:

- Monday: Low-level design fundamentals.
- Tuesday: Parking lot or rate limiter design.
- Wednesday: High-level design fundamentals.
- Thursday: URL shortener or notification system design.
- Friday: Employee Management scale design.
- Saturday: Draw architecture and data-flow diagrams.
- Sunday: Conduct a timed system-design mock.

**Exit condition:** You can design, defend, and question an architecture and explain AI boundaries.

## Week 20: Consolidation and Interview Readiness

- Monday: Review Java, SQL, HTTP, and REST.
- Tuesday: Review Spring, JPA, and transactions.
- Wednesday: Review testing and security.
- Thursday: Review observability, caching, and microservices.
- Friday: Complete a timed mock interview.
- Saturday: Complete a full project demonstration.
- Sunday: Identify the top five weak areas and schedule the next month.

**Exit condition:** You can explain the project architecture and solve focused backend interview questions.

---

# First 30-Day Accelerated Plan

Use this shorter plan if you want immediate structure.

## Days 1 to 7

- Complete transaction propagation and rollback behavior.
- Add 10 focused Hibernate and transaction notes.
- Add transaction tests.

## Days 8 to 14

- Review Java collections and exceptions.
- Learn HTTP status codes and REST conventions.
- Add API contract validation and OpenAPI.

## Days 15 to 21

- Learn JUnit 5 and Mockito.
- Test the Employee and Department services.
- Test controller validation and exceptions.

## Days 22 to 30

- Add PostgreSQL.
- Add Flyway or Liquibase.
- Add one migration.
- Add logs and a correlation ID.
- Run an end-to-end application check.

---

# Weekly Progress Tracker

Copy this table into notes or update it every Friday.

| Week | Main Topic | Code Completed | Tests Added | Interview Confidence | Remaining Blockers |
| --- | --- | --- | --- | --- | --- |
| 1 | Transactions |  |  | 1-5 |  |
| 2 | JPA and Hibernate |  |  | 1-5 |  |
| 3 | Java Core |  |  | 1-5 |  |
| 4 | HTTP and API |  |  | 1-5 |  |
| 5 | Testing |  |  | 1-5 |  |
| 6 | SQL |  |  | 1-5 |  |
| 7 | Database migrations |  |  | 1-5 |  |

## Friday Progress Rule

A week is successful when it produces all of the following:

- One documented concept.
- One verifiable code change.
- One test or behavior check.
- Five interview explanations.
- A clear list of unresolved weaknesses.
