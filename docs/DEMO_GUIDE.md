# Demo guide

Allow **3–5 minutes** at [pawtrack-demo.onrender.com](https://pawtrack-demo.onrender.com/). The public service may cold-start and its data is shared. Use fictional notes only. For a predictable fresh Nori/Mochi walkthrough, use the [local disposable demo](../README.md#run-locally); restarting that backend restores the fixtures.

## Accounts

- **ADOPTER:** `adopter@example.com` / `PawTrack-demo-adopter!`
- **STAFF:** `staff@example.com` / `PawTrack-demo-staff!`
- **Other ADOPTER:** `other-adopter@example.com` / `PawTrack-demo-other!`

These are public fake identities, not personal accounts. Sign out before switching roles.

## 1. Browse as a visitor

Open the gallery and a cat profile. Notice separate health and adoption labels. On fresh data, Mochi is available for applications and Nori has an unresolved care alert. Opening or refreshing a detail URL works without login; private staff data still requires authentication.

If another visitor has already adopted Mochi or resolved Nori's alert, choose another eligible cat for adoption or use a fresh local demo for the complete sequence. A changed public seed state is expected.

## 2. Apply as ADOPTER

Choose **Sign in to apply**, use the ADOPTER account and return to the eligible cat. The application shows the signed-in identity; add a fictional note such as “Demo application: a quiet home with space to play.” Submit once.

The receipt shows PENDING. Open **My applications** to find it again and keep its receipt URL. Duplicate pending submissions for this account/cat are rejected. The backend also rechecks eligibility at submission time.

## 3. Review as STAFF

Sign out, sign in as STAFF and open the staff review workspace at `/staff`. Find the application, inspect its note/receipt and choose **Approve**, then **Confirm decision**.

The application becomes APPROVED, the cat becomes ADOPTED and any competing pending applications are declined atomically. Health state is preserved. **Decline** is the alternative rejection action: it ends that application while leaving cat availability unchanged. Decisions are terminal; this demo treats approval as completed adoption rather than modeling a later handover process.

## 4. Resolve care for Nori

Open **Care alerts** at `/staff/care`, select Nori's open alert and inspect the newest-first timeline. It combines observations, alerts and human care records. Wait for the history to load, choose CHECKUP and enter a fictional care note, then choose **Resolve care alert**.

The alert leaves the open queue, its timeline entry becomes CLOSED, and a linked care record appears while the same cat remains selected. On fresh Nori data, resolving the last open alert changes UNDER_OBSERVATION to NORMAL and restores eligibility because Nori is still AVAILABLE. An adopted or SICK cat would not automatically become eligible.

## 5. Check identity boundaries

Sign out and sign in as the original ADOPTER to revisit the decided receipt. Optionally switch to the Other ADOPTER and open that saved URL: it shows **Application unavailable**, with no applicant content. This account's My applications list contains only its own records. ADOPTER cannot enter the staff workspace; logout removes private access.

The hosted smoke-check record covers read/authentication behavior, not an execution of every mutation above. These steps are a hands-on demonstration; the automated real-stack workflow and its limits are documented in [Testing](TESTING.md). For an interview, continue with [Engineering decisions](ENGINEERING_DECISIONS.md) and [Architecture](ARCHITECTURE.md).
