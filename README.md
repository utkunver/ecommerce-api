# E-Commerce API

A backend for an e-commerce platform built with **Java 21** and **Spring Boot 4**. It covers the core commerce flow end to end: catalog, inventory, customers, cart, checkout and the order lifecycle. The focus is on data consistency under concurrent use and on efficient database access.

## Highlights

- **Transactional checkout with stock reservation.** Checkout reserves stock and creates the order inside one transaction. If any item is out of stock, the whole checkout rolls back.
- **Concurrency-safe inventory.** Stock updates use pessimistic row locks (`PESSIMISTIC_WRITE`), so two customers buying the last item at the same time can't both succeed.
- **Order snapshots.** Each order line stores the product name, SKU and unit price at purchase time, so later catalog changes don't rewrite order history.
- **Order lifecycle.** Orders move through `PENDING_PAYMENT → PAID` or `PENDING_PAYMENT → CANCELLED`. Invalid transitions are rejected, and cancelling releases the reserved stock.
- **N+1 query prevention.** Paginated listings load related entities with `@EntityGraph`, so a page is fetched in a fixed number of queries.
- **Versioned schema.** The database schema is managed with Flyway migrations, and Hibernate only validates it (`ddl-auto: validate`).
- **Ownership checks.** Customer-scoped resources (addresses, cart, orders) check that the resource belongs to the customer in the URL.

## Tech Stack

- Java 21
- Spring Boot 4 (Web MVC, Data JPA, Validation, Security)
- Hibernate / JPA
- PostgreSQL
- Flyway
- Springdoc OpenAPI (Swagger UI)
- Lombok
- JUnit 5, AssertJ, Spring Boot Test
- Maven

## Architecture

The code is organized by feature (package-by-feature). Each module has its own controller, service, repository, mapper, DTOs and exceptions:

```
src/main/java/com/utku/ecommerceapi
├── catalog
│   ├── brand
│   ├── category
│   └── product
├── inventory
├── customer
│   └── address
├── cart
├── order
├── security
├── common        # base entity, page response, global exception handling
└── config        # OpenAPI configuration
```

- Requests and responses use DTOs; entities are never exposed directly.
- A global exception handler returns a single, consistent error format.
- Services are `@Transactional(readOnly = true)` by default, and write methods opt in to a read-write transaction.

## API Overview

| Module | Base path | Operations |
|---|---|---|
| Categories | `/api/categories` | Create, list, get, update, soft delete |
| Brands | `/api/brands` | Create, list, get, update, soft delete |
| Products | `/api/products` | Create (with inventory), paginated list, get, update, soft delete |
| Inventory | `/api/v1/inventories` | Get stock, add stock |
| Customers | `/api/v1/customers` | Create, list, get, update, delete |
| Addresses | `/api/v1/customers/{customerId}/addresses` | CRUD |
| Cart | `/api/v1/customers/{customerId}/cart` | Get cart, add item, change quantity, remove item, clear cart |
| Orders | `/api/v1/customers/{customerId}/orders` | Checkout, list, get, confirm payment, cancel |

The full, interactive documentation is available in Swagger UI once the application is running.

### Order flow

```
Cart ──checkout──▶ PENDING_PAYMENT ──payment-confirmation──▶ PAID
                         │
                         └──cancellation──▶ CANCELLED (stock released)
```

## Getting Started

### Requirements

- Java 21
- PostgreSQL

### 1. Create the database

```sql
CREATE DATABASE ecommerce_db;
```

### 2. Configure the connection

Connection settings are read from environment variables. The defaults below are used when they are not set:

| Variable | Default |
|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/ecommerce_db` |
| `DB_USERNAME` | `postgres` |
| `DB_PASSWORD` | `postgres` |

### 3. Run the application

```bash
./mvnw spring-boot:run
```

Flyway creates the schema automatically on first start.

### 4. Open Swagger UI

```
http://localhost:8080/swagger-ui/index.html
```

## Tests

```bash
./mvnw test
```

The tests cover:

- Inventory domain rules and stock reservation logic (unit tests)
- Order domain rules and checkout, payment and cancellation flows (unit tests)
- Order item persistence (JPA repository test)
- User lookup and password hashing (security tests)

## Roadmap

- JWT-based authentication and role-based authorization (user accounts and password hashing are already in place)
- Integration tests with Testcontainers
- Docker Compose setup
