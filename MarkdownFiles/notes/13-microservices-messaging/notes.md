# Stage 14 — Microservices and Messaging

## Boundaries and costs

A microservice is an independently deployable capability with a clear boundary, data ownership, and operational lifecycle. Domain decomposition begins from business capabilities and bounded contexts, not from splitting every entity or table into a service.

Microservices add network failure, latency, data duplication, deployment, observability, security, and consistency complexity. Keep a modular monolith until independent scaling, ownership, or deployment needs justify distribution.

## Synchronous communication

- An **API Gateway** can provide a client-facing entry point, routing, and selected cross-cutting policies; it should not become a hidden monolith of business logic.
- **Service discovery** helps clients locate dynamic service instances.
- **OpenFeign** or another HTTP client simplifies service calls but does not remove timeout/retry/error semantics.
- Set explicit deadlines/timeouts; retries need backoff, jitter, and a bounded attempt policy. Retry only when safe.
- **Circuit breaker:** temporarily stops calls to a failing dependency to limit cascading failure.
- **Bulkhead:** limits resource use for one dependency/path so it cannot consume all capacity.
- **Rate limiting:** bounds request rate.

Retries can amplify load. Apply resilience controls together with observability and idempotency.

## Messaging

Messaging decouples producer and consumer in time but introduces delivery, ordering, schema, and duplicate-processing concerns.

- **Kafka:** distributed append-only log with topics and partitions. Partitions provide parallelism and ordering within a partition; consumer groups divide work among consumers. Ordering across all partitions is not generally guaranteed.
- **RabbitMQ:** message broker with exchanges, queues, routing, acknowledgements, and consumer delivery controls; often suitable for work-queue/routing patterns.
- **Producer:** emits records/messages.
- **Consumer:** processes messages and acknowledges or commits progress.
- **Dead-letter queue (DLQ):** stores messages that cannot be processed after defined attempts for investigation/replay.
- **Event contract:** versioned schema and semantics agreed by producer and consumers.

Assume at-least-once delivery unless the system specifically proves otherwise; consumers should be idempotent. “Exactly once” claims have a limited scope and do not automatically make external side effects exactly once.

## Distributed consistency

A database transaction typically cannot atomically include an arbitrary remote service call or broker publication. A **Saga** models a long-running workflow as local transactions with compensating actions. Compensation is a new business action, not a time machine.

The **outbox pattern** stores a business change and an event record in the same local database transaction. A publisher later delivers the outbox event. Consumers must still handle duplicates; outbox delivery is generally eventual.

Choose synchronous request/response for immediate results and simple dependencies; choose events for decoupled, asynchronous workflows. Explain consistency and user-visible pending states.

## Practice

Write an employee-created event contract, publish it through an outbox-style flow, consume it idempotently, and simulate duplicate delivery and consumer failure. Do not split employee and department services merely to practice microservices; first identify ownership and consistency boundaries.

## Interview questions

### Why not start with microservices?

**How to tackle:** Discuss distributed-systems cost versus a real driver.

**Answer:** A modular monolith has simpler local calls, transactions, testing, and deployment. Microservices add network failures, eventual consistency, service operation, and observability needs. I split when independent ownership, deployment, or scaling provides enough value to justify those costs.

### Synchronous versus asynchronous communication?

**How to tackle:** Compare immediate response with decoupling and eventual consistency.

**Answer:** Synchronous HTTP is useful when the caller needs an immediate result and coupling is acceptable. Asynchronous messaging decouples availability and processing time but requires event contracts, duplicate handling, ordering decisions, and eventual-consistency UX. The workflow's business semantics decide.

### What is a circuit breaker?

**How to tackle:** Explain state behavior and what it protects.

**Answer:** A circuit breaker tracks failures and, after a threshold, rejects calls temporarily rather than continuing to overload a failing dependency. It can later allow limited probes to recover. It complements timeouts and fallback policy; it does not repair the dependency.

### What is the outbox pattern?

**How to tackle:** State the dual-write failure and atomic local remedy.

**Answer:** It addresses the failure gap between committing a database change and publishing an event. The application stores the domain update and outbox row in one database transaction; a separate publisher delivers the event. Delivery can repeat, so consumers should be idempotent.

### Kafka topic, partition, and consumer group?

**How to tackle:** Explain storage, ordering/parallelism, and work distribution.

**Answer:** A topic is a named event stream divided into partitions. A partition is an ordered log and the unit of parallelism; ordering is guaranteed within a partition, not across the whole topic. Consumers in one group split partitions so each partition is handled by one group member at a time.

### What is a Saga?

**How to tackle:** Explain local commits plus compensation for a multi-step workflow.

**Answer:** A Saga coordinates a sequence of local transactions across services. If a later step fails, compensating actions attempt to restore an acceptable business state. It avoids a long distributed database transaction but requires explicit failure and compensation design.

## Visual model: asynchronous employee-created event

```mermaid
sequenceDiagram
    participant API as Employee API
    participant DB as Employee database
    participant Outbox as Outbox publisher
    participant Broker as Message broker
    participant Consumer as Reporting consumer
    API->>DB: Begin local transaction
    API->>DB: Insert employee + outbox event
    API->>DB: Commit
    Outbox->>DB: Read unpublished event
    Outbox->>Broker: Publish EmployeeCreated
    Broker-->>Consumer: Deliver event (may redeliver)
    Consumer->>Consumer: Deduplicate and update projection
```

The employee record and outbox row commit atomically in one database. Publishing happens later; a consumer may receive the event more than once, so it tracks processed event IDs or makes the operation naturally idempotent.

## Integration walkthrough: add messaging without splitting the app

1. Define the business event as a fact that has already happened (`EmployeeCreated`), not as an imperative command to another service.
2. Specify a versioned schema: event ID, event type/version, occurred-at timestamp, aggregate ID, and only the fields consumers need.
3. Choose a broker (Kafka for partitioned durable event logs; RabbitMQ for broker-routed work/queue patterns) based on ordering, replay, throughput, and operations.
4. For reliable database-to-broker publication, write an outbox row in the same transaction as the employee. A publisher retries delivery and marks progress.
5. Make the consumer idempotent; acknowledge/commit only after successful processing or durable handoff.
6. Set timeouts, bounded retries/backoff, DLQ policy, schema compatibility rules, and monitoring for consumer lag.
7. Test duplicate delivery, poison messages, broker outage, consumer restart, and replay.
8. Keep the existing application modular until there is a concrete boundary and independent deployment need.

## Real-world example: order confirmation

An order service accepts an order, reserves inventory, and requests payment. If payment fails after reservation, the system may release the inventory as a compensating action. The steps commit locally and communicate asynchronously; the UI may show “processing” before final confirmation. This is not a single ACID transaction spanning all services.

### Further reading

- [Apache Kafka Documentation](https://kafka.apache.org/documentation/)
- [RabbitMQ Tutorials](https://www.rabbitmq.com/tutorials)
- [Spring for Apache Kafka Reference](https://docs.spring.io/spring-kafka/reference/)
- [Spring Cloud Circuit Breaker](https://docs.spring.io/spring-cloud-circuitbreaker/reference/)
- [microservices.io — Transactional Outbox pattern](https://microservices.io/patterns/data/transactional-outbox.html)
- [Microsoft — Transactional Outbox pattern](https://learn.microsoft.com/en-us/azure/architecture/databases/guide/transactional-out-box-cosmos)
- [CloudEvents specification](https://cloudevents.io/)
