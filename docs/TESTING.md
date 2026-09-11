# Testing & verification

PawTrack separates isolated regression, PostgreSQL behavior, frontend state, real browser workflows, container startup and external hosted checks. Passing one category does not substitute for the others.

The latest recorded complete local run was **2026-09-10**, on Windows with Java 21, Maven 3.9.11 and Node 24.11.1. CI uses Java 21, the Maven 3.9.12 wrapper and Node 22 on Ubuntu 24.04. The counts below are recorded evidence, not a claim that tests were rerun during documentation consolidation. The [CI page](https://github.com/Casthecat/pawtrack/actions/workflows/ci.yml) is the source for current run/commit status.

## Default backend regression

From `backend`:

```sh
bash ./mvnw --batch-mode --no-transfer-progress clean test
```

Use `./mvnw.cmd` in PowerShell, or an installed Java-21-compatible `mvn`. The wrapper lacks its executable Git bit, so Linux commands invoke Bash explicitly.

**Recorded result: 174 passed, zero failures/errors/skips.** This is fast isolated regression, mostly H2. It covers business transactions, typed state, ownership, sessions/CSRF, role and unclassified-route denial, upload validation, demo isolation, static routing and bootstrap behavior with Open Session in View disabled. Opt-in PostgreSQL `*IT` classes run separately.

## PostgreSQL schema verification

Use an isolated disposable PostgreSQL server. Set these environment variables to that server; CI uses ephemeral database/user/password `pawtrack`:

```text
PAWTRACK_TEST_JDBC_URL=jdbc:postgresql://localhost:5432/pawtrack
PAWTRACK_TEST_DB_USER=pawtrack
PAWTRACK_TEST_DB_PASSWORD=pawtrack
```

Run all seven historical migration classes from `backend`:

```sh
bash ./mvnw --batch-mode --no-transfer-progress -Dtest=PostgresMigrationIT,CareRecordPostgresMigrationIT,AlertResolutionPostgresMigrationIT,CatStatusPostgresMigrationIT,RemoveLegacyCatStatusPostgresMigrationIT,UserAccountPostgresMigrationIT,AdoptionOwnershipPostgresMigrationIT test
```

**Recorded result: 12 passed, zero failures/errors/skips.** These verify real PostgreSQL schema upgrades and validation through V10, including older transition targets and existing-data preservation. Each test creates and cleans its own disposable schema. Historical migrations are retained unchanged; these checks do not merely test a fresh final schema.

## Targeted PostgreSQL runtime locking

Using the same disposable server:

```sh
bash ./mvnw --batch-mode --no-transfer-progress -Dtest=CatLockPostgresRuntimeIT test
```

**Recorded result: 4 passed.** The coordinated histories cover:

1. Competing approvals: one approval wins without two adopted applications.
2. Competing resolutions: one resolution succeeds, the other receives a conflict, and only one linked care action is created.
3. A health write waiting behind resolution: after the lock is released, a new fever observation can create a new OPEN alert.
4. Same-adopter submissions for the same Cat: one succeeds, one receives 409, and exactly one owned PENDING application remains.

The tests observe actual lock contention through `pg_blocking_pids` before releasing the coordinating lock. They are targeted Spring/JPA/PostgreSQL execution histories, not performance tests, all-interleavings proofs or production concurrency certification.

## Cloud-profile PostgreSQL startup and restart

```sh
bash ./mvnw --batch-mode --no-transfer-progress -Dtest=DemoCloudPostgresIT test
```

**Recorded result: 1 passed.** This test creates a uniquely named disposable database, starts the real `demo-cloud` profile, verifies V10 and encoded fixtures, exercises same-origin/forwarded-HTTPS session and CSRF behavior, then restarts to check database state and password hashes survive. It drops only its generated database.

Unlike schema-only tests, its isolated administrative connection needs CREATEDB. Use a disposable test server/user, not ordinary development data or a production account. CI's PostgreSQL service user already has the required capability.

## Mocked browser regression

From `frontend` with Node 22.12+:

```sh
npm ci
npm run build
npm run lint
npx playwright install --with-deps chromium
npm run test:care
```

For an existing local Windows browser installation, `npx playwright install chromium` suffices; the `--with-deps` command supplies Linux CI dependencies.

**Recorded result: build/lint passed; 34 browser executions passed.** Playwright runs Chromium desktop (1440×1100) and narrow (390×844) projects, two workers and zero retries. It starts Vite on port 5175 and mocks API responses to exercise deterministic loading, errors, empty states, care selection/drafts, conflicts, auth guards and ownership UX.

Account-switch regressions load owner A's receipt/list, log out and sign in as B, checking that A's private content is absent. These tests verify frontend cache behavior with controlled responses; separate backend tests enforce actual ownership.

## Real local-stack browser regression

With Java 21 and Maven on PATH, Chromium installed, and ports 19091/5173 free:

```sh
npm run test:live
```

**Recorded result: 1 passed.** One worker, no retries and no API interception. Playwright owns a fresh disposable H2 demo backend and Vite, refuses server reuse, and exercises public browsing, real login/session/CSRF, adopter submission/list/receipt, wrong-owner denial, STAFF review/approval, Nori care resolution, independent adopted/health state and logout.

Playwright tears down both server process trees on success and failure. CI checks that both ports can be rebound afterward. A separately recorded intentional timeout run also confirmed failure cleanup; that probe is not part of the regression count.

An additional local packaging check ran the unchanged live scenario directly against the jar containing real React build assets, without Vite or API interception: **1 passed**. This was local HTTP with disposable H2, separate from the cloud-profile PostgreSQL and hosted HTTPS evidence.

## Docker and current CI

The [workflow source](../.github/workflows/ci.yml) defines five independent Ubuntu jobs:

- **backend:** Java 21, Maven dependency cache and the complete default suite.
- **frontend-browser:** Node 22, npm download cache, `npm ci`, build, lint, Chromium/Linux dependencies and `test:care`.
- **postgres:** health-checked PostgreSQL 16 service on localhost:5432; separate steps for all seven migration classes, four lock cases and cloud-profile startup/restart.
- **live-demo:** Java/Maven, Node/npm and Chromium; the real local-stack scenario, followed by an always-run port cleanup check.
- **docker-image:** repository-root `docker build --file Dockerfile --tag pawtrack:ci .`; run that image using `demo-cloud` against a disposable PostgreSQL 16 service database named `pawtrack_portfolio_demo`; require `/actuator/health` to return `UP`.

CI runs on pull requests and pushes to `main`, cancelling superseded runs for the same workflow/ref. It has read-only repository contents permission and checkout does not persist credentials. There are no scheduled runs, registry pushes, release jobs or deployment secrets in this workflow.

The Docker job uses Linux host networking to reach the service's published port, logs the container on failure and removes it with `always()` cleanup. **Recorded local Docker result:** the unchanged multi-stage image built, ran as UID/GID 999, migrated a fresh PostgreSQL 16 database through V10 and returned health UP; packaged SPA routing and six seeded cats also worked. Local verification used a temporary bridge network rather than CI host networking.

Maven and npm downloads are cached. Build output, databases, test results and browser binaries are not cached; no cross-run Docker layer cache is configured. Browser failures upload available `frontend/test-results/` screenshots/traces for seven days under separate mocked/live artifact names. Successful runs do not upload them. Docker errors appear in job logs. Generated results stay out of Git.

## Hosted Render verification

The public [Render demo](https://pawtrack-demo.onrender.com/) was checked on **2026-09-11 at approximately 02:07 UTC** (2026-09-10 evening in America/New_York), using direct HTTPS requests and a fresh headless Chromium session, with TLS validation enabled and no local backend or interception.

Observed on the host:

- HTTPS root HTML rendered the gallery; the Cat API returned six cats at that time. Health returned 200/UP.
- `/cats/1`, `/login`, `/applications` and `/staff/care` served the SPA shell. Cat detail rendered after reload; anonymous staff navigation required login.
- Browser API traffic used the public origin without localhost dependencies or observed page errors.
- Both fake ADOPTER and STAFF logged in through the hosted UI, and `/api/auth/me` confirmed the roles. Session cookies were Secure, HttpOnly and SameSite=Lax; the CSRF cookie was Secure.
- ADOPTER read My applications (200) and was denied the staff queue (403). STAFF read review and OPEN-alert queues (200).
- Anonymous protected reads returned JSON 401. An unclassified API read returned 401 anonymously and 403 for either role.
- Login without CSRF returned 403. Normal UI login/logout worked; after logout, identity reads returned 401.
- A missing upload returned JSON 404 rather than SPA HTML.

**Scope:** only sessions changed. No hosted application submissions, receipt ownership transitions, approvals/rejections, alert resolutions or uploads were performed. Real adopter/staff business writes and owner isolation are covered by the local/CI suites above, not relabeled as hosted execution.

**PostgreSQL persistence:** the configured hosted topology uses PostgreSQL, and the disposable cloud-profile test proves restart behavior locally. No hosted database inspection or restart/persistence experiment was performed. The smoke check does not establish live Flyway history, exact deployed commit, current CI provenance, Render dashboard settings, cold-start behavior, database expiry, reset effects or upload loss across redeploy.

## Evidence limits

These results do not establish production load capacity, every concurrent history, full browser compatibility, clinical validity, durable media, high availability or a complete security audit. Latest counts are consolidated here; earlier counts and implementation-specific evidence remain in the clearly separated [history archive](history/README.md).
