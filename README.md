# Multi-Tenant Spring Boot Starter

A reusable Spring Boot starter providing auto-configured, header-based multi-tenant data source routing.

## Project Structure

- `multitenancy-spring-boot-starter`: The core library providing tenant context management, routing datasource, and auto-configuration.
- `demo-application`: A Spring Boot app demonstrating the usage of the starter.
- `db-init`: SQL/Shell scripts for initializing tenant databases in Postgres.

## Prerequisites

- Java 17
- Docker and Docker Compose
- Maven (optional, build is performed inside Docker)

## How to Run

### Building Locally

To build the starter locally and install it into your local Maven repository before running the demo:
```bash
mvn clean install
```

### Running with Docker Compose

1. **Start the environment:**
   ```bash
   docker compose up --build -d
   ```
   This will start:
   - A PostgreSQL instance with 3 tenant databases (`tenant1_db`, `tenant2_db`, `tenant3_db`).
   - The demo application on port `8080`.

2. **Verify Health:**
   ```bash
   curl http://localhost:8080/actuator/health/datasources
   ```

## Testing Data Isolation

### Create Users for Different Tenants

- **Tenant 1:**
  ```bash
  curl -X POST -H "Content-Type: application/json" -H "X-Tenant-ID: tenant1" -d '{"name": "Alice", "email": "alice@tenant1.com"}' http://localhost:8080/api/users
  ```

- **Tenant 2:**
  ```bash
  curl -X POST -H "Content-Type: application/json" -H "X-Tenant-ID: tenant2" -d '{"name": "Bob", "email": "bob@tenant2.com"}' http://localhost:8080/api/users
  ```

### Verify Isolation

- **Fetch Tenant 1 Users:**
  ```bash
  curl -H "X-Tenant-ID: tenant1" http://localhost:8080/api/users
  ```
  *Should only return Alice.*

- **Fetch Tenant 2 Users:**
  ```bash
  curl -H "X-Tenant-ID: tenant2" http://localhost:8080/api/users
  ```
  *Should only return Bob.*

## Implementation Details

- **`TenantContext`**: Uses `ThreadLocal` to safely store and retrieve the tenant ID for each request.
- **`TenantAwareRoutingDataSource`**: Extends `AbstractRoutingDataSource` to switch datasources based on `TenantContext`.
- **`TenantInterceptor`**: Extracts `X-Tenant-ID` header and manages the `TenantContext` lifecycle.
- **Auto-Configuration**: Automatically registers beans when `multitenancy.enabled=true` is set in `application.yml`.
