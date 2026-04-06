# Finance API
Backend Engineering Assignment — Finance Data Processing and Access Control System

---

## Quick Start

1. Create database: `CREATE DATABASE finance_db;`
2. Update DB credentials in `application.yml`
3. Run: `./mvnw spring-boot:run`
4. Open Swagger: `http://localhost:8080/swagger-ui/index.html`
5. Login: `admin@zorvyn.com` / `admin@Zorvyn#123`

---

## Project Overview

An internal company finance dashboard backend where users interact with financial data based on their role. The system handles user management, role-based access control, financial record management, and dashboard analytics.

This is a company-level transaction system — not a personal expense tracker. Records represent shared organisational financial data. The `created_by` field exists for audit purposes only, not ownership. Access to all records is governed entirely by role.

---

## Tech Stack

| Technology | Purpose |
|---|---|
| Java 21 + Spring Boot 4 | Core framework |
| Spring Security + JJWT | Stateless JWT authentication and RBAC |
| Spring Data JPA + Hibernate | Persistence, soft delete, and dynamic querying |
| PostgreSQL | Relational database |
| Jakarta Bean Validation | Input validation at the API boundary |
| Springdoc OpenAPI | Auto-generated Swagger UI |
| d76-spring-boot-starter-exception | Personal open-source library for unified error handling |

---

## Prerequisites

- Java 21
- Maven 3.9.11
- PostgreSQL 18.1

---

## How to Run

### 1. Database Setup

```sql
CREATE DATABASE finance_db;
\c finance_db;
CREATE EXTENSION IF NOT EXISTS "pgcrypto";
```

### 2. Configure Connection

Update `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/finance_db
    username: your_username
    password: your_password
```

### 3. Start Application

```bash
./mvnw spring-boot:run
```

The application runs on `http://localhost:8080`.

Hibernate creates tables automatically. `data.sql` seeds users and financial records on first run. No manual data entry required.

---

## Demo Users

| Email | Password | Role |
|---|---|---|
| admin@zorvyn.com | admin@Zorvyn#123 | Admin |
| demo.analyst@zorvyn.com | Analyst@Zorvyn#1 | Analyst |
| demo.viewer@zorvyn.com | Viewer@Zorvyn#1 | Viewer |

Sample financial records across February, March, and April are pre-seeded — including one soft-deleted record to demonstrate that behaviour. Dashboard endpoints return real data immediately after startup.

Note: Seed emails use the `demo.` prefix to avoid conflicts if the Postman
collection is run on a fresh setup — the collection creates its own
`analyst@zorvyn.com` and `viewer@zorvyn.com` accounts separately.
---

## API Documentation

| Resource | Link |
|---|---|
| Postman Documentation | https://documenter.getpostman.com/view/45135482/2sBXiqEUZ1 |
| Swagger UI | http://localhost:8080/swagger-ui/index.html (available when running locally) |

### Postman Setup

Set the `baseUrl` environment variable to `http://localhost:8080`. Login requests auto-populate `adminToken`, `analystToken`, and `viewerToken` via test scripts — no manual token copying needed.

---

## Role and Access Matrix

| Operation | Admin | Analyst | Viewer |
|---|---|---|---|
| Create and manage users | Yes | No | No |
| Create and update records | Yes | Yes | No |
| Delete records | Yes | No | No |
| View financial records | Yes | Yes | No |
| Access dashboard | Yes | Yes | Yes |

---

## Key Design Decisions

**Feature-based package structure with DDD at the domain layer**
Each feature — `auth`, `user`, `record`, `dashboard` — is self-contained with its own controller, service, repository, domain model, and error codes. The `security` package sits at the root as a cross-cutting concern. Domain entities carry their own invariants and behaviours. Services orchestrate; they do not contain business logic.

**Value Objects**
`Email`, `RawPassword`, `Money`, `UserId`, and `RecordId` are modelled as value objects. Each enforces its own validation at construction time regardless of which layer calls it. `Money` rejects null and non-positive values at the domain level — not just at the DTO validation layer. This eliminates primitive obsession and ensures the domain cannot be constructed in an invalid state.

**Soft Delete**
`@SQLRestriction("deleted_at IS NULL")` on `FinancialRecord` automatically excludes deleted records from all queries and dashboard aggregations without any explicit filter in the service or repository. Deletion is performed through `record.softDelete()` — a domain behaviour — keeping the state transition consistent with all other domain operations.

