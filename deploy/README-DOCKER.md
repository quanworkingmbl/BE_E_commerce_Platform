# Docker — Local & Production

## Yêu cầu

- Docker Desktop / Docker Engine + Compose v2
- Ports: `5432`, `6379`, `8080`, `80` (hoặc override trong `.env`)

## Quick start — full stack

```bash
cd deploy
cp .env.example .env
# Sửa JWT_SECRET, DB_PASSWORD trong .env

docker compose -f docker-compose.yml -f docker-compose.prod.yml up -d --build
```

| Service | URL |
|---------|-----|
| Admin FE (nginx) | http://localhost |
| Backend API | http://localhost:8080/api/v1 |
| Swagger | http://localhost:8080/swagger-ui/index.html |
| Health | http://localhost:8080/actuator/health |

Login admin: `admin@ecommerce.com` / `Admin@123` → Dashboard hiển thị KPI từ `/admin/reports`.

## Dev — backend only

```bash
docker compose up -d --build
```

Chạy FE/APP ngoài container:

```bash
cd ../../FE_E_commerce_Platform && npm run dev
cd ../../APP_E_commerce_Platform && flutter run --dart-define=API_BASE_URL=http://10.0.2.2:8080/api/v1
```

## Services

| Service | Image / build | Mô tả |
|---------|---------------|--------|
| `db` | postgres:16-alpine | PostgreSQL + volume `ecommerce-pgdata` |
| `redis` | redis:7-alpine | Cache top products |
| `backend` | Multi-stage Dockerfile | Spring Boot, profile `docker` hoặc `prod` |
| `frontend` | FE Dockerfile → nginx | Static Vite build, proxy `/api/` |
| `adminer` | adminer (profile `tools`) | DB UI port 8081 |

## Lệnh thường dùng

```bash
docker compose ps
docker compose logs -f backend
docker compose restart backend
docker compose down          # giữ volume
docker compose down -v       # xóa data DB
```

## Backup DB

```bash
./backup-db.sh
```

Script dump PostgreSQL ra file `backup-YYYYMMDD-HHMMSS.sql` (cần container `ecommerce-db` đang chạy).

## Production (VPS / AWS)

1. Copy repo lên server, tạo `.env` với secret mạnh (`JWT_SECRET`, `DB_PASSWORD`).
2. Set `CORS_ORIGINS` cho domain FE thật.
3. Chạy full stack với prod override (`SPRING_PROFILES_ACTIVE=prod`).
4. Đặt reverse proxy TLS (Caddy / nginx / ALB) phía trước port 80.
5. Cron backup: `deploy/backup-db.sh`.

## Troubleshooting

**Backend unhealthy** — `docker compose logs backend` (Flyway, DB connection, Redis).

**Port conflict** — đổi `BACKEND_PORT`, `FRONTEND_PORT` trong `.env`.

**Reset DB** — `docker compose down -v && docker compose up -d --build`.

## CI

- BE: `mvn test` (Testcontainers + Postgres)
- FE: `npm run build`
- APP: `flutter analyze`

Workflows nằm trong từng repo `.github/workflows/ci.yml`.
