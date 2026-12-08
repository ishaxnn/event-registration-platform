# Event Registration Platform

A Spring Boot REST API for creating events, registering attendees, managing capacity and waitlists, issuing QR tickets, and viewing admin analytics.

The app also serves a responsive event-discovery frontend at `/` from the same Spring Boot service.

## Stack

- Java 21 and Spring Boot
- Spring Web, Validation, Data JPA, Security, and Redis
- MySQL for application data; Redis for temporary login-failure limits
- JWT bearer tokens and BCrypt password hashes
- ZXing QR ticket images
- Optional SMTP email (disabled by default)
- Docker Compose for local app, MySQL, and Redis

## Run locally with Docker

Install Docker Desktop and start it. In PowerShell, from this project folder:

```powershell
Copy-Item .env.example .env
notepad .env
```

Replace all placeholder passwords in `.env` with unique passwords, and set a strong admin password. The admin password must be 12–72 UTF-8 bytes. You can generate a JWT key with:

```powershell
$bytes = New-Object byte[] 32
[System.Security.Cryptography.RandomNumberGenerator]::Fill($bytes)
[Convert]::ToBase64String($bytes)
```

Paste that value into `APP_JWT_SECRET`, save `.env`, then start the services:

```powershell
docker compose up --build
```

Check the API at `http://localhost:8080/api/health`. Stop it with `Ctrl+C`, or run `docker compose down` from another terminal. MySQL and Redis data persist in Docker volumes; `docker compose down -v` deletes that local data.

Do not commit `.env`. It is ignored by Git. The committed `.env.example` contains placeholders only.

## Run tests

Install Java 21 and run:

```powershell
.\mvnw.cmd test
```

Tests use a temporary H2 database and an in-memory login-attempt tracker. They do not need a running MySQL or Redis instance.

## Frontend

Open `http://localhost:8080/` after starting the app. The frontend is served by Spring Boot, so it uses the same origin and does not need a separate Node server or CORS configuration. It includes searchable event cards, category filters, attendee sign-up and login, registration and waitlist flows, a personal ticket view with authenticated QR loading, registration cancellation, and an admin view for analytics and event creation. The visual system uses a warm editorial palette and original CSS illustrations rather than a generic dashboard template.

On Railway the frontend shares the API service’s generated domain. No secrets are placed in browser code; the UI only stores the signed-in user’s short-lived bearer token in browser local storage.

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

Log in as the admin configured in `.env`, then create an event:

```powershell
$adminLogin = @{ email = "admin@example.com"; password = "your-admin-password" } | ConvertTo-Json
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

Create an attendee, sign in as them, then register for the event:

```powershell
$attendee = @{ fullName = "Alex Example"; email = "alex@example.com"; password = "your-attendee-password" } | ConvertTo-Json
Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/auth/register `
  -ContentType "application/json" -Body $attendee

$attendeeLogin = @{ email = "alex@example.com"; password = "your-attendee-password" } | ConvertTo-Json
$attendeeToken = (Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/auth/login `
  -ContentType "application/json" -Body $attendeeLogin).accessToken

Invoke-RestMethod -Method Post `
  -Uri "http://localhost:8080/api/events/$($createdEvent.id)/registrations" `
  -Headers @{ Authorization = "Bearer $attendeeToken" }
```

A confirmed response includes a ticket code and QR route. When an event is full, the API returns a waitlist position. Cancelling a confirmed registration promotes the first person on the waitlist and issues their ticket.

## Email configuration

Ticket emails are sent after the database transaction commits. Sending is disabled by default. To enable SMTP, set `MAIL_ENABLED=true`, `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD`, and `MAIL_FROM` in the app environment. If email is disabled or delivery fails, the registration and ticket remain saved; the app logs the email status.

## Deploy on Railway

The repository includes a Dockerfile, which Railway can use when deploying the GitHub repository. In a Railway project:

1. Add this GitHub repository as a service. Add separate MySQL and Redis database services in the same project.
2. In the app service variables, reference the database services' private variables:
   - `DB_URL=jdbc:mysql://${{MySQL.MYSQLHOST}}:${{MySQL.MYSQLPORT}}/${{MySQL.MYSQLDATABASE}}?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC`
   - `DB_USERNAME=${{MySQL.MYSQLUSER}}`
   - `DB_PASSWORD=${{MySQL.MYSQLPASSWORD}}`
   - `REDIS_HOST=${{Redis.REDISHOST}}`
   - `REDIS_PORT=${{Redis.REDISPORT}}`
   - `REDIS_USERNAME=${{Redis.REDISUSER}}`
   - `REDIS_PASSWORD=${{Redis.REDISPASSWORD}}`
3. Set a unique `APP_JWT_SECRET` (a base64-encoded random 32-byte key), `ADMIN_EMAIL`, and a unique 12–72-byte `ADMIN_PASSWORD`. `PORT` is provided by Railway. Leave SMTP disabled unless you configure its variables.
4. Deploy the app, then open its generated domain and check `/api/health`.

Keep all secrets in Railway's Variables panel; never put real credentials in GitHub. Review Railway's current plan and usage limits before deploying. Database backups are not enabled automatically on the basic single-node database services, so do not use this setup for important production data without configuring backups.

## Capacity and data

Registration and cancellation run in a database transaction and take a write lock on the event row, preventing simultaneous reservations from exceeding the event capacity. MySQL stores events, users, registrations, and tickets. Redis tracks repeated failed logins by a normalized, hashed email key; the default limit is five failures per 15 minutes, configurable with `LOGIN_FAILURE_LIMIT` and `LOGIN_WINDOW`.

## Project milestones

- [x] Event creation, listing, and persistence in MySQL.
- [x] Attendee registration, JWT authentication, and admin roles.
- [x] Capacity enforcement, waitlists, and transactional seat reservation.
- [x] QR tickets, email notifications, and admin analytics.
- [x] Redis-backed login failure limits and Docker Compose setup.
- [x] Integration tests for authorization, capacity, promotion, QR tickets, and analytics.
