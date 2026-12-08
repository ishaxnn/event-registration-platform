# Local development

## Prerequisites

- Java 21
- Docker Desktop with Docker Compose
- Git

## Start dependencies and the app

```powershell
Copy-Item .env.example .env
# Edit .env and replace every placeholder before use.
docker compose up --build
```

The app listens on `http://localhost:8080`; MySQL and Redis run in Compose. Check `/api/health`. To stop the services, press `Ctrl+C` or run `docker compose down`. To delete local database and Redis volumes, run `docker compose down -v`.

Run the automated checks with `./mvnw test` (PowerShell: `.\mvnw.cmd test`). Tests use H2 and do not require Docker services.
