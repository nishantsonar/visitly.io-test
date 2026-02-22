# Technical Documentation: User Management System (RBAC)

This document provides a deep dive into the architecture, design decisions, and implementation details of the User Management System.

## 1. System Architecture

The application follows a standard **Layered Architecture** pattern, ensuring separation of concerns and maintainability.

![System Architecture](./assets/sequence_diagram.png)

### Components

- **Controller Layer**: Handles HTTP requests, validates input using JSR-380, and maps DTOs to internal requests.
- **Service Layer**: Contains business logic, manages transactions, interacts with the security context, and triggers external events.
- **Security Layer**: Intercepts requests, validates JWT tokens, and populates the `SecurityContext`.
- **Infrastructure**: MySQL for persistence, RabbitMQ for asynchronous event notifications.

---

## 2. Database Schema

The system uses a relational schema with many-to-many relationships for roles and a flat table for audit logging.

![Database Schema](./assets/er_diagram.png)

## 3. Security Flow

### Authentication (Login)

1. User provides `email` and `password`.
2. `UserService` authenticates via `AuthenticationManager`.
3. `JwtUtils` generates a signed token.
4. Token is returned to the client.

### Authorization (RBAC)

1. Client includes `Authorization: Bearer <JWT>` in header.
2. `AuthTokenFilter` validates the token and extracts the `username`.
3. `UserDetailsServiceImpl` loads user roles from the database.
4. `SecurityContext` is updated with user authorities.
5. `@PreAuthorize` annotations on controllers enforce role requirements.

---

## 4. Event-Driven Architecture

The system uses **RabbitMQ** to decouple side-effects from the main business transaction.

- **Registration Event**: Published to `user.registration.queue`.
- **Login Event**: Published to `user.login.queue`.

This allows for future scalability, such as adding email notification services or analytics workers without modifying the core `UserService`.

---

## 5. Design Decisions

### Lombok Implementation

Project uses **Lombok** to reduce boilerplate code (getters, setters, constructors).

> [!WARNING]
> **COMPATIBILITY NOTE**: While Lombok is used for developer productivity, it may encounter issues in bleeding-edge Java environments (e.g., Java 25+) due to its reliance on internal JDK APIs. If compilation failures occur in such environments, a "de-lomboking" strategy (replacing annotations with standard Java code) is recommended as a fallback. This project currently uses Lombok even though it is "unsafe" in the current build environment.

### Multi-Stage Docker Build

To minimize the "it works on my machine" problem, the `Dockerfile` uses a multi-stage approach:

1. **Build Stage**: Compiles and packages the JAR using a clean Maven environment.
2. **Runtime Stage**: A lean Alpine-based JRE image that only contains the resulting JAR.

### Caching Strategy

The `/api/users/me` endpoint is cached using `@Cacheable`. In a production scenario, this reduces database load for frequently accessed profile data. The cache is automatically managed by the Spring Cache abstraction.

---

## 6. API Reference Summary

| Endpoint | Method | Role | Description |
| :--- | :--- | :--- | :--- |
| `/api/users/register` | POST | Public | Create a new user |
| `/api/users/login` | POST | Public | Authenticate and get JWT |
| `/api/users/me` | GET | USER/ADMIN | Get current user details |
| `/api/roles` | POST | ADMIN | Create a new system role |
| `/api/users/{id}/roles` | POST | ADMIN | Assign roles to a user |
| `/api/admin/stats` | GET | ADMIN | View system statistics |

---

## 7. Testing Strategy

- **Integration Tests**: Uses H2 in-memory database and `@MockBean` for RabbitMQ to ensure tests run fast and reliably in isolation.
- **Validation**: JSR-380 annotations ensure data integrity at the entry point.
- **Postman**: A complete collection is provided for end-to-end manual verification.
