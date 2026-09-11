# Architecture

PawTrack is a modular monolith with a React browser client and PostgreSQL. It connects adoption decisions to unresolved care state within ordinary database transactions. The [live portfolio demo](https://pawtrack-demo.onrender.com/) runs one Spring Boot process on Render.

## Request and deployment topology

The browser reaches Render over HTTPS. Render forwards requests to the Docker Web Service, where Spring Boot serves the compiled React assets, JSON APIs and public portraits. PostgreSQL is a separate Render database reached through environment configuration. There is no deployed Vite server, second frontend origin or API gateway.

Existing static assets resolve directly. Extensionless client routes such as `/cats/1` and `/staff/care` fall back to the SPA shell, allowing React Router navigation and refresh. API, upload, actuator, developer-doc and error namespaces are excluded; missing assets do not become successful HTML responses. Security still runs before protected handlers.

Local development uses Vite's proxy to keep browser requests same-origin. The disposable `demo` profile uses H2; the hosted `demo-cloud` profile uses PostgreSQL. [Deployment](DEPLOYMENT.md) explains the container, environment and storage lifetimes.

## Feature modules

Code lives under `backend/src/main/java/com/pawtrack/backend/`, with API/DTO, service, domain and repository responsibilities grouped by feature:

- **Cat:** profiles, typed health/adoption state, public gallery/detail/dashboard, creation and portraits. Its repository provides the shared pessimistic row lock.
- **Adoption:** account-owned applications, receipts, owner lists, staff review and atomic decisions.
- **Health Data:** timestamped observations and latest-observation selection. Monitoring applies the existing fever rule during ingestion.
- **Alert:** persisted OPEN/CLOSED alerts and the staff queue, including existing per-cat read aliases.
- **Care:** chronological timeline assembly and the transaction recording a care action while resolving an alert.
- **Identity:** account lookup, encoded passwords, detached session principals, role authorization and guarded demo fixtures.

Controllers accept validated requests and return explicit DTOs, never JPA entities. Services own transactions; repositories encapsulate persistence queries. Timeline, queue, adoption and resolution DTOs are assembled within service transactions with associations fetched explicitly. Older scalar Cat/observation mappings do not require an open persistence session to render responses. Open Session in View is disabled.

This boundary keeps the project navigable without independent databases or remote calls between features that must commit together. Cross-module repository access is deliberate in coordinating services; the modules are not separately deployable services.

## Transactions and Cat locking

The Cat row is the serialization point for supported workflows competing over one cat. Submissions, approval/rejection, health writes, alert resolution and portrait updates acquire its pessimistic write lock. Requests concerning different applications or alerts for the same cat meet at the same lock.

Review and resolution first locate the Cat ID, acquire the Cat lock, then load the mutable application or alert. This avoids deciding from an entity loaded before waiting for another transaction.

- **Submit:** resolve the trusted account; lock Cat; check availability, health and open alerts; reject another PENDING application from that account for that Cat; save ownership and identity snapshots.
- **Approve:** lock Cat; require a PENDING application and current eligibility; approve it, set Cat adoption state to ADOPTED and reject competing pending applications atomically. Health is preserved.
- **Reject:** lock Cat and require PENDING before recording the terminal decision. Repeating a terminal decision returns 409.
- **Observe:** lock Cat; save the observation; evaluate the newest observation by timestamp and ID; create at most one supported OPEN fever alert. A normal observation does not silently resolve an alert.
- **Resolve:** lock Cat; require OPEN; close the alert and create a linked care record with the same server timestamp; flush and inspect remaining OPEN alerts. Only UNDER_OBSERVATION can return to NORMAL when none remain. SICK and adoption state are preserved.

Failures roll back the database transaction. Repeated resolution returns 409 without another care record. A subsequent high-temperature observation can create a new alert after resolution.

These invariants apply to writers following the service protocol, not arbitrary SQL. PostgreSQL tests do not cover every execution history. See [Testing](TESTING.md).

## Independent state and adoption eligibility

Cat `healthStatus` is NORMAL, UNDER_OBSERVATION or SICK. Cat `adoptionStatus` is AVAILABLE or ADOPTED. AdoptionApplication has its own PENDING/APPROVED/REJECTED lifecycle. This separation prevents care updates from reopening an adopted cat for adoption.

Submission and approval require AVAILABLE, NORMAL and no OPEN alert. The gallery's state-based filter is a browsing hint; detail/dashboard and ultimately the locked backend transaction determine eligibility. Closing an alert does not universally make a cat adoptable.

## Timeline and care boundary

`GET /api/cats/{catId}/health-timeline` is STAFF-only. A read-only service transaction combines observations, alerts and care records into a DTO. It orders newest first: occurrence time descending, then ALERT before CARE_RECORD before HEALTH_OBSERVATION, then source ID descending.

Observations use measurement time; alerts and care records use creation time. Each event identifies its kind and source ID; resolution-created care records also identify their related alert. Existing alert entries reflect current status. This is composed operational history, not an immutable event log.

The service merges three result sets in memory without pagination. At normal READ COMMITTED isolation these reads are not a guaranteed single-instant snapshot. The UI uses focus/manual refresh and query invalidation, not push updates or a freshness/version requirement on care decisions.

## Identity and ownership

One server-side session holds a detached account principal. STAFF and ADOPTER have explicit, separate permissions; STAFF is not implicitly an adopter. Ownership comes from authenticated account ID. Display name/email are submission-time snapshots, never ownership evidence.

Historical applications may have a NULL owner because old email text cannot safely establish account ownership. They remain accessible to STAFF and absent from adopter lists. A non-owner receipt request returns 404. The frontend removes private cached queries on authentication changes, clears mutations on logout and keys owner data by account, but the server remains the authority. See [Security](SECURITY.md).

## Persistence and media

Flyway V1–V10 define the PostgreSQL schema; Hibernate validates it at startup. [Data model](DATA_MODEL.md) covers the six main entities. H2 provides disposable regression/demo environments, with explicit PostgreSQL tests for migrations and locking.

Portrait uploads are STAFF/CSRF-protected, validated and re-encoded JPEG/PNG files stored under server-generated names. GET URLs are public on the application origin. Filesystem writes and database updates do not share an atomic transaction; old/orphaned files are not garbage-collected. Render storage is ephemeral: a database image path may outlive its file. This bounded demo feature avoids object storage and durability claims.

See [Engineering decisions](ENGINEERING_DECISIONS.md) for reasons and tradeoffs, and [Testing](TESTING.md) for distinct regression, PostgreSQL, browser, container and hosted evidence.
