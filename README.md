# Loan App API

Simple REST API built with Spring Boot for managing personal loan requests with PostgreSQL persistence.

## Run

Requirements: Java 17+ (Java 11+ should also work), Maven, and Docker if you want PostgreSQL.

```bash
./mvnw spring-boot:run
```

The API starts on `http://localhost:8080`.

### PostgreSQL (optional)

Start the local database with Docker Compose:

```bash
docker compose up -d
```

The app uses PostgreSQL when running locally with the defaults in `src/main/resources/application.yaml`.

### Swagger / OpenAPI

Swagger UI: `http://localhost:8080/swagger-ui/index.html`  
OpenAPI JSON: `http://localhost:8080/v3/api-docs`

Use Swagger UI to explore and list all available endpoints.

## Endpoints

- `POST /loans` create a loan request
- `GET /loans` list all loan requests
- `GET /loans/{id}` get a loan request by id
- `PUT /loans/{id}` update a loan request
- `PATCH /loans/{id}/status` update loan status
- `DELETE /loans/{id}` delete a loan request

Example payloads:

```json
{
  "applicantName": "Ana Perez",
  "amount": 15000,
  "currency": "EUR",
  "documentId": "12345678A",
  "createdAt": "2024-06-01T10:15:30Z"
}
```

```json
{
  "status": "APPROVED"
}
```

```json
{
  "applicantName": "Ana Perez",
  "amount": 18000,
  "currency": "EUR",
  "documentId": "12345678A",
  "createdAt": "2024-06-02T10:15:30Z"
}
```

## Architecture and decisions

- REST controller + service + JPA repository for storage.
- UUIDs are generated on creation; status starts as `PENDING`.
- Status transitions are enforced in the service: `PENDING -> APPROVED/REJECTED`, `APPROVED -> CANCELLED`.
- Validation uses `spring-boot-starter-validation` to reject invalid input early.

## Possible improvements

- Pagination and filtering on `GET /loans` (by status, date range, document id).
- Authentication and role-based authorization (client vs manager).
