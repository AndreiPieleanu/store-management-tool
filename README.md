# Store Management API

A backend-only REST API for managing a store's product catalog, built with **Java 17** and **Spring Boot 3**.

## Tech stack

| Concern     | Choice                                           |
|-------------|--------------------------------------------------|
| Language    | Java 17 (records, `var`, text blocks-ready)      |
| Framework   | Spring Boot 4.1.0                                |
| Build tool  | Maven                                            |
| Persistence | Spring Data JPA + H2 in-memory database          |
| Security    | Spring Security — HTTP Basic + role-based access |
| Validation  | Jakarta Bean Validation                          |
| Testing     | JUnit + Mockito + AssertJ                        |
| Logging     | SLF4J / Logback (console + rolling file)         |

## Running the application

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

The app starts on `http://localhost:8080`. An H2 in-memory database is used, so no external DB setup is required.
On startup, `DataSeeder` inserts 3 demo products (SKU-001, SKU-002, SKU-003) so the API can be exercised immediately.

The H2 console (dev-only) is available at `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:storedb`).

### Additional note
In case app fails to load in 'local' environment, make sure you added the .env file variables. 

## Authentication & authorization

The API uses **HTTP JWT authentication** with two in-memory demo users:

| Username | Password   | Role  | Access                                              |
|----------|------------|-------|-----------------------------------------------------|
| `admin`  | `admin123` | ADMIN | Full access: create, change price, delete, and read |
| `user`   | `user123`  | USER  | Read-only: list and find products                   |

Role checks are enforced both at the URL level (`SecurityConfig`) and again at the method level (`@PreAuthorize`
on `ProductController`), as extra security.

## Endpoints

| Method | Endpoint                  | Description                                                          | Required role |
|--------|---------------------------|----------------------------------------------------------------------|---------------|
| POST   | `/api/products`           | Add a new product                                                    | ADMIN         |
| GET    | `/api/products`           | List all products                                                    | ADMIN, USER   |
| GET    | `/api/products?name=xyz`  | Search products by name (case-insensitive)                           | ADMIN, USER   |
| GET    | `/api/products/{id}`      | Find a product by id                                                 | ADMIN, USER   |
| GET    | `/api/products/sku/{sku}` | Find a product by sku                                                | ADMIN, USER   |
| PATCH  | `/api/products/{id}`      | Partially update a product (any of: name, price, quantity, category) | ADMIN         |
| DELETE | `/api/products/{id}`      | Delete a product                                                     | ADMIN         |
| POST   | `/api/auth/login`         | Log in                                                               | N/A           |

### Examples

Login: 
```bash
curl -X POST http://localhost:8080/api/auth/login -H "Content-Type: application/json" -d "{\"username\":\"admin\",\"password\":\"admin123\"}"
```

Return example: 
```json
{
  "accessToken":"eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiJhZG1pbiIsInJvbGVzIjpbIlJPTEVfQURNSU4iXSwiaWF0IjoxNzg0OTA2NDI1LCJleHAiOjE3ODQ5MTAwMjV9.CD4f3pyAG9cDYfPp5sbMEMtlUsfT6clusEXnaTdiyvxJfUZ0C__KMdWhuYPDnuV7DZYb9b7d5wK2Wl4n0RDjRQ",
  "tokenType":"Bearer",
  "expiresInSeconds":3600
}
```

## Error handling

All errors are returned as a consistent JSON:

```json
{
  "timestamp": "2026-07-24T10:15:30Z",
  "status": 404,
  "error": "Not Found",
  "message": "Product not found with id: 999",
  "path": "/api/products/999",
  "details": []
}
```

| Situation                           | HTTP status                         |
|-------------------------------------|-------------------------------------|
| Product not found                   | 404                                 |
| Duplicate SKU on create             | 409                                 |
| Validation failure (bad payload)    | 400 (with per-field `details`)      |
| Missing/invalid credentials         | 401                                 |
| Authenticated but insufficient role | 403                                 |
| Any unexpected error                | 500 (message is generic to clients) |

## Logging

- Every request is logged by `RequestLoggingFilter` with method, path, authenticated user, response status and duration. It is useful as a basic checking trail of who changed what.
- The service layer logs key business events (product created, price changed, product deleted) and rejected operations (duplicate SKU, not found) at `INFO`/`WARN` level.
- Unexpected exceptions are logged at `ERROR` with the full stack trace, while only a safe generic message is returned to the client.
- Logs go to both console and `logs/store-management-api.log` (see `application-local.properties`).

## Testing

Run all tests:

```mvn clean test```

Build the application:

```mvn clean package```

## Docker

Build the image:

```bash
docker build -t store-management-api .
```

Run the container:

```bash
docker run -p 8080:8080 store-management-api
```

# CI/CD

GitHub Actions automatically performs the following on every push and pull request to the `main` branch:

- Build the project 
- Run automated tests 
- Build a Docker image 
- Push the image to Docker Hub

# Configuration profiles

The application uses Spring profiles to separate configuration by environment.

# Profile purpose
- local: Local development 
- test: Automated testing
- stage: Staging environment 
- prod: Production environment

# Future improvements: 
- PostgreSQL for staging and production 
- Redis caching 
- Integration tests with Testcontainers 
- API documentation using OpenAPI/Swagger 
- Automated deployment to a cloud environment 
- Code coverage reporting 
- Vulnerability and dependency scanning
- Monitoring & Metrics on deployed pods