**Unified Error Handling**
All errors flow through `BusinessException` and `ErrorCode` enums from [d76-spring-boot-starter-exception](https://github.com/dhanesh76/d76-spring-boot-starter-exception) — a personal open-source Spring Boot starter. There are no ad-hoc exception classes in this codebase. Every error produces a consistent response structure — see Error Response Format below.

**Composable Filtering via JPA Specifications**
Record filtering uses `JpaSpecificationExecutor` and a `RecordSpecification` class with individual static methods per criterion — `hasType`, `hasCategory`, `dateAfter`, `dateBefore`, `amountGreaterThan`, `amountLessThan`. These compose via `Specification.where().and()` in the service layer. Each filter is independently applied and all combinations are supported.

**RBAC at Two Layers**
Access is enforced in `SecurityConfig` at the URL pattern level and via `@PreAuthorize` at the method level on every controller. Dual enforcement ensures no endpoint is accidentally left open even if a URL pattern is missed.

**JWT Secret and Expiry**
Tokens expire after 15 minutes to limit exposure if a token is intercepted. In this codebase the secret is stored as a plain string in `application.yml` to prevent GitHub secret scanning from flagging the repository. In production this would be injected via environment variables or a secrets manager. Both the secret and expiry are bound via `@ConfigurationProperties` so they are overridable without code changes.

**Pagination and Sorting**
The records listing endpoint supports Spring Data `Pageable`:

```
GET /api/records?page=0&size=10
GET /api/records?sort=date,desc
GET /api/records?type=INCOME&sort=amount,asc&page=0&size=5
```

**Code Clarity Over Comment Density**
The codebase favours self-documenting code. Method names like `guardActiveUser`, `softDelete`, and `guardNotDeleted` communicate intent directly. Architectural decisions are documented here in the README rather than as inline comments that fall out of sync with the code over time.

---

## Error Response Format

All errors return a consistent JSON structure regardless of which endpoint or layer they originate from:

```json
{
  "timestamp": "2026-04-06T10:15:30Z",
  "errorCode": "INVALID_CREDENTIALS",
  "httpStatusCode": 401,
  "message": "The provided credentials are invalid.",
  "path": "/api/auth/login"
}
```

This is handled by the [d76-spring-boot-starter-exception](https://github.com/dhanesh76/d76-spring-boot-starter-exception) library and ensures predictable error handling for API consumers across all endpoints.

---

## Trade-offs

**No refresh tokens** — tokens expire after 15 minutes. Re-authentication required. Kept simple to stay focused on core requirements.

**Categories as enum** — consistent dashboard aggregation at the cost of flexibility. An `OTHER` category handles edge cases.

**No optimistic locking** — concurrent updates result in last-write-wins. Acceptable for this scope; a `@Version` field would address this in production.

**No automated tests** — behaviour verified through a structured Postman collection with saved example responses covering all endpoints, all roles, and all significant error cases.

**Cross-boundary value object** — `FinancialRecord` references `UserId` from the `user` package. In strict bounded context design this would be a local `CreatedBy` type. Accepted to avoid redundancy in a single-module project.

**JWT secret in application.yml** — plain text to avoid GitHub secret scanning. Production deployment would use environment injection or a secrets manager.

---

## Architecture and Package Structure

The project follows a feature-based package structure with Domain-Driven Design principles applied at the domain model level. Each feature is self-contained. The `security` package is kept at the root level as a cross-cutting infrastructure concern that serves all feature slices.

```
finance/
├── auth/
│   ├── controller/         AuthController
│   ├── dto/
│   │   ├── request/        LoginRequest
│   │   └── response/       LoginSuccess
│   ├── exception/          AuthErrorCode
│   ├── model/              AuthAttributes
│   └── service/            AuthService
│
├── user/
│   ├── controller/         UserController
│   ├── domain/
│   │   ├── model/          User, Role, UserStatus
│   │   └── valueobject/    Email, RawPassword, EncodedPassword, UserId
│   ├── dto/
│   │   ├── request/        CreateUserRequest, ChangeRoleRequest
│   │   └── response/       UserResponse
│   ├── exception/          UserErrorCode
│   ├── repository/         UserRepository
│   └── service/            UserService
│
├── record/
│   ├── controller/         FinancialRecordController
│   ├── domain/
│   │   ├── model/          FinancialRecord, Category, RecordType
│   │   └── valueobject/    Money, RecordId
│   ├── dto/
│   │   ├── request/        CreateRecordRequest, UpdateRecordRequest
│   │   └── RecordResponse
│   ├── exception/          RecordErrorCode
│   ├── repository/         FinancialRecordRepository, RecordSpecification, RecordFilterParams
│   └── service/            FinancialRecordService
│
├── dashboard/
│   ├── controller/         DashboardController
│   ├── dto/                SummaryResponse, CategorySummary, MonthlySummary, RecentRecord
│   ├── repository/         DashboardRepository
│   └── service/            DashboardService
│
├── security/
│   ├── access/             RestAccessDeniedHandler, RestAuthenticationEntryPoint
│   ├── config/             SecurityConfig
│   ├── exception/          MethodSecurityExceptionHandler
│   ├── jwt/                JwtFilter, JwtService, JwtProperties
│   ├── principal/          UserPrincipal
│   └── userdetails/        AuthUserDetailsService
│
└── config/                 AppConfig, CorsConfig, CryptoConfig
```