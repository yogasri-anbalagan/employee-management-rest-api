# Employee Management REST API

A Java 25 and Spring Boot REST API for creating, retrieving, updating, and deleting employee records. The API runs with in-memory storage by default and supports PostgreSQL for records that need to survive application restarts.

I built the initial service during the Hewlett Packard Enterprise (HPE) Software Engineering Job Simulation on Forage. I then extended it with full CRUD operations, validation, PostgreSQL persistence, integration tests, and continuous integration through GitHub Actions.

## Getting Started

The commands below use Bash and work in GitHub Codespaces. You need Git and JDK 25. The repository includes the Gradle wrapper. Docker is required for the PostgreSQL instructions and the full test suite.

```bash
git clone https://github.com/yogasri-anbalagan/employee-management-rest-api.git
cd employee-management-rest-api
```

### Option 1 — Run with in-memory storage

```bash
./gradlew bootRun
```

The API starts on port `8080` with four sample employees, `E001` through `E004`. Changes made in this mode reset when the application restarts. To check the service, open a second terminal and run:

```bash
curl -i http://localhost:8080/employees
```

A successful request returns `200 OK` and a JSON object containing an `Employees` array.

### Option 2 — Run with PostgreSQL

The `postgres` profile uses the same API endpoints and stores records in PostgreSQL. The local setup uses database `employee_db`, user `employee_dev`, and host port `5433`. If the in-memory application is running on port `8080`, stop it with `Ctrl+C` before starting this profile.

#### First-time database setup

Choose a local development password at the prompt. Run these commands in the same terminal:

```bash
read -rsp "Choose a local PostgreSQL password: " POSTGRES_PASSWORD
echo
export POSTGRES_PASSWORD

docker run --name employee-api-postgres \
  -e POSTGRES_DB=employee_db \
  -e POSTGRES_USER=employee_dev \
  -e POSTGRES_PASSWORD \
  -p 127.0.0.1:5433:5432 \
  -v employee-api-postgres-data:/var/lib/postgresql/data \
  -d postgres:17
```

The named volume stores the database files. Check that PostgreSQL is ready:

```bash
docker exec employee-api-postgres pg_isready -U employee_dev -d employee_db
```

Once it reports `accepting connections`, start the API:

```bash
./gradlew bootRun --args='--spring.profiles.active=postgres'
```

#### Start an existing development container

On later runs, use the existing container and its configured password:

```bash
docker start employee-api-postgres
export POSTGRES_PASSWORD="$(docker exec employee-api-postgres printenv POSTGRES_PASSWORD)"
./gradlew bootRun --args='--spring.profiles.active=postgres'
```

## API Endpoints

| Method | Endpoint | Operation | Success | Common errors |
|---|---|---|---|---|
| `GET` | `/employees` | List all employees | `200 OK` | — |
| `GET` | `/employees/{id}` | Find an employee by ID | `200 OK` | `404 Not Found` |
| `POST` | `/employees` | Create an employee | `201 Created` | `400 Bad Request`, `409 Conflict` |
| `PUT` | `/employees/{id}` | Update an existing employee | `200 OK` | `400 Bad Request`, `404 Not Found` |
| `DELETE` | `/employees/{id}` | Delete an employee | `204 No Content` | `404 Not Found` |

### Interactive API documentation

With the application running, open `/swagger-ui/index.html` on the same host
and port as the API. In GitHub Codespaces, open the forwarded application
port in your browser and append that path.

Expand an operation and select **Try it out** to send a request. Swagger UI
shows the request URL, response status, and response body. POST, PUT, and
DELETE requests modify records in the active storage profile.

The OpenAPI JSON document is available at `/v3/api-docs`.

### Paginate the employee list

`GET /employees` returns the full list in insertion order. To request one page,
supply both `page` and `size`. Page numbers start at `0`, and `size` must be
a positive integer.

```bash
curl -i 'http://localhost:8080/employees?page=1&size=2'
```

With the four sample employees, this returns `E003` and `E004` in the
`Employees` array. A page beyond the last record returns `200 OK` with
`{"Employees":[]}`. Supplying only one parameter, a negative page, or a
non-positive size returns `400 Bad Request`.

### Example workflow

With the API running, use a second terminal to try the five endpoints. The example uses a separate employee ID so you can run it without editing the sample records.

**1. Create an employee.**

