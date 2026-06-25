# EV Smart Charge Scheduler — JD Practice Plan

> **Source JD:** Senior Software Engineer — ChargeScape (EV/Grid Integration Platform)
> **Total Comp Range:** $150,000–$200,000 | Fully Remote (US) | Austin TX travel ~8–10x/yr

---

## 1. JD Skill Extraction

### Required Technical Skills
- **Frontend:** React, Next.js, TypeScript (strong expertise)
- **Backend:** Java, Spring Boot (strong expertise)
- **Cloud:** AWS — EC2, Lambda, S3, API Gateway
- **Databases:** DynamoDB, PostgreSQL
- **DevOps:** Docker, Kubernetes, CI/CD pipelines
- **Observability:** Logging, monitoring, alerting tooling
- **Architecture:** RESTful APIs, microservices, distributed systems, scalable system design
- **Data:** Data ingestion, transformation, partner integrations, data integrity

### Preferred / Nice-to-Have Technical Skills
- AI/ML tools for prototyping and exploration
- ETL pipelines, data warehousing concepts
- Experience in EV, renewable energy, or utility sectors
- International team collaboration (async communication)

### Soft Skills & Collaboration Expectations
- Async collaboration across time zones (US + Brazil teams)
- Code review and technical mentoring
- Technical writing and documentation
- Comfort with ambiguity; initiative on research/PoC work
- AI-augmented development workflow

---

## 2. Skill Categories

| Category | Skills |
|---|---|
| **Backend** | Java 21, Spring Boot 3, REST APIs, Spring Data JPA, Spring Scheduler |
| **Frontend** | React 18, Next.js 14, TypeScript, Tailwind CSS |
| **Database** | PostgreSQL (relational), DynamoDB (NoSQL session/event store) |
| **Cloud** | AWS Lambda (scheduling), AWS S3 (static assets / exports), AWS API Gateway, LocalStack (local emulation) |
| **DevOps / CI/CD** | Docker, docker-compose, GitHub Actions, Kubernetes (Helm chart) |
| **Testing** | JUnit 5, Mockito, Jest, React Testing Library, Testcontainers |
| **Security** | Spring Security + JWT, HTTPS, CORS policy, env-based secrets |
| **AI Tools / Automation** | GitHub Copilot, AI-assisted code generation, prompt-driven PoC |
| **Observability** | Actuator + Micrometer, structured JSON logging (Logback), Prometheus-ready metrics |
| **Other** | OpenAPI / Swagger, Adminer DB admin UI, Storybook component explorer |

---

## 3. Recommended Mini Project

### **EV Smart Charge Scheduler**

A full-stack dashboard that lets EV drivers view their vehicles, set charging preferences (time window, target %, cost cap), and receive optimized charging schedules based on simulated utility rate data — mirroring exactly what ChargeScape's platform does.

**Why it's the right size:**
- One Spring Boot API, one Next.js frontend, one PostgreSQL schema, one DynamoDB table
- Runnable with `docker compose up` in under 5 minutes
- Every screen maps to a real ChargeScape business concept you can reference in the interview

---

## 4. Why This Project Matches the JD

| JD Responsibility | Project Feature |
|---|---|
| Full-stack development with React, Next.js, Java, Spring Boot | Next.js dashboard + Spring Boot REST API |
| Data ingestion and transformation | Utility rate import job (CSV → PostgreSQL) |
| AWS Lambda + API Gateway | Lambda function that runs the scheduling algorithm |
| DynamoDB + PostgreSQL | Charging session events in DynamoDB; vehicles/users in PostgreSQL |
| CI/CD pipelines | GitHub Actions: test → build → Docker push |
| Observability | Spring Actuator + Micrometer endpoints; structured Logback output |
| AI-augmented development | Use Copilot to generate OpenAPI spec, seed data, and test scaffolding |
| Microservices / distributed systems | Separate scheduler Lambda decoupled from the API via SQS (simulated with LocalStack) |

---

## 5. Architecture Overview

