# Registration API

All routes in this guide require a signed-in attendee or admin.

## Register or join the waitlist

`POST /api/events/{eventId}/registrations` takes no body. It returns a registration with `CONFIRMED` and a ticket code when a seat is available, or `WAITLISTED` with a waitlist position when full. Repeated registration for the same event is not a second seat.

## List your registrations

`GET /api/me/registrations` returns the current user's registrations and event details.

## Cancel

`DELETE /api/registrations/{registrationId}` returns `204 No Content`. Only the registration owner or an admin can cancel. Cancelling a confirmed seat may promote the next waitlisted attendee in the same transaction.

Use the token belonging to the user whose registrations are being managed; never trust an owner ID supplied by a client.
