# Job Application Tracker API

A REST API for keeping track of job applications — which company you applied to,
the position, current status, the date you applied, and any notes. Each user has
their own private set of applications, protected behind JWT authentication.

Built as a portfolio project to demonstrate a clean, layered backend architecture
with Spring Boot, Spring Security, and stateless token-based authentication.

## Features

- **JWT authentication** — stateless, signed tokens instead of session state
- **User registration** with securely hashed passwords (BCrypt)
- **Per-user data isolation** — each user can only see and manage their own applications
- Full CRUD (Create, Read, Update, Delete) for job applications
- Clean layered architecture: Controller → Service → Repository → Entity
- **Input validation** with clear, field-level error responses
- **Global exception handler** for consistent error formatting
- Data persistence with Spring Data JPA (no hand-written SQL for standard operations)
- Correct RESTful HTTP status codes (`200`, `201`, `204`, `400`, `401`, `404`)
- **Unit and integration tests**, including tests that verify the security rules
- **Rate limiting** on the login endpoint (Bucket4j) — 5 attempts per minute per IP, to blunt brute-force attacks
## Tech stack

| Layer | Technology |
|-------|-----------|
| Language | Java 25 (LTS) |
| Framework | Spring Boot 4.1 |
| Security | Spring Security, JWT (jjwt), BCrypt |
| Data access | Spring Data JPA (Hibernate) |
| Database | MySQL (runtime), H2 (tests) |
| Testing | JUnit 5, Mockito, MockMvc |
| Build tool | Maven |

## Prerequisites

- **Java 25** (JDK) or newer
- A running **MySQL** server (this project was developed against XAMPP)

## Getting started

### 1. Create the database

Create an empty database named `jobtracker` (for example via phpMyAdmin, or with
the MySQL client):

```sql
CREATE DATABASE jobtracker CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
```

The application creates the tables automatically on first start.

### 2. Configure the connection

Database credentials and the JWT signing key live in
`src/main/resources/application.properties`. Adjust them to match your local
setup:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/jobtracker
spring.datasource.username=root
spring.datasource.password=

jwt.secret=<a long random string, at least 32 characters>
jwt.expiration=86400000
```

> **Note:** The values committed here are development defaults. In a real
> deployment the database password and JWT secret belong in environment
> variables, never in source control.

### 3. Run it

**macOS / Linux:**

```bash
./mvnw spring-boot:run
```

**Windows:**

```cmd
mvnw.cmd spring-boot:run
```

The API starts on `http://localhost:8080`.

## Authentication

The API uses **JWT (JSON Web Token)** authentication. Registration and login are
open to everyone; every other endpoint requires a valid token.

The flow is: **register → log in → receive a token → send that token with each
request.**

### 1. Register a new user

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

### 2. Log in to obtain a token

`POST /api/auth/login` — open, no authentication required.

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "alice",
    "password": "secret123"
  }'
```

Response:

```json
{ "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhbGljZSIsImlhdCI6..." }
```

Tokens are valid for 24 hours by default.

### 3. Authenticate requests

Send the token in the `Authorization` header, prefixed with `Bearer `:

```bash
curl -H "Authorization: Bearer <your-token>" \
  http://localhost:8080/api/applications
```

Requests without a token, or with an invalid or expired one, are rejected with
`401 Unauthorized`.

## API endpoints

| Method | Endpoint | Description | Auth | Success status |
|--------|----------|-------------|------|----------------|
| `POST` | `/api/auth/register` | Register a new user | No | `201 Created` |
| `POST` | `/api/auth/login` | Log in and receive a JWT | No | `200 OK` |
| `GET` | `/api/applications` | List the current user's applications | Yes | `200 OK` |
| `GET` | `/api/applications/{id}` | Get one of the user's applications | Yes | `200 OK` / `404 Not Found` |
| `POST` | `/api/applications` | Create a new application | Yes | `201 Created` |
| `PUT` | `/api/applications/{id}` | Update one of the user's applications | Yes | `200 OK` / `404 Not Found` |
| `DELETE` | `/api/applications/{id}` | Delete one of the user's applications | Yes | `204 No Content` |

Requesting an application that belongs to another user returns `404 Not Found`,
so users cannot discover or access each other's data.

### Data model

A job application is represented as JSON:

```json
{
  "id": 1,
  "company": "Bouvet",
  "position": "Junior Developer",
  "status": "Applied",
  "appliedDate": "2026-07-09",
  "notes": "Java position"
}
```

The `id` is generated by the database and should be omitted when creating a new
application. Each application is automatically linked to the authenticated user
who created it.

### Validation

`company`, `position`, and `status` are required. Invalid input returns
`400 Bad Request` with a field-by-field explanation:

```json
{ "company": "Company is required" }
```

## Example requests

All examples assume `TOKEN` holds a valid JWT from `/api/auth/login`.

Create a new application:

```bash
curl -H "Authorization: Bearer $TOKEN" \
  -X POST http://localhost:8080/api/applications \
  -H "Content-Type: application/json" \
  -d '{
    "company": "Bouvet",
    "position": "Junior Developer",
    "status": "Applied",
    "appliedDate": "2026-07-09",
    "notes": "Java position"
  }'
