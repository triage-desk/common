# Triage Desk — Common Library (`triage-common`)

Shared domain contracts, immutable event models, multi-tenant context management, HTTP client interceptors, and RFC 7807 error-handling utilities for the **Triage Desk** microservices platform.

---

## Overview

The `common` module is a core Java library consumed by all backend services across the Triage Desk ecosystem (such as `triage-command-service`, `triage-query-service`, and `triage-routing-worker`). It ensures consistent multi-tenancy propagation, contract safety, and standardized cross-service communication.

### Key Capabilities

- **Multi-Tenant Context Management:** ThreadLocal-backed `TenantContext` with automatic SLF4J MDC synchronization (`tenantId`) for trace and log correlation.
- **Kafka Event Records:** Strongly typed, immutable event records (`TicketCreatedEvent`, `TicketAssignedEvent`, `TicketResolvedEvent`) with Jakarta Validation constraints.
- **Declarative HTTP Interceptors:** Standard `ClientHttpRequestInterceptor` implementations for propagating `X-Tenant-ID` and OAuth2 Bearer JWT tokens across synchronous service boundaries.
- **Standardized Error Handling:** Factory methods for RFC 7807 `ProblemDetail` responses pre-populated with timestamps, tenant IDs, and validation error details.
- **Null Safety:** Strict nullability analysis using [JSpecify](https://jspecify.dev/) (`@NullMarked`, `@Nullable`).

---

## Coordinates & Dependency Setup

### Maven Dependency

```xml
<dependency>
    <groupId>dev.eyad-sharkawy.triage-desk</groupId>
    <artifactId>common</artifactId>
    <version>0.0.1-SNAPSHOT</version>
</dependency>
```

### GitHub Packages Repository

```xml
<repositories>
    <repository>
        <id>github</id>
        <url>https://maven.pkg.github.com/triage-desk/common</url>
        <snapshots>
            <enabled>true</enabled>
        </snapshots>
    </repository>
</repositories>
```

---

## Core Packages & Features

### 1. Multi-Tenant Context (`dev.eyad_sharkawy.triage_desk.common.context`)

Manages the current tenant's context within the thread execution lifecycle and keeps SLF4J MDC aligned for distributed logging:

```java
// Set tenant context (automatically updates MDC "tenantId")
TenantContext.setTenantId(tenantId);

// Access current tenant (nullable)
UUID tenantId = TenantContext.getTenantId();

// Require tenant (throws IllegalStateException if missing)
UUID requiredId = TenantContext.requireTenantId();

// Always clear in a finally block or servlet filter
TenantContext.clear();
```

### 2. Kafka Event Contracts (`dev.eyad_sharkawy.triage_desk.common.events`)

Immutable Java records representing state changes published via Kafka or Transactional Outbox:

| Event | Trigger | Key Fields |
|---|---|---|
| `TicketCreatedEvent` | When a new support ticket is persisted | `ticketId`, `tenantId`, `customerId`, `customerEmail`, `subject`, `priority`, `createdAt`, `slaDueAt` |
| `TicketAssignedEvent` | When a ticket is routed or assigned to an agent | `ticketId`, `tenantId`, `agentId`, `assignedAt` |
| `TicketResolvedEvent` | When a ticket is marked resolved by an agent | `ticketId`, `tenantId`, `resolvedBy`, `resolutionSummary`, `resolvedAt` |

### 3. Domain Enums (`dev.eyad_sharkawy.triage_desk.common.domain`)

Shared domain enumerations:

- **`TicketPriority`**: `NONE`, `LOW`, `MEDIUM`, `HIGH`, `URGENT`
- **`TicketStatus`**: `OPEN`, `ASSIGNED`, `IN_PROGRESS`, `RESOLVED`, `CLOSED`

### 4. HTTP Client Interceptors (`dev.eyad_sharkawy.triage_desk.common.security`)

For synchronous inter-service communication via Spring 6 `RestClient` and declarative `@HttpExchange` interfaces:

- **`TenantHeaderInterceptor`**: Appends `X-Tenant-ID: <uuid>` from `TenantContext` to all outbound HTTP requests.
- **`OAuth2TokenInterceptor`**: Extracts the incoming JWT access token from `SecurityContextHolder` and forwards it as an `Authorization: Bearer <token>` header.

#### Example `RestClient` Registration:

```java
@Bean
public RestClient restClient(RestClient.Builder builder) {
    return builder
        .requestInterceptor(new TenantHeaderInterceptor())
        .requestInterceptor(new OAuth2TokenInterceptor())
        .build();
}
```

### 5. Error Handling & RFC 7807 (`dev.eyad_sharkawy.triage_desk.common.exceptions`)

- **`ProblemDetailFactory`**: Generates Spring `ProblemDetail` responses stamped with the active `tenantId` and UTC `timestamp`.
- **`ValidationErrorDetail`**: Standard record format for field validation failures (`field`, `message`, `rejectedValue`).
- **Standard Exceptions**:
  - `ResourceNotFoundException`: Entity/resource not found in tenant boundary.
  - `TenantNotFoundException`: Tenant slug or identifier cannot be resolved.
  - `TenantAccessDeniedException`: Tenant isolation breach or unauthorized tenant access.

---

## Package Structure

```
src/main/java/dev/eyad_sharkawy/triage_desk/common/
├── context/
│   └── TenantContext.java
├── domain/
│   ├── TicketPriority.java
│   └── TicketStatus.java
├── dto/
│   └── ValidationErrorDetail.java
├── events/
│   ├── TicketAssignedEvent.java
│   ├── TicketCreatedEvent.java
│   └── TicketResolvedEvent.java
├── exceptions/
│   ├── ProblemDetailFactory.java
│   ├── ResourceNotFoundException.java
│   ├── TenantAccessDeniedException.java
│   └── TenantNotFoundException.java
└── security/
    ├── OAuth2TokenInterceptor.java
    └── TenantHeaderInterceptor.java
```

---

## Development & Build Commands

### Prerequisites
- **Java 21**
- **Maven 3.9+** (or use included `./mvnw`)

### Running Builds and Tests

```bash
# Compile and run unit tests
./mvnw clean test

# Run code style and formatting checks
./mvnw spotless:check checkstyle:check

# Auto-format code using Google Java Format (AOSP style)
./mvnw spotless:apply

# Generate JaCoCo code coverage report
./mvnw test jacoco:report
```

---

## Quality & CI/CD Pipeline

The repository includes a declarative `Jenkinsfile` for CI/CD automation:
1. **Lint and Format:** Runs `spotless:check` and `checkstyle:check`.
2. **Unit Tests:** Executes test suites and collects JaCoCo coverage metrics.
3. **SonarQube Analysis:** Evaluates quality gates against the `triage-desk-common` project key.
4. **Deploy:** Automatically publishes releases and snapshots to GitHub Packages upon merge to `main`.
