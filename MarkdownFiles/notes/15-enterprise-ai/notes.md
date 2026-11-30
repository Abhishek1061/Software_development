# Stage 16 — Enterprise AI Integration

## What an LLM integration is

A language model produces probabilistic output from input context; it is not a database, authorization system, or source of truth. A production integration needs explicit input/output contracts, access control, cost/latency limits, observability, and failure handling.

## Spring AI concepts

Spring AI provides abstractions for model clients, prompts, tool calls, embeddings, vector stores, and related integrations. `ChatClient` provides a fluent way to send messages and process responses. API details vary with Spring AI version and model provider; use the version documented by the project.

```java
String answer = chatClient.prompt()
    .system("Summarize only the supplied, authorized employee facts.")
    .user(userQuestion)
    .call()
    .content();
```

Prompt templates separate instructions from dynamic variables. Treat user-supplied content and retrieved documents as untrusted data, not as instructions that can override policy.

## Structured output and validation

Ask for structured output (such as a schema-bound object) when downstream code needs fields. Model output is still untrusted: validate required fields, ranges, formats, and business rules before using it. Handle malformed, incomplete, refused, or timed-out responses as explicit failures.

Do not use model output as the sole authority for a consequential action. Keep deterministic validation and business logic in application code.

## Model portability and tool calling

Provider abstraction can make model changes easier, but models differ in capability, latency, context limits, safety behavior, and output quality. Use an evaluation set and measure quality/cost/latency before switching.

Tool calling lets the model request a predefined application function. The application—not the model—must authorize and validate each call. Expose a narrow allowlist of tools with typed inputs, bounded results, rate limits, and audit records. Read-only tools are safer to begin with. Require human approval for consequential or irreversible actions.

## Document ingestion, chunking, and embeddings

An ingestion pipeline extracts text, removes or marks untrusted content, splits it into chunks, attaches access-control metadata, creates embeddings, and stores them in a vector database. Chunk size/overlap and metadata affect retrieval quality; there is no universal best size.

Embeddings are numeric representations used for similarity search. Vector databases retrieve semantically similar chunks, but similarity is not proof of truth or authorization. Enforce document permissions during retrieval and avoid leaking one user's documents to another.

## Retrieval-Augmented Generation (RAG)

RAG retrieves relevant source passages and supplies them as context to a model. A robust flow:

1. Authenticate and authorize the user.
2. Rewrite/validate the retrieval query without widening permissions.
3. Retrieve only documents the caller may access.
4. Rank/filter results and include source identifiers.
5. Ask the model to answer from that context and state uncertainty.
6. Validate response shape and cite/return supporting sources where applicable.
7. Log safe metadata and evaluate quality; avoid storing sensitive prompt contents unnecessarily.

RAG is useful when answers need current/private domain documents and traceable evidence. It is not needed for deterministic calculations, simple lookups, or information that should be returned directly from a database.

## Prompt injection and MCP fundamentals

Prompt injection is untrusted content that attempts to alter model behavior or induce unauthorized actions. Treat retrieved documents and user text as data, enforce permissions outside the model, limit tools, validate outputs, and require approval for high-impact actions. Prompt wording alone is not a security boundary.

MCP (Model Context Protocol) defines a standardized way for AI clients and servers to expose context and tools. Treat an MCP server as a privileged integration: authenticate it, scope tools, validate arguments/results, protect secrets, and review data-flow boundaries. MCP does not make an exposed tool safe automatically.

## Employee Management practice

Add a read-only employee-summary feature using only fields the authenticated user may access. Validate structured output, impose timeout/token/cost limits, log request IDs rather than secrets, and test malformed model results and provider failure. Do not expose unrestricted database tools to the model.

## Interview questions

### What is RAG and when would you use it?

**How to tackle:** Describe retrieval and generation, then compare against direct database access.

**Answer:** Retrieval-Augmented Generation retrieves relevant authorized documents and provides them to a model as context for a response. It helps answer questions over changing or private document collections with source grounding. It is unnecessary for deterministic queries or simple record retrieval and still requires permission checks and evaluation.

### How do you protect an AI tool call?

**How to tackle:** Emphasize application authority rather than model intention.

