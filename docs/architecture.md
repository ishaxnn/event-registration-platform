# Architecture

The application is a single Spring Boot service. Spring MVC controllers define the HTTP boundary; services own business rules; Spring Data JPA repositories persist users, events, registrations, and tickets. The same service serves the static Gather frontend from `src/main/resources/static`.

Spring Security validates JWTs on each request and maps the authenticated principal to an attendee or admin role. Registration and cancellation use database transactions. A pessimistic write lock on the event row serializes seat changes so concurrent requests cannot exceed capacity. When a confirmed seat is released, the next eligible waitlisted registration is promoted within that transaction.

MySQL is the intended deployment database. Redis stores temporary failed-login counters. Ticket email notification runs after the registration transaction commits, so mail failure does not roll back a saved registration. H2 is used by tests.
