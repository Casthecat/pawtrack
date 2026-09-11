# P2.2: Alert resolution and care-state reconciliation

> Historical development record, translated into English. Statements, counts and deferred work describe this milestone, not the finished system. Start with the [current documentation](../../README.md#documentation) or [archive index](README.md).

Scope: the atomic backend resolution workflow. P1 adoption behavior and P2.1 timeline ordering were preserved; this milestone added no staff page.

## Transaction and lock order

1. `AlertRepository.findCatIdByAlertId` reads only the Cat ID, without loading Alert.
2. `CatRepository.findByIdForUpdate` obtains that Cat's pessimistic write lock.
3. Reload Alert and require OPEN; CLOSED returns 409.
4. Set CLOSED and server-generated `resolvedAt`; create a CareRecord for the same Cat/Alert with the same timestamp as `createdAt`.
5. Flush writes and query the Cat's remaining OPEN alerts.
6. Only zero OPEN alerts and legacy `Cat.status` exactly UNDER_OBSERVATION allow NORMAL.
7. Commit all changes; failure rolls back the alert, care record and Cat state together.

`care.service.AlertResolutionService` orchestrated the operation. Care could use Alert/Cat repositories without a reverse Alert-to-Care dependency. Persistence and DTO assembly remained inside the service transaction with Open Session in View disabled.

Resolution followed by a high-temperature observation could create a new OPEN FEVER alert and block adoption again. When observation committed first, existing OPEN FEVER deduplication remained and resolution saw the current state. No extra lock type, asynchronous job or retry was introduced.

## Schema

Only `V6__alert_resolution.sql` was added; V1–V5 stayed byte-identical.

- `alerts.resolved_at`: nullable timestamptz; new resolution writes server time, while historical CLOSED alerts retain NULL.
- `care_records.alert_id`: nullable bigint foreign key to alerts, `ON DELETE SET NULL`.
- `idx_care_records_alert`: index on alert_id.

OPEN/CLOSED and the four CareRecordType values were preserved. Ordinary care records could remain unlinked. No actor identity or guessed historical resolution time was added. V1's unused `acknowledged_at` was not reused: acknowledgement and resolution have different meanings.

## HTTP contract at this milestone

`PATCH /api/alerts/{alertId}/resolve`:

```json
{
  "careType": "CHECKUP",
  "note": "Temperature rechecked; resting comfortably."
}
```

`careType` was required: CHECKUP, MEDICATION, FEEDING or OTHER. The note was required, nonblank, at most 2,000 characters and trimmed before storage.

Example 200 response, with generated IDs/time:

```json
{
  "alertId": 12,
  "catId": 4,
  "status": "CLOSED",
  "resolvedAt": "2026-09-10T12:00:00Z",
  "careRecordId": 8
}
```

- Invalid type, missing fields or blank/long notes: normal validation 400, without writes.
- Missing alert: 404, `Alert not found: <id>`.
- Already CLOSED: 409, `This alert is already closed. Please refresh the cat's health timeline.`, without another record.
- Former bodyless `/close`: removed, returning 404 under the routing/security rules then in effect. It could not bypass the care transaction.

There were no production clients requiring a bodyless compatibility adapter. The one adoption regression using the old endpoint was updated to `/resolve`.

The timeline retained its shape, three event kinds and ordering, adding nullable `relatedAlertId` for linked CARE_RECORD events. Ordinary records and other events left it null. Alert occurrence time remained original creation time, while care used resolution time. Alert entries showed current state rather than an immutable state-change audit log.

## Temporary state bridge and limits

At this historical stage, zero OPEN plus exactly UNDER_OBSERVATION became NORMAL; ADOPTED, SICK, ADOPTABLE and other manual states were unchanged. Adoption retained its existing status/OPEN checks.

The mixed status could not distinguish manual UNDER_OBSERVATION from fever-induced state. The bridge did not restore earlier ADOPTABLE or reevaluate temperature. A staff decision could resolve an alert, while a later high observation could block adoption again.

Authentication, actor attribution, general care-write APIs, pagination, full audit and status separation were outside this milestone. The foreign key checked alert existence; same-Cat linkage came from the service and could be bypassed by direct SQL. H2 concurrency regression was not PostgreSQL production/load evidence.

## Compatibility and verification

The older V4→V5 migration test explicitly retained target 5. Demo/bootstrap, adoption business code, the 39.5 °C threshold, timeline service and frontend were unchanged.

New integration coverage included successful closure/timestamps, one linked record, timeline/OSIV, repeated and historical closure, one/multiple alerts, protected legacy states, later fever, restored/blocked adoption, invalid input, 404, retired entrypoint, rollback, concurrent resolution and current-state reads after Cat-lock waiting.

The PostgreSQL test covered V5→V6, unknown historical resolution time, unlinked care preservation, linked timestamps, invalid FK rejection, SET NULL without losing notes, index presence and repeat migration. It created/cleaned only its random schema.

An isolated H2 database named `alert-resolution` prevented one cached test context's create-drop shutdown from deleting data used by another context sharing the same database name.

Recorded on 2026-09-10:

- Java 21, full Maven `clean test`: **47 tests**, zero failures/errors/skips, BUILD SUCCESS.
- PostgreSQL 16.11, three explicit MigrationIT classes: **3 tests**, zero failures/errors/skips.
- V1–V5 SHA-256 comparison: all unchanged.

AlertResolutionIntegrationTest added 22 executions including parameterized cases. P1's repeated-close regression became repeated-resolution 409. Migration tests were separate from the default 47; random schemas were cleaned and development public schema was untouched. Local logs were `backend/p2-2-test.log` and `backend/p2-2-migration-test.log`. The milestone ended here; subsequent work required its own review.

## Original changed-file inventory

Paths below are relative to the repository root at that milestone. Removed files are historical identifiers, not broken navigation links.

- **Added:** `backend/src/main/java/com/pawtrack/backend/care/api/AlertResolutionController.java`.
- **Added:** `backend/src/main/java/com/pawtrack/backend/care/api/dto/AlertResolutionRequest.java`.
- **Added:** `backend/src/main/java/com/pawtrack/backend/care/api/dto/AlertResolutionResponse.java`.
- **Added:** `backend/src/main/java/com/pawtrack/backend/care/service/AlertResolutionService.java`.
- **Added:** `backend/src/main/resources/db/migration/V6__alert_resolution.sql`.
- **Modified:** `backend/src/main/java/com/pawtrack/backend/alert/domain/Alert.java`.
- **Modified:** `backend/src/main/java/com/pawtrack/backend/alert/repo/AlertRepository.java`.
- **Modified:** `backend/src/main/java/com/pawtrack/backend/alert/service/AlertService.java`.
- **Removed:** `backend/src/main/java/com/pawtrack/backend/alert/api/AlertController.java`.
- **Modified:** `backend/src/main/java/com/pawtrack/backend/care/domain/CareRecord.java`.
- **Modified:** `backend/src/main/java/com/pawtrack/backend/care/api/dto/HealthTimelineEventResponse.java`.
- **Modified:** `backend/src/main/java/com/pawtrack/backend/care/api/mapper/HealthTimelineMapper.java`.
- **Added:** `backend/src/test/java/com/pawtrack/backend/care/api/AlertResolutionIntegrationTest.java`.
- **Added:** `backend/src/test/java/com/pawtrack/backend/care/api/AlertResolutionPostgresMigrationIT.java`.
- **Modified:** `backend/src/test/java/com/pawtrack/backend/adoption/api/AdoptionReviewIntegrationTest.java`.
- **Modified:** `backend/src/test/java/com/pawtrack/backend/care/api/CareRecordPostgresMigrationIT.java`.
- **Modified:** `README.md, backend/ARCHITECTURE.md, backend/TASK.md`.
- **Added:** `docs/P2_2_ALERT_RESOLUTION.md`.
