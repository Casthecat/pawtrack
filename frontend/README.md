# PawTrack frontend

React 19 and TypeScript SPA using Vite, React Router, TanStack Query, Axios and Tailwind CSS. The deployed build is served by Spring Boot at the [public demo](https://pawtrack-demo.onrender.com/). See the [project README](../README.md) for product scope, backend startup and fake accounts.

## Local development

Use Node 22.12+ and start the disposable backend as described in the root README, then run from this directory:

```sh
npm ci
npm run dev -- --host 127.0.0.1 --port 5173 --strictPort
```

The browser calls relative `/api` and `/uploads` URLs. Vite proxies both to `http://127.0.0.1:9090` by default; `PAWTRACK_API_TARGET` can select another local backend, such as the default PostgreSQL profile on port 8080. The supported session arrangement is same-origin through that proxy.

Axios uses `VITE_API_BASE_URL` when explicitly supplied, otherwise the page origin. Keep it empty for the packaged deployment; an arbitrary credentialed cross-origin configuration is not the documented auth topology.

## Pages and private state

- `/`: public gallery.
- `/cats/:id`: public detail, eligibility and account-bound application form.
- `/login`: session sign-in.
- `/applications`: ADOPTER's My applications.
- `/applications/:id`: authenticated receipt, with server owner-or-STAFF checking.
- `/staff`: STAFF adoption review and Cat creation.
- `/staff/care`: STAFF alert queue, timeline and care resolution.

React route guards guide navigation; backend role and object authorization protect data. The shared HTTP client obtains CSRF tokens for writes and renews them after authentication changes. It does not store credentials in local/session storage or replay failed mutations automatically.

Receipt/list query keys include account ID. Login/logout remove cached queries other than current identity; logout also clears the mutation cache. API 401 removes private queries and clears identity/CSRF state. This prevents switching accounts from displaying the previous user's applications. Care invalidation refreshes the affected queue, timeline and public cat data. Care drafts survive network failure within the selected context; they are not persistent across navigation/session expiry.

## Build and checks

```sh
npm run build
npm run lint
npx playwright install chromium
npm run test:care
npm run test:live
```

The build type-checks and writes `dist/`. The root Dockerfile copies these assets into the Spring Boot jar; deployed runtime uses no Vite process. SPA fallback belongs to the backend and excludes API/media namespaces.

`test:care` starts Vite on 5175 and uses mocked APIs for Chromium desktop/narrow regressions, two workers and no retries. Linux CI installs Chromium with `npx playwright install --with-deps chromium`.

`test:live` requires Java 21, Maven on PATH, Chromium and free ports 19091/5173. It starts a fresh real H2 demo backend and Vite, runs session/CSRF/ownership/adoption/care flows without interception, then tears down both process trees. Results and failure artifacts are generated under ignored `test-results/`.

See [Testing & verification](../docs/TESTING.md) for commands, counts and evidence boundaries, [Security](../docs/SECURITY.md) for authorization and [Deployment](../docs/DEPLOYMENT.md) for the same-origin hosted build and ephemeral uploads.
