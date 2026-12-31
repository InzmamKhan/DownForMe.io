# DownForMe.io

A website availability ("down detector") web application built with **React (Vite + Recharts)**, **Spring Boot (Java 21 + Maven)**, and **PostgreSQL**.

## Features

- **Server-side availability checks (`POST /api/check`)**: Executes `HEAD`, `HEAD`, `GET`, `GET` with a `3s` timeout and `3s` retry interval on network/timeout errors.
  - Status codes considered **UP**: `200–299`, `301`, `302`, `401`, `403`, `429`.
  - Strictly stops on any HTTP response outside the UP list and marks it **DOWN**.
  - Enforces a `64 KB` response body cap and blocks private/loopback/metadata IP addresses (SSRF protection).
- **7-day report history graph (`POST /api/graph`)**: Uses PostgreSQL `generate_series` to aggregate `ManualReport` and `SystemReport` counts from `Today - 6 days` to `Today` (oldest on left, today on right).
- **Explicit reporting**:
  - **DOWN** result → `"Report"` button saves to `system_report` (`POST /api/reports/system`).
  - **UP** result → `"Force Report Anyway"` button saves to `manual_report` (`POST /api/reports/manual`).
  - Both upsert `url_dictionary` with server UTC timestamps.
- **Chromatic Aberration / RGB Split UI**: Retro VHS RGB-split styling, skeletal loaders, button click-locking, and error banners.

## Project Structure

```
DownForMe.io/
├── backend/   # Spring Boot 3 (Java 21, Maven, JPA, PostgreSQL)
└── frontend/  # React 18 (Vite, React Router, Recharts)
```

## Database Tables

Defined in `backend/src/main/resources/schema.sql` (auto-initialized on startup):
- `url_dictionary` (`url_id`, `url`, `last_checked_timestamp`, `last_checked_day`)
- `system_report` (`id`, `url_id`, `url`, `report_time_stamp`, `report_date`)
- `manual_report` (`id`, `url_id`, `url`, `report_time_stamp`, `report_date`)

## Local Development

### 1. Backend
Set PostgreSQL credentials (or run a local PostgreSQL instance with database `downforme`):
```powershell
cd backend
$env:DATABASE_URL="jdbc:postgresql://localhost:5432/downforme"
$env:DATABASE_USERNAME="postgres"
$env:DATABASE_PASSWORD="your_password"
mvn spring-boot:run
```

### 2. Frontend
```powershell
cd frontend
npm install
npm run dev
```
Open `http://localhost:5173`. Vite proxies `/api` requests to `http://localhost:8080`.

## Deployment (Neon + Render + Vercel)

1. **Neon (PostgreSQL)**:
   - Create a database and note your JDBC connection string:
     `jdbc:postgresql://<host>/<db>?sslmode=require`
2. **Render (Spring Boot Backend)**:
   - Create a Web Service pointing to `backend/` (uses `backend/Dockerfile`).
   - Set environment variables:
     - `DATABASE_URL` = your Neon JDBC URL
     - `DATABASE_USERNAME` = your Neon username
     - `DATABASE_PASSWORD` = your Neon password
     - `CORS_ALLOWED_ORIGINS` = `https://your-app.vercel.app`
3. **Vercel (React Frontend)**:
   - Import the repo with **Root Directory** set to `frontend`.
   - Set environment variable:
     - `VITE_API_BASE_URL` = `https://your-backend.onrender.com`
   - `frontend/vercel.json` handles SPA routing for `/result`.
