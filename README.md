# BookShelf

**BookShelf is a RESTful backend API for managing book information. Built with Java and Spring Boot, it provides a foundation for book catalog operations, request validation, and reliable HTTP communication.**

BookShelf is a backend application designed to explore and apply professional Java and Spring Boot engineering practices through the development of a practical book management system.

The project emphasizes a clear understanding of the Spring ecosystem, maintainable code, HTTP fundamentals, validation, and progressively evolving application architecture.

> **Project status:** Active development. The initial REST API and request validation are implemented. Persistence and additional application capabilities are planned.

## Features

### Currently implemented

- REST endpoints for retrieving and submitting book data.
- JSON request and response handling.
- Request validation using Jakarta Bean Validation.
- Centralized exception handling with Spring MVC's `@RestControllerAdvice`.
- Structured validation error responses.
- HTTP status handling through `ResponseEntity`.

### Planned

- Service and repository layers.
- Persistent storage with PostgreSQL.
- Database integration using Spring Data JPA.
- Transaction management.
- Comprehensive unit and integration tests.
- API documentation with OpenAPI.
- Authentication and authorization.
- Logging, monitoring, and deployment.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 25 | Programming language |
| Spring Boot 4.2.1 | Application framework |
| Spring MVC | REST API and HTTP request handling |
| Jakarta Bean Validation | Request validation |
| Maven | Dependency and build management |
| Git | Version control |

## Project Structure

The application follows a package-oriented structure:

```text
src/
├── main/
│   ├── java/com/interno/bookshelf/
│   │   ├── book/
│   │   │   ├── Book.java
│   │   │   └── BookController.java
│   │   ├── common/
│   │   │   └── exception/
│   │   │       └── GlobalExceptionHandler.java
│   │   └── BookShelfApplication.java
│   └── resources/
│       └── application.properties
└── test/
    └── java/com/interno/bookshelf/
```

The structure will evolve as application responsibilities become more clearly separated into controller, service, and repository layers.

## REST API

The API currently exposes the following endpoints:

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/books` | Retrieve the example book |
| POST | `/api/books` | Submit a book and receive the validated representation |

### Retrieve a book

```bash
curl -i \
  -H "Accept: application/json" \
  http://localhost:8080/api/books
```

Example response:

```json
{
  "title": "Effective Java",
  "author": "Joshua Bloch"
}
```

### Submit a book

```bash
curl -i -X POST http://localhost:8080/api/books \
  -H "Content-Type: application/json" \
  -H "Accept: application/json" \
  -d '{"title":"Effective Java","author":"Joshua Bloch"}'
```

Example response:

```json
{
  "title": "Effective Java",
  "author": "Joshua Bloch"
}
```

### Request validation

Both `title` and `author` are required and must contain non-whitespace characters.

For example, submitting an empty title:

```bash
curl -i -X POST http://localhost:8080/api/books \
  -H "Content-Type: application/json" \
  -H "Accept: application/json" \
  -d '{"title":"","author":"Joshua Bloch"}'
```

Returns HTTP `400 Bad Request`, with a structured validation response:

```json
{
  "status": 400,
  "error": "Validation failed",
  "details": {
    "title": "must not be blank"
  }
}
```

## Getting Started

### Prerequisites

- JDK 25 or compatible Java 25 installation.
- Git.
- No separate Maven installation is required when using the included Maven Wrapper.

### Clone the repository

```bash
git clone https://github.com/khalidintero-ops/bookshelf.git
cd bookshelf
```

### Run the application

On Linux and macOS:

```bash
./mvnw spring-boot:run
```

The application starts on:

```text
http://localhost:8080
```

### Build and verify

```bash
./mvnw clean verify
```

## Current Implementation Notes

BookShelf is being developed incrementally.

At this stage:

- The GET endpoint returns an example book.
- The POST endpoint validates and echoes the submitted book.
- Book data is not yet persisted.
- A dedicated service and repository architecture has not yet been introduced.

These boundaries are intentional and will change as the project evolves.

## Engineering Goals

BookShelf is developed with an emphasis on:

- Separation of concerns.
- Constructor-based dependency injection.
- Clear application boundaries.
- Correct HTTP semantics.
- Consistent error handling.
- Automated testing.
- Maintainability and readability.
- Understanding framework behavior rather than relying blindly on abstractions.

## Development Roadmap

The project will evolve through several milestones:

1. **REST API foundations** — controllers, HTTP semantics, JSON conversion, and validation.
2. **Application architecture** — service and repository layers.
3. **Persistence** — PostgreSQL, Spring Data JPA, and transactions.
4. **Testing** — unit tests, integration tests, and Testcontainers.
5. **API documentation** — OpenAPI and interactive API documentation.
6. **Security** — authentication and authorization.
7. **Production readiness** — observability, configuration, and deployment.

---

**BookShelf is an evolving engineering project focused on building a practical backend application while developing a deep understanding of Java and Spring Boot.**