```

List your applications:

```bash
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/applications
```

Update an application:

```bash
curl -H "Authorization: Bearer $TOKEN" \
  -X PUT http://localhost:8080/api/applications/1 \
  -H "Content-Type: application/json" \
  -d '{
    "company": "Bouvet",
    "position": "Junior Developer",
    "status": "Interview",
    "appliedDate": "2026-07-09",
    "notes": "Got a reply!"
  }'
```

Delete an application:

```bash
curl -H "Authorization: Bearer $TOKEN" \
  -X DELETE http://localhost:8080/api/applications/1
```

## Running the tests

```bash
./mvnw test
```

Tests run against an in-memory H2 database, so they are fast and require no
MySQL server. The suite covers:

- **Unit tests** (JUnit 5 + Mockito) — registration hashes the password and
  rejects duplicate usernames
- **Integration tests** (MockMvc) — protected endpoints reject unauthenticated
  requests and invalid tokens, registration is open, and a valid token grants
  access
- Added test for the ratelimiting 

## Project structure

```
src/main/java/com/kleiverun/jobtracker
├── JobtrackerApplication.java          # Application entry point
├── config
│   ├── SecurityConfig.java             # Security rules, password encoder
│   └── JwtAuthenticationFilter.java    # Reads and verifies the JWT per request
├── controller
│   ├── JobApplicationController.java   # Job application endpoints
│   └── UserController.java             # Registration and login endpoints
├── service
│   ├── JobApplicationService.java      # Job application logic
│   ├── UserService.java                # Registration logic
│   ├── JwtService.java                 # Creates and validates JWTs
│   └── CustomUserDetailsService.java   # Loads users for authentication
├── repository
│   ├── JobApplicationRepository.java   # Job application data access
│   └── UserRepository.java             # User data access
├── model
│   ├── JobApplication.java             # Job application entity
│   └── User.java                       # User entity
└── exception
    └── GlobalExceptionHandler.java     # Turns validation errors into clean JSON
```

## Security notes

- Passwords are hashed with **BCrypt** and never stored or returned in plain text.
- JWTs are **signed, not encrypted** — the payload is readable by anyone holding
  the token, so it carries only the username and expiry, never sensitive data.
  Tampering with a token invalidates its signature and the request is rejected.
- Authentication is **stateless**: no server-side sessions are created.
- Every job application is tied to its owner; queries are always filtered by the
  authenticated user, so one user can never read or modify another user's data.
- Missing or invalid credentials return `401 Unauthorized` rather than `403`,
  which is the semantically correct response for an unauthenticated request.
- The login endpoint is **rate limited** with Bucket4j: 5 attempts per minute per
  IP address, after which requests are rejected with `429 Too Many Requests`. The
  check runs *before* password verification, so an attacker cannot force the
  server to do expensive BCrypt work. Tokens refill over time, so a legitimate
  user who mistypes their password is never locked out permanently.
- Two known limitations of the current implementation, both acceptable for a
  single-instance development setup:
  - The client IP comes from `getRemoteAddr()`, which reports the proxy's address
    if the app runs behind one. A production deployment would need to read
    `X-Forwarded-For` from a trusted proxy.
  - Buckets are held in an in-memory map that never expires entries, and is not
    shared between instances. Redis or a cache with a TTL would be needed to scale
    horizontally.

## Possible future improvements

- Refresh tokens, so clients don't have to re-enter credentials when a token expires
- Token revocation (e.g. a denylist for logout)
- Role-based authorization (`USER` / `ADMIN`)
- Move the JWT secret and database password to environment variables
- API documentation with OpenAPI / Swagger UI
- Containerize with Docker for a one-command setup
- Move rate limiting to Redis so limits are shared across instances and buckets expire