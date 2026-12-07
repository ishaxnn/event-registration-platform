# Event Registration Platform

A beginner-friendly Spring Boot REST API that will grow into an event registration and ticketing platform.

## Current starter

- Java 21 and Spring Boot
- Spring Web, Validation, and Data JPA
- H2 in-memory database for local development
- `GET /api/health` starter endpoint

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

## Planned milestones

1. Create and list events.
2. Persist events and registrations.
3. Enforce capacity and manage the waitlist.
4. Add attendee accounts, authentication, and admin roles.
5. Add QR tickets, email notifications, and admin analytics.
