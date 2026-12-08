# Admin analytics API

Both routes require a JWT with the `ADMIN` role.

- `GET /api/admin/analytics` returns platform totals, including event and registration counts and registration status totals.
- `GET /api/admin/events/{eventId}/analytics` returns totals scoped to one event.

Analytics are calculated from current database records. They are operational summaries, not an immutable financial or audit ledger.
