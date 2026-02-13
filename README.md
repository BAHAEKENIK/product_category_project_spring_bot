# Shop API

Production-quality Spring Boot REST API for e-commerce core entities: **Products** and **Categories**.

## Features

- Clean architecture with clear package boundaries (`domain`, `application`, `web`, `common`, `config`)
- Product and Category CRUD APIs
- DTO-based request/response model (no entity exposure)
- Bean Validation with structured validation error response
- Global exception handling (`@ControllerAdvice`)
- Pagination and sorting metadata wrapper
- Product filtering by keyword, category, price range, and active flag
- Flyway database migrations
- PostgreSQL and MySQL profile support
- Custom themed and animated Swagger UI
- Repository and controller tests (JUnit 5 + Spring Boot Test)

## Tech Stack

- Java 21
- Spring Boot 3.3.8
- Spring Web
- Spring Validation
- Spring Data JPA (Hibernate)
- Flyway
- MapStruct
- Lombok
- springdoc-openapi
- Maven
- Docker + Docker Compose
- JUnit 5

## Project Structure

```text
com.shopapi
+- config
+- common
¦  +- ApiResponse
¦  +- error
¦  +- pagination
+- domain
¦  +- model
¦  +- repository
¦  +- service
+- application
¦  +- dto
¦  +- mapper
¦  +- service
+- web
¦  +- controller
¦  +- advice
+- ShopApiApplication.java
```

## API Endpoints

### Categories

- `POST /api/v1/categories`
- `GET /api/v1/categories`
- `GET /api/v1/categories/{id}`
- `PUT /api/v1/categories/{id}`
- `DELETE /api/v1/categories/{id}`

### Products

- `POST /api/v1/products`
- `GET /api/v1/products`
- `GET /api/v1/products/{id}`
- `PUT /api/v1/products/{id}`
- `DELETE /api/v1/products/{id}`

### Product Filters

- `page`, `size`, `sort`
- `q` (search by name or SKU)
- `categoryId`
- `minPrice`, `maxPrice`
- `active`

Example:

```http
GET /api/v1/products?page=0&size=10&sort=createdAt,desc&q=phone&categoryId=1&minPrice=10&maxPrice=500&active=true
```

## API Response Wrapper

Success response shape:

```json
{
  "success": true,
  "message": "Products fetched successfully",
  "data": [],
  "meta": {
    "page": 0,
    "size": 10,
    "totalElements": 0,
    "totalPages": 0,
    "sort": "createdAt: DESC"
  },
  "timestamp": "2026-02-13T12:00:00Z"
}
```

Validation error shape:

```json
{
  "timestamp": "2026-02-13T12:00:00Z",
  "status": 400,
  "error": "Validation Error",
  "details": [
    {
      "field": "name",
      "message": "name must not be blank"
    }
  ]
}
```

## Database Migrations

- PostgreSQL: `src/main/resources/db/migration/postgres/V1__init.sql`
- MySQL: `src/main/resources/db/migration/mysql/V1__init.sql`

Both include:

- Tables: `categories`, `products`
- Constraints: unique category name, unique product SKU, FK to category
- Indexes: `products(name)`, `products(sku)`, `products(category_id)`

## Docker Setup

`docker-compose.yml` includes:

- PostgreSQL + pgAdmin
- MySQL + Adminer

Copy environment template:

### Windows (CMD)

```cmd
copy .env.example .env
docker compose up -d
```

### Linux/Mac

```bash
cp .env.example .env
docker compose up -d
```

## Run Application

### Prerequisites

- JDK 21
- Maven 3.9+
- Docker (recommended for local DB)

### Windows (CMD)

#### Run with PostgreSQL profile (default)

```cmd
set SPRING_PROFILES_ACTIVE=postgres
mvn spring-boot:run
```

#### Run with MySQL profile

```cmd
set SPRING_PROFILES_ACTIVE=mysql
set DB_PORT=3306
mvn spring-boot:run
```

### Linux/Mac

#### Run with PostgreSQL profile (default)

```bash
export SPRING_PROFILES_ACTIVE=postgres
mvn spring-boot:run
```

#### Run with MySQL profile

```bash
export SPRING_PROFILES_ACTIVE=mysql
export DB_PORT=3306
mvn spring-boot:run
```

## API Documentation

- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- Custom animated Swagger UI: `http://localhost:8080/swagger-ui.html`

## Example cURL Requests

Create category:

```bash
curl -X POST http://localhost:8080/api/v1/categories \
  -H "Content-Type: application/json" \
  -d '{"name":"Electronics","description":"Devices and accessories"}'
```

Create product:

```bash
curl -X POST http://localhost:8080/api/v1/products \
  -H "Content-Type: application/json" \
  -d '{
    "name":"Noise Cancelling Headphones",
    "description":"Over-ear",
    "price":199.99,
    "quantity":25,
    "sku":"HP-1000",
    "active":true,
    "categoryId":1
  }'
```

List products:

```bash
curl "http://localhost:8080/api/v1/products?page=0&size=10&sort=createdAt,desc&q=head&active=true"
```

## Tests

Run tests:

### Windows (CMD)

```cmd
mvn test
```

### Linux/Mac

```bash
mvn test
```

Included tests:

- Repository filtering test: `ProductRepositoryTest`
- Controller validation and 404 test: `ProductControllerTest`

## Troubleshooting

- Port conflict:
  - PostgreSQL uses `5432`, MySQL uses `3306`, app uses `8080`, Adminer uses `8081`, pgAdmin uses `5050`.
- Flyway migration mismatch:
  - Ensure selected profile matches target DB (`postgres` or `mysql`).
- Connection issues:
  - Verify `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD`.
- Validation failures:
  - Check payload against DTO rules in `application/dto`.

## Commit-Style Change Summary

- `build:` setup Spring Boot 3.3 + Java 21 + MapStruct + Flyway dependencies
- `feat(domain):` add product/category entities, repos, service interfaces
- `feat(app):` implement DTOs, mappers, and business services with filtering
- `feat(web):` add REST controllers with paginated wrapped responses
- `feat(errors):` add global exception handler and validation error shape
- `feat(db):` add Flyway V1 schema for postgres/mysql with indexes
- `feat(docs):` add custom animated Swagger UI and OpenAPI config
- `test:` add repository and controller tests
- `chore:` add Docker Compose, env template, Postman collection, README
