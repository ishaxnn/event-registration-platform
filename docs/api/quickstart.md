# API quickstart

The API uses JSON and is served from the same origin as the web app. Local Docker defaults to `http://localhost:8080`; examples below use PowerShell.

## Public routes

- `GET /api/health` checks that the service responds.
- `GET /api/events` lists events.
- `GET /api/events/{eventId}` returns one event.
- `POST /api/auth/register` creates an attendee account.
- `POST /api/auth/login` returns an access token.

Sign in with `POST /api/auth/login`, then pass `Authorization: Bearer <accessToken>` to protected routes. An admin account is seeded from `ADMIN_EMAIL` and `ADMIN_PASSWORD` at startup. See the route-specific guides for request and response details.
