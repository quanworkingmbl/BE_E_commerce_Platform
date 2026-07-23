# E-Commerce Platform — Backend

Spring Boot 3 modular monolith. Phase 1: Auth + User.

## Requirements

- Java 17+
- Maven 3.9+
- PostgreSQL (optional — default profile uses H2 in-memory)

## Run (H2 — local dev)

```bash
mvn spring-boot:run
```

- API: http://localhost:8080/api/v1
- Swagger: http://localhost:8080/swagger-ui/index.html
- H2 Console: http://localhost:8080/h2-console

## Run (PostgreSQL)

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=postgres
```

## Run (Docker — recommended for team dev)

See [deploy/README-DOCKER.md](deploy/README-DOCKER.md):

```bash
cd deploy
cp .env.example .env
docker compose up -d --build
```

Profile `docker` uses PostgreSQL service `db` from Compose + `/actuator/health` for healthcheck.

## Seed accounts

| Email | Password | Role |
|-------|----------|------|
| admin@ecommerce.com | Admin@123 | ADMIN |
| staff@ecommerce.com | Staff@123 | STAFF |

## Auth endpoints

- `POST /api/v1/auth/register`
- `POST /api/v1/auth/login`
- `POST /api/v1/auth/refresh`
- `POST /api/v1/auth/logout`
- `POST /api/v1/auth/forgot-password`
- `GET /api/v1/users/me`
- `PATCH /api/v1/users/me`
- `PATCH /api/v1/users/me/password`