```bash
curl -i -X POST http://localhost:8080/employees \
  -H 'Content-Type: application/json' \
  -d '{
    "employee_id": "DEMO-001",
    "first_name": "David",
    "last_name": "Wong",
    "email": "david@example.com",
    "title": "Software Engineer"
  }'
```

**2. Retrieve the employee using a lowercase ID.** The response contains the normalized ID `DEMO-001`.

```bash
curl -i http://localhost:8080/employees/demo-001
```

**3. List all employees.** The response wraps the records in an `Employees` array.

```bash
curl -i http://localhost:8080/employees
```

**4. Update the employee’s title.** Supply all five fields in the `PUT` request.

```bash
curl -i -X PUT http://localhost:8080/employees/DEMO-001 \
  -H 'Content-Type: application/json' \
  -d '{
    "employee_id": "DEMO-001",
    "first_name": "David",
    "last_name": "Wong",
    "email": "david@example.com",
    "title": "Senior Software Engineer"
  }'
```

**5. Delete the employee and verify the result.** The delete returns `204 No Content`. The subsequent lookup returns `404 Not Found`.

```bash
curl -i -X DELETE http://localhost:8080/employees/DEMO-001
curl -i http://localhost:8080/employees/DEMO-001
```

## Business Rules

- All five employee fields are required for creation and updates.
- Employee IDs are normalized by trimming surrounding whitespace and converting letters to uppercase.
- IDs must be unique after normalization. Creating `demo-001` when `DEMO-001` exists returns `409 Conflict` and preserves the original record.
- An employee’s ID is fixed. On update, the ID in the request body must match the ID in the URL after normalization.
- Invalid request data and malformed JSON return `400 Bad Request`. Looking up, updating, or deleting a missing employee returns `404 Not Found`.

## Architecture

`EmployeeController` handles HTTP requests and delegates operations to `EmployeeService`. The service validates employee data, normalizes IDs, and uses `EmployeeMapper` to convert between API data transfer objects (DTOs) and employee models. It accesses storage through the `EmployeeRepository` interface.

| Storage mode | Implementation |
|---|---|
| In-memory | `InMemoryEmployeeRepository` stores employees in a `LinkedHashMap` keyed by normalized ID. Synchronized operations protect concurrent access within one application instance. Defensive copies protect stored records from changes made by callers. |
| PostgreSQL | The `postgres` profile uses Spring Data JPA and PostgreSQL. The employee ID is the database primary key. A conflicting insert preserves the existing row. |

### Project layout

| Location | Contents |
|---|---|
| `src/main/java/com/example/restservice/` | Application entry point, controller, service, DTOs, mapper, employee models, repositories, and persistence classes |
| `src/main/resources/` | Application settings, PostgreSQL profile configuration, and database initialization SQL |
| `src/test/java/com/example/restservice/` | Unit, controller, application context, and PostgreSQL integration tests |
| `.github/workflows/ci.yml` | GitHub Actions build and test workflow |

## Build and Test

To build the application and run the full test suite, start Docker and run:

```bash
./gradlew clean build
```

To run only the tests:

```bash
./gradlew test
```

To run the PostgreSQL duplicate-ID integration test on its own:

```bash
./gradlew test --tests '*PostgresEmployeeIntegrationTest'
```

JUnit and MockMvc cover employee operations, request validation, HTTP responses, ID normalization, and malformed JSON. Repository tests cover defensive copying and concurrent insertion. The PostgreSQL integration test uses Testcontainers to launch a temporary PostgreSQL 17 database and verifies that a duplicate ID with different capitalization returns `409 Conflict` while preserving the original employee.

After a test run, open `build/reports/tests/test/index.html` for results by test class.

## Continuous Integration

GitHub Actions runs `./gradlew clean build` with Java 25 for pull requests targeting `main` and for pushes to `main`. The **Build and test** check reports the result on each pull request.

## Future Enhancements

- Add filtering and sorting to the employee list.
- Add authentication and authorization for employee operations.
- Package the Spring Boot application as a Docker image.

## Author and Acknowledgements

Developed by [Yogasri Anbalagan](https://github.com/yogasri-anbalagan). The original exercise was part of the HPE Software Engineering Job Simulation on Forage and used the [Spring Guides REST service starter](https://spring.io/guides/gs/rest-service/).

The starter project is distributed under the Apache License 2.0. See [LICENSE.txt](LICENSE.txt) for details.