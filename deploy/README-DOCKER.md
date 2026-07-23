# Docker Local — Hướng dẫn dev

Chạy PostgreSQL + Backend Spring Boot bằng Docker Compose. FE và APP vẫn chạy **ngoài container** (dev local).

## Yêu cầu

- [Docker Desktop](https://www.docker.com/products/docker-desktop/) (hoặc Docker Engine + Compose v2)
- Port trống: `5432` (Postgres), `8080` (Backend)

## Quick start (dev mới join)

```bash
# 1. Tạo file env (chỉ làm 1 lần)
cd deploy
cp .env.example .env
# Sửa JWT_SECRET và DB_PASSWORD trong .env nếu cần

# 2. Build & chạy stack
docker compose up -d --build

# 3. Kiểm tra health
docker compose ps
curl http://localhost:8080/actuator/health

# 4. Swagger
# http://localhost:8080/swagger-ui/index.html
```

## Lệnh thường dùng

| Lệnh | Mô tả |
|------|--------|
| `docker compose up -d --build` | Build image + chạy nền |
| `docker compose up --build` | Chạy foreground (xem log trực tiếp) |
| `docker compose logs -f backend` | Theo dõi log backend |
| `docker compose logs -f db` | Theo dõi log Postgres |
| `docker compose ps` | Trạng thái services + health |
| `docker compose restart backend` | Restart BE (giữ data DB) |
| `docker compose down` | Dừng containers — **giữ volume DB** |
| `docker compose down -v` | Dừng + **xóa volume pgdata** (mất data) |

### Adminer (optional — debug DB)

```bash
docker compose --profile tools up -d
# http://localhost:8081 — Server: db, User/Pass: theo .env
```

## Test API Phase 1

```bash
# Login
curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d "{\"email\":\"admin@ecommerce.com\",\"password\":\"Admin@123\"}"

# Health
curl -s http://localhost:8080/actuator/health
```

**Seed accounts** (tạo lúc backend start lần đầu):

| Email | Password | Role |
|-------|----------|------|
| admin@ecommerce.com | Admin@123 | ADMIN |
| staff@ecommerce.com | Staff@123 | STAFF |

## FE Admin (dev local → BE container)

```bash
cd ../FE_E_commerce_Platform
npm run dev   # hoặc pnpm dev
```

- Vite proxy `/api` → `http://localhost:8080` (đã cấu hình trong `vite.config.ts`)
- Mở http://localhost:5173 → login `admin@ecommerce.com` / `Admin@123`

## APP Flutter (emulator → BE container)

```bash
cd ../APP_E_commerce_Platform
# Android emulator:
flutter run --dart-define=API_BASE_URL=http://10.0.2.2:8080/api/v1
# iOS simulator / máy thật: dùng IP LAN máy dev
```

## Verify checklist

- [ ] `docker compose up --build` → db + backend **healthy**
- [ ] Flyway migrate trong log backend (`Successfully applied ... migration`)
- [ ] Login API trả JWT qua curl/Postman
- [ ] FE dev login được BE container
- [ ] `docker compose down` + `up` → data DB **còn** (volume `ecommerce-pgdata`)
- [ ] `docker compose down -v` → DB reset (Flyway chạy lại từ đầu)

## Cấu trúc

```
deploy/
├── docker-compose.yml       # Local: db + backend
├── docker-compose.prod.yml  # Skeleton Phase 7 (redis, nginx FE, prod limits)
├── .env.example
└── README-DOCKER.md         # File này

BE_E_commerce_Platform/
├── Dockerfile               # Multi-stage Maven → JRE 17
└── src/main/resources/application-docker.yml
```

## Secrets

| File | Commit? |
|------|---------|
| `.env.example` | ✅ Có (template) |
| `.env` | ❌ Không — thêm vào `.gitignore` |

Prod (Phase 7): dùng `.env.prod` trên VPS hoặc GitHub Secrets trong CI.

## Troubleshooting

**Port 8080 đã bị chiếm** — tắt Spring Boot local (`mvn spring-boot:run`) hoặc đổi `BACKEND_PORT` trong `.env`.

**Backend unhealthy / Flyway lỗi** — xem log:
```bash
docker compose logs backend
```

**Reset DB hoàn toàn:**
```bash
docker compose down -v
docker compose up -d --build
```

## Phase 7 (sau này)

Thêm vào stack: `redis`, `frontend` (nginx), TLS, CI/CD push image, `docker-compose.prod.yml` đầy đủ.

Xem thêm: [AI/08-DOCKER-DEPLOY.md](../AI/08-DOCKER-DEPLOY.md)
