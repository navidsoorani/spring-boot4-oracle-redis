# Spring Boot 4 + Oracle + Redis Store API

A runnable CRUD sample using Java 21, Spring Boot 4, Oracle Free, Redis, Spring Data JPA and Spring Cache.

## Requirements
- JDK 21
- Maven 3.9+
- Docker Compose

## Start infrastructure

```bash
docker compose up -d
```

Wait for Oracle to become healthy. The Oracle Free image creates `storeuser` and the `FREEPDB1` pluggable database using the environment variables in `docker-compose.yml`.

## Start the application

```bash
mvn spring-boot:run
```

The application validates the schema (`ddl-auto: validate`). Create the table and sequence once, using SQL*Plus or SQL Developer connected as `storeuser` to `FREEPDB1`:

```sql
CREATE SEQUENCE PRODUCT_SEQ START WITH 1 INCREMENT BY 1 NOCACHE;

CREATE TABLE PRODUCTS (
    ID NUMBER(19) PRIMARY KEY,
    NAME VARCHAR2(150 CHAR) NOT NULL,
    DESCRIPTION VARCHAR2(1000 CHAR),
    PRICE NUMBER(12,2) NOT NULL,
    QUANTITY NUMBER(10) NOT NULL,
    VERSION NUMBER(19) DEFAULT 0 NOT NULL,
    CREATED_AT TIMESTAMP WITH TIME ZONE NOT NULL,
    UPDATED_AT TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT CK_PRODUCTS_PRICE CHECK (PRICE >= 0),
    CONSTRAINT CK_PRODUCTS_QUANTITY CHECK (QUANTITY >= 0)
);
```

## API examples

Create:

```bash
curl -i -X POST http://localhost:8080/api/products \
  -H 'Content-Type: application/json' \
  -d '{"name":"Keyboard","description":"Mechanical keyboard","price":89.90,"quantity":20}'
```

Get one:

```bash
curl http://localhost:8080/api/products/1
```

List:

```bash
curl http://localhost:8080/api/products
```

Update:

```bash
curl -i -X PUT http://localhost:8080/api/products/1 \
  -H 'Content-Type: application/json' \
  -d '{"name":"Keyboard Pro","description":"Updated model","price":99.90,"quantity":15}'
```

Delete:

```bash
curl -i -X DELETE http://localhost:8080/api/products/1
```

Health:

```bash
curl http://localhost:8080/actuator/health
```

## Redis behavior

- `GET /api/products/{id}` uses cache-aside through `@Cacheable`.
- Cache TTL is 5 minutes.
- Create, update and delete evict the product cache.
- Oracle remains the source of truth.
- `@Version` enables optimistic locking for concurrent updates.

## Important production notes

This is a production-oriented learning baseline, not a fully hardened deployment:
- Configure secrets outside source control and use TLS/authentication for Redis.
- Use Flyway or Liquibase migrations instead of manually applying `schema.sql`.
- Cache eviction through Spring Cache occurs after method invocation, but a database commit can still fail after cache advice has run. For strict cache/database consistency, use transaction-aware cache handling or an outbox/event-based invalidation design.
- Redis unavailability can cause cache operations to fail. Add an explicit cache error policy/fallback if the application must continue serving reads during Redis outages.
- For payments, use idempotency keys and database uniqueness constraints; a Redis lock alone does not provide exactly-once processing.
- Add integration tests against Oracle and Redis before production use.

## Notes
The Maven parent version is pinned to Spring Boot 4.0.1 as a reproducible 4.0.x baseline. Update to the latest approved 4.0.x patch after checking Spring's release notes.
