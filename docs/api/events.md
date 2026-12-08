# Events API

## List events

`GET /api/events` is public and returns an array ordered by start time. Each event includes its id, title, description, location, `startsAt`, capacity, registered count, and available seats.

## Get an event

`GET /api/events/{eventId}` is public. Unknown IDs return `404`.

## Create an event

`POST /api/events` requires an admin JWT. Example:

```json
{"title":"Spring Meetup","description":"An evening for local developers.","location":"Community Hall","startsAt":"2027-01-20T18:00:00+05:30","capacity":100}
```

The title is limited to 120 characters, location to 200, description to 1000. Start time must be in the future; capacity must be at least one. Success returns `201 Created` and a `Location` header for the new event.
