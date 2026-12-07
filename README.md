# Event Registration Platform

A beginner-friendly Spring Boot REST API that will grow into an event registration and ticketing platform.

## Current starter

- Java 21 and Spring Boot
- Spring Web, Validation, and Data JPA
- H2 in-memory database for local development
- `GET /api/health` health check
- `POST /api/events` create an event
- `GET /api/events` list events by start time

Events are currently stored in memory, so they reset when the application restarts. Database persistence is the next milestone.

## Run locally

Install a Java 21 JDK, open this folder in IntelliJ IDEA, then run:

```powershell
.\mvnw.cmd spring-boot:run
```

In a second PowerShell window, call the health endpoint:

```powershell
Invoke-RestMethod http://localhost:8080/api/health
```

It should return:

```json
{"status":"ok"}
```

## Create an event

With the application running, use PowerShell:

```powershell
$event = @{
  title = "Spring Meetup"
  description = "An evening meetup for local developers."
  location = "Community Hall"
  startsAt = "2027-01-20T18:00:00+05:30"
  capacity = 100
} | ConvertTo-Json

Invoke-RestMethod -Method Post `
  -Uri http://localhost:8080/api/events `
  -ContentType "application/json" `
  -Body $event
```

The API returns the created event with `registeredCount` set to `0` and `availableSeats` equal to its capacity. Call `GET http://localhost:8080/api/events` to list all events.

## Project milestones

- [x] Create and list events.
- [ ] Persist events and registrations.
- [ ] Enforce capacity and manage the waitlist.
- [ ] Add attendee accounts, authentication, and admin roles.
- [ ] Add QR tickets, email notifications, and admin analytics.
