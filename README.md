# MediCore — Smart Hospital Management System

Role-based web app with Patient, Doctor and Super Admin portals.
React (Vite) frontend, Spring Boot 3.5 (Java 21) REST API, Docker.

## Run with Docker

```bash
docker compose up --build

```

Open http://localhost:3000.
Open http://localhost:3000.

## Run for development

Needs Java 21, Maven 3.9+ and Node 22+.

```bash
cd backend && mvn spring-boot:run      # http://localhost:8080, file-based H2
cd frontend && npm install && npm run dev   # http://localhost:5173
```

## Demo accounts

Password for all: `Demo@1234`

| Role | Email |
|---|---|
| Super admin | admin@medicore.demo |
| Doctor | doctor@medicore.demo (also vikram@, meera@, arjun@, sara@) |
| Patient | patient@medicore.demo (also sneha@, imran@) |

## Project layout

```
backend/src/main/java/com/medicore/hms/
  config/ controller/ dto/ entity/ exception/
  repository/ security/ seed/ service/ util/
frontend/src/
  admin/ doctor/ patient/     one portal per role
  assets/ components/ context/ pages/ services/ utils/
```

## Business rules

- Slots are 30 minutes, inside working hours, up to 90 days ahead.
- A doctor or patient cannot be double booked (also enforced by unique database keys).
- Leave: 20 days a year, 10 days per request, one doctor per department away at a time.
  Limits are set in `application.yml` under `app.leave`.
- Approved leave does not cancel bookings. They appear under **Admin → Appointments → Needs rescheduling**.
- A "visit" on the dashboard is a completed appointment.
- A doctor sees a patient's history only if they share an appointment.

## Configuration

| Variable | Default | Purpose |
|---|---|---|
| `JWT_SECRET` | random per start | 32+ characters. Set it so logins survive restarts |
| `APP_SEED_DEMO` | `true` | Set `false` outside demos |
| `APP_TIMEZONE` | `Asia/Kolkata` | Hospital time zone (the UI also assumes this) |
| `DB_PASSWORD` | `hms_local_dev` | PostgreSQL password in compose |

## Main API routes

| Route | Who |
|---|---|
| `POST /api/auth/register`, `/login` | public |
| `GET /api/doctors`, `/treatments`, `/departments`, `/doctors/{id}/slots` | signed in |
| `/api/patient/**` | patient |
| `/api/doctor/**` | doctor |
| `/api/admin/**` | super admin |

## Before real patient data

This is a prototype. At minimum add: HTTPS, login rate limiting, audit logging of record access,
database migrations (Flyway) instead of `ddl-auto`, pagination, a real payment provider,
and a review against the health data laws that apply to you. Also remove the demo buttons
from `LoginPage.jsx` and set `APP_SEED_DEMO=false`.

## Cookies, notifications and API docs

The JWT is stored in an HttpOnly, SameSite=Strict cookie (set `app.cookie-secure=true` behind HTTPS).
Swagger UI: `/swagger-ui.html` on port 3000 (Docker) or 8080 (local). Sign in to the app first to try protected calls.