```
┌─────────────────────────────────────────────────────────────────┐
│  Browser / EV Driver UI                                         │
│  Next.js 14 (React + TypeScript + Tailwind)   :3000            │
└───────────────────┬────────────────────────────────────────────┘
                    │ HTTPS REST calls
┌───────────────────▼────────────────────────────────────────────┐
│  Spring Boot API                              :8080            │
│  - /vehicles  /schedules  /rates  /users                       │
│  - Spring Security (JWT)                                       │
│  - Spring Data JPA → PostgreSQL                                │
│  - AWS SDK → DynamoDB (session events)                         │
│  - Publishes schedule requests → SQS (LocalStack)              │
│  - Actuator /metrics /health                                   │
└──────────────┬──────────────────────────┬──────────────────────┘
               │                          │
┌──────────────▼──────────┐   ┌───────────▼──────────────────────┐
│  PostgreSQL  :5432       │   │  DynamoDB Local (LocalStack)      │
│  - users                │   │  - charging_events table          │
│  - vehicles             │   └──────────────────────────────────┘
│  - utility_rates        │
│  - charging_schedules   │   ┌──────────────────────────────────┐
└─────────────────────────┘   │  Lambda (LocalStack)  :4566       │
                              │  handler.js — optimizer algorithm │
                              │  Triggered by SQS message         │
                              └──────────────────────────────────┘

Developer Exploration Tools:
  Swagger UI    → http://localhost:8080/swagger-ui.html
  Adminer       → http://localhost:8888  (PostgreSQL)
  DynamoDB Admin→ http://localhost:8001  (DynamoDB Local)
  Storybook     → npm run storybook      (port 6006, local only)
```

---

## 6. Tech Stack Mapping

| JD Skill | Project Feature | How to Explain in an Interview |
|---|---|---|
| React + Next.js + TypeScript | Dashboard pages: vehicle list, schedule builder, rate chart | "I used Next.js App Router with TypeScript for full type safety. Server components fetch schedule data at the edge, client components handle form interactions." |
| Java + Spring Boot | REST API with CRUD for vehicles, schedules, utility rates | "Spring Boot gave me fast startup and production-ready features like Actuator out of the box. I used Spring Data JPA with PostgreSQL for relational data." |
| PostgreSQL | Users, vehicles, utility rate windows, schedules | "Relational model made sense for structured scheduling data with FK constraints between vehicles and schedules." |
| DynamoDB | Charging session event log (append-only, high-frequency) | "DynamoDB handles the high-throughput event stream — one item per charging session tick — where a relational DB would be overkill." |
| AWS Lambda | Schedule optimizer function invoked via SQS | "The optimizer runs as a stateless Lambda so it scales independently from the API. I emulate it locally with LocalStack." |
| AWS SQS | Decouples API from Lambda scheduler | "Async messaging means the API responds immediately while the optimizer computes the schedule in the background — classic distributed systems pattern." |
| AWS S3 | Export charging history as CSV/JSON | "S3 pre-signed URLs let the frontend download reports without routing large files through the API." |
| Docker + docker-compose | All services start with one command | "Every engineer can run the full stack locally — no shared dev environment drift." |
| CI/CD (GitHub Actions) | Test → Build → Docker push pipeline | "On every PR, tests run automatically; on merge to main, the image is built and pushed to GHCR." |
| Kubernetes | Helm chart for deploying to EKS | "I packaged the API as a Helm chart with configurable replicas and resource limits — production-ready from day one." |
| Observability | Actuator + Micrometer + structured Logback | "Every request logs a correlation ID, status, and duration in JSON. Prometheus can scrape /actuator/prometheus for metrics." |
| Spring Security + JWT | Auth endpoints, protected routes | "Stateless JWT auth means the API can scale horizontally without session affinity." |
| Testcontainers | Integration tests spin up real Postgres + DynamoDB | "Tests run against the real DB engine in CI — no mocking the persistence layer." |
| AI tools | Copilot used throughout | "I used GitHub Copilot to generate OpenAPI annotations, seed SQL, and test stubs — a real example of AI-augmented development." |

---

## 7. Step-by-Step Build Plan

### Phase 1 — Backend Foundation
- Spring Boot 3 project (Maven, Java 21)
- Entities: `User`, `Vehicle`, `UtilityRate`, `ChargingSchedule`
- REST controllers: `/api/vehicles`, `/api/schedules`, `/api/rates`
- Spring Security + JWT auth (`/api/auth/login`, `/api/auth/register`)
- PostgreSQL datasource config via environment variables
- Spring Actuator endpoints: `/actuator/health`, `/actuator/metrics`
- springdoc-openapi → Swagger UI

### Phase 2 — Database Layer
- PostgreSQL schema via Flyway migrations
- DynamoDB Local (via LocalStack) for `charging_events` table
- AWS SDK v2 DynamoDB client bean (pointed at LocalStack)
- Seed SQL: sample utility rate windows (off-peak 11pm–6am)
- LocalStack `01-setup.sh` init script: create SQS queue + DynamoDB table

