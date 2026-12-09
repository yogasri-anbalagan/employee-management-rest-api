# Employee Management REST API

A RESTful web service developed using Java and Spring Boot to manage
employee records. The application supports retrieving and adding employees
through HTTP endpoints, with automated testing using JUnit and MockMvc.

Developed as part of the Hewlett Packard Enterprise (HPE)
Software Engineering Job Simulation on Forage.

## Features

- Retrieve all employee records
- Add new employees using JSON requests
- JSON serialization and deserialization
- Constructor-based dependency injection
- In-memory employee storage
- Automated unit and controller testing
- Malformed JSON request handling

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

The application separates responsibilities across three main components.

- Controller – Handles HTTP requests and responses.
- Manager – Manages employee records and business operations.
- Model – Represents employee data and collections.

## API Endpoints

| Method | Endpoint | Description | Status |
|---|---|---|---|
| GET | /employees | Retrieve all employees | 200 OK |
| POST | /employees | Add a new employee | 201 Created |

### GET /employees

```bash
curl http://localhost:8080/employees
```

### POST /employees

Example request body:

```json
{
    "employee_id": "E005",
    "first_name": "David",
    "last_name": "Wong",
    "email": "david@example.com",
    "title": "Software Architect"
}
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

Run the automated tests using:

```bash
./gradlew test
```

### Test Results

| Test Suite | Passed | Failed |
|---|---:|---:|
| EmployeeManagerTest | 2 | 0 |
| EmployeeControllerTest | 4 | 0 |
| RestServiceApplicationTests | 1 | 0 |
| Total | 7 | 0 |

### Test Scenarios

- Retrieve the initial employee collection
- Add a new employee
- Verify HTTP GET responses
- Verify HTTP POST responses
- Verify employee retrieval after insertion
- Handle malformed JSON requests
- Verify application context initialization

## Current Limitations

Employee records are stored in memory and reset when
the application restarts.

## Future Enhancements

- Implement PUT and DELETE endpoints
- Integrate a relational database
- Implement input validation
- Add global exception handling
- Introduce Swagger API documentation
- Implement CI/CD using GitHub Actions

## Acknowledgements

- Hewlett Packard Enterprise (HPE)
- Forage Software Engineering Job Simulation
- Spring Guides – Building a RESTful Web Service

Based on the Spring Guides starter project, distributed under
the Apache License 2.0. See LICENSE.txt for details.

## Author

Yogasri Anbalagan

[GitHub](https://github.com/yogasri-anbalagan)