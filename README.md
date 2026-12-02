# Help Desk Ticketing System

A full-stack help desk and ticket management application built with **Java, Spring Boot, PostgreSQL, React, and TypeScript**.

The application models an IT support workflow where tickets can be created, tracked, updated, and resolved through a REST API and React interface. The backend enforces ticket lifecycle rules, validates requests, and provides centralized error handling. Recent development has introduced a user-management domain with password hashing, account validation, and automated service tests.

**Development status:** Ticket management is implemented across the backend and frontend. The user-management service is implemented; account endpoints, authentication, and authorization are the next development milestone.

## Features

### Ticket Management

- Create, retrieve, partially update, and delete tickets through the REST API.
- Create, view, edit, and delete tickets through the React interface.
- Track priorities: `LOW`, `MEDIUM`, `HIGH`, and `URGENT`.
- Track statuses: `OPEN`, `IN_PROGRESS`, `RESOLVED`, and `CLOSED`.
- Record creation, modification, and resolution timestamps.
- Enforce valid status transitions and prevent modification of closed tickets.
- Clear the resolution timestamp when a resolved ticket returns to progress.
- Persist tickets in PostgreSQL using Spring Data JPA and Hibernate.

### User Management (Backend Service)

- Create user accounts with unique usernames and email addresses.
- Retrieve users by ID or email address.
- Partially update usernames, email addresses, first names, and last names.
- Skip redundant uniqueness queries when a username or email is unchanged.
- Define `USER`, `TECHNICIAN`, and `ADMIN` roles, with new accounts defaulting to `USER`.
- Hash passwords using Spring Security's `PasswordEncoder` with BCrypt.
- Verify the current password before allowing a password change.
- Apply shared password validation during account creation and password changes, including BCrypt's 72-byte UTF-8 limit.
- Use transactional service methods for profile and password updates.
- Reject duplicate accounts, invalid passwords, missing users, and empty update requests through custom exceptions.

User functionality currently exists at the service and persistence layers. User-facing REST endpoints, account ownership checks, role management, and authentication are not yet complete.

### Frontend

- React components for ticket listing, creation, editing, and deletion confirmation.
- Reusable ticket form supporting creation and partial updates.
- Typed API requests, responses, and ticket models.
- Custom React hook for ticket loading, refresh, and error state management.
- Generic Fetch API client for JSON responses, network failures, backend errors, and `204 No Content` responses.
- Consistent frontend error handling through a reusable `ApiError` class.
- Vite development proxy for communication with the backend.

## Tech Stack

| Layer | Technologies |
| --- | --- |
| Backend | Java 21, Spring Boot, Spring Web MVC, Spring Data JPA, Hibernate |
| Security foundation | Spring Security, BCrypt |
| Database | PostgreSQL |
| Validation | Jakarta Bean Validation, service-level business rules |
| Frontend | React, TypeScript, Vite, Fetch API, CSS |
| Testing | JUnit, Mockito, MockMvc, AssertJ, H2 |
| API documentation | Springdoc OpenAPI, Swagger UI |
| Build tools | Maven Wrapper, npm |

## Architecture

The application is organized as a single Spring Boot backend with a separate React frontend. Backend packages are grouped by feature, with layers separating HTTP request handling, business rules, persistence, and data mapping.

```mermaid
flowchart TD
    A[React / TypeScript] --> B[Frontend API Client]
    B -->|HTTP / JSON| C[REST Controllers]
    C --> D[Services]
    D --> E[Spring Data JPA Repositories]
    E --> F[(PostgreSQL)]
    D --> G[DTOs and Mappers]
    G --> C
```

The diagram shows the existing ticket API architecture. The user domain currently has model, repository, and service layers; its API and authentication layers are being developed next.

### Backend Responsibilities

| Layer | Responsibility |
| --- | --- |
| Controllers | Handle HTTP requests and responses |
| DTOs | Define and validate API request and response models |
| Services | Enforce business rules and coordinate operations |
| Repositories | Handle database access |
| Models | Represent persistent domain entities and domain state |
| Mappers | Convert between entities and response models |
| Exception handling | Translate application failures into appropriate API responses |