### Phase 3 — Scheduling Lambda
- Node.js Lambda handler: reads vehicle prefs + rate windows → outputs optimal charge window
- Triggered by SQS message published by the Spring Boot API
- LocalStack Lambda deployment script
- Lambda writes result back to `ChargingSchedule` table via API callback or direct DB write

### Phase 4 — Frontend UI
- Next.js 14 with App Router, TypeScript, Tailwind CSS
- Pages: Login, Dashboard (vehicle cards), Schedule Builder (form), Rate Chart (recharts)
- API client: `fetch` wrapper with JWT bearer token
- Storybook stories for: `VehicleCard`, `ScheduleForm`, `RateChart`
- Responsive layout — mobile-first (EV drivers use phones)

### Phase 5 — Testing
- Backend: JUnit 5 + Mockito unit tests for service layer
- Backend: Testcontainers integration tests (PostgreSQL + DynamoDB Local)
- Frontend: Jest + React Testing Library for key components
- API contract test: validate responses match OpenAPI spec

### Phase 6 — Docker
- `backend/Dockerfile` (multi-stage: Maven build → JRE runtime)
- `frontend/Dockerfile` (multi-stage: npm build → nginx)
- `docker-compose.yml` with services: `api`, `frontend`, `postgres`, `localstack`, `adminer`, `dynamodb-admin`
- Health checks on all services
- `.env.example` with all required variables

### Phase 7 — CI/CD (GitHub Actions)
- `ci.yml`: on PR → run backend tests (Maven) + frontend tests (Jest)
- `cd.yml`: on push to `main` → Docker build + push to GHCR
- `deploy.yml`: manual trigger → apply Helm chart to EKS (stubbed)
- Use secrets for `POSTGRES_PASSWORD`, `JWT_SECRET`, `AWS_ACCESS_KEY_ID`

### Phase 8 — Developer Exploration Tools

| Tool | Purpose | URL | How Added |
|---|---|---|---|
| Swagger UI | Explore + test all REST endpoints | `http://localhost:8080/swagger-ui.html` | `springdoc-openapi-starter-webmvc-ui` dependency |
| Adminer | Browse PostgreSQL tables and run queries | `http://localhost:8888` | `adminer:4` Docker image in compose |
| DynamoDB Admin | Browse DynamoDB charging_events table | `http://localhost:8001` | `aaronshaf/dynamodb-admin` in compose |
| Storybook | Explore React UI components in isolation | `http://localhost:6006` | `npm run storybook` (dev only, not in compose) |

**Swagger auth flow:** Add JWT bearer security scheme to springdoc config. New hires click **Authorize** in Swagger UI, paste the token from `/api/auth/login`, and immediately try protected endpoints.

### Phase 9 — Interview Demo Script
- Start with `docker compose up`
- Show Swagger UI → walk through the auth flow → create a vehicle → request a schedule
- Show Adminer → show the schedule row written to PostgreSQL
- Show DynamoDB Admin → show the charging_events log
- Open Next.js dashboard → show vehicle card + schedule display
- Show GitHub Actions run → explain the CI/CD pipeline
- Explain the Lambda optimizer architecture and why SQS decouples it

---

## 8. Developer Exploration Tools (Detail)

### API Explorer — springdoc-openapi (Spring Boot)
```xml
<!-- pom.xml -->
<dependency>
  <groupId>org.springdoc</groupId>
  <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
  <version>2.5.0</version>
</dependency>
```
- URL: `http://localhost:8080/swagger-ui.html`
- Configure `SecurityScheme` bean for JWT Bearer in `OpenApiConfig.java`
- New hire workflow: `POST /api/auth/login` → copy token → Authorize → try `GET /api/vehicles`

### Component Explorer — Storybook (React/Next.js)
```bash
# Install
npx storybook@latest init

# Run
npm run storybook   # → http://localhost:6006
```
- Stories for: `VehicleCard`, `ScheduleTimeline`, `RateChart`, `StatusBadge`
- **Not added to docker-compose** — runs locally during development

### Database Admin UI — Adminer (PostgreSQL)
```yaml
# docker-compose.yml
adminer:
  image: adminer:4
  ports:
    - "8888:8080"
  depends_on:
    - postgres
```
- URL: `http://localhost:8888`
- Server: `postgres`, User: `evuser`, Password: from `.env`, DB: `evdb`

