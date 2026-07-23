# E-Commerce Platform — Backend

Spring Boot 3 modular monolith — Auth, Catalog, Orders, Payments, Reviews, Reports.

## Requirements

- Java 17+
- Maven 3.9+
- PostgreSQL + Redis (production / Docker)
- Docker (optional — recommended for team dev & integration tests)

## Run locally (H2)

```bash
mvn spring-boot:run
```

- API: http://localhost:8080/api/v1
- Swagger: http://localhost:8080/swagger-ui/index.html

## Run with Docker (full stack)

```bash
cd deploy
cp .env.example .env
docker compose -f docker-compose.yml -f docker-compose.prod.yml up -d --build
```

Services: **PostgreSQL**, **Redis**, **Backend**, **Frontend (nginx)**.

- Admin UI: http://localhost (port `FRONTEND_PORT` in `.env`)
- API: http://localhost:8080/api/v1
- Health: http://localhost:8080/actuator/health

See [deploy/README-DOCKER.md](deploy/README-DOCKER.md) for details, backup script, and troubleshooting.

## Profiles

| Profile | Use case |
|---------|----------|
| `local` (default) | H2, simple in-memory cache |
| `postgres` | Local PostgreSQL |
| `docker` | Compose stack (db + redis) |
| `prod` | Production overrides |
| `test` | Integration tests (Testcontainers) |

## Reports & cache (admin)

- `GET /api/v1/admin/reports/summary`
- `GET /api/v1/admin/reports/revenue/month?year=`
- `GET /api/v1/admin/reports/top-products` (Redis cache when enabled)
- `GET /api/v1/admin/reports/low-stock`
- `GET/PUT /api/v1/admin/settings`
- `GET/PATCH /api/v1/admin/users`

## Tests

```bash
mvn test
```

Requires Docker for Testcontainers (auth + checkout integration tests).

## CI

GitHub Actions: `.github/workflows/ci.yml` — `mvn test` on push/PR.

## Seed accounts

| Email | Password | Role |
|-------|----------|------|
| admin@ecommerce.com | Admin@123 | ADMIN |
| staff@ecommerce.com | Staff@123 | STAFF |