### Project Structure

```text
helpdesk-ticketing-system/
├── frontend/                       # React application
├── src/
│   ├── main/
│   │   ├── java/com/anthonyk/Helpdesk/
│   │   │   ├── ticket/            # Ticket domain and API
│   │   │   ├── user/              # User model, repository, and service
│   │   │   ├── security/          # Password encoder configuration
│   │   │   ├── exception/         # Shared exceptions and error handling
│   │   │   └── docs/              # API documentation annotations
│   │   └── resources/             # Application configuration
│   └── test/                      # Backend tests
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
```

### Frontend Data Flow

```text
React pages and components
          ↓
Custom hooks / event handlers
          ↓
Typed ticket API functions
          ↓
Generic API client (Fetch)
          ↓
Vite development proxy
          ↓
Spring Boot REST API
          ↓
PostgreSQL
```

The API client handles transport and error conversion, while React components manage user interaction and presentation.

## REST API

The implemented ticket endpoints use the base path `/api/tickets`.

| Method | Endpoint | Description |
| --- | --- | --- |
| GET | `/api/tickets` | Retrieve all tickets |
| GET | `/api/tickets/{id}` | Retrieve one ticket |
| POST | `/api/tickets` | Create a ticket |
| PATCH | `/api/tickets/{id}` | Update supplied ticket fields |
| DELETE | `/api/tickets/{id}` | Delete a ticket |

### Create a Ticket

`POST /api/tickets`

```json
{
  "title": "Warehouse printer offline",
  "description": "The shipping department printer cannot be reached from any workstation.",
  "ticketPriority": "HIGH"
}
```

New tickets are initialized with the `OPEN` status.

### Update a Ticket

`PATCH /api/tickets/{id}`

```json
{
  "ticketStatus": "IN_PROGRESS"
}
```

Only supplied fields are updated. Status changes must comply with the ticket lifecycle rules.

### Example Ticket Response

```json
{
  "id": 1,
  "title": "Warehouse printer offline",
  "description": "The shipping department printer cannot be reached from any workstation.",
  "ticketPriority": "HIGH",
  "ticketStatus": "OPEN",
  "createdAt": "2026-11-12T18:40:00",
  "updatedAt": "2026-11-12T18:40:00",
  "resolvedAt": null
}
```

Successful deletion returns `204 No Content`.

### Validation and Error Handling

Ticket requests use DTO validation and service-level rules to reject missing or blank required values, invalid field lengths, empty updates, and disallowed lifecycle transitions.

| HTTP status | Example |
| --- | --- |
| `400 Bad Request` | Invalid request or validation failure |
| `403 Forbidden` | Attempt to modify a closed ticket |
| `404 Not Found` | Ticket does not exist |
| `409 Conflict` | Invalid ticket status transition |
| `500 Internal Server Error` | Unexpected server failure |

User-specific exception mappings will be integrated when the user API is implemented.

## API Documentation

With the backend running, the API documentation is available at:

- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI specification: `http://localhost:8080/v3/api-docs`

Documentation includes ticket endpoint descriptions, request and response schemas, and HTTP response codes. Access may be restricted by the current Spring Security configuration while authentication is under development.

## Getting Started

### Prerequisites

