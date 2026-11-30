# Stage 12 — Logging and Observability

## Three pillars

- **Logs** are timestamped event records with context. They help explain what happened.
- **Metrics** are numeric measurements aggregated over time, such as request rate, error rate, latency, queue depth, and JVM memory.
- **Traces** represent a request's path across components, with spans for operations and parent/child relationships.

They complement one another: metrics reveal a symptom, traces locate the slow/failing path, and logs provide event detail.

## SLF4J, Logback, and log levels

SLF4J is a logging facade; Logback is a common implementation. Use parameterized messages and structured fields:

```java
log.info("Employee created employeeId={} departmentId={}", employeeId, departmentId);
```

Levels commonly range from `TRACE`/`DEBUG` (diagnostics), `INFO` (significant normal events), `WARN` (unexpected but handled), to `ERROR` (operation failed). Avoid logging every successful low-value event or full request bodies by default. Never log passwords, tokens, personal data without a justified policy, or secret headers.

Configure levels by environment and use consistent, parseable fields in production.

## Correlation IDs and MDC

A correlation/request ID connects events for one request. Accept a client-provided identifier only with validation and a policy against spoofing; otherwise generate one. Put it in MDC (Mapped Diagnostic Context), include it in log output, propagate it through outbound calls, and clear it after request processing to prevent thread-pool leakage.

For cross-service traces, use standard trace context propagation (such as W3C Trace Context) rather than inventing unrelated identifiers.

## Health and metrics

Spring Boot Actuator exposes operational endpoints. Expose only required endpoints and protect details; health information can reveal infrastructure state. Distinguish:

- **Liveness:** should this process be restarted?
- **Readiness:** should it receive traffic now?
- **Startup:** has initialization completed?

Micrometer provides instrumentation abstractions and registry integrations. Prometheus scrapes metrics; Grafana visualizes them. Use bounded-cardinality labels: avoid IDs, emails, or arbitrary request values as labels because each unique label combination creates a time series.

## Tracing and alerting

OpenTelemetry instruments and exports traces/metrics/logs. Zipkin/Jaeger are trace backends; ELK and Application Insights provide log/telemetry capabilities depending on configuration. Instrument meaningful boundaries, propagate context, and avoid recording sensitive payloads.

Alerts should map to user impact or actionable SLO symptoms, not every internal fluctuation. Define threshold/window, owner, runbook, and severity. Alert fatigue makes important pages easier to miss.

## Employee Management practice

Add a request ID, structured logs for create/update failures, Actuator health checks, and a latency/error metric. Simulate a slow or failing dependency and follow one request through its logs/trace. Keep health details private.

## Interview questions

### Logs versus metrics versus traces?

**How to tackle:** State the question each data type answers.

**Answer:** Logs describe individual events, metrics quantify aggregate behavior over time, and traces show the path and timing of one request across components. During an incident, metrics identify a symptom, traces localize a slow segment, and correlated logs explain its details.

### What is a correlation ID?

**How to tackle:** Explain request-wide identity and propagation.

**Answer:** It is an identifier attached to events belonging to one request or operation, allowing related logs to be searched together across layers. It should be generated or validated at ingress and propagated downstream; standard trace context is preferable for distributed tracing.

### Why avoid high-cardinality metric labels?

**How to tackle:** Explain time-series explosion and cost.

**Answer:** Every distinct label combination can create a separate time series. Labels such as user IDs or request IDs can create unbounded cardinality, increasing memory, storage, and query costs. Put per-request identifiers in logs or traces instead.

### Liveness versus readiness?

**How to tackle:** Connect each probe to the orchestrator's decision.

**Answer:** Liveness asks whether the process should be restarted; readiness asks whether it should receive traffic. A dependency outage should not necessarily fail liveness and trigger restart loops, though readiness may need to reflect whether the app can serve its intended requests.

### What makes a useful alert?

**How to tackle:** Link it to impact, action, and ownership.

**Answer:** It signals a user-impacting or imminent reliability issue with a defined threshold, evaluation window, owner, and runbook action. It should be tested and tuned to avoid noisy pages and alert fatigue.

## Visual model: diagnose one slow request

```mermaid
flowchart LR
    M[Metric: p95 latency rises] --> T[Trace: identify slow span]
    T --> L[Correlated logs: inspect event/context]
    L --> H[Hypothesis: slow SQL or downstream call]
    H --> V[Measure and verify fix]
    V --> A[Add regression alert/runbook]
```

Percentiles describe a distribution: p95 is the latency below which 95% of observed requests completed in the measurement window. Average latency can hide a slow tail.

## Integration walkthrough: trace a Spring request

1. Add request/trace instrumentation through the project's Spring Boot and Micrometer/OpenTelemetry versions.
2. Ensure inbound request context is created or accepted through standard trace propagation, and outbound HTTP/database instrumentation propagates context where supported.
3. Add structured logs for meaningful business events and include the trace/request ID. Do not log request bodies, tokens, or secrets by default.
4. Define a small metric set: request count, error count, latency histogram, and dependency/pool health. Labels must be bounded (route template, method, status family), not employee ID.
5. Expose only required Actuator endpoints and protect details. Keep liveness and readiness checks semantically distinct.
6. Export to a local/dev backend first, then configure the production collector/backend and retention.
7. Trigger a controlled failure or slow query, follow metric → trace → logs, and document an actionable alert.

## Real-world example: noisy alert versus useful alert

An alert for every individual 500 response can page repeatedly during a brief blip. A rate/error-budget alert over a meaningful window is more connected to user impact. Page on symptoms that need immediate action; use dashboards/log searches for lower-severity diagnostic detail.

### Further reading

- [Spring Boot Actuator Reference](https://docs.spring.io/spring-boot/reference/actuator/index.html)
- [Micrometer Documentation](https://docs.micrometer.io/micrometer/reference/)
- [OpenTelemetry Documentation](https://opentelemetry.io/docs/)
- [Prometheus Documentation](https://prometheus.io/docs/introduction/overview/)
- [Grafana Documentation](https://grafana.com/docs/)
- [Google SRE Book — Monitoring Distributed Systems](https://sre.google/sre-book/monitoring-distributed-systems/)
