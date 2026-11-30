# Stage 10 — Frontend Integration with Angular

## TypeScript and Angular

TypeScript adds static types to JavaScript and compiles to JavaScript. Types catch many errors during development but do not validate untrusted runtime JSON. Treat API responses as data that still needs validation when trust or correctness requires it.

Modern Angular supports standalone components; NgModules remain relevant in existing applications and some libraries. A component owns a view and presentation behavior. Templates bind data and events. Services hold reusable application logic or HTTP access. Angular dependency injection provides services at configured scopes.

## Components and communication

Use inputs to pass data down and outputs/events to communicate user actions upward. Keep components focused; extract repeated UI behavior without creating excessive layers. Use a typed view model rather than coupling templates directly to backend entities.

## Reactive forms

Reactive forms define form state and validators in TypeScript. They are useful for dynamic forms and explicit validation flows. Mirror backend validation for usability, but the backend remains authoritative.

## `HttpClient`, Observables, and RxJS

`HttpClient` methods return Observables. An Observable is a stream description; subscription starts or observes work depending on the source. Angular's `async` pipe manages subscriptions for template-bound streams. For imperative subscriptions, manage lifecycle and cancellation to avoid leaks.

Use RxJS operators deliberately:

- `map`: transform emitted values.
- `tap`: perform side effects without changing values.
- `catchError`: translate/propagate errors.
- `switchMap`: switch to a new inner operation and unsubscribe from the previous one (useful for search-as-you-type).
- `concatMap`: preserve sequential order.
- `mergeMap`: allow concurrent inner work.
- `exhaustMap`: ignore new triggers while work is active.

Choose operators based on concurrency and cancellation semantics, not just syntax.

```ts
searchTerms.pipe(
  debounceTime(250),
  distinctUntilChanged(),
  switchMap(term => this.http.get<EmployeePage>('/api/v1/employees', {
    params: { name: term }
  }))
);
```

## Interceptors, routing, and UI states

HTTP interceptors can add cross-cutting headers, correlation IDs, or handle common authentication failures. Avoid retrying non-idempotent operations blindly. Route guards improve navigation UX but are not authorization boundaries; the backend must enforce permissions.

Represent loading, success, empty, and error states explicitly. Display useful validation errors without exposing sensitive server details. On create/update/delete, refresh or update local state consistently.

## CORS and pagination

The backend must allow the intended browser origin and methods; CORS is not a replacement for authentication. Keep the frontend's page/sort/filter contract aligned with the API, including page indexing and maximum size. Use stable sorting where records can change during paging.

## Employee Management practice

Build employee and department list/forms. Use a typed API service, reactive forms, loading/error states, paging/sorting, and an interceptor only for cross-cutting concerns. Test both successful and failed HTTP paths with Angular's HTTP testing utilities.

## Interview questions

### What is Angular dependency injection?

**How to tackle:** Explain service creation scope and why injection helps testing.

**Answer:** Angular's injector creates and supplies dependencies such as services to components or other services. Provider scope determines instance lifetime. It reduces manual construction and makes dependencies replaceable in tests, but provider scope should be chosen intentionally.

### What is an Observable?

**How to tackle:** Compare it to a value/promise and mention stream lifecycle.

**Answer:** An Observable represents a potentially asynchronous stream of values over time, including completion or error. Unlike a Promise, it can emit multiple values and supports operators such as cancellation and transformation. Subscription behavior depends on the source; Angular's `async` pipe is a convenient lifecycle-managed consumer.

### `switchMap` versus `mergeMap`?

**How to tackle:** Focus on concurrency and cancellation behavior.

**Answer:** `switchMap` unsubscribes from the prior inner stream when a new source value arrives, which suits latest-search results. `mergeMap` allows concurrent inner work and can emit results out of order. For ordered mutations, `concatMap` may be better; for ignoring duplicate triggers during active work, `exhaustMap` may fit.

### Are route guards security?

**How to tackle:** Distinguish client navigation from server authorization.

**Answer:** No. Guards control client-side navigation and can improve user experience, but users can call APIs directly or modify client code. Every protected operation must be authenticated and authorized by the backend.

### How do you handle UI loading and errors?

**How to tackle:** Describe explicit states and user-recoverable messaging.

**Answer:** Model loading, success/empty, and error states explicitly. Show field validation beside fields, provide a safe actionable message for server/network failures, and preserve enough context for support without exposing stack traces or tokens. Tests should exercise both success and failure.

## Visual model: Angular to Spring API

```mermaid
sequenceDiagram
    actor HR
    participant Form as Angular reactive form
    participant Svc as Angular API service
    participant Int as HTTP interceptor
    participant API as Spring controller
    participant DB as Database
    HR->>Form: Enter employee details
    Form->>Form: Client-side validation
    Form->>Svc: createEmployee(request DTO)
    Svc->>Int: HttpClient POST
    Int->>API: Add approved cross-cutting headers
    API->>API: Authenticate, authorize, validate
    API->>DB: Execute application operation
    DB-->>API: Persisted result
    API-->>Form: 201 JSON or structured error
    Form-->>HR: Show success or field/error message
```

## Integration walkthrough: add the employee create flow

1. Define the backend request/response contract and verify it through OpenAPI; keep the Angular TypeScript interface aligned.
2. Create an Angular service that owns the `HttpClient` call; components should not construct URLs in multiple places.
3. Build a reactive form with required/email/positive-value checks for fast feedback. The server repeats validation as the authority.
4. On submit, prevent duplicate submissions while the request is active and represent loading/success/error states explicitly.
5. Handle `201` by showing the created result or navigating to its detail page. Handle `400` field errors, `404`, `409`, network errors, and `5xx` without displaying internal server details.
6. Configure backend CORS for the actual development/production frontend origins. CORS is not a substitute for backend authentication.
7. Use an interceptor only for genuinely cross-cutting concerns such as correlation headers or approved auth handling; never blindly retry writes.
8. Test the service with Angular's HTTP testing utilities and test the user-visible error state.

### Small Angular API-service example

The service owns the endpoint and typed request/response boundary. The component calls this service and presents the resulting state.

```ts
export interface EmployeeRequest {
  name: string;
  email: string;
  salary: number;
  departmentId: number;
}

export interface EmployeeResponse {
  id: number;
  name: string;
  email: string;
  departmentName: string;
}

@Injectable({ providedIn: 'root' })
export class EmployeeApiService {
  constructor(private readonly http: HttpClient) {}

  create(request: EmployeeRequest): Observable<EmployeeResponse> {
    return this.http.post<EmployeeResponse>('/api/v1/employees', request);
  }
}
```

`HttpClient` returns an Observable and handles JSON serialization/deserialization. The generic type documents the expected response to TypeScript; it does not runtime-validate the server's JSON. The backend still validates the request. In a real component, show loading/error/success states and test the request URL, payload, and failure path.

## Real-world analogy

The Angular form is a receptionist checking that a form is filled out before sending it. The Spring API is the authoritative office that verifies identity, permissions, and business rules. Client validation improves user experience; it cannot protect the database because a caller can bypass the browser.

### Further reading

- [Angular documentation](https://angular.dev/overview)
- [Angular — HTTP requests](https://angular.dev/guide/http)
- [Angular — Reactive forms](https://angular.dev/guide/forms/reactive-forms)
- [Angular — Dependency injection](https://angular.dev/guide/di)
- [TypeScript Handbook](https://www.typescriptlang.org/docs/handbook/intro.html)
- [RxJS documentation](https://rxjs.dev/guide/overview)
