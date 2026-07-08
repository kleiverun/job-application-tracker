# Job Application Tracker API

A REST API for keeping track of job applications — which company you applied to,
the position, current status, the date you applied, and any notes. Each user has
their own private set of applications, protected behind authentication.

Built as a portfolio project to demonstrate a clean, layered backend architecture
with Spring Boot and Spring Security.

## Features

- **User registration** with securely hashed passwords (BCrypt)
- **Authentication** with Spring Security — users log in against the database
- **Per-user data isolation** — each user can only see and manage their own applications
- Full CRUD (Create, Read, Update, Delete) for job applications
- Clean layered architecture: Controller → Service → Repository → Entity
- Data persistence with Spring Data JPA (no hand-written SQL for standard operations)
- Correct RESTful HTTP status codes (`200`, `201`, `204`, `400`, `401`, `404`)
- In-memory H2 database with a web console for inspecting data

## Tech stack

| Layer | Technology |
|-------|-----------|
| Language | Java 25 (LTS) |
| Framework | Spring Boot 4.1 |
| Security | Spring Security (HTTP Basic, BCrypt) |
| Data access | Spring Data JPA (Hibernate) |
| Database | H2 (in-memory) |
| Build tool | Maven |

## Prerequisites

- **Java 25** (JDK) or newer installed
- No separate database setup required — H2 runs in memory and starts with the app

## Getting started

Clone the repository and start the application using the included Maven wrapper.

**macOS / Linux:**

```bash
./mvnw spring-boot:run
```

**Windows:**

```cmd
mvnw.cmd spring-boot:run
```

The API starts on `http://localhost:8080`.

> Note: The database is in-memory, so all data (including registered users) is
> reset every time the application restarts.

## Authentication

The API uses HTTP Basic authentication. Registration is open to everyone; all
other endpoints require a valid username and password.

### Register a new user

`POST /api/auth/register` — open, no authentication required.

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "alice",
    "email": "alice@example.com",
    "password": "secret123"
  }'
```

The password is hashed with BCrypt before being stored — it is never saved in
plain text, and it is never returned in any response.

### Authenticating requests

All `/api/applications` endpoints require authentication. With `curl`, supply the
username and password using the `-u` flag:

```bash
curl -u alice:secret123 http://localhost:8080/api/applications
```

## API endpoints

Base path: `/api/applications` (all require authentication)

| Method | Endpoint | Description | Success status |
|--------|----------|-------------|----------------|
| `POST` | `/api/auth/register` | Register a new user (open) | `201 Created` |
| `GET` | `/api/applications` | List the current user's applications | `200 OK` |
| `GET` | `/api/applications/{id}` | Get one of the user's applications | `200 OK` / `404 Not Found` |
| `POST` | `/api/applications` | Create a new application | `201 Created` |
| `PUT` | `/api/applications/{id}` | Update one of the user's applications | `200 OK` / `404 Not Found` |
| `DELETE` | `/api/applications/{id}` | Delete one of the user's applications | `204 No Content` |

Requesting an application that belongs to another user returns `404 Not Found`,
so users cannot access each other's data.

### Data model

A job application is represented as JSON:

```json
{
  "id": 1,
  "company": "Bouvet",
  "position": "Junior Developer",
  "status": "Applied",
  "appliedDate": "2026-07-08",
  "notes": "Java position"
}
```

The `id` is generated automatically by the database and should be omitted when
creating a new application. Each application is automatically linked to the
authenticated user who created it.

## Example requests

Create a new application (as the logged-in user):

```bash
curl -u alice:secret123 -X POST http://localhost:8080/api/applications \
  -H "Content-Type: application/json" \
  -d '{
    "company": "Bouvet",
    "position": "Junior Developer",
    "status": "Applied",
    "appliedDate": "2026-07-08",
    "notes": "Java position"
  }'
```

List your applications:

```bash
curl -u alice:secret123 http://localhost:8080/api/applications
```

Update an application:

```bash
curl -u alice:secret123 -X PUT http://localhost:8080/api/applications/1 \
  -H "Content-Type: application/json" \
  -d '{
    "company": "Bouvet",
    "position": "Junior Developer",
    "status": "Interview",
    "appliedDate": "2026-07-08",
    "notes": "Got a reply!"
  }'
```

Delete an application:

```bash
curl -u alice:secret123 -X DELETE http://localhost:8080/api/applications/1
```

## Inspecting the database

While the application is running, open the H2 web console at:

```
http://localhost:8080/h2-console
```

Connect using these settings:

| Field | Value |
|-------|-------|
| JDBC URL | `jdbc:h2:mem:jobtrackerdb` |
| User Name | `sa` |
| Password | *(leave empty)* |

The `USERS` table holds registered users (with BCrypt password hashes), and the
`JOB_APPLICATION` table holds the applications, linked to a user via `user_id`.

## Project structure

```
src/main/java/com/kleiverun/jobtracker
├── JobtrackerApplication.java          # Application entry point
├── config
│   └── SecurityConfig.java             # Security rules + password encoder
├── controller
│   ├── JobApplicationController.java   # Job application endpoints
│   └── UserController.java             # Registration endpoint
├── service
│   ├── JobApplicationService.java      # Job application logic
│   ├── UserService.java                # Registration logic
│   └── CustomUserDetailsService.java   # Loads users for authentication
├── repository
│   ├── JobApplicationRepository.java   # Job application data access
│   └── UserRepository.java             # User data access
└── model
    ├── JobApplication.java             # Job application entity
    └── User.java                       # User entity
```

## Security notes

- Passwords are hashed with **BCrypt** and never stored or returned in plain text.
- Every job application is tied to its owner; queries are always filtered by the
  authenticated user, so one user can never read or modify another user's data.
- No secrets or credentials are stored in the source code.

## Possible future improvements

- Input validation (e.g. reject empty company names) with clear error responses
- A global exception handler for consistent error formatting
- Upgrade authentication from HTTP Basic to JWT (stateless tokens)
- Switch to a persistent database (e.g. MySQL) so data survives restarts
- Automated tests for the service and controller layers
- API documentation with OpenAPI / Swagger UI
