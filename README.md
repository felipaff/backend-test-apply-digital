# HN Java Backend

## Overview

A **Java 21 + Spring Boot** backend service that periodically ingests the latest Hacker News articles from the **Algolia API** related to the keyword `"java"`, persists them in **PostgreSQL**, and exposes a **secured REST API (JWT)** for browsing, filtering, and managing articles.

---

## Tech Stack

| Component | Technology |
|------------|-------------|
| Language | Java 21 |
| Framework | Spring Boot 3 (Web, Data JPA, Security, Scheduling) |
| Database | PostgreSQL 16 |
| Migrations | Flyway |
| Security | JWT (HS256, Nimbus JOSE) |
| Documentation | springdoc-openapi / Swagger UI |
| Build & CI | Maven + GitHub Actions |
| Containers | Docker & Docker Compose |

---

## Project Structure

```
com.example.hnjava
 ├─ config/         → WebClient, Jackson, Swagger, CORS, Scheduler
 ├─ security/       → JWT utils, filters, and Spring Security config
 ├─ ingest/         → AlgoliaClient, DTOs, Mapper, IngestionJob, AdminIngestController
 ├─ article/
 │   ├─ model/      → Article.java, DeletedItem.java
 │   ├─ repository/ → ArticleRepository, DeletedItemRepository
 │   ├─ service/    → ArticleService, ArticleServiceImpl
 │   └─ controller/ → ArticleController
 ├─ common/         → DTOs, error handling, pagination
 └─ Application.java
```

---

## Setup & Run

### Environment Variables

Create a `.env` file in the project root:

```env
APP_NAME=hn-java-backend
PORT=8080

DB_URL=jdbc:postgresql://db:5432/hn
DB_USERNAME=hn
DB_PASSWORD=hn

APP_SECURITY_JWT_SECRET_BASE64=E1ESM9DgB7p+yHtEwD86pSWKs4ugJ/gFBaX4Emlm8Po=
ALGOLIA_BASE_URL=https://hn.algolia.com/api/v1
```

> The JWT secret **must be Base64-encoded** and at least **32 bytes long**.

---

### Run with Docker Compose

```bash
docker compose up --build -d
```

- API → <http://localhost:8080>
- Swagger UI → <http://localhost:8080/api/docs>

---

### Generate JWT Token

```bash
curl -s -X POST "http://localhost:8080/api/auth/token?sub=felipe"
```

Returns:
```json
{ "token": "<JWT>" }
```

Use it in subsequent requests:

```
Authorization: Bearer <JWT>
```

---

### Trigger Initial Ingestion (Manual Backfill)

```bash
curl -i -X POST "http://localhost:8080/api/admin/ingest?pages=3"   -H "Authorization: Bearer <JWT>"
```

- Returns **202 Accepted**.
- Executes `IngestionJob` immediately to populate the first pages.

> The ingestion job also runs automatically **every hour** via `@Scheduled(cron = "0 0 * * * *")`.

---

## API Endpoints

| Method | Path | Description |
|---------|------|-------------|
| `POST` | `/api/auth/token?sub={user}` | Generate JWT token |
| `GET` | `/api/articles` | List paginated articles (5 per page, sorted by createdAt DESC) |
| | Query params: `author`, `title`, `_tags`, `month` |
| `DELETE` | `/api/articles/{hnObjectId}` | Delete an article and create a tombstone |
| `POST` | `/api/admin/ingest?pages=n` | Force ingestion manually (admin) |

---

## Data Flow & Strategy

1. **Scheduled Ingestion (hourly)**
    - `IngestionJob` fetches data from Algolia (`search_by_date?query=java`).
    - Maps hits to `Article` entities.
    - Skips items marked as deleted (`DeletedItem`).
    - Inserts new ones or updates existing ones by `hnObjectId`.

2. **Manual Backfill**
    - Triggered via `POST /api/admin/ingest?pages=n` for demo or initial load.

3. **Filtering API**
    - `/api/articles` supports filters for `author`, `title`, `tags`, and `month`.
    - Month filter works by **date range** `[startOfMonth, nextMonth)` (UTC).

4. **Deletion (Tombstone)**
    - `DELETE /api/articles/{hnObjectId}` removes the record and stores a `DeletedItem`.
    - Ensures deleted items **never reappear** in future ingestions.

5. **Security (JWT)**
    - Tokens generated with HS256 (issuer: `hnjava`, audience: `api`).
    - Validate via `Authorization: Bearer <token>` header.


## Technical Decisions

- **Tags Bridge Table (`@ElementCollection`)**: portable JPA implementation, avoids Postgres-specific `text[]`.
- **DeletedItem Tombstone**: permanent record of deletions to guarantee idempotency across re-ingestions.
- **Month Filter by Range**: uses `BETWEEN start and end` instead of database-specific `EXTRACT()` functions.
- **WebClient with Timeouts**: robust Algolia API calls with configurable connection/read/write limits.
- **JWT HS256 Base64 Secret (≥32 bytes)**: security-compliant, easily configured via environment variable.

---

## License

MIT © 2025 Felipe Peña Fredes
