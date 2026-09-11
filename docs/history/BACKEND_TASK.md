# Historical backend task record

> Archived internal checklist, translated into English. It records the P1/P2 work tracked on 2026-09-10; it is not an active task list or roadmap. Start with the [current documentation](../../README.md#documentation) or [archive index](README.md).

The objective was an interview-ready portfolio demonstrating workflows and explaining implementation.

## First delivery: completed items

- Compared logs, historical requirements/UML and actual code.
- Added cat listing/filtering/detail and health guidance.
- Completed submission, receipts and staff review UI.
- Added application list/detail APIs and Bean Validation.
- Added terminal-state protection, duplicate checks, same-Cat transactions and row locking.
- Synchronized Cat state and rejected competing pending applications on approval.
- Fixed duplicate fever alerts and health monitoring overwriting ADOPTED.
- Added local demo fixtures, test isolation and Java 21 alignment.
- Documented architecture, startup and walkthrough.

## P2.1: completed items

- CareRecord, a four-value enum and Flyway V5.
- Read-only timeline combining observations, alerts and care records.
- Explicit newest-first ordering with deterministic ties.
- Nori seed with two observations, one fever alert and one human checkup.
- Three-event, ordering, 404, OSIV-disabled, bootstrap/P1 and PostgreSQL V4→V5 regression coverage.

## P2.2: completed items

- Atomic Cat-first resolution with resolvedAt and linked care action.
- V6 while retaining V1–V5 and OPEN/CLOSED.
- `/resolve` replacing `/close`; repeat resolution returning 409.
- UNDER_OBSERVATION → NORMAL only after the last OPEN alert.
- Nullable relatedAlertId without changing timeline ordering.
- Full backend 47 tests and three PostgreSQL V3→V4, V4→V5, V5→V6 migration tests passed.

## P2.3: completed items

- Global alert queue DTO API and four backend tests.
- Shared `/staff` and `/staff/care` navigation preserving adoption.
- Queue, three-kind timeline, care note and resolution form.
- Stable Cat context after success and queue/history/detail/gallery invalidation.
- Explicit 409, network-error draft retention, loading/error/empty states and refresh.
- Backend 51 tests, frontend build/lint and desktop/narrow browser verification passed.

## P2.4a/b: recorded hardening

- Latest observation `ts DESC, id DESC`; HTTP precision aligned with NUMERIC(5,2).
- Automatic selection and drafts preserved; resolution enabled only after history loads.
- Detail/timeline temperatures displayed to two decimals.
- PostgreSQL Spring/JPA approval, resolution and subsequent-health cases proved actual Cat-lock waiting.
- Reproducible mocked browser and real demo workflow commands.
- Stale comments, personal paths and completed-work future wording cleaned up.

Author review of the freeze report was still unchecked when this task record was written. That historical checklist state is preserved here as prose, not an instruction to reopen completed work.

Evidence is in the [P2.4b freeze report](P2_4B_MILESTONE_FREEZE.md); original design reasoning is in [PROJECT_REVIEW](PROJECT_REVIEW.md). Status separation, authorization, AI/IoT, pagination, notifications and deployment were explicitly outside this checklist's scope. Current capabilities are described only by the product documents.
