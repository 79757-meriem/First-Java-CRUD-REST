# First-Java-CRUD-REST

Spring Boot CRUD application for managing customers, with a web interface and a REST API that share the same data.

**Student ID:** 79761

## Technologies

Java 17, Spring Boot 3, Spring Data JPA, H2 (in-memory database), Thymeleaf, Maven.

## Project structure

```
First-Java-CRUD-REST/
├── pom.xml
├── README.md
├── requests.http
├── test-api.sh
├── doc/
│   ├── test-output.txt
│   └── output-screenshot.png
└── src/
    ├── java/crud/
    │   ├── Application.java
    │   ├── Customer.java
    │   ├── CustomerRepository.java
    │   ├── CustomerService.java
    │   ├── CustomerRestController.java
    │   ├── InfoController.java
    │   ├── StatisticsController.java
    │   └── WebController.java
    └── resources/
        ├── application.properties
        └── customers.html
```

| File | Role |
|---|---|
| `Application.java` | Starts the application and loads three sample customers |
| `Customer.java` | JPA entity with validation rules |
| `CustomerRepository.java` | Database access with Spring Data JPA, including the name filter query |
| `CustomerService.java` | Business logic shared by the web interface and the REST API |
| `CustomerRestController.java` | REST endpoints for `/api/customers`, including 400 and 404 handling |
| `InfoController.java` | `/api/info` endpoint |
| `StatisticsController.java` | `/api/customers/statistics` endpoint, added by my partner through a Pull Request |
| `WebController.java` | Web interface for listing, adding, editing and deleting customers |
| `application.properties` | Application name, version, student ID and database settings |
| `customers.html` | Thymeleaf page of the web interface |
| `requests.http` | All API requests for the IntelliJ HTTP Client |
| `test-api.sh` | Script that runs all API requests and checks the status codes |

The project uses a flat source layout (`src/java`, `src/resources`) configured in `pom.xml` with `sourceDirectory` and `resources`.

Request flow: controller → `CustomerService` → `CustomerRepository` → H2 database.

## How to run

Requirements: Java 17+ and Maven.

```bash
git clone https://github.com/79761-ziad/First-Java-CRUD-REST
cd First-Java-CRUD-REST
mvn spring-boot:run
```

Then open:

- Web interface: http://localhost:8080/
- REST API: http://localhost:8080/api/customers
- H2 console: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:customersdb`, user `sa`, no password)

The application starts with three sample customers. Data is stored in memory and resets on restart.

## API endpoints

| Method | Endpoint | Description | Success | Errors |
|---|---|---|---|---|
| GET | `/api/customers` | Return all customers | 200 | |
| GET | `/api/customers?name=John` | Filter by first or last name (partial, case-insensitive) | 200 | |
| GET | `/api/customers/{id}` | Return a customer by ID | 200 | 404 |
| POST | `/api/customers` | Create a customer | 201 | 400 |
| PUT | `/api/customers/{id}` | Update a customer | 200 | 400, 404 |
| DELETE | `/api/customers/{id}` | Delete a customer | 204 | 404 |
| GET | `/api/info` | Student ID, application name and version | 200 | |
| GET | `/api/customers/statistics` | Total number of customers and contributor's student ID | 200 | |

Customer JSON:

```json
{
  "id": 1,
  "firstName": "ziad",
  "lastName": "karoune",
  "email": "ziadkarouneh@example.com"
}
```

## Example requests

```bash
curl -i http://localhost:8080/api/customers

curl -i "http://localhost:8080/api/customers?name=john"

curl -i -X POST http://localhost:8080/api/customers \
  -H "Content-Type: application/json" \
  -d '{"firstName":"Maria","lastName":"Kowalska","email":"maria.kowalska@example.com"}'

curl -i -X PUT http://localhost:8080/api/customers/1 \
  -H "Content-Type: application/json" \
  -d '{"firstName":"John","lastName":"Smith-Updated","email":"john.updated@example.com"}'

curl -i -X DELETE http://localhost:8080/api/customers/2

curl -i http://localhost:8080/api/info

curl -i http://localhost:8080/api/customers/statistics
```

All requests are also available in `requests.http` for the IntelliJ HTTP Client.

## Testing

### Automated test script

`test-api.sh` sends every request in order, prints the request, status code and JSON response, checks the status code against the expected one and prints PASS or FAIL.

With the application running, in a second terminal:

```bash
chmod +x test-api.sh
./test-api.sh
```

To save the output:

```bash
./test-api.sh | tee doc/test-output.txt
```

Restart the application before running the script again, because it deletes and updates customers.

### Tested cases

| Test | Request | Expected |
|---|---|---|
| Get all customers | `GET /api/customers` | 200 |
| Get customer by id | `GET /api/customers/1` | 200 |
| Filter by name | `GET /api/customers?name=john` | 200 |
| Create customer | `POST /api/customers` | 201 |
| Update customer | `PUT /api/customers/1` | 200 |
| Delete customer | `DELETE /api/customers/2` | 204 |
| Get deleted customer | `GET /api/customers/2` | 404 |
| Not found | `GET /api/customers/999` | 404 |
| Bad request | `POST /api/customers` with invalid data | 400 |
| Info | `GET /api/info` | 200 |
| Statistics | `GET /api/customers/statistics` | 200 |

### Example output

```
==================================================
Create customer
POST /api/customers
Body: {"firstName":"Maria","lastName":"Kowalska","email":"maria.kowalska@example.com"}
Status: 201 (expected 201)
{
  "id": 4,
  "firstName": "Maria",
  "lastName": "Kowalska",
  "email": "maria.kowalska@example.com"
}
PASS
==================================================
Bad request
POST /api/customers
Body: {"firstName":"","lastName":"Test","email":"not-an-email"}
Status: 400 (expected 400)
{
  "status": 400,
  "error": "Bad Request",
  "fields": {
    "firstName": "First name is required",
    "email": "Email must be valid"
  }
}
PASS
==================================================
Passed: 11  Failed: 0
```

Full output: [doc/test-output.txt](doc/test-output.txt)

## Pull Requests

- Statistics endpoint added to this repository by my partner: https://github.com/79761-ziad/First-Java-CRUD-REST/pull/1

## Screenshots

The [doc](doc) folder contains screenshots of the application running locally, the web interface, and the test output for all endpoints: GET, filtering, POST, PUT, DELETE, the 404 and 400 error responses, `/api/info` and `/api/customers/statistics`.