### DynamoDB Admin (DynamoDB Local via LocalStack)
```yaml
# docker-compose.yml
dynamodb-admin:
  image: aaronshaf/dynamodb-admin
  ports:
    - "8001:8001"
  environment:
    DYNAMO_ENDPOINT: http://localstack:4566
    AWS_REGION: us-east-1
    AWS_ACCESS_KEY_ID: test
    AWS_SECRET_ACCESS_KEY: test
  depends_on:
    - localstack
```
- URL: `http://localhost:8001`
- Browse `charging_events` table; confirm Lambda writes are landing

---

## 9. Project Structure

```
ev-smart-charge-scheduler/
├── docker-compose.yml
├── .env.example
├── README.md
│
├── backend/
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/chargescape/scheduler/
│       │   ├── config/
│       │   │   ├── OpenApiConfig.java
│       │   │   └── SecurityConfig.java
│       │   ├── controller/
│       │   │   ├── AuthController.java
│       │   │   ├── VehicleController.java
│       │   │   ├── ScheduleController.java
│       │   │   └── RateController.java
│       │   ├── domain/
│       │   │   ├── User.java
│       │   │   ├── Vehicle.java
│       │   │   ├── UtilityRate.java
│       │   │   └── ChargingSchedule.java
│       │   ├── repository/
│       │   │   ├── VehicleRepository.java
│       │   │   ├── ScheduleRepository.java
│       │   │   └── ChargingEventRepository.java  (DynamoDB)
│       │   ├── service/
│       │   │   ├── ScheduleService.java
│       │   │   ├── RateService.java
│       │   │   └── SqsPublisherService.java
│       │   └── SchedulerApplication.java
│       ├── main/resources/
│       │   ├── application.yml
│       │   └── db/migration/
│       │       ├── V1__init_schema.sql
│       │       └── V2__seed_rates.sql
│       └── test/java/com/chargescape/scheduler/
│           ├── controller/
│           ├── service/
│           └── integration/
│
├── frontend/
│   ├── Dockerfile
│   ├── package.json
│   ├── tsconfig.json
│   ├── next.config.ts
│   ├── tailwind.config.ts
│   └── src/
│       ├── app/
│       │   ├── layout.tsx
│       │   ├── page.tsx              (login)
│       │   ├── dashboard/page.tsx
│       │   └── schedule/page.tsx
│       ├── components/
│       │   ├── VehicleCard.tsx
│       │   ├── ScheduleForm.tsx
│       │   ├── RateChart.tsx
│       │   └── StatusBadge.tsx
│       ├── lib/
│       │   └── api-client.ts
│       └── stories/
│           ├── VehicleCard.stories.tsx
│           └── RateChart.stories.tsx
│
├── lambda/
│   ├── handler.js          (schedule optimizer)
│   └── package.json
│
├── localstack-init/
│   └── 01-setup.sh         (create SQS queue + DynamoDB table)
│
├── k8s/
│   └── ev-scheduler/
│       ├── Chart.yaml
│       ├── values.yaml
│       └── templates/
│           ├── deployment.yaml
│           ├── service.yaml
│           └── ingress.yaml
│
└── .github/
    └── workflows/
        ├── ci.yml
        └── cd.yml
```

---

## 10. Local Setup Commands

```bash
# 1. Clone and enter
git clone https://github.com/your-username/ev-smart-charge-scheduler
cd ev-smart-charge-scheduler

# 2. Copy environment config
cp .env.example .env
# Edit .env: set POSTGRES_PASSWORD, JWT_SECRET

# 3. Start all services (API, frontend, Postgres, LocalStack, Adminer, DynamoDB Admin)
docker compose up --build

# 4. Service URLs
#   Next.js dashboard  → http://localhost:3000
#   Spring Boot API    → http://localhost:8080
#   Swagger UI         → http://localhost:8080/swagger-ui.html
#   Adminer (Postgres) → http://localhost:8888
#   DynamoDB Admin     → http://localhost:8001

# 5. Run Storybook (separate terminal, not in Docker)
cd frontend
npm install
npm run storybook
# → http://localhost:6006

# 6. Run backend tests only
cd backend
./mvnw test

# 7. Run frontend tests only
cd frontend
npm test
```

---

## 11. Testing Plan

### Backend — Unit Tests (JUnit 5 + Mockito)
- `ScheduleServiceTest` — verify optimizer picks the lowest-rate window
- `RateServiceTest` — verify rate windows are returned in order
- `AuthControllerTest` — verify login returns JWT, reject bad credentials

