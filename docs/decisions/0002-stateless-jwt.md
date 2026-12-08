# Decision 0002: use stateless bearer tokens

**Status:** Accepted

## Context

The API and static frontend run as one service today, and deployments may have more than one application instance. Server-side HTTP sessions would require shared session storage and additional lifecycle management.

## Decision

The backend authenticates signed JWT bearer tokens on each request and does not create HTTP sessions. Clients send the token in the `Authorization` header.

## Consequences

Instances can validate requests without session affinity. Tokens expire and cannot be individually revoked by the current implementation; clients should discard them on logout and deployments should rotate the signing secret only with a planned reauthentication impact.
