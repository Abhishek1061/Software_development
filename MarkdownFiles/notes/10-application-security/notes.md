# Stage 11 — Application Security

## Authentication and authorization

- **Authentication:** establish who the caller is.
- **Authorization:** decide what the authenticated caller may do.
- Apply least privilege: grant only the permissions needed.
- Enforce authorization on the server for every protected resource and operation; UI hiding is not enforcement.

Threat-model assets, actors, entry points, trust boundaries, and failure impact before selecting controls.

## Spring Security request flow

Spring Security's filter chain processes requests before controller handling. It can handle authentication, security context, CSRF, CORS integration, session behavior, and authorization. Configure explicit route rules, authentication mechanisms, and method security for sensitive service operations.

```java
@PreAuthorize("hasRole('ADMIN')")
public void deleteEmployee(long id) { /* enforce at server boundary */ }
```

Use current Spring Security configuration APIs for the project's version; avoid old adapter-based examples from outdated tutorials.

## Passwords and credentials

Never store plaintext passwords or reversible password encryption. Use a password-hashing function designed for credentials, such as BCrypt with an appropriate work factor (or a suitable modern alternative supported by the platform). Salted password hashes make precomputed attacks harder. Do not log passwords, tokens, session IDs, or authorization headers.

Secrets belong in a managed secret store or protected environment configuration, not source control, images, logs, or client bundles. Rotate and scope credentials.

## Sessions, cookies, JWT

- **Session authentication:** server tracks session state; a secure cookie carries a session identifier.
- Cookie protections include `HttpOnly`, `Secure`, and an appropriate `SameSite` policy; choose settings based on deployment and cross-site requirements.
- **JWT:** signed token claims can be verified without a central session lookup, but a signed token is not encrypted by default. Validate signature, allowed algorithm, issuer, audience, expiry, and relevant claims.
- Keep access tokens short-lived and plan revocation/rotation. Refresh tokens require especially careful storage and rotation.
- A bearer token is a credential: protect it in transit and storage. Browser storage choices have different XSS/CSRF trade-offs; do not claim one storage approach is universally safe.

## CSRF, CORS, and browser threats

CSRF abuses ambient browser credentials (often cookies) to make an authenticated browser send an unwanted request. CSRF protections are important for cookie-based authentication; bearer-header configurations have a different threat profile but still require careful design.

CORS controls browser cross-origin response access; it does not authorize API callers. Configure explicit trusted origins and never treat CORS as an access-control policy.

Validate input at boundaries, use parameterized database queries, encode output in the correct context, and set secure browser headers to mitigate common injection and script risks.

## Roles, resource authorization, OAuth2/OIDC

Role-based checks are useful but often insufficient when access depends on ownership, tenant, or resource state. Check object-level access at the service boundary (for example, whether this user may edit this employee).

OAuth 2.0 is an authorization framework. OpenID Connect adds an identity layer on top of OAuth 2.0. Use a vetted identity provider/library rather than designing a token protocol yourself. Keycloak is one option for identity and access management.

## Interview questions

### Authentication versus authorization?

**How to tackle:** Define identity versus permission and give one request flow.

**Answer:** Authentication establishes the caller's identity; authorization decides whether that identity can perform an action on a resource. After authentication, the server must still check roles, permissions, ownership, or tenant scope for each protected operation.

### Is a JWT encrypted?

**How to tackle:** Distinguish signing from confidentiality and state validation requirements.

**Answer:** A typical signed JWT is encoded and signed, not encrypted; its claims can be read by anyone holding it. The server must validate signature and claims such as issuer, audience, and expiry. Sensitive data should not be placed in a readable token unless a separately designed encryption scheme is used.

### What is CSRF and when is protection needed?

**How to tackle:** Describe browser ambient credentials and distinguish token transport.

**Answer:** CSRF tricks a browser into sending an authenticated request using credentials the browser attaches automatically, commonly cookies. Cookie-authenticated applications generally need CSRF defenses. A bearer token manually attached in an authorization header changes this risk, but does not remove other security requirements.

### Why hash passwords instead of encrypting them?

**How to tackle:** Explain that the server only needs to verify, not recover, a password.

**Answer:** Password verification needs to compare a candidate with a stored verifier, not recover the original. A slow salted password hash such as BCrypt raises the cost of guessing if the database is stolen. Encryption is reversible and creates a key whose compromise reveals every password.

### What is the difference between OAuth2 and OpenID Connect?

**How to tackle:** Explain authorization grant versus identity layer.

