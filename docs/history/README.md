# Development history

These are development milestone reports and one internal task record. They preserve migration decisions, rejected approaches, historical test counts and the scope understood at the time. They are **not the recommended starting point or the current API/security/deployment contract**.

Start with the [project README](../../README.md), [demo guide](../DEMO_GUIDE.md), [architecture](../ARCHITECTURE.md) and [engineering decisions](../ENGINEERING_DECISIONS.md). Current security, data, test evidence and hosting are consolidated in [Security](../SECURITY.md), [Data model](../DATA_MODEL.md), [Testing](../TESTING.md) and [Deployment](../DEPLOYMENT.md).

An archive notice distinguishes each report from current documentation. Historical references to mixed Cat status, public write routes, absent authentication, four-job CI, pending deployment and subsequent phases describe earlier implementations. Their old counts are not the latest regression totals. Historical commands, file inventories and ignored local log paths are evidence references, not a current contributor runbook. Current commands belong in Testing.

The formerly Chinese task/review/care reports have been translated into English while retaining their scope, evidence and limitations. No milestone report was discarded. Moved-file Markdown links were adjusted; code paths in historical change inventories retain their original meaning, including paths later removed from the application.

## Original inventory and disposition

Classification key: **A** current product documentation; **B** historical development report; **C** superseded/redundant reference; **D** internal task/handoff. This inventory covers all 22 originally tracked Markdown files; no documentation-like `.txt` file was tracked. Counts: A = 5, B = 12, C = 4, D = 1.

### Current entry points and internal task record

- **A — `README.md`:** mixed landing page/runbook/evidence. Retained as the public product entry point; detailed content consolidated into the seven topic documents.
- **A — `backend/ARCHITECTURE.md`:** backend architecture with accumulated milestone notes. Current facts merged into Architecture, Data model and Security; original location retained as a short navigation pointer.
- **D — `backend/TASK.md`:** implementation checklist with an obsolete pending review. Moved to [BACKEND_TASK.md](BACKEND_TASK.md), translated and explicitly archived; no active roadmap remains at the old path.
- **A — `frontend/README.md`:** subproject commands/routes with obsolete open-staff wording. Retained and rewritten for current stack, sessions, ownership, same-origin builds and both browser suites.

### Care workflow records

- **B — `docs/P2_2_ALERT_RESOLUTION.md`:** care transaction, V6 and migration evidence. Moved to [P2_2_ALERT_RESOLUTION.md](P2_2_ALERT_RESOLUTION.md), translated; current facts merged into Architecture, Data model and Testing.
- **B — `docs/P2_3_STAFF_HEALTH_WORKSPACE.md`:** staff UI, query state and browser evidence. Moved to [P2_3_STAFF_HEALTH_WORKSPACE.md](P2_3_STAFF_HEALTH_WORKSPACE.md), translated; current behavior merged into Architecture, Demo guide and frontend reference.
- **B — `docs/P2_4A_CORRECTNESS_FIXES.md`:** ordering, precision and selection fixes. Moved to [P2_4A_CORRECTNESS_FIXES.md](P2_4A_CORRECTNESS_FIXES.md); final invariants merged into Data model/Architecture and regression evidence into Testing.
- **B — `docs/P2_4B_MILESTONE_FREEZE.md`:** freeze evidence, row locking and reproducible browser checks. Moved to [P2_4B_MILESTONE_FREEZE.md](P2_4B_MILESTONE_FREEZE.md); current testing strategy and tradeoffs consolidated.

### Typed-state records

