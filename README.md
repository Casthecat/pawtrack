# PawTrack

A shelter care and adoption portfolio application that connects cat health observations, staff care actions and account-owned adoption applications.

**[Open the live demo](https://pawtrack-demo.onrender.com/)**

[![CI](https://github.com/Casthecat/pawtrack/actions/workflows/ci.yml/badge.svg)](https://github.com/Casthecat/pawtrack/actions/workflows/ci.yml)

<!-- Hero screenshot placeholder: add a reviewed screenshot of the public gallery here. -->

## What PawTrack does

Visitors browse cats and their availability. Adopters sign in, apply for an eligible cat and follow their own applications. Staff review applications, inspect health timelines and resolve care alerts with a recorded action. Health and adoption state remain independent: an adopted cat can still need care.

The public demo uses fake accounts and shared, changeable data. Please enter only fictional information. Free hosting may cold-start; uploaded portraits are temporary.

## Core workflows

- **Adopter:** browse → sign in → apply → My applications → owned receipt. Identity comes from the signed-in account, not editable applicant fields.
- **Staff adoption review:** inspect pending applications → approve or reject. Approval marks the cat adopted and rejects competing pending applications in one transaction.
- **Care:** record a health observation through the staff API → threshold-based alert → inspect the timeline → record a care action and resolve the alert. Unresolved care state blocks adoption; resolution can restore eligibility when the remaining state permits it.

Try the [3–5 minute demo guide](docs/DEMO_GUIDE.md). Observation ingestion is an API capability; there is no device simulator or observation-entry page.

## Architecture

One Render Docker Web Service runs Spring Boot with the compiled React SPA inside its executable jar. The browser uses the same HTTPS origin for pages, `/api/**` and `/uploads/**`. PostgreSQL stores domain data; Flyway applies V1–V10 and Hibernate validates the result.

The backend is a modular monolith organized into Cat, Adoption, Health Data, Alert, Care and Identity modules. Services own transactions, controllers return DTOs, and Open Session in View is disabled. A pessimistically locked Cat row coordinates adoption decisions, health writes and alert resolution.

## Engineering decisions

- A modular monolith keeps cross-feature transactions explicit without distributed-system overhead.
- Cat row locking serializes operations competing over the same adoption or care state.
- Independent health and adoption statuses prevent a health update from undoing adoption.
- Server-side sessions and same-origin requests keep authentication and CSRF handling in one browser lifecycle.
- Account ownership controls application access; historical applications without an owner remain staff-only.

See [Engineering decisions](docs/ENGINEERING_DECISIONS.md) for context and tradeoffs.

## Security boundary

Public cat reads are explicitly allowed. ADOPTER accounts can submit and read their own applications; STAFF accounts can review applications and manage care. Receipt reads require an owner or STAFF check, with 404 for a different adopter. Unclassified API routes are denied even to STAFF.

The application uses encoded passwords, session fixation protection and CSRF-protected writes. Hosted session cookies are Secure, HttpOnly and SameSite=Lax. Staff image uploads accept bounded, decoded and re-encoded JPEG/PNG files with server-generated names. Known-password fixtures are guarded by disposable demo configuration. See [Security](docs/SECURITY.md) for exact routes and limitations.

## Verification

The [CI workflow](https://github.com/Casthecat/pawtrack/actions/workflows/ci.yml) has five jobs: backend, frontend-browser, postgres, live-demo and docker-image.

Latest recorded local verification (2026-09-10): **174 backend tests**, **12 PostgreSQL migration tests**, **4 PostgreSQL lock cases**, **1 cloud-profile PostgreSQL test**, **34 mocked browser executions** and **1 real local-stack browser scenario** passed. Frontend build/lint and Docker build/startup also passed.

The hosted smoke check verified HTTPS, SPA deep links, same-origin API calls, both role logins, role denial, CSRF enforcement, Secure cookies and logout. Hosted application submission, approval, care resolution, uploads and persistence across a hosted restart were not exercised in that check. Their local/CI evidence is described separately in [Testing & verification](docs/TESTING.md).

## Stack

- Backend: Java 21, Spring Boot 3.3.6, Spring Security, Spring Data JPA, Maven.
- Data: PostgreSQL 16, Flyway; isolated H2 for default regression and local demo.
- Frontend: React 19, TypeScript, Vite, React Router, TanStack Query, Axios, Tailwind CSS.
- Verification and hosting: JUnit, Playwright Chromium, GitHub Actions, Docker, Render.

## Run locally

Use Java 21, Node 22.12+ and npm. The disposable demo needs no PostgreSQL installation.

Start the backend in one terminal:

```sh
cd backend
bash ./mvnw spring-boot:run -Dspring-boot.run.profiles=demo
```

On Windows PowerShell, use `./mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=demo"` instead. Linux uses Bash because the wrapper is tracked without the executable bit.

Start the frontend in another terminal:

```sh
cd frontend
npm ci
npm run dev -- --host 127.0.0.1 --port 5173 --strictPort
```

Open [localhost:5173](http://127.0.0.1:5173). Vite proxies API and image requests to the demo backend on port 9090. Stopping the backend discards its H2 data; restart and reload the browser for fresh fixtures. PostgreSQL/container configuration is in [Deployment](docs/DEPLOYMENT.md); reproducible checks are in [Testing](docs/TESTING.md).

## Demo accounts

These credentials are public, shared **DEMO-ONLY** fixtures:

- **STAFF:** `staff@example.com` / `PawTrack-demo-staff!`
- **ADOPTER:** `adopter@example.com` / `PawTrack-demo-adopter!`
- **Other ADOPTER:** `other-adopter@example.com` / `PawTrack-demo-other!`

Anyone can use these accounts, including STAFF. Account ownership demonstrates authorization behavior; it does not provide personal privacy between people sharing a demo login.

## Documentation

- [Demo guide](docs/DEMO_GUIDE.md) — a short product walkthrough.
- [Architecture](docs/ARCHITECTURE.md) — modules, transactions and deployment topology.
- [Security](docs/SECURITY.md) — sessions, route authorization, ownership and upload safety.
- [Data model](docs/DATA_MODEL.md) — entities, relationships and invariants.
- [Testing & verification](docs/TESTING.md) — commands, evidence and limits.
- [Deployment](docs/DEPLOYMENT.md) — the live Render demo, configuration and reset behavior.
- [Engineering decisions](docs/ENGINEERING_DECISIONS.md) — interview-facing tradeoffs.

Development records are preserved separately in the [history archive](docs/history/README.md).

## Portfolio limitations

PawTrack is a public portfolio demo, not a production shelter system or a clinically validated monitoring tool. The inherited fever threshold is a demonstration rule. No AI/ML, deployed IoT devices, live camera integration, registration, email verification, password reset, OAuth/MFA or notifications are implemented.

The project does not claim a penetration test, production load capacity, high availability, durable uploaded media or production deployment security. Sessions live in one process; queues and timelines are not paginated. Dependency remediation and production operations require separate work. The current implementation and its evidence are the project boundary, not a promise of additional features.
