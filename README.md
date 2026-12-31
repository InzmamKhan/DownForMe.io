# DownForMe.io

**Find out in seconds if a site is dead for everyone or just your Wi-Fi—backed by server-side probes, SSRF guardrails, and 7-day outage history.**

**[Live Demo](https://downforme.vercel.app/)** · **[GitHub](https://github.com/InzmamKhan/DownForMe.io)**

![Java 21](https://img.shields.io/badge/Java-21-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.4.5-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![React 18](https://img.shields.io/badge/React-18-61DAFB?style=flat-square&logo=react&logoColor=000)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Neon-4169E1?style=flat-square&logo=postgresql&logoColor=white)

## The Problem & Solution

Browser-based "is it down" checks get blocked by CORS, poisoned by local DNS/ISP outages, and can't distinguish a bot-challenge `403` from a dead server. Basic server-side `fetch()` wrappers fare no better—they trigger SSRF vulnerabilities, hang on slow hosts, or OOM on multi-gigabyte responses.

**DownForMe.io** runs deterministic server-side HTTP probes from outside your network, validates and blocks internal IP ranges before connecting, caps response bodies at 64 KB, and tracks verified outages separately from manual user reports across a rolling 7-day window.

## Key Capabilities

- **Deterministic 4-step probe engine (`HEAD → HEAD → GET → GET`)** — Retries transient network/timeout failures every `3s` with a `3s` per-request timeout, short-circuiting immediately on any non-UP HTTP status.
- **Smart status classification** — Treats `200–299`, `301`, `302`, `401`, `403`, and `429` as **UP** so WAF/auth walls don't trigger false outage alerts.
- **Defense-in-depth SSRF & memory protection** — Normalizes URLs, rejects embedded credentials/control chars/SQLi patterns, blocks loopback, private, CGNAT (`100.64.0.0/10`), link-local/metadata (`169.254.0.0/16`), and IPv6 ULA (`fc00::/7`) addresses, disables redirects, and drains `GET` streams up to a strict `64 KB` cap.
- **Gap-free 7-day outage analytics** — Uses PostgreSQL `generate_series` with `LEFT JOIN` to aggregate daily `system_report` vs. `manual_report` counts (`Today - 6 days` → `Today`, oldest left) in a single UTC query.
- **Explicit dual-channel reporting** — Separates verified `DOWN` reports (`POST /api/reports/system`) from `UP` "Force Report Anyway" overrides (`POST /api/reports/manual`), upserting `url_dictionary` with server UTC timestamps.

## Architecture & Engineering Decisions

```mermaid
flowchart LR
    U[Browser] --> FE[React + Vite + Recharts\nVercel]
    FE -->|/api/*| BE[Spring Boot 3 API\nRender / Docker]
    BE -->|HEAD/HEAD/GET/GET\nSSRF guard + 64 KB cap| T[Target Site]
    BE -->|JPA + generate_series\nUTC| DB[(PostgreSQL\nNeon)]
```

- **Why `java.net.http.HttpClient` with `Redirect.NEVER`?** Avoids redirect-chain SSRF bypasses and gives explicit connect/request timeouts plus streaming `InputStream` control for the 64 KB drain limit.
- **Why PostgreSQL `generate_series`?** Guarantees zero-filled 7-day time series straight from the database using composite `(url_id, report_date)` indexes, keeping backend aggregation O(1) in Java memory.
- **Why separate `system_report` and `manual_report`?** Prevents crowd-noise overrides from polluting verified outage signals while still surfacing localized/ISP-specific failures on the graph.
- **Why `ddl-auto: validate` + `schema.sql`?** Explicit schema ownership with deterministic startup initialization and zero Hibernate surprise migrations.
- **Frontend UX:** Retro VHS RGB-split chromatic aberration UI (`frontend/src/styles/chromatic.css`), skeletal loaders, button click-locking, and structured error banners.

## Tech Stack

| Layer | Technologies |
| --- | --- |
| **Frontend** | React 18, Vite 6, React Router 6, Recharts 2 |
| **Backend** | Java 21, Spring Boot 3.4.5, Spring Data JPA, Bean Validation, `HttpClient` |
| **Database** | PostgreSQL (`url_dictionary`, `system_report`, `manual_report`) |
| **Infra & Deploy** | Docker (multi-stage Temurin 21), Neon, Render, Vercel |

## Quickstart

<details>
<summary><strong>Local Setup & Environment Variables</strong></summary>

### 1. Backend (PostgreSQL database: `downforme`)

```powershell
cd backend
$env:DATABASE_URL="jdbc:postgresql://localhost:5432/downforme"
$env:DATABASE_USERNAME="postgres"
$env:DATABASE_PASSWORD="your_password"
mvn spring-boot:run
```

### 2. Frontend (`http://localhost:5173`, proxies `/api` → `http://localhost:8080`)

```powershell
cd frontend
npm install
npm run dev
```

### Environment Variables

| Variable | Default | Purpose |
| --- | --- | --- |
| `DATABASE_URL` | `jdbc:postgresql://localhost:5432/downforme` | Postgres JDBC connection string (`?sslmode=require` on Neon) |
| `DATABASE_USERNAME` | `postgres` | Postgres username |
| `DATABASE_PASSWORD` | `postgres` | Postgres password |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:5173,http://127.0.0.1:5173` | Allowed frontend origins |
| `CHECKER_TIMEOUT_MS` | `3000` | Connect & request timeout (ms) |
| `CHECKER_RETRY_INTERVAL_MS` | `3000` | Delay between failed probe attempts (ms) |
| `CHECKER_MAX_RESPONSE_BYTES` | `65536` | Max `GET` response bytes drained (64 KB) |
| `CHECKER_ALLOW_PRIVATE_IPS` | `false` | SSRF toggle (keep `false` in prod) |
| `VITE_API_BASE_URL` | *(empty — uses Vite proxy)* | Backend base URL on Vercel |

</details>

<details>
<summary><strong>API Reference & Database Schema</strong></summary>

### Endpoints

| Method | Path | Purpose |
| --- | --- | --- |
| `GET` | `/api/health` | Service liveness check |
| `POST` | `/api/check` | Run 4-step probe (`HEAD`, `HEAD`, `GET`, `GET`) and return `UP`/`DOWN` |
| `POST` | `/api/graph` | Fetch 7-day `system_report` & `manual_report` counts (UTC) |
| `POST` | `/api/reports/system` | Save verified `DOWN` outage report & upsert `url_dictionary` |
| `POST` | `/api/reports/manual` | Save `UP` "Force Report Anyway" report & upsert `url_dictionary` |

### Tables (`backend/src/main/resources/schema.sql`, auto-initialized on startup)

- `url_dictionary` (`url_id`, `url`, `last_checked_timestamp`, `last_checked_day`)
- `system_report` (`id`, `url_id`, `url`, `report_time_stamp`, `report_date`)
- `manual_report` (`id`, `url_id`, `url`, `report_time_stamp`, `report_date`)

Indexed on `(url_id, report_date)` for both report tables.

</details>

<details>
<summary><strong>Deployment (Neon + Render + Vercel)</strong></summary>

1. **Neon** — Provision PostgreSQL and copy `jdbc:postgresql://<host>/<db>?sslmode=require`.
2. **Render** — Deploy Web Service from `backend/` using `backend/Dockerfile`. Set `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD`, and `CORS_ALLOWED_ORIGINS=https://downforme.vercel.app`.
3. **Vercel** — Import repo with **Root Directory** set to `frontend` (`frontend/vercel.json` handles `/result` SPA routing). Set `VITE_API_BASE_URL=https://your-backend.onrender.com`.

</details>
