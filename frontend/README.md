# Service Tool — Frontend

React single-page application of the Service Tool system (see the [root README](../README.md)).

## Tech Stack

- React 19, TypeScript, Vite
- Ant Design 6 (UI), SCSS
- TanStack React Query (server state), axios
- React Router 7
- i18next (English, Czech, Ukrainian)
- STOMP + SockJS (real-time chat)
- ESLint (airbnb + TypeScript) and Prettier

## Scripts

| Command             | Description                                     |
|---------------------|-------------------------------------------------|
| `npm run dev`       | Start the dev server on `http://localhost:3000` |
| `npm run build`     | Production build into `dist/`                   |
| `npm run preview`   | Preview the production build                    |
| `npm run typecheck` | TypeScript type check                           |
| `npm run lint`      | ESLint                                          |

## Configuration

Backend URLs are read from Vite environment variables (`src/features/api/config.ts`):

| Variable                   | Default in `.env`  | Description                      |
|----------------------------|--------------------|----------------------------------|
| `VITE_API_ROOT`            | `/root`            | root-service base URL            |
| `VITE_API_SECURITY`        | `/security`        | security-service base URL        |
| `VITE_API_CHATS`           | `/chats`           | chats-service base URL           |
| `VITE_API_CHATS_WEBSOCKET` | `/chats/websocket` | chats-service WebSocket endpoint |

The defaults are relative paths for the production setup, where Nginx serves the app and proxies the API.
For local development override them in `.env.local` (not committed) with the URLs of the locally running
services, e.g. `http://localhost:8080/root`.

## Project Structure

```
src/
├── app/              # ServiceToolApp, routing (Routing.tsx, paths.ts, ProtectedRoute)
├── pages/            # route pages composed from feature components
├── components/       # shared UI components on top of Ant Design
└── features/
    ├── api/          # axios clients (rootClient, securityClient, chatsClient), interceptors, React Query client
    ├── auth/         # authentication session, token refresh, CSRF
    ├── lang/         # i18next configuration and locales (en, cs, ua)
    ├── websocket/    # STOMP client
    ├── errors/, common/, search/, ...
    └── domain/<entity>/
        ├── api/        # <entity>.api.ts, .keys.ts, .queries.ts, .mutations.ts
        ├── dto/
        ├── components/ # buttons, forms, modals, tables, ...
        └── hooks/
```

## Conventions

- Absolute imports from `src` (`features/...`, `components/...`); `../` imports are forbidden by ESLint.
- Every folder exposes its public API through `index.ts`; named exports only.
- Server data only through React Query hooks and the shared axios clients.
- All user-visible text through i18next, with keys in every locale.

## Docker

`Dockerfile` builds the app with Node.js and serves `dist/` with Nginx (`nginx.conf`, SPA fallback to `index.html`).
