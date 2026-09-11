# Data model

PostgreSQL is the deployed database. Flyway V1–V10 own the schema, and Hibernate validates it. Entities use generated IDs and explicit DTOs at the API boundary; lazy JPA associations are not serialized.

## Cat

A Cat has a name, independent `healthStatus` and `adoptionStatus`, portrait/stream URL fields and creation/update timestamps. The stream URL is a retained data field, not deployed camera integration.

- `healthStatus`: NORMAL, UNDER_OBSERVATION, SICK.
- `adoptionStatus`: AVAILABLE, ADOPTED.
- New cats default to NORMAL and AVAILABLE. All six combinations are allowed, including an adopted cat needing care.

There is no legacy `status` API field or unrestricted status setter. Submission and approval require AVAILABLE, NORMAL and zero OPEN alerts. Health updates and care resolution preserve adoption state. The Cat row also supplies the shared service lock.

## UserAccount

An account stores normalized email, display name, encoded password, explicit STAFF/ADOPTER role and creation/update timestamps. Email uses trimming and locale-independent lowercasing. The database enforces unique normalized email and valid role values.

Passwords use Spring Security's delegating encoder with BCrypt; hashes never appear in API responses. Sessions store a detached principal, not a managed UserAccount. No public account creation, editing or deletion API exists.

## AdoptionApplication

Each application belongs to one Cat and has PENDING, APPROVED or REJECTED status, optional notes, adopter name/email snapshots and creation/update timestamps. Its optional `adopterAccount` relation points to UserAccount.

**Cat adoptionStatus describes availability; application status describes one applicant's decision.** Approval sets the application to APPROVED and Cat to ADOPTED, while competing PENDING applications become REJECTED. These changes commit together. Rejection changes only the selected pending application.

New submissions accept `catId` and optional notes (up to 2,000 characters). The service obtains owner, display name and email from the authenticated ADOPTER account. Supplied identity text cannot select ownership. Snapshots retain what the account displayed at submission time even if account data later changes internally.

The ownership column remains nullable for historical records. There is no email-based backfill or claiming mechanism. NULL-owner applications are staff-only, even if a snapshot email matches an account. The foreign key uses `ON DELETE RESTRICT`; an owner/date/ID index supports newest-first owner lists. No account deletion feature exists.

Under the Cat lock, an account cannot create a second PENDING application for the same Cat. A different account may apply; a terminal application does not by itself prevent a later eligible submission. This duplicate invariant belongs to the service protocol; the schema does not impose uniqueness across all application history.

## HealthData

Each observation belongs to one Cat and records measurement time `ts`, optional `temperatureC`, optional integer `activityLevel` and storage creation time. Latest selection is `ts DESC, id DESC`; a backdated insertion does not become current merely because it arrived last.

Temperature is `NUMERIC(5,2)`. Requests reject excess fractional precision instead of rounding; null is supported. This is a storage/validation boundary, not a clinically justified range. Activity is stored/displayed without an AI interpretation.

The synchronous monitor evaluates the newest observation against the inherited demonstration threshold of greater than 39.5 °C. It avoids another OPEN fever alert through the Cat lock. Fever moves non-SICK health state to UNDER_OBSERVATION; SICK and adoption state remain intact. A normal observation does not close an alert.

## Alert

An Alert belongs to one Cat and stores type, severity, OPEN/CLOSED status, message, creation time and optional `resolvedAt`. Monitoring currently creates FEVER alerts. There is no direct HealthData foreign key; the timeline associates records through Cat.

Resolution requires OPEN. The service stores CLOSED and server resolution time with a linked care record. Historical CLOSED alerts may have null resolution time; past timestamps are not invented. The legacy schema's acknowledgement field is not the resolution timestamp or an implemented acknowledgement workflow.

## CareRecord

A CareRecord belongs to one Cat and stores type, human note and creation time. Types are CHECKUP, MEDICATION, FEEDING and OTHER. Resolution notes are trimmed, nonblank and limited to 2,000 characters.

The optional alert relation links a resolution action to its alert. Its foreign key uses `ON DELETE SET NULL`; a note is not deleted merely because its link is removed. The service enforces that both records belong to the same Cat; a cross-table same-Cat constraint is not claimed. Domain/bootstrap records can be unlinked, but there is no general care-record CRUD API.

`PATCH /api/alerts/{alertId}/resolve` closes the alert and creates the linked record atomically with identical `resolvedAt`/`createdAt`. After flushing, zero remaining OPEN alerts permits UNDER_OBSERVATION → NORMAL. It does not reset SICK or alter adoption state. There is no staff-attribution field or backdated action-time input.

## Relationships and read models

- One Cat has many observations, alerts, care records and adoption applications.
- One UserAccount can own many applications; historical applications can have no owner.
- A care record can link to one alert; repeated resolution is rejected rather than adding another resolution record.

The STAFF timeline returns `catId`, `catName`, `order: NEWEST_FIRST` and events with explicit kind, source ID, occurrence time and kind-specific fields. It uses observation measurement time and alert/care creation time. Ties sort ALERT, CARE_RECORD, HEALTH_OBSERVATION, then descending source ID. A care event can expose `relatedAlertId`.

Queue and owner-list order is creation time descending, then ID descending. Deterministic read models stabilize UI behavior; they do not turn mutable rows into an audit ledger. See [Architecture](ARCHITECTURE.md) for transactions and [Security](SECURITY.md) for read permissions.
