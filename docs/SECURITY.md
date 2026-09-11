# Security

PawTrack demonstrates session authentication, explicit role authorization and application ownership in a single-origin portfolio application. The public demo contains shared known-password fixtures, including STAFF. **Use fictional data only.** These controls do not make a shared demo account private to an individual visitor.

## Authentication and sessions

Spring Security authenticates normalized email/password through the account repository. Passwords are stored using the standard delegating encoder with BCrypt. API identity responses contain only ID, email, display name and role. The session principal is a detached identity snapshot; credentials are erased after authentication.

Successful login uses `changeSessionId` fixation protection. The server owns session state; there are no JWTs, refresh tokens or credentials in browser local/session storage. Logout invalidates the session and clears authentication. Sessions expire after 30 minutes of inactivity and are lost when the single application process restarts.

Hosted `JSESSIONID` cookies are Secure, HttpOnly and SameSite=Lax, with cookie-only session tracking. The cloud profile processes forwarded HTTPS headers from Render. Local HTTP development retains usable non-Secure session behavior. Proxy/TLS configuration for an arbitrary production deployment is not certified by this setup.

## Current route inventory

The following classifications reflect current controller mappings and the security chain. `{id}`/`{catId}` denote numeric IDs. Listed GET reads also allow HEAD. Unsupported methods and unclassified API paths fall through to denial; a role does not create a handler.

### PUBLIC

- GET `/api/cats`, `/api/cats/{id}`, `/api/cats/{id}/dashboard`: gallery, detail and public summary. Human care notes and full history are excluded.
- GET `/uploads/**`: public portraits.
- GET `/actuator/health`: health status without sensitive details.
- GET `/api/auth/csrf`: initializes the submission token.
- POST `/api/auth/login` and `/api/auth/logout`: lifecycle operations requiring CSRF, including anonymous calls.
- Non-API SPA/static routes remain publicly servable. Allowed CORS preflights follow the configured origin policy; this does not authorize a business operation.

### AUTHENTICATED

- GET `/api/auth/me`: current identity.
- GET `/api/adoptions/{id}`: receipt, followed by service-level owner-or-STAFF authorization.

### ADOPTER

- POST `/api/adoptions`: submit using the authenticated account and valid CSRF.
- GET `/api/me/adoptions`: only that account's applications; no caller-supplied owner selector.

### STAFF

- GET `/api/adoptions`: review queue.
- PATCH `/api/adoptions/{id}/approve` and `/api/adoptions/{id}/reject`.
- GET `/api/alerts`: OPEN or CLOSED queue.
- GET `/api/cats/{catId}/health-timeline` and `/api/cats/{catId}/health`.
- GET `/api/cats/{catId}/alerts` and `/api/cats/{catId}/health/alerts`: both existing alert aliases.
- PATCH `/api/alerts/{id}/resolve`.
- POST `/api/cats`, `/api/cats/{catId}/health` and `/api/cats/{catId}/upload-image`.
- Developer docs at `/v3/api-docs`, `/v3/api-docs/**`, `/swagger-ui/**` and `/swagger-ui.html`. Other actuator paths require STAFF if exposed; only health is currently exposed.

The final `/api` and `/api/**` rules are `denyAll`, before the public non-API fallback. This includes STAFF: new API routes require an explicit classification. Numeric public matchers prevent a new literal route from inheriting detail-read access accidentally. A test-only controller proves denial for anonymous, ADOPTER and STAFF callers without adding a production probe.

## Ownership and error behavior

New application ownership comes from the authenticated principal's account ID and the stored account. Names/emails are display snapshots, not permission evidence. STAFF may read any receipt. ADOPTER may read only a matching owner; a different owner, historical NULL owner or missing row returns the normal JSON 404 without an applicant DTO. Legacy email equality never grants access.

Anonymous protected requests return JSON 401. Authenticated callers lacking authority return JSON 403. STAFF cannot submit as an adopter; ADOPTER cannot use staff APIs. CSRF failures return JSON 403 before an authenticated write is processed. These are backend rules; hidden buttons and React route guards provide UX only.

