# Deployment

**Live demo: [https://pawtrack-demo.onrender.com/](https://pawtrack-demo.onrender.com/)**

PawTrack is publicly deployed on Render as a portfolio demo. Accounts and data are fake/shared: do not enter real applicant, contact or medical information. Free hosting may cold-start, database availability depends on the demo tier, and uploaded images are temporary. This is not a production hosting or security guarantee.

## Deployed topology and build

The repository's [Render Blueprint](../render.yaml) defines one Docker Web Service and one PostgreSQL 16 database in Oregon. The service follows `main` with `autoDeployTrigger: checksPass`, builds from the repository root and checks `/actuator/health`. The database's empty external IP allow list keeps the intended connection on Render's private network. The Blueprint requests free plans; dashboard/account availability is separate from the code configuration.

The [Dockerfile](../Dockerfile) uses three stages:

1. Node 22 installs locked frontend dependencies and builds React with an empty `VITE_API_BASE_URL`.
2. Maven 3.9.12 and Java 21 copy the frontend build into Spring Boot static resources and package the executable jar. Tests run separately in CI rather than during this packaging step.
3. A Java 21 JRE image runs the jar as the unprivileged `pawtrack` user (UID/GID 999), with `/app/uploads` writable. The runtime contains no Node, Vite or Maven server.

`.dockerignore` excludes local environment files, dependencies, logs, test artifacts, builds, uploads and local tools. One Java process serves the SPA, `/api/**` and `/uploads/**`; no separate frontend service or object store is required.

## Environment contract

The Blueprint supplies:

- `SPRING_PROFILES_ACTIVE=demo-cloud`, with no additional active profile.
- `PAWTRACK_DEMO_DATABASE_ACK=I_ACKNOWLEDGE_THIS_DATABASE_IS_DISPOSABLE`, an explicit safety acknowledgement rather than a secret.
- `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD` from the dedicated Render database. Its reserved database name is `pawtrack_portfolio_demo`; credentials are generated/referenced by Render, not committed.
- Render's `PORT`; Spring binds to `0.0.0.0`, using port 10000 if absent. The database port defaults to 5432 outside Blueprint configuration.

The cloud profile constructs a JDBC PostgreSQL URL from these fields. A raw `postgresql://...` URL is not the Spring JDBC configuration contract. The pool is bounded to five connections. No real PawTrack secret or deployment token is required by CI.

## Database startup and fixture safety

Startup applies Flyway V1–V10, with Flyway clean disabled, then validates the schema with Hibernate. There is no cloud `create-drop`, automatic data deletion or alternate schema. Open Session in View stays disabled.

Known-password accounts are provisioned only after the disposable configuration and actual JDBC connection pass the guard. `demo-cloud` requires the reserved name, explicit acknowledgement, PostgreSQL driver/URL, correct schema settings and sole-profile activation. Default and ordinary development configurations do not seed these credentials. Existing fixture accounts are not overwritten on restart. [Security](SECURITY.md) explains local H2 isolation and the guard's limits.

This guard reduces accidental seeding; it cannot prove that an operator has kept real data out of a deliberately acknowledged demo database. Every public account, including STAFF, is shared.

## SPA, sessions and HTTPS

Spring resolves real assets first, then falls back to `index.html` for extensionless client routes. API, upload, actuator, developer-doc and error namespaces are excluded, as are missing asset paths with extensions. Deep-link shell access does not bypass API authorization.

The production frontend uses relative API/media URLs. Vite retains its local proxy for development; the deployed application has no localhost API dependency. Render terminates HTTPS, forwarded headers preserve the external scheme, and the cloud profile requires Secure session cookies. Session cookies are also HttpOnly and SameSite=Lax. CSRF, role checks, object ownership and API default denial remain enabled.

`/actuator/health` is public and exposes health status without sensitive details. The recorded external check returned UP. The [hosted verification record](TESTING.md#hosted-render-verification) describes exactly what was observed; it is not a dashboard or database audit.

## Storage lifetime and reset

PostgreSQL retains adoption/care state across ordinary application restarts while that database remains available. In-memory sessions are lost. Portrait files live on Render's ephemeral `/app/uploads` filesystem and can disappear on replacement, restart or redeploy. A saved database image URL may outlive its file; the UI's existing image fallback handles missing portraits. Upload validation and public retrieval remain enabled.

A service restart is **not a database reset**. The smallest full hosted reset is manual recreation of the dedicated disposable database, followed by service restart/redeploy so migrations and fixtures initialize it again. There is no reset endpoint, scheduler, persistent disk or object storage.

For an intentional reset, suspend the demo service, verify that only `pawtrack-demo-db` is being replaced and contains no real/development data, recreate it through the Blueprint with the reserved database name, refresh the service's database references and resume/redeploy. Check the six seeded cats, three fake accounts and Nori's initial alert. These are reset instructions, not a claim that a hosted reset was performed during verification.

For a repeatable interview walkthrough, the local H2 demo is simpler: stop/restart its backend and reload the browser. That resets fixtures without changing the shared public database.

## Reproducing the hosting configuration

The public service already exists. To recreate the demo in an authorized Render account, connect `Casthecat/pawtrack` as a Blueprint from `main`, select the root `render.yaml` and keep the Docker context at the repository root. Review resource/plan availability, the dedicated database and environment references before creation. Use `/actuator/health`, then inspect startup logs for migration/validation and check the HTTPS pages and session flow.

Do not reuse an unrelated database or silently select paid resources if free-tier creation is unavailable. Current provider terms are maintained in [Render's hosting documentation](https://render.com/docs/free); the repository does not promise uptime or database longevity.

For local PostgreSQL development, the existing [Compose file](../infra/docker-compose.yml) starts the development database. The default backend accepts `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` and `SPRING_DATASOURCE_PASSWORD`, uses port 8080, and does not seed known demo accounts. Set the Vite `PAWTRACK_API_TARGET` to that backend when using this mode. Prefer the root README's isolated H2 instructions for the full seeded walkthrough.

## Verification boundary

Current CI builds the image and starts it against disposable PostgreSQL, requiring health UP. Separate tests verify static/API routing, cloud fixture refusal, schema migration, encoded accounts, forwarded HTTPS/CSRF and persistence over a test restart. The real browser scenario also passed locally against packaged React assets in the jar.

External hosted verification confirmed HTTPS, gallery/deep links, same-origin API traffic, login/logout, role denial and Secure cookies. It did not mutate hosted business data, upload files, inspect live Flyway metadata or restart Render to test persistence. [Testing](TESTING.md) keeps these evidence categories separate.

No object storage, distributed sessions, production monitoring, real-user onboarding, high availability or production operations are included in this deployment.
