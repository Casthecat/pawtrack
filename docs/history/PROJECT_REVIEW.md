# PawTrack P1/P2 milestone review

> Historical development record, translated into English. This review describes the P1/P2 implementation and its 2026-09-10 evidence, not the finished system. Start with the [current documentation](../../README.md#documentation) or [archive index](README.md).

The goal was an interview-ready portfolio that could demonstrate workflows and explain technical design. This review covered P1/P2 and P2.4a/b; it did not authorize automatic work beyond that scope.

## Background requirements

The original, external `prev docs/2.pdf` described shelter health monitoring and adoption: staff locate cats needing care, while adopters learn about cats and apply. `3.docx` supplied UML/entities; `4.docx` proposed module boundaries and microservices; `5.docx` expanded analysis, alerts, notifications and reporting. Class/activity diagrams reflected those relationships.

`1.docx` concerned TripsForHealth process/risk coursework, not PawTrack functionality. `log.txt` narrowed the coursework scope to cat profiles, care alerts, adoption review, workspace and camera display. These are historical source references, not tracked documentation dependencies.

The course documents supplied direction; code/tests determined implementation. AI, cameras, notifications, reports and activity management could not be presented as completed features.

## Starting point before P1

- Cat code had list/detail/status writes, image upload and dashboard DTO, but few profile fields, string status and incomplete management UI.
- Health had observation writes, latest temperature and fixed-threshold alerts, but duplicate alerts and possible overwriting of ADOPTED.
- Adoption had submission/approval/rejection endpoints, without list/receipt, validation, terminal-state or concurrency protection.
- Frontend had only a cat list; failures looked like empty results and detail/application/review pages were absent.
- Eleven original tests included development-PostgreSQL coupling; Maven/JDK selection differed and CORS lacked PATCH.

These were historical findings, not current gaps.

## P1 delivery

The local workflow became gallery/search → detail/health guidance → apply → receipt → staff review → consistent application/Cat state. UI text was English for portfolio presentation; original engineering notes were written in Chinese and this archival copy translates them into English.

Backend additions included list/detail reads, validation, updatedAt and V4. Submission/approval/rejection used transactions and Cat locking; duplicate review, duplicate pending application and ineligible state returned explicit errors. Approval rejected other pending applications for that Cat.

Health writes and status changes used the same Cat lock. Fever alerts were deduplicated; monitoring preserved ADOPTED and did not downgrade SICK. Generic status writes could not bypass review to set or undo adoption.

The isolated H2 demo seeded six cats, including Nori's sample high-temperature alert. Restart restored the demo. Schema changes appended migrations without rewriting V1–V3.

## P2.1 delivery

Care began with the domain/read foundation. CareRecord and four types (CHECKUP, MEDICATION, FEEDING, OTHER) used V5. The timeline service transaction merged observations, alerts and care notes into explicit DTOs.

Newest-first ties used ALERT, CARE_RECORD, HEALTH_OBSERVATION, then descending source ID. Nori's small seed included normal/high observations, fever alert and human checkup. P1 behavior, mixed Cat.status and temperature threshold were unchanged at this step.

## Architecture choices

A modular monolith retained controller/DTO, service, domain and repository boundaries. Shared-database transactions made approval and Cat changes atomic; microservices would add cross-service consistency/deployment costs without helping this demo.

The existing React/Vite frontend remained. Next.js was an early proposal, but current routes/query caching/API interactions did not require server rendering.

Java 21 was standardized after discovering Maven's JAVA_HOME selected JDK 17 while command-line Java selected 21. Environments remained distinct: PostgreSQL/Flyway by default, separate H2 databases for tests and demo.

## P2.2–P2.4b delivery

The care loop became observation → deduplicated OPEN alert → staff timeline/action → atomic closure → eligibility reconciliation. Resolution, health ingestion and adoption writes shared Cat locking; competing applications/resolutions had explicit terminal outcomes and 409.

P2.4a fixed tied observations, request/storage precision mismatch, automatic-selection draft loss and initial timeline loading races. P2.4b standardized two-decimal display, added targeted real PostgreSQL service-transaction verification and reproducible mocked/live browser commands.

## Scope and debt at that freeze

The monolith and mixed Cat.status bridge remained. Known limitations included mixed status meaning, a non-single-snapshot timeline, no pagination, direct SQL bypassing application invariants and lack of a freshness condition on human decisions. Targeted PostgreSQL cases were not exhaustive concurrency or performance testing.

Identity/authorization, status separation, AI/ML, actual IoT, device simulation, charts, notifications, microservices, Kafka, realtime streams and deployment were outside this historical freeze. It scheduled no automatic subsequent phase.

## Interview explanations

- Transactions avoid an approved application with an unchanged Cat or unrejected competitors.
- Cat locking coordinates two different application rows competing over one adoption slot.
- HTTP 409 means valid input conflicts with current business state; the UI should explain and refresh.
- Associated DTO assembly inside service transactions allows adoption, timeline and queue serialization without OSIV; some older controllers map only scalar fields.
- Isolated demo/test data makes repeated verification independent of development data.

The review supported claims about adoption transactions, race regression, consistency and complete frontend/backend interaction. It did not support production authentication, AI prediction, actual IoT, throughput or clinical claims.

## Recorded evidence

On 2026-09-10, P2.1's clean default backend suite passed 25 tests. Separate PostgreSQL V3→V4 and V4→V5 upgrades passed and cleaned their random schemas. P1 frontend production build/lint and browser submission, approval, receipt updates, mobile gallery/detail and care blocking had passed; P2.1 changed no frontend code.

Windows reserved a port range containing 8080, so local demo used 127.0.0.1:9090 with matching Vite proxy; default persistent development kept 8080.

The P2.4b freeze recorded 63 H2 tests, three PostgreSQL migration checks and three separate service-transaction cases. Runtime cases used Flyway UUID schemas, Hibernate validation and `pg_blocking_pids` to observe waiting before checking outcomes. Frontend build/lint and 12 desktop/narrow browser executions passed. The real demo scenario and detailed boundaries are in the [P2.4b report](P2_4B_MILESTONE_FREEZE.md); current reproducible commands are in [Testing](../TESTING.md).
