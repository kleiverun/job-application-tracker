# Job Application Tracker API

A REST API for keeping track of job applications — which company you applied to,
the position, current status, the date you applied, and any notes. Built as a
portfolio project to demonstrate a clean, layered backend architecture with
Spring Boot.

## Features

- Full CRUD (Create, Read, Update, Delete) for job applications
- Clean layered architecture: Controller → Service → Repository → Entity
- Data persistence with Spring Data JPA (no hand-written SQL for standard operations)
- Correct RESTful HTTP status codes (`200`, `201`, `204`, `404`)
- In-memory H2 database with a web console for inspecting data

## Tech stack

| Layer | Technology |
|-------|-----------|
| Language | Java 25 (LTS) |
| Framework | Spring Boot 4.1 |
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

> Note: The database is in-memory, so all data is reset every time the
> application restarts.

## API endpoints

Base path: `/api/applications`

| Method | Endpoint | Description | Success status |
|--------|----------|-------------|----------------|
| `GET` | `/api/applications` | List all applications | `200 OK` |
| `GET` | `/api/applications/{id}` | Get one application by id | `200 OK` / `404 Not Found` |
| `POST` | `/api/applications` | Create a new application | `201 Created` |
| `PUT` | `/api/applications/{id}` | Update an existing application | `200 OK` / `404 Not Found` |
| `DELETE` | `/api/applications/{id}` | Delete an application | `204 No Content` |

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
creating a new application.

## Example requests

Create a new application:

```bash
curl -X POST http://localhost:8080/api/applications \
  -H "Content-Type: application/json" \
  -d '{
    "company": "Bouvet",
    "position": "Junior Developer",
    "status": "Applied",
    "appliedDate": "2026-07-08",
    "notes": "Java position"
  }'
```

List all applications:

```bash
curl http://localhost:8080/api/applications
```

Update an application:

```bash
curl -X PUT http://localhost:8080/api/applications/1 \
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
curl -X DELETE http://localhost:8080/api/applications/1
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

The `JOB_APPLICATION` table holds the stored applications.

## Project structure

```
src/main/java/com/kleiverun/jobtracker
├── JobtrackerApplication.java      # Application entry point
├── controller
│   └── JobApplicationController.java   # REST endpoints
├── service
│   └── JobApplicationService.java      # Business logic
├── repository
│   └── JobApplicationRepository.java   # Data access (Spring Data JPA)
└── model
    └── JobApplication.java             # Entity (database table)
```

## Possible future improvements

- Input validation (e.g. company name cannot be empty)
- Consistent error responses via a global exception handler
- Switch to a persistent database (e.g. MySQL) so data survives restarts
- Automated tests for the service and controller layers
- API documentation with OpenAPI / Swagger UI