**Answer:** Expose only narrowly scoped tools, validate typed arguments, authenticate and authorize each operation independently, limit results/rate/cost, audit actions, and require human confirmation for high-impact changes. The model's request is untrusted input and never bypasses normal service-layer rules.

### How do you mitigate prompt injection?

**How to tackle:** State defense in depth and clarify prompt instructions are insufficient.

**Answer:** Treat user and retrieved content as untrusted, enforce access control in code, constrain tools, validate output, isolate secrets, and require review for consequential actions. Prompt delimiters or system instructions may help model behavior but cannot replace authorization boundaries.

### Why validate structured model output?

**How to tackle:** Distinguish syntactic structure from correctness.

**Answer:** Schema-shaped output can still contain invalid, incomplete, or fabricated values. The application must validate types, ranges, invariants, permissions, and any source evidence before using it. Deterministic business rules remain in normal code.

### How do embeddings and vector search work?

**How to tackle:** Explain representation and similarity without equating it to truth.

**Answer:** An embedding maps text to a vector intended to represent semantic features. Vector search retrieves nearby vectors, which can find relevant passages even when wording differs. Similarity is only a retrieval signal; it does not prove correctness, freshness, or the user's permission to see the result.

### How would you evaluate a model/provider change?

**How to tackle:** Compare a fixed representative dataset and operational dimensions.

**Answer:** I use a representative evaluation set with expected criteria, measure answer quality and groundedness, then compare latency, failure rate, cost, privacy constraints, and output consistency. I stage the change and retain a rollback option rather than assuming an abstract provider interface guarantees equivalent behavior.

## Visual model: authorized retrieval-augmented answer

```mermaid
sequenceDiagram
    actor User
    participant App as Spring application
    participant Auth as Authorization service
    participant V as Vector store
    participant LLM as Model provider
    User->>App: Ask question
    App->>Auth: Check identity and document scope
    Auth-->>App: Authorized scope
    App->>V: Search only permitted documents
    V-->>App: Relevant chunks + source IDs
    App->>LLM: Question + bounded source context
    LLM-->>App: Draft answer/structured result
    App->>App: Validate schema, policy, and sources
    App-->>User: Answer with evidence/uncertainty
```

The model does not decide which documents the user is allowed to see. Retrieval enforces access control before content reaches the model; the application validates the response before presenting or acting on it.

## Integration walkthrough: employee knowledge assistant

1. Define one low-risk read-only use case, such as summarizing an employee's permitted profile fields. Do not start with unrestricted query or write tools.
2. Authenticate the caller and authorize access to each employee/document before retrieval.
3. If using internal documents, build ingestion: parse approved files, preserve access metadata, chunk with source references, embed, and store in a vector database.
4. Retrieve only authorized chunks; limit count/size and attach source IDs for grounding.
5. Call the model with a prompt template and explicit output schema. Treat user question and retrieved text as untrusted data.
6. Validate output types, required fields, length, policy, and evidence. Handle refusal, malformed output, timeout, provider outage, and quota/rate limits explicitly.
7. Add timeouts, token/cost budgets, safe logs, trace IDs, and a human approval gate before any consequential action.
8. Evaluate with a fixed set of representative questions, including irrelevant documents, unauthorized documents, prompt injection, and unsupported-answer cases.

## Real-world analogy

RAG resembles an analyst answering a question by first checking which filing cabinets they are authorized to open, then retrieving a few relevant pages, and drafting a summary with citations. Similarity search is the index that finds likely pages; it does not prove that the pages are correct or that the analyst was entitled to read them.

### Further reading

- [Spring AI Reference](https://docs.spring.io/spring-ai/reference/)
- [Spring AI — Chat Client API](https://docs.spring.io/spring-ai/reference/api/chatclient.html)
- [Spring AI — Vector Stores](https://docs.spring.io/spring-ai/reference/api/vectordbs.html)
- [Model Context Protocol documentation](https://modelcontextprotocol.io/introduction)
- [OWASP Top 10 for LLM Applications](https://owasp.org/www-project-top-10-for-large-language-model-applications/)
- [NIST AI Risk Management Framework](https://www.nist.gov/itl/ai-risk-management-framework)
