# Event Registration Platform

A Spring Boot REST API for creating events, registering attendees, managing capacity and waitlists, issuing QR tickets, and viewing admin analytics.

## Stack

- Java 21 and Spring Boot
- Spring Web, Validation, Data JPA, and Security
- H2 file database for local development
- JWT bearer tokens and BCrypt password hashes
- ZXing for QR ticket images
- SMTP email (optional; disabled by default)

## Run locally

Install a Java 21 JDK. In PowerShell, open this project folder and configure an admin account before the first startup:

```powershell
$env:ADMIN_EMAIL = "admin@example.com"
$env:ADMIN_PASSWORD = "replace-with-a-long-unique-password"
$env:ADMIN_NAME = "Event Admin"

# Optional: keep JWT tokens valid across app restarts.
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$secretBytes = New-Object byte[] 32
$rng.GetBytes($secretBytes)
$env:APP_JWT_SECRET = [Convert]::ToBase64String($secretBytes)

.\mvnw.cmd spring-boot:run
```

The first startup creates the local database in `data/`. Local database files are ignored by Git. If `APP_JWT_SECRET` is omitted, the app generates a temporary key at startup, and existing tokens stop working when it restarts. Admin variables can be left unset, but then no admin account is seeded and admin-only routes cannot be used.

In a second PowerShell window, check the app:

```powershell
Invoke-RestMethod http://localhost:8080/api/health
```

## API routes

| Method | Route | Access | Purpose |
|---|---|---|---|
| `POST` | `/api/auth/register` | Public | Create an attendee account |
| `POST` | `/api/auth/login` | Public | Get a JWT access token |
| `GET` | `/api/events` | Public | List events by start time |
| `GET` | `/api/events/{eventId}` | Public | Get event details |
| `POST` | `/api/events` | Admin | Create an event |
| `POST` | `/api/events/{eventId}/registrations` | Signed in | Register or join the waitlist |
| `GET` | `/api/me/registrations` | Signed in | List your registrations |
| `DELETE` | `/api/registrations/{id}` | Owner or admin | Cancel a registration |
| `GET` | `/api/tickets/{code}/qr` | Ticket owner or admin | Get the ticket QR image |
| `GET` | `/api/admin/tickets/{code}` | Admin | Validate a ticket code |
| `GET` | `/api/admin/analytics` | Admin | Get platform totals |
| `GET` | `/api/admin/events/{eventId}/analytics` | Admin | Get event totals |

Protected routes require `Authorization: Bearer <accessToken>`.

## Try it with PowerShell

Log in as the admin seeded above, then create an event:

```powershell
$adminLogin = @{ email = "admin@example.com"; password = "replace-with-a-long-unique-password" } | ConvertTo-Json
$adminToken = (Invoke-RestMethod -Method Post `
  -Uri http://localhost:8080/api/auth/login `
  -ContentType "application/json" -Body $adminLogin).accessToken

$event = @{
  title = "Spring Meetup"
  description = "An evening meetup for local developers."
  location = "Community Hall"
  startsAt = "2027-01-20T18:00:00+05:30"
  capacity = 100
} | ConvertTo-Json

$createdEvent = Invoke-RestMethod -Method Post `
  -Uri http://localhost:8080/api/events `
  -Headers @{ Authorization = "Bearer $adminToken" } `
  -ContentType "application/json" -Body $event
```

Register an attendee and log in with that account:

```powershell
$attendee = @{
  fullName = "Alex Example"
  email = "alex@example.com"
  password = "replace-with-a-long-unique-password"
} | ConvertTo-Json

Invoke-RestMethod -Method Post `
  -Uri http://localhost:8080/api/auth/register `
  -ContentType "application/json" -Body $attendee

$attendeeLogin = @{ email = "alex@example.com"; password = "replace-with-a-long-unique-password" } | ConvertTo-Json
$attendeeToken = (Invoke-RestMethod -Method Post `
  -Uri http://localhost:8080/api/auth/login `
  -ContentType "application/json" -Body $attendeeLogin).accessToken
```

Register for the event with the attendee token:

```powershell
Invoke-RestMethod -Method Post `
  -Uri "http://localhost:8080/api/events/$($createdEvent.id)/registrations" `
  -Headers @{ Authorization = "Bearer $attendeeToken" }
```

A confirmed response includes a ticket code and QR route; when the event is full, it includes the waitlist position. Cancelling a confirmed registration promotes the first person on the waitlist and issues their ticket.

## Email configuration

Ticket emails are sent after the database transaction commits. Sending is disabled by default. To enable SMTP, set `MAIL_ENABLED=true`, `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD`, and `MAIL_FROM` in the environment before starting the app. If email is disabled or delivery fails, the registration and ticket remain saved; the app logs the email status.

## Capacity and data

Registration and cancellation use a database transaction and a write lock on the event row, so simultaneous requests cannot reserve more seats than the event capacity. Events, users, registrations, and tickets are stored in the local H2 file database. To reset development data, stop the app and remove `data/`.

## Project milestones

- [x] Create and list events.
- [x] Persist events in the local database.
- [x] Persist registrations.
- [x] Enforce capacity and manage the waitlist.
- [x] Add attendee accounts, authentication, and admin roles.
- [x] Add QR tickets, email notifications, and admin analytics.
