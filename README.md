# EV Smart Charge Scheduler

> **ChargeScape interview demo project** — a full-stack app that schedules EV charging during grid-friendly, low-cost utility rate windows.
> Mirrors the core use case of the [ChargeScape](https://www.chargescape.com) platform.

---

## Service Map

| Service | URL | Credentials |
|---|---|---|
| **Next.js Dashboard** | http://localhost:3000 | Login with demo/demo1234 |
| **Spring Boot API** | http://localhost:8080 | — |
| **Swagger UI** | http://localhost:8080/swagger-ui.html | Click Authorize → paste JWT from login |
| **Adminer (PostgreSQL)** | http://localhost:8888 | Server: `postgres` / User: `evuser` / Pass: `evpassword` / DB: `evdb` |
| **DynamoDB Admin** | http://localhost:8001 | No auth — shows `charging_events` table |
| **LocalStack (AWS)** | http://localhost:4566 | — |
| **Storybook** | http://localhost:6006 | Run `npm run storybook` in `frontend/` |

---

## Quick Start

### Prerequisites
- [Docker Desktop](https://www.docker.com/products/docker-desktop/) 24+ with Compose v2
- Ports 3000, 4566, 5432, 8001, 8080, 8888 free on your machine

### 1. Clone and configure
```bash
git clone <repo-url>
cd ev-smart-charge-scheduler
cp .env.example .env          # uses safe defaults — no edits needed for local dev
```

### 2. Build and start all services
```bash
docker compose up --build
```

Docker will build both images and start 6 containers. First run takes ~3–5 minutes (Maven dependency download + Next.js build). Subsequent runs are fast due to layer caching.

### 3. Wait for healthy status
Watch for this in the terminal output:
```
Container ev-api        Healthy
Container ev-frontend   Started
```
Or poll until all containers are healthy:
```bash
docker compose ps
```

### 4. Open the app
| What | URL |
|---|---|
| **Dashboard (start here)** | http://localhost:3000 |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| Adminer (PostgreSQL) | http://localhost:8888 |
| DynamoDB Admin | http://localhost:8001 |

### 5. Log in

**Dashboard** (http://localhost:3000)
```
Username:  demo
Password:  demo1234
```

**Adminer** (http://localhost:8888) — PostgreSQL browser
```
System:    PostgreSQL
Server:    postgres
Username:  evuser
Password:  evpassword
Database:  evdb
```

**Swagger UI** (http://localhost:8080/swagger-ui.html) — call `POST /api/auth/login` with the demo credentials above, copy the `token` from the response, click **Authorize**, and paste it.

### Stop all services
```bash
docker compose down           # stop containers, keep database volume
docker compose down -v        # stop and delete all data (fresh start)
```

---

## Try the Demo Flow

### Via Swagger UI (best for interviews)
1. Open http://localhost:8080/swagger-ui.html
2. `POST /api/auth/login` → body: `{"username":"demo","password":"demo1234"}`
3. Copy the `token` from the response
4. Click **Authorize** → paste token → **Authorize**
5. `GET /api/vehicles` → see the pre-seeded Tesla Model 3
6. `POST /api/schedules` → body: `{"vehicleId":1,"targetChargePercent":80}`
7. `GET /api/rates` → see all utility rate windows
8. Open Adminer → browse `charging_schedules` table to confirm the DB write
9. Open DynamoDB Admin → browse `charging_events` table to confirm DynamoDB write

---

## Stack

| Layer | Technology |
|---|---|
| Frontend | Next.js 14 (App Router), React 18, TypeScript, Tailwind CSS |
| Backend | Java 21, Spring Boot 3.5, Spring Security (JWT), Spring Data JPA |
| Database (relational) | PostgreSQL 16 with Flyway migrations |
| Database (NoSQL) | DynamoDB Local via LocalStack |
| Messaging | SQS via LocalStack |
| Compute | AWS Lambda (Node.js optimizer) via LocalStack |
| Dev tools | Adminer, DynamoDB Admin, Swagger UI, Storybook |
| CI/CD | GitHub Actions (test + Docker push to GHCR) |

---

## Run Tests

```bash
# Backend unit + integration tests
cd backend && ./mvnw test

# Frontend component tests
cd frontend && npm test

# Frontend Storybook
cd frontend && npm run storybook
```

---

## Architecture

```
Browser
  └─ Next.js :3000
       └─ Spring Boot API :8080
            ├─ PostgreSQL :5432   (users, vehicles, schedules, rates)
            ├─ DynamoDB :4566     (charging_events log)
            └─ SQS :4566 ──► Lambda optimizer (handler.js)
```

---

## JD Skills Demonstrated

| ChargeScape JD Requirement | This Project |
|---|---|
| React + Next.js + TypeScript | Next.js App Router dashboard with TypeScript throughout |
| Java + Spring Boot | Full REST API with JPA, Security, Actuator |
| PostgreSQL + DynamoDB | Both databases — relational + NoSQL side by side |
| AWS Lambda + SQS | Async optimizer Lambda triggered via SQS (LocalStack) |
| Docker + CI/CD | docker-compose + GitHub Actions CI/CD pipeline |
| Observability | Actuator `/actuator/health`, `/actuator/metrics`, JSON structured logs |
| Distributed systems | API → SQS → Lambda decoupled architecture |
| Security | JWT stateless auth, BCrypt passwords, CORS policy |
| AI-augmented dev | GitHub Copilot used for OpenAPI annotations, SQL seeds, test stubs |