The frontend includes account IDs in receipt/list query keys. Login/logout remove cached queries other than current identity; logout also clears the mutation cache. API 401 removes private queries and clears current identity/CSRF state. Focused browser regressions cover owner A loading private data, logout, and owner B signing in without seeing A's cached receipt/list.

## CSRF flow

`GET /api/auth/csrf` returns `headerName` and the XOR-encoded submission `token`, backed by an HttpOnly `XSRF-TOKEN` cookie. The cookie uses SameSite=Lax and is Secure on the hosted HTTPS request. JavaScript uses the response token; it does not read either HttpOnly cookie.

The shared client initializes CSRF before unsafe requests, posts form-encoded login with the token, and reacquires it after login. Logout also requires the token. A 403 clears cached token state for an explicit retry; failed mutations are never automatically replayed.

All unsafe auth requests and all authenticated unsafe requests require CSRF. Anonymous business writes are rejected by authorization with 401. The application does not disable CSRF for demo or CI. The supported browser arrangement is same-origin, including the local Vite proxy.

## Image-upload boundary

STAFF upload requires a session and valid CSRF. The existing implementation:

- Accepts actual JPEG/PNG content with matching declared media type; SVG, HTML, disguised non-images and unsupported formats are rejected.
- Uses Java ImageIO to decode and re-encode images, removing appended payload bytes and original metadata.
- Limits files to 5 MiB, multipart requests to 6 MiB, each dimension to 4,096 pixels and total pixels to 16 million.
- Ignores original filenames for storage. UUID-based names use the verified format extension and create-new semantics.
- Resolves the upload root and destination so stored files remain direct children of the configured root, preventing filename path traversal.
- Returns understandable 400 validation errors or 413 size errors. Valid portraits remain public under `/uploads/**`, with the security filter's `nosniff` response header.

Tests cover valid formats, authorization/CSRF, disguised content, SVG, size limits, malicious names and public retrieval. This is a bounded local upload feature, not antivirus scanning or a media service. Files manually placed outside the validated upload path are not sanitized by this mechanism. File/database writes are not atomic; orphan cleanup is absent. Hosted files are ephemeral.

## Known-password fixture isolation

There are two explicitly disposable contexts. Default, normal development, test and ordinary PostgreSQL configurations do not provision these accounts.

- **Local `demo`:** a pre-datasource guard requires the expected named in-memory H2 URL/driver and `create-drop`. Actual JDBC product and URL are checked again before fixtures are written. A demo profile pointed at persistent storage fails closed.
- **Hosted `demo-cloud`:** it must be the sole active profile, use PostgreSQL and the reserved `pawtrack_portfolio_demo` database name, and include `PAWTRACK_DEMO_DATABASE_ACK=I_ACKNOWLEDGE_THIS_DATABASE_IS_DISPOSABLE`. The guard requires the expected JDBC URL shape, schema validation, enabled Flyway and disabled Flyway clean. Actual JDBC product/URL/catalog must match before seeding. Isolated tests can use the reserved name plus a generated 32-hex suffix.

The cloud guard rejects ordinary database names, profile mixtures, missing acknowledgement and unsafe/mismatched configuration. Accepted URLs do not embed credentials or query overrides. Existing fixture hashes are not overwritten on restart.

These checks reduce accidental provisioning; a name and acknowledgement cannot prove that an operator has truthfully dedicated the database to disposable data. Anyone using the public STAFF credentials can act on the shared demo. See [Deployment](DEPLOYMENT.md) for reset and storage behavior.

## Explicit limits

No registration, email verification, password reset, OAuth/MFA, brute-force/rate-limit protection, distributed sessions, account management or staff-action attribution is implemented. This project has not undergone a full security audit or penetration test and does not establish production TLS/proxy configuration or production deployment security.

The last recorded dependency install (2026-09-10) reported 20 existing vulnerabilities: 2 low, 4 moderate and 14 high. This is an installation-time finding, not a fresh security assessment or proof of exploitability. No dependency remediation is claimed here. [Testing](TESTING.md) describes the positive evidence and its boundaries.