- Java 21
- PostgreSQL
- Node.js and npm (compatible with the frontend's Vite version)
- Git

The repository includes the Maven Wrapper, so a separate Maven installation is not required.

### 1. Clone the Repository

```bash
git clone https://github.com/aklinedev/helpdesk-ticketing-system.git
cd helpdesk-ticketing-system
```

### 2. Configure PostgreSQL

Create a local PostgreSQL database and configure the connection in `src/main/resources/application.properties`.

Provide the database password through the configured `DB_PASSWORD` environment variable rather than committing credentials to Git.

PowerShell:

```powershell
$env:DB_PASSWORD = "your-local-database-password"
```

macOS / Linux:

```bash
export DB_PASSWORD="your-local-database-password"
```

Ensure the configured database name, username, and port match your local PostgreSQL installation.

### 3. Start the Backend

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

macOS / Linux:

```bash
./mvnw spring-boot:run
```

Default backend address: `http://localhost:8080`.

### 4. Start the Frontend

In a separate terminal:

```bash
cd frontend
npm install
npm run dev
```

Default frontend address: `http://localhost:5173`.

Vite forwards `/api` requests to the Spring Boot backend. Both applications must be running to use the ticket interface.

**Development note:** Spring Security has been introduced for password management, but application-specific authentication and authorization are still in development. Default security behavior may restrict API requests or Swagger access until the security configuration is completed. This project is not yet intended for production deployment.

## Testing

The backend uses JUnit and Mockito for isolated unit tests, MockMvc for controller tests, and H2 for persistence testing.

### Ticket Tests

- Ticket CRUD operations and missing-ticket behavior.
- Status transitions and closed-ticket immutability.
- Resolution timestamps and JPA lifecycle behavior.
- DTO validation, entity mapping, and controller responses.
- Invalid requests, malformed JSON, invalid enum values, and error handling.

### User Service Tests

- Account creation, default roles, and duplicate username/email rejection.
- Password encoding and storage of the encoder's returned hash.
- Password complexity, minimum length, and UTF-8 byte-limit validation.
- Retrieval by ID and email, including missing-user scenarios.
- Full and partial profile updates and preservation of unspecified fields.
- Unchanged usernames and emails without unnecessary uniqueness queries.
- Current password verification, successful password changes, and rejection of invalid new passwords.
- Verification that failed password operations do not encode or persist changes.

Parameterized JUnit tests use `@ValueSource`, `@NullAndEmptySource`, `@MethodSource`, and `@CsvSource` to exercise multiple inputs and boundary cases without duplicating test logic. Mockito argument captors and interaction verification are used to check service behavior and persistence requests.

### Run Tests

Windows:

```powershell
.\mvnw.cmd clean test
```

macOS / Linux:

```bash
./mvnw clean test
```

Run the user service tests independently on Windows:

```powershell
.\mvnw.cmd "-Dtest=UserServiceTest" test
```

Maven Surefire is configured to load Mockito as a JVM agent at test startup, rather than relying on dynamic agent attachment.

Transaction rollback, database-level concurrency, and authentication/authorization behavior require additional integration testing as the user domain develops.

## Development Roadmap

### Implemented

- [x] Ticket REST API and PostgreSQL persistence
- [x] Ticket lifecycle rules, validation, and error handling
- [x] Swagger / OpenAPI documentation
- [x] React ticket CRUD interface and typed API integration
- [x] User entity, role model, and repository
- [x] Core user service and BCrypt password management
- [x] Transactional profile and password updates
- [x] Ticket and user service test coverage

### In Progress / Next

- [ ] User request and response DTOs, validation, and mapping
- [ ] User API and centralized user exception handling
- [ ] Spring Security authentication and session management
- [ ] Role-based authorization and account ownership checks
- [ ] Initial administrator provisioning and administrator protection
- [ ] Authorized user listing, role changes, and account deletion
- [ ] User authentication and authorization tests

### Planned

- [ ] Ticket ownership and technician assignment
- [ ] Login and account management interfaces
- [ ] Ticket search, filtering, and pagination
- [ ] Ticket comments and history
- [ ] Dashboard metrics
- [ ] Docker-based setup
- [ ] CI/CD with GitHub Actions
- [ ] Deployment and live demonstration

## Project Goals

This portfolio project is intended to develop practical experience building and maintaining a full-stack application, with an emphasis on backend architecture, REST API design, relational database modeling, business-rule enforcement, automated testing, and application security.

Development is incremental, with new features introduced alongside validation, tests, and refactoring as the application evolves.