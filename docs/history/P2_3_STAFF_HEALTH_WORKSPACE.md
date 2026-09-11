# P2.3: Staff health workspace

> Historical development record, translated into English. Statements, counts and deferred work describe this milestone, not the finished system. Start with the [current documentation](../../README.md#documentation) or [archive index](README.md).

Completed on 2026-09-10. The UI demonstrated OPEN alert → inspect history → enter care action → resolve → see CLOSED/new care record → public eligibility restored. Scope ended at P2.3.

## Backend read contract

`GET /api/alerts?status=OPEN` defaulted to OPEN and also accepted CLOSED, without pagination, search or combined filters. The array contained `id`, `catId`, `catName`, `type`, `severity`, `status`, `message`, `createdAt` and `resolvedAt`. Message/resolution time could be null; an empty queue was `[]`; invalid status used the normal 400/message response.

Order was `createdAt DESC, id DESC`. The repository fetched Cat with a join and AlertService assembled DTOs in a read-only transaction, without OSIV. AlertResponse gained resolvedAt. Four new integration tests covered filtering, Cat metadata/OSIV, tied timestamps, empty results and invalid status.

## Routing and components

The existing app shell remained. StaffLayout provided navigation and Outlet: `/staff` kept ReviewPage; `/staff/care` rendered CarePage.

CarePage owned queue queries, selected-alert context, resolution mutation and invalidation. CareDetail reset its local form when alert ID changed and queried that Cat's timeline. HealthTimeline rendered server ordering without resorting or charting. Requests used `api/pawtrack.ts`; components did not call Axios directly.

The desktop layout placed queue and history/action side by side, stacking below 900px. It retained warm backgrounds, green buttons and cards. Type/severity/status had text labels; fields used associated labels, required/maxLength and keyboard-accessible controls. Feedback used status/alert roles.

## Query keys and refresh

Success and 409 invalidated `['alerts', 'OPEN']`, `['health-timeline', catId]`, `['cat', String(catId)]` and `['cats']`. The string Cat ID matched the existing detail query.

Active queries refetched; inactive queries became stale and refetched when visited. There was no full reload. Care queries used staleTime 0, remount/focus refresh and manual refresh of related Cat queries. No polling, push updates or simulator was added.

Only selected-alert identity/display context lived in local state; remote rows/events remained in React Query. Removing a resolved alert from the queue did not switch to another cat. Explicit selection changed the panel and reset the draft.

## Success and failure behavior

Success showed the resolved alert/care-note message, refreshed data and retained that Cat's CLOSED event and new CARE_RECORD. Other queue entries remained. Pending requests disabled inputs, repeat submission and queue switching.

A 409 displayed the backend refresh guidance and refreshed the same queries without a success message. If updated history showed CLOSED, the form disappeared while error/history stayed visible.

Network/server failures retained care type and note for retry. `apiError` rendered validation reasons. Blank notes could not submit; length was capped at 2,000. Queue and timeline had independent loading, error/retry and empty states.

## Recorded verification

With Java 21, `mvn clean test` passed **51 tests**, zero failures/errors/skips, including all prior default tests and four queue cases. No schema changed, so the separate PostgreSQL migration suite was not rerun for this milestone.

`npm.cmd run build` passed TypeScript/Vite production compilation. `npm.cmd run lint` passed with zero errors/warnings. An initial sandbox directory-access failure was resolved through execution permission; a Fast Refresh lint issue was fixed by extracting `careLabel`.

The backend used `mvn spring-boot:run '-Dspring-boot.run.profiles=demo'`; Vite served port 5173 and proxied 9090. Personal cache paths from the original local invocation were removed from these instructions.

The historical browser helper used available Playwright with headless local Edge at 1440×1100 and 390×844. Actual screenshots were inspected. Checks covered:

- Nori initially blocked from applying, then reachable through shared care navigation.
- Queue/timeline 503 and retry, without treating failures as empty data.
- Aborted resolution preserving notes, then successful retry.
- Nori resolution emptying the initial queue while retaining its CLOSED alert, new care record and link.
- Previously cached detail/gallery refetching and restoring the application form.
- P1 Mochi submission, receipt and staff approval.
- Narrow-screen multiple-alert selection, care type/note and resolution; Cleo remaining after Nori.
- Fresh selected-alert history after replacing the inherited five-second stale interval with care staleTime 0.
- Another request actually resolving Cleo, followed by UI 409 and refreshed history with exactly one linked care record.
- Initial empty queue, keyboard movement from Care type to Care note, no horizontal overflow or page errors at either width.

Extra observations were written only to temporary H2 demo data; seed and simulator behavior did not change. The backend was restarted afterward to restore Nori's initial OPEN alert.

Ignored helpers/artifacts were `.local/p2-3-browser.cjs`, `.local/p2-3-browser/` and `backend/p2-3-test.log`. This milestone introduced no frontend test framework/dependency. The historical helper cannot run from a clean clone; its reproducible successors are `npm run test:care` and `npm run test:live`, documented in [Testing](../TESTING.md).

## Preserved scope and debt

P1 pages, P2.1/P2.2 domain/resolution transactions, timeline DTO, demo seed and V1–V6 were unchanged. Dates/times used browser-local formatting; activity values had no medical interpretation. Drafts were local to selection and lost on navigation/selection changes, while network failures retained them.

At this point the mixed Cat.status, missing authentication, lack of pagination and primarily H2 transaction regression remained. The inherited 39.5 °C rule was not clinically validated. P2.4 hardening, stale-observation protection, status separation and deployment were outside this historical milestone.

## Original changed-file inventory

Paths below are relative to the repository root at that milestone. Removed files are historical identifiers, not broken navigation links.

- **Added:** `backend/src/main/java/com/pawtrack/backend/alert/api/AlertQueueController.java`.
- **Modified:** `backend/src/main/java/com/pawtrack/backend/alert/api/dto/AlertResponse.java`.
- **Modified:** `backend/src/main/java/com/pawtrack/backend/alert/api/mapper/AlertMapper.java`.
- **Modified:** `backend/src/main/java/com/pawtrack/backend/alert/repo/AlertRepository.java`.
- **Modified:** `backend/src/main/java/com/pawtrack/backend/alert/service/AlertService.java`.
- **Added:** `backend/src/test/java/com/pawtrack/backend/alert/api/AlertQueueIntegrationTest.java`.
- **Modified:** `frontend/src/App.tsx`.
- **Modified:** `frontend/src/api/types.ts`.
- **Modified:** `frontend/src/api/pawtrack.ts`.
- **Modified:** `frontend/src/api/axiosInstance.ts`.
- **Added:** `frontend/src/api/careQueryKeys.ts`.
- **Added:** `frontend/src/components/StaffLayout.tsx`.
- **Added:** `frontend/src/components/HealthTimeline.tsx`.
- **Added:** `frontend/src/pages/CarePage.tsx`.
- **Added:** `frontend/src/lib/careLabel.ts`.
- **Modified:** `frontend/src/styles/globals.css`.
- **Modified:** `README.md, backend/ARCHITECTURE.md, backend/TASK.md`.
- **Added:** `docs/P2_3_STAFF_HEALTH_WORKSPACE.md`.