### Backend — Integration Tests (Testcontainers)
- Spin up real PostgreSQL container; run Flyway migrations
- `ScheduleIntegrationTest` — full request → DB round-trip
- Spin up LocalStack; `ChargingEventRepositoryTest` — DynamoDB put/get

### Frontend — Component Tests (Jest + React Testing Library)
- `VehicleCard.test.tsx` — renders vehicle name and status correctly
- `ScheduleForm.test.tsx` — submits form with correct payload
- `api-client.test.ts` — mock fetch; verify JWT header is attached

### Why this test pyramid matters in the interview:
> "I kept the pyramid balanced: fast unit tests catch business logic bugs, Testcontainers integration tests prevent DB migration regressions, and RTL component tests ensure the UI contract doesn't break silently."

---

## 12. CI/CD Plan

### GitHub Actions — `ci.yml` (on every PR)
```
1. Checkout
2. Set up Java 21 + Maven cache
3. Run: mvn test (backend)
4. Set up Node 20
5. Run: npm ci && npm test (frontend)
6. Upload test reports as artifacts
```

### GitHub Actions — `cd.yml` (on push to main)
```
1. Checkout
2. Docker build: backend image → tag with SHA
3. Docker build: frontend image → tag with SHA
4. Docker push → GitHub Container Registry (GHCR)
5. (Stub) kubectl apply Helm chart — gated by manual approval
```

**Secrets required:** `GHCR_TOKEN`, `POSTGRES_PASSWORD`, `JWT_SECRET`

---

## 13. Cloud Deployment Plan

### Simplest path: AWS ECS Fargate (no Kubernetes ops overhead)
1. **ECR** — push Docker images from GitHub Actions
2. **ECS Fargate** — run API task + frontend task
3. **RDS PostgreSQL** — managed Postgres (free tier: `db.t3.micro`)
4. **DynamoDB** — fully managed, no provisioning needed
5. **API Gateway** — routes `/api/*` to ECS API task
6. **Lambda** — deploy optimizer function from `lambda/` folder
7. **SQS** — connect API → Lambda via standard queue
8. **S3 + CloudFront** — alternatively serve the Next.js static export
9. **Secrets Manager** — store `JWT_SECRET`, `POSTGRES_PASSWORD`

### Alternative (cheapest): Railway.app
- Deploy Spring Boot API → Railway service
- Deploy Next.js → Vercel (free tier)
- PostgreSQL → Railway managed Postgres
- DynamoDB → keep LocalStack for demo purposes; note real AWS in production

---

## 14. Interview Talking Points

### Project Pitch (30 seconds)
> "I built an EV Smart Charge Scheduler — a full-stack app that mirrors ChargeScape's core use case: scheduling EV charging during grid-friendly, low-cost utility rate windows. The Spring Boot API manages vehicles, rates, and schedules; a decoupled Lambda optimizer computes the optimal charge window; and a Next.js dashboard lets drivers see and control their schedule. Everything runs locally with docker compose up."

### Technical Depth Points
- **Why DynamoDB for events?** "High-frequency, append-only charging ticks don't need relational joins. DynamoDB's single-table design gave me sub-millisecond writes with no schema lock."
- **Why SQS between API and Lambda?** "Decoupling via a queue means the API stays responsive even if the optimizer is slow. It's also idempotent — duplicate messages don't double-schedule."
- **JWT + Spring Security?** "Stateless tokens let the API scale horizontally with no session store. Each microservice validates the token independently."
- **Testcontainers?** "Running tests against a real Postgres container in CI caught a Flyway migration bug that an H2 mock would have missed completely."
- **AI-augmented workflow?** "I used GitHub Copilot to generate OpenAPI annotations and Flyway migration SQL. That cut the boilerplate by 40% and let me focus on the scheduling logic."

### ChargeScape-Specific Talking Points
- "The rate window data model maps directly to utility Time-of-Use tariff structures."
- "The Lambda optimizer is a simplified version of what a real V2G scheduling engine would do."
- "The DynamoDB event log mimics the telemetry stream you'd receive from OEM vehicle APIs."
- "The async SQS pattern scales to millions of vehicles — the same architecture pattern needed for ChargeScape's actual platform."

---

*Plan created: 2026-06-24 | Project: EV Smart Charge Scheduler | Target role: Senior Software Engineer at ChargeScape*
