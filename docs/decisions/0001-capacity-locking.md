# Decision 0001: lock the event row for seat changes

**Status:** Accepted

## Context

Two attendees can attempt to reserve the final seat at nearly the same time. A read-then-write check without serialization could let both requests observe the same availability and oversell.

## Decision

Registration and cancellation run in a database transaction and obtain a pessimistic write lock on the event row before changing the confirmed registration count or promoting a waitlisted attendee.

## Consequences

Requests for one event are serialized during seat changes. This keeps capacity and registrations consistent across app instances using the same database. Lock contention may increase for very popular events, so keep the transaction focused and do not call external services while holding the lock.
