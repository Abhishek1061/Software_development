# Stage 5 — HTTP and API Fundamentals

## HTTP request/response model

An HTTP request has a method, target URI, headers, and optionally a body. A response has a status code, headers, and optionally a body. JSON is a common representation, identified by `Content-Type: application/json`; `Accept` communicates acceptable response types.

- **Path variable:** identifies a resource, such as `/employees/42`.
- **Query parameter:** refines a collection operation, such as `/employees?page=0&size=20`.
- **Header:** carries metadata, such as authorization, content type, caching, or correlation data.

## HTTP methods and idempotency

- `GET`: retrieve; safe and idempotent by convention.
- `POST`: create or trigger an operation; generally not idempotent unless designed with an idempotency key.
- `PUT`: replace a resource representation at a known URI; intended to be idempotent.
- `PATCH`: apply partial changes; idempotency depends on the patch semantics.
- `DELETE`: remove a resource; repeated requests should converge to the same state, though responses may differ.

**Safe** means intended not to change server state. **Idempotent** means repeating the same request has the same intended effect as one request. Network retries make these semantics important.

## Status codes

- `200 OK`: successful request with a representation.
- `201 Created`: resource created; `Location` may identify it.
- `204 No Content`: successful operation without a response body.
- `400 Bad Request`: malformed or invalid request.
- `401 Unauthorized`: authentication is missing or invalid.
- `403 Forbidden`: caller is authenticated but not allowed.
- `404 Not Found`: resource not present or intentionally concealed.
- `409 Conflict`: request conflicts with current state, such as a duplicate unique value.
- `422 Unprocessable Content`: syntactically valid but semantically invalid (API convention-dependent).
- `429 Too Many Requests`: rate limit exceeded.
- `500 Internal Server Error`: unexpected server failure.
- `503 Service Unavailable`: temporarily unable to handle requests.

Choose a consistent API policy; do not expose internal exception messages as public contracts.

## REST resource design

Model nouns and relationships as resources: `/api/v1/employees/{id}`. Use query parameters for filtering, sorting, and pagination. Keep response shapes stable and document nullability, validation, errors, pagination metadata, and authentication requirements.

Versioning can be URI-based (`/v1`) or negotiated through headers/media types. URI versioning is visible and straightforward; whichever policy is chosen, avoid versioning every small additive change unnecessarily.

## CORS and content negotiation

CORS is a browser-enforced policy controlling cross-origin access. It is not authentication and does not stop non-browser clients. Configure specific trusted origins, methods, and headers rather than wildcarding credentials.

Content negotiation uses request headers such as `Accept` to choose a representation. Support it deliberately; otherwise document JSON as the contract.

## API documentation and errors

OpenAPI describes endpoints, schemas, parameters, responses, and security requirements. Keep it aligned with runtime validation and behavior. Standard error objects should provide a stable code/message and, where useful, field errors and a trace/correlation ID, while omitting stack traces and secrets.

Pagination contracts should define zero- or one-based page numbering, maximum size, default sort, and ordering stability. For large changing datasets, cursor/keyset pagination may be more robust than offsets.

## Interview questions

### PUT versus PATCH?

**How to tackle:** Compare replacement semantics with partial-update semantics, including retries.

**Answer:** PUT conventionally replaces the representation at a known URI and is idempotent. PATCH describes a partial change and may or may not be idempotent depending on the operation. I document omitted/null field semantics and make retry behavior explicit.

### What does idempotency mean?

**How to tackle:** Define effect, not identical response bytes; give a payment or retry example.

**Answer:** Repeating an operation has the same intended state effect as performing it once. It matters because clients and proxies retry after timeouts when they may not know whether the server completed the first attempt. For non-idempotent creates or payments, an idempotency key can prevent duplicate processing.

### 401 versus 403?

**How to tackle:** State whether identity has been established.

**Answer:** 401 means valid authentication credentials are absent or invalid; 403 means the caller is authenticated but lacks permission. Some systems intentionally return 404 to conceal resource existence, but that should be a deliberate policy.

### Is CORS a security/authentication mechanism?

**How to tackle:** Limit it to browser behavior.

**Answer:** No. CORS controls whether browsers expose cross-origin responses to frontend code. It does not authenticate callers, authorize actions, or prevent direct HTTP clients from making requests. Server-side authorization is still required.

### How should an API handle validation errors?

**How to tackle:** Mention status, stable shape, useful field context, and information exposure.

**Answer:** Return a consistent client error, commonly 400, with a stable error structure and field-level details where useful. Do not expose stack traces, database messages, or secrets. Document the contract and test that validation and exception handling produce it.

### Offset versus cursor pagination?

**How to tackle:** Trade ease and total counts against deep-page cost and concurrent changes.

**Answer:** Offset pagination is simple and supports page-number navigation but can become expensive for deep offsets and may shift when rows are inserted. Cursor/keyset pagination uses a stable sort key to continue after the last result, usually scaling better for sequential feeds but making arbitrary page jumps and total counts harder.

## Visual model: one API request

```mermaid
sequenceDiagram
    actor User
    participant Browser
    participant API as Spring REST API
    participant Auth as Authentication/authorization
    participant Service
    participant DB as Database
    User->>Browser: Search "Lee"
    Browser->>API: GET /api/v1/employees?name=Lee&page=0
    API->>Auth: Authenticate and authorize
    Auth-->>API: Caller may read employees
    API->>Service: Search and page
    Service->>DB: Parameterized query
    DB-->>Service: Rows + page metadata
    Service-->>API: Response DTOs
    API-->>Browser: 200 + JSON + cache/request headers
```

## Build and integrate an API contract

For an employee list endpoint:

1. Write the contract first: `GET /api/v1/employees`, supported filters, pagination indexing, maximum page size, sort fields, response schema, and error schema.
2. Choose method/status semantics: `GET` is safe; creation uses `POST` and normally returns `201` plus the created representation; deletion can return `204`.
3. Bind query parameters to typed controller inputs and validate bounds/allowlisted sort fields.
4. Enforce authentication and authorization on the server before returning data.
5. Pass validated filters to a parameterized repository query; never concatenate user text into SQL.
6. Map result fields to an explicit response DTO and return consistent metadata.
7. Publish the contract using OpenAPI and test both success and error responses.
8. Configure CORS only for the frontend origin(s) that need browser access; test from a browser as well as an API client.

## Real-world example: a retried create request

A browser sends `POST /employees`; the server saves the employee, but the network drops before the response reaches the browser. The browser cannot know whether the write happened. Blindly retrying can create a duplicate. For operations where duplicate execution is harmful, design an idempotency key, store the key/result atomically with the operation, and return the same logical outcome for a retry.

### Terms to recognize

| Term | Plain-language meaning |
| --- | --- |
| Contract | Agreed request, response, error, and compatibility behavior. |
| Representation | Resource data encoded in a format such as JSON. |
| Idempotency key | Client-supplied operation identifier used to deduplicate safe retries. |
| CORS | Browser policy governing cross-origin response access. |
| Content negotiation | Selecting a response representation based on request preferences. |
| OpenAPI | Machine-readable description of an HTTP API. |

### Further reading

- [MDN — HTTP](https://developer.mozilla.org/en-US/docs/Web/HTTP)
- [RFC 9110 — HTTP Semantics](https://www.rfc-editor.org/rfc/rfc9110)
- [MDN — CORS](https://developer.mozilla.org/en-US/docs/Web/HTTP/CORS)
- [OpenAPI Specification](https://spec.openapis.org/oas/latest.html)
- [Spring Framework — Web](https://docs.spring.io/spring-framework/reference/web.html)
