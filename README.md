# User Management System with RBAC

A secure, modular User Management System built with Spring Boot, MySQL, and RabbitMQ.

## Features

- **User Registration & Login**: Securely handles user accounts with BCrypt password hashing.
- **JWT Authentication**: Stateless authentication using JSON Web Tokens.
- **Role-Based Access Control (RBAC)**: Manage users and roles (ADMIN, USER) with method-level security.
- **RabbitMQ Integration**: Publishes events on registration and login.
- **Caching**: Caches user profile requests for performance.
- **Audit Logging**: Logs key security actions to the database.
- **Swagger Documentation**: Interactive API docs available at `/swagger-ui.html`.

## Prerequisites

- Docker and Docker Compose
- Java 21+ and Maven (for local running)

## Setup & Running

### 1. Using Docker Compose (Recommended)

This starts MySQL, RabbitMQ, and the Spring Boot application together.

```bash
mvn clean package -DskipTests
docker-compose up --build
```

### 2. Local Setup

If you want to run the app locally, ensure MySQL and RabbitMQ are running (you can use docker-compose for just the dependencies):

```bash
docker-compose up db rabbitmq -d
mvn spring-boot:run
```

## API Documentation

Once running, you can access the Swagger UI:

- `http://localhost:8080/swagger-ui/index.html`

## Design Decisions

- **Architecture**: Layered architecture (Controller -> Service -> Repository) for clear separation of concerns.
- **Security**: Stateless JWT-based security to ensure scalability.
- **Messaging**: RabbitMQ used for decoupling event publishing from the main transaction.
- **Compatibility**: The project was de-lomboked to ensure compatibility with bleeding-edge Java versions (e.g., Java 25) during the assessment environment.

## Integration Tests

Run tests using:

```bash
mvn test
```
