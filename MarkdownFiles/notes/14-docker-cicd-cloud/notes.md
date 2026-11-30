# Stage 15 — Docker, CI/CD, and Cloud

## Containers and images

A **container image** is an immutable layered package of application files and metadata. A **container** is a running isolated process created from an image. Containers share the host kernel; they are not full virtual machines.

A Dockerfile should be reproducible, use a small trusted base image, pin dependencies where practical, avoid copying credentials, and run as a non-root user. Multi-stage builds separate compilation tools from the runtime image.

```dockerfile
FROM maven:3-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml .
COPY src ./src
RUN mvn -B package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /workspace/target/*.jar app.jar
USER 10001
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
```

Adapt versions and build steps to the project; do not use mutable tags or copy build credentials into image layers.

## Compose, configuration, volumes, networks

Docker Compose describes a local multi-container environment, such as the app and PostgreSQL. Containers on a user-defined network can communicate by service name. Volumes persist data beyond a container lifecycle.

Separate environment configuration from the image. Use environment-specific configuration and secret management; environment variables are not automatically secret-safe if exposed in logs or host metadata.

## Kubernetes basics

- **Pod:** scheduling unit containing one or more tightly coupled containers.
- **Deployment:** manages desired replicas and rolling updates for stateless workloads.
- **Service:** stable network endpoint/load balancing for pods.
- **ConfigMap:** non-secret configuration.
- **Secret:** sensitive configuration object; still requires access control and encryption-at-rest practices.
- **Readiness/liveness probes:** decide traffic eligibility and restart behavior.

Kubernetes is an orchestration platform, not a substitute for application health, graceful shutdown, resource limits, or secure configuration.

## CI/CD pipeline

A CI pipeline should checkout, build, run tests, perform appropriate static/security checks, package, and publish an artifact/image. A CD pipeline deploys that immutable artifact through environments with approvals/health gates as appropriate.

Use least-privilege pipeline credentials, protect release branches/environments, pin third-party actions where policy requires, and avoid printing secrets. A rollback should redeploy a known artifact or use a tested roll-forward strategy; database schema changes require compatible migration planning.

## Cloud and managed services

Understand identity, networking, regions/availability zones, observability, cost, backups, and shared responsibility. Managed databases reduce operational burden but still require capacity, access control, backups, patching policy, network design, and restore testing.

Deploy to Azure App Service/Container Apps or AWS ECS only after reproducible local container and CI behavior. Verify startup, readiness, logs, database connectivity, and a rollback path.

## Interview questions

### Image versus container?

**How to tackle:** Compare template/package to running process.

**Answer:** An image is an immutable template with filesystem layers and configuration. A container is a running instance of that image with a process and runtime state. Multiple containers can be created from the same image.

### Why multi-stage Docker builds?

**How to tackle:** Mention build/runtime separation and attack surface.

**Answer:** The build stage can contain compilers and tools, while the final stage copies only the runtime artifact into a smaller image. This reduces image size and unnecessary tools in production, improving distribution and reducing attack surface.

### What is the purpose of CI?

**How to tackle:** Connect automation to repeatability and early feedback.

**Answer:** Continuous integration automatically validates changes with reproducible builds and tests so regressions are detected early. A CI pipeline should produce a traceable artifact; CD deploys that artifact with health checks and controlled release practices.

### ConfigMap versus Secret?

**How to tackle:** Differentiate sensitivity, then note access controls remain required.

**Answer:** ConfigMaps hold non-sensitive configuration; Secrets are intended for sensitive values. A Secret is not safe merely because of its type—restrict access, protect storage and transport, avoid logging it, and prefer an external secret manager where appropriate.

### How do you roll back a deployment with a schema change?

**How to tackle:** Explain application artifact rollback versus irreversible data changes.

**Answer:** First determine whether the old application version remains compatible with the new schema. Expand/contract migrations aim to preserve that compatibility. Roll back to a known artifact if safe; otherwise roll forward with a fix. I do not assume a destructive database migration can be reversed automatically.

## Visual model: build once, promote the artifact

```mermaid
flowchart LR
    SRC[Git commit] --> CI[Build and test]
    CI --> IMG[Versioned container image]
    IMG --> REG[Container registry]
    REG --> DEV[Development deployment]
    DEV --> CHECK[Health and smoke checks]
    CHECK --> STAGE[Staging]
    STAGE --> PROD[Production with rollout/rollback plan]
```

Promote the same immutable image between environments; inject environment configuration at deployment time. Do not rebuild subtly different artifacts for each environment.

## Integration walkthrough: local to cloud

1. Create a multi-stage Dockerfile that packages the app, runs as a non-root user, and excludes credentials/build caches.
2. Use Docker Compose to run the application and PostgreSQL locally with named services, health checks, and a persistent development volume.
3. Externalize database URL, credentials, and profile configuration. Use local-only example values and a managed secret store for deployed environments.
4. Create CI steps for compile, unit/integration tests, and image build; tag the image with a commit/release identifier and push to a registry.
5. Deploy the immutable image to a non-production environment. Configure resource requests/limits, network access, readiness/liveness, graceful shutdown, and database connectivity.
6. Run smoke checks against health and a safe API flow; observe logs/metrics before production promotion.
7. Roll out gradually where platform supports it. Keep the previous image and ensure schema migrations remain compatible.
8. Document rollback criteria, backup/restore responsibility, and who can approve production changes.

### Example local Compose topology

This illustrates service discovery by Compose service name and persistent database storage. Use local-only credentials; do not reuse these values outside a disposable development environment.

```yaml
services:
  db:
    image: postgres:16
    environment:
      POSTGRES_DB: employees
      POSTGRES_USER: app
      POSTGRES_PASSWORD: local-only-password
    ports:
      - "5432:5432"
    volumes:
      - employee-db:/var/lib/postgresql/data

  app:
    build: .
    environment:
      SPRING_DATASOURCE_URL: jdbc:postgresql://db:5432/employees
      SPRING_DATASOURCE_USERNAME: app
      SPRING_DATASOURCE_PASSWORD: local-only-password
    ports:
      - "8080:8080"
    depends_on:
      - db

volumes:
  employee-db:
```

Compose starts both services on a shared network, so the app connects to hostname `db`, not `localhost` (inside the app container, `localhost` means that app container itself). For robust startup, add a database health check and make the application retry connection initialization safely; `depends_on` alone may order startup without guaranteeing database readiness.

## Real-world example: “works on my machine”

A developer's local Java version, database, and environment variables differ from production. A container image and automated pipeline reduce those differences by capturing runtime dependencies and repeating build/test steps. They do not eliminate configuration, network, secret, or database compatibility issues; those still need environment-aware checks.

### Further reading

- [Docker Get Started](https://docs.docker.com/get-started/)
- [Dockerfile reference](https://docs.docker.com/reference/dockerfile/)
- [Docker Compose documentation](https://docs.docker.com/compose/)
- [Kubernetes Concepts](https://kubernetes.io/docs/concepts/)
- [GitHub Actions documentation](https://docs.github.com/actions)
- [Azure Well-Architected Framework](https://learn.microsoft.com/azure/well-architected/)
- [AWS Well-Architected Framework](https://docs.aws.amazon.com/wellarchitected/latest/framework/welcome.html)
