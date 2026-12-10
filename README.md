# Employee Management REST API

A RESTful backend application built with Java and Spring Boot
that supports complete CRUD operations for employee management
through HTTP endpoints.

The application demonstrates object-oriented programming,
dependency injection, RESTful API design, request validation,
data integrity and automated testing using JUnit and MockMvc.

Initially developed as part of the Hewlett Packard Enterprise
(HPE) Software Engineering Job Simulation on Forage, this project
has been independently enhanced with additional functionality,
business rules and automated tests.

## Features

- Complete CRUD operations for employee management
- Retrieve individual employees by ID
- Duplicate employee ID prevention
- Employee ID normalization
- Centralized request validation
- HTTP status code handling
- JSON serialization and deserialization
- Constructor-based dependency injection
- Synchronized in-memory employee management
- Defensive copying for data integrity
- Automated unit and controller testing
- Positive and negative testing
- PUT and DELETE idempotency testing
- Concurrent employee insertion testing

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 25 | Programming language |
| Spring Boot 4.0.10 | Backend framework |
| Spring Web MVC | REST API development |
| Gradle | Build automation |
| JUnit | Unit testing |
| MockMvc | Controller testing |
| GitHub Codespaces | Development environment |

## Project Structure

```text
src/
├── main/java/com/example/restservice/
│   ├── RestServiceApplication.java
│   ├── Employee.java
│   ├── Employees.java
│   ├── EmployeeManager.java
│   └── EmployeeController.java
└── test/java/com/example/restservice/
    ├── EmployeeManagerTest.java
    ├── EmployeeControllerTest.java
    └── RestServiceApplicationTests.java
```

## Architecture

`EmployeeController` handles HTTP requests and delegates employee operations
to `EmployeeService`. The service validates required fields, normalizes IDs
and uses `EmployeeMapper` to convert between API DTOs and employee models.

The service accesses storage through the `EmployeeRepository` interface.
`InMemoryEmployeeRepository` stores records in a `LinkedHashMap` keyed by
normalized employee ID. This supports direct lookup and preserves insertion
order when listing employees. Repository operations are synchronized, and
callers receive copies of stored records.

The API continues to expose the same five CRUD endpoints. Employee fields
use JSON names such as `employee_id` and `first_name`, and the list endpoint
returns an object with an `Employees` array. Records reset on restart.

## Business Rules

- Employee IDs must be unique.
- Employee IDs are normalized by removing surrounding
  whitespace and converting characters to uppercase.
- Employee IDs cannot be changed during updates.
- All employee fields are required for creation and updates.
- Duplicate employee IDs return HTTP 409 Conflict.
- Missing employees return HTTP 404 Not Found.
- Invalid requests return HTTP 400 Bad Request.
- Defensive copying protects stored employee records
  from unintended external modification.
- Synchronized operations protect shared in-memory data
  during concurrent requests within a single application instance.

## API Endpoints

| Method | Endpoint | Description | Success | Error |
|---|---|---|---|---|
| GET | /employees | Retrieve all employees | 200 | — |
| GET | /employees/{id} | Retrieve employee by ID | 200 | 404 |
| POST | /employees | Create employee | 201 | 400, 409 |
| PUT | /employees/{id} | Update employee | 200 | 400, 404 |
| DELETE | /employees/{id} | Delete employee | 204 | 404 |

## API Usage Examples

## HTTP Status Codes

| Status Code | Description |
|---|---|
| 200 OK | Successful retrieval or update |
| 201 Created | Employee successfully created |
| 204 No Content | Employee successfully deleted |
| 400 Bad Request | Invalid request or malformed JSON |
| 404 Not Found | Employee does not exist |
| 409 Conflict | Employee ID already exists |

### GET /employees

```bash
curl http://localhost:8080/employees
```

### POST /employees

```bash
curl -i -X POST http://localhost:8080/employees \
-H "Content-Type: application/json" \
-d '{
    "employee_id": "E005",
    "first_name": "David",
    "last_name": "Wong",
    "email": "david@example.com",
    "title": "Software Architect"
}'
```

### GET /employees/{id}

```bash
curl -i http://localhost:8080/employees/E001
```

### PUT /employees/{id}

```bash
curl -i -X PUT http://localhost:8080/employees/E001 \
-H "Content-Type: application/json" \
-d '{
    "employee_id": "E001",
    "first_name": "Yoga",
    "last_name": "Sri",
    "email": "yoga@example.com",
    "title": "Senior Software Engineer"
}'
```

### DELETE /employees/{id}

```bash
curl -i -X DELETE http://localhost:8080/employees/E001
```

## Getting Started

### Prerequisites

- Java JDK 25
- Git

### Clone the repository

```bash
git clone https://github.com/yogasri-anbalagan/employee-management-rest-api.git
cd employee-management-rest-api
```

### Build the application

```bash
./gradlew clean build
```

### Run the application

```bash
./gradlew bootRun
```

The application runs on http://localhost:8080.

## Testing

Automated tests are implemented using JUnit and MockMvc
to verify business logic and REST API behaviour.

### Run Tests

```bash
./gradlew clean test
```

### Test Results

| Test Suite | Passed | Failed |
|---|---:|---:|
| EmployeeManagerTest | 19 | 0 |
| EmployeeControllerTest | 22 | 0 |
| RestServiceApplicationTests | 1 | 0 |
| Total | 42 | 0 |

### Test Coverage Areas

- Employee creation and retrieval
- Employee lookup by ID
- Employee updates and deletion
- Duplicate employee ID prevention
- Request validation
- HTTP response status verification
- Data integrity
- Idempotency
- Malformed JSON handling
- Application context initialization

## Current Limitations

Employee records are stored in memory and reset when
the application restarts.

## Future Enhancements

- Refactor into a layered architecture
- Introduce Data Transfer Objects (DTOs)
- Integrate PostgreSQL using Spring Data JPA
- Implement Jakarta Bean Validation
- Introduce global exception handling
- Add Swagger and OpenAPI documentation
- Implement pagination, filtering and sorting
- Introduce authentication and authorization
- Automate CI/CD using GitHub Actions
- Containerize the application using Docker

## Acknowledgements

- Hewlett Packard Enterprise (HPE)
- Forage Software Engineering Job Simulation
- Spring Guides – Building a RESTful Web Service

Based on the Spring Guides starter project, distributed under
the Apache License 2.0. See LICENSE.txt for details.

## Author

Yogasri Anbalagan

[GitHub](https://github.com/yogasri-anbalagan)