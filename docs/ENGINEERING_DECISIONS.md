# Engineering decisions

These decisions explain the finished portfolio system's main tradeoffs. They are not a roadmap or a claim that the same choices fit every shelter application.

## 1. Modular monolith instead of microservices

**Context:** adoption, observations and care share Cat state and require coordinated commits.

**Decision:** organize one Spring Boot application by feature with service-owned transactions.

**Reason:** this makes domain boundaries visible while retaining local calls and database atomicity.

**Tradeoff:** modules share deployment and persistence. Independent scaling or release cycles would require additional separation.

## 2. Pessimistic Cat row locking

**Context:** competing applications and care operations can refer to different rows while changing one cat's eligibility.

**Decision:** acquire a pessimistic write lock on Cat before loading and deciding on mutable application/alert state.

**Reason:** the shared parent row serializes decisions over the same cat, including duplicate submissions and health writes racing resolution.

**Tradeoff:** requests for one cat may wait. Direct SQL bypasses the protocol; four targeted PostgreSQL histories do not prove every interleaving or production throughput.

## 3. Server sessions instead of JWT

**Context:** one browser SPA talks to one same-origin backend.

**Decision:** use Spring Security's server-side sessions, standard login/logout and CSRF protection.

**Reason:** session invalidation and browser cookie handling meet current needs without token refresh/revocation infrastructure.

**Tradeoff:** session state resides in one process and disappears on restart. Multi-instance session management is not implemented.

## 4. Independent health and adoption state

**Context:** an adopted cat can become ill; resolving care should not undo an adoption.

**Decision:** model Cat health and adoption as separate enums, distinct from application decision status.

**Reason:** each state has one meaning, and eligibility combines both with unresolved alerts.

**Tradeoff:** six Cat combinations are possible and clients must display both. A convenient single status label is insufficient.

## 5. Explicit STAFF and ADOPTER permissions

**Context:** managing applications and submitting one are different responsibilities.

**Decision:** classify method/path permissions explicitly and deny unclassified APIs, including to STAFF.

**Reason:** neither role hierarchy nor a future forgotten matcher should silently grant a capability.

**Tradeoff:** new routes need deliberate classification and regression evidence. These two roles do not model granular teams or staff attribution.

## 6. Owner checks with non-owner 404

**Context:** application receipts contain applicant information; historical rows have only name/email text.

**Decision:** bind new ownership to the authenticated account, allow STAFF review, and return 404 to other adopters. Keep historical owners NULL without email backfill.

**Reason:** caller-supplied identity and matching email snapshots are not proof of ownership. A shared not-found response avoids confirming another applicant's record.

**Tradeoff:** historical records cannot be claimed by adopters. A 404 intentionally does not explain whether the record exists.

## 7. H2 regression plus explicit PostgreSQL evidence

**Context:** fast isolated tests and deployed-database behavior answer different questions.

**Decision:** run the default suite on isolated H2, and explicitly run every historical PostgreSQL migration test, four coordinated lock cases and a disposable cloud-profile startup/restart test.

**Reason:** H2 makes routine checks reproducible without touching development data; PostgreSQL verifies schema and real row-lock behavior where substitution is insufficient.

**Tradeoff:** PostgreSQL checks require a disposable server and additional permissions for the test-created database. Coverage remains targeted, not load certification.

## 8. One-origin packaged SPA

**Context:** a public portfolio needs reproducible hosting without separate frontend/API cookie and CORS configuration.

**Decision:** build React into Spring Boot's static resources and deploy one Docker Web Service on Render.

**Reason:** pages, APIs and portraits share the HTTPS origin and session/CSRF lifecycle. Vite's proxy provides the equivalent browser arrangement locally.

**Tradeoff:** frontend changes rebuild the service; there is no independent CDN deployment. SPA fallback must explicitly preserve API/media not-found behavior.

## 9. Ephemeral local portraits

**Context:** the demo includes uploads but does not need a durable media platform.

**Decision:** validate and re-encode bounded JPEG/PNG images, store them under generated names, and disclose their temporary lifetime.

**Reason:** this demonstrates the existing feature with a small, inspectable boundary and no object-storage credentials or services.

**Tradeoff:** database image paths can outlive files. Uploads can disappear on restart/redeploy; file and database updates are not atomic and cleanup is limited.

## 10. No Kafka, Redis or additional services

**Context:** current workflows are synchronous, use one database and have no proven throughput or asynchronous delivery requirement.

**Decision:** retain ordinary service calls, database transactions and process-local sessions without Kafka, Redis or microservices.

**Reason:** infrastructure should solve an observed requirement. Distributed delivery, invalidation and operational failure modes would obscure this project's transaction and authorization claims.

**Tradeoff:** no durable event distribution, distributed cache/session store or independent worker scaling is provided. Those would need new requirements and evidence.

See [Architecture](ARCHITECTURE.md), [Security](SECURITY.md) and [Testing](TESTING.md) for implementation details and verification boundaries.