- **C — `docs/P3_1_STATUS_INVENTORY.md`:** pre-migration mixed-status audit. Superseded as a system reference; retained as [P3_1_STATUS_INVENTORY.md](P3_1_STATUS_INVENTORY.md) for migration rationale. Current state belongs in Data model.
- **B — `docs/P3_1_TYPED_CAT_STATUS.md`:** typed-state backend migration and validation. Moved to [P3_1_TYPED_CAT_STATUS.md](P3_1_TYPED_CAT_STATUS.md); final design consolidated into Data model and Engineering decisions.
- **B — `docs/P3_2_COMPLETE_TYPED_STATUS.md`:** API/client migration completion and compatibility evidence. Moved to [P3_2_COMPLETE_TYPED_STATUS.md](P3_2_COMPLETE_TYPED_STATUS.md); current contracts consolidated into Architecture/Data model.
- **C — `docs/P3_2_STATUS_INVENTORY.md`:** transitional field-consumer inventory. Superseded by the completed model; retained as [P3_2_STATUS_INVENTORY.md](P3_2_STATUS_INVENTORY.md) for migration traceability.

### Identity and authorization records

- **B — `docs/P4_1_IDENTITY_SESSION.md`:** session/identity implementation and transitional permissions. Moved to [P4_1_IDENTITY_SESSION.md](P4_1_IDENTITY_SESSION.md); final authentication facts merged into Security and Data model.
- **C — `docs/P4_2_ROUTE_INVENTORY.md`:** transitional STAFF route classification. Superseded by the final inventory; retained as [P4_2_ROUTE_INVENTORY.md](P4_2_ROUTE_INVENTORY.md) for audit history.
- **B — `docs/P4_2_STAFF_AUTHORIZATION.md`:** STAFF enforcement, auth UI and tests. Moved to [P4_2_STAFF_AUTHORIZATION.md](P4_2_STAFF_AUTHORIZATION.md); current permissions/client behavior merged into Security and frontend reference.
- **B — `docs/P4_3_ADOPTER_OWNERSHIP.md`:** owner binding, V10, NULL-owner policy and privacy regression. Moved to [P4_3_ADOPTER_OWNERSHIP.md](P4_3_ADOPTER_OWNERSHIP.md); final rules consolidated into Security/Data model/Testing.
- **C — `docs/P4_3_ADOPTION_INVENTORY.md`:** pre-ownership entity/API/cache audit. Superseded as a current reference; retained as [P4_3_ADOPTION_INVENTORY.md](P4_3_ADOPTION_INVENTORY.md) for evidence.
- **B — `docs/P4_4_AUTHORIZATION_FREEZE.md`:** default denial, upload hardening, fixture isolation and targeted tests. Moved to [P4_4_AUTHORIZATION_FREEZE.md](P4_4_AUTHORIZATION_FREEZE.md); current guarantees and limits consolidated into Security/Testing.
- **A — `docs/P4_4_ROUTE_INVENTORY.md`:** final business-route inventory. Rechecked against current mappings and merged into Security; milestone copy retained as [P4_4_ROUTE_INVENTORY.md](P4_4_ROUTE_INVENTORY.md).

### CI, deployment and project review records

- **B — `docs/P5_1_CONTINUOUS_INTEGRATION.md`:** original CI implementation and local validation. Moved to [P5_1_CONTINUOUS_INTEGRATION.md](P5_1_CONTINUOUS_INTEGRATION.md); Testing documents the current five-job workflow, including later container/cloud checks.
- **A — `docs/P5_2_RENDER_DEMO.md`:** deployment configuration plus local/container/hosted evidence. Merged into current Deployment and Testing, preserving verification boundaries; original report retained as [P5_2_RENDER_DEMO.md](P5_2_RENDER_DEMO.md).
- **B — `docs/PROJECT_REVIEW.md`:** original scope, design rationale and early verification. Moved to [PROJECT_REVIEW.md](PROJECT_REVIEW.md), translated; durable reasoning consolidated into Architecture/Engineering decisions.

In total, 18 reports formerly directly under `docs/` and the backend checklist were moved here. None was removed as redundant: even superseded inventories retain useful migration/security evidence. The old backend architecture prose was consolidated rather than kept as a second competing system reference; its original text remains in Git history.