**Answer:** OAuth 2.0 is an authorization framework for delegated access. OpenID Connect builds an identity/authentication layer on OAuth 2.0 and defines identity claims and an ID token. An API access token and an OIDC ID token have different intended audiences and uses.

### Why is frontend authorization insufficient?

**How to tackle:** Point out that the client is controlled by the user.

**Answer:** A user can bypass UI checks and call the endpoint directly. The backend must enforce permissions on every request and resource, while frontend guards only improve navigation and presentation.

### How should JWTs be validated?

**How to tackle:** Cover cryptographic verification plus semantic claim checks.

**Answer:** Verify the signature using a trusted key and an explicitly allowed algorithm, then validate issuer, audience, expiry/not-before, and application-specific claims. Token parsing alone is not validation. Key rotation and refresh/revocation policy also need to be planned.

## Visual model: authenticated API call

```mermaid
sequenceDiagram
    actor User
    participant UI as Angular client
    participant IdP as Identity provider
    participant API as Spring Security filter chain
    participant Service
    participant DB as Database
    User->>UI: Sign in
    UI->>IdP: Authentication flow
    IdP-->>UI: Credential/session result
    UI->>API: Request with configured credential
    API->>API: Validate identity and token/session
    API->>API: Authorize role + resource/tenant access
    API->>Service: Invoke allowed operation
    Service->>DB: Read/write permitted data
    DB-->>Service: Result
    Service-->>UI: Safe response
```

The actual secure browser flow depends on whether the application uses a server session, an OAuth2/OIDC client, or a separately designed bearer-token architecture. Do not copy a storage pattern without considering XSS, CSRF, same-site deployment, and token lifecycle.

## Integration walkthrough: secure one employee endpoint

1. Decide the identity provider and authentication model; use a maintained Spring Security/OIDC library rather than implementing token cryptography.
2. Configure the filter chain for public health/documentation routes and protected application routes; default to denying unknown access.
3. Establish an authenticated principal and map claims/groups to application authorities in one controlled place.
4. Add method/resource authorization at the service boundary: role checks alone are not enough if employees are tenant- or owner-scoped.
5. Validate JWT signature, issuer, audience, expiry, and key rotation when JWT bearer tokens are used; do not treat decoded claims as verified.
6. Protect session cookies with appropriate `HttpOnly`, `Secure`, and `SameSite` settings; configure CSRF defenses for cookie-authenticated state-changing requests.
7. Store secrets outside source control and logs; use least-privilege credentials and rotation.
8. Test unauthenticated, authenticated-but-forbidden, authorized, cross-tenant, expired credential, and validation-failure scenarios.
9. Configure CORS for the browser deployment, but separately test authorization by calling the API directly.

### Example configuration shape for a bearer-token API

This is an illustration of a stateless API authenticated by bearer tokens, not a universal configuration to paste into every application. It assumes the required Spring Security resource-server dependencies and issuer/JWK configuration are present. A browser application authenticated by cookies has different CSRF requirements.

With `import org.springframework.security.config.Customizer;`:

```java
@Bean
SecurityFilterChain apiSecurity(HttpSecurity http) throws Exception {
    return http
        .authorizeHttpRequests(authorize -> authorize
            .requestMatchers("/actuator/health").permitAll()
            .anyRequest().authenticated())
        .oauth2ResourceServer(resourceServer ->
            resourceServer.jwt(Customizer.withDefaults()))
        .build();
}
```

This requires authentication for other requests and delegates token verification to Spring Security's resource-server support. Add role/resource checks separately; authentication alone does not grant access to every employee. Configure trusted issuer/audience and CSRF behavior for the actual token transport and deployment rather than disabling protections by habit.

## Real-world example: tenant data leakage

An authenticated employee from company A requests `/employees/123`, where employee 123 belongs to company B. A valid login proves identity only. The service must verify that the caller is allowed to access that specific resource and tenant before returning it. This is object-level authorization; checking only “is logged in?” or “has role USER?” is insufficient.

### Further reading

- [Spring Security Reference](https://docs.spring.io/spring-security/reference/)
- [Spring Security — Servlet architecture](https://docs.spring.io/spring-security/reference/servlet/architecture.html)
- [Spring Security — OAuth2 Resource Server JWT](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html)
- [OWASP Cheat Sheet Series](https://cheatsheetseries.owasp.org/)
- [OWASP Password Storage Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html)
- [OWASP JSON Web Token Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/JSON_Web_Token_for_Java_Cheat_Sheet.html)
- [OpenID Connect specifications](https://openid.net/developers/specs/)
