# Configuration reference

Configuration is supplied through environment variables. Local Docker users can put values in an untracked `.env` copied from `.env.example`.

| Variable | Purpose | Required for |
|---|---|---|
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | MySQL connection | MySQL deployment |
| `APP_JWT_SECRET` | Base64-encoded random 32-byte signing key | Any deployment |
| `ADMIN_EMAIL`, `ADMIN_PASSWORD`, `ADMIN_NAME` | Seed the administrator account | Admin access |
| `REDIS_HOST`, `REDIS_PORT`, `REDIS_USERNAME`, `REDIS_PASSWORD` | Redis connection | Shared login rate limits |
| `LOGIN_FAILURE_LIMIT`, `LOGIN_WINDOW` | Failed login threshold and duration | Optional; defaults are 5 and 15 minutes |
| `MAIL_ENABLED`, `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `MAIL_FROM` | SMTP delivery | Optional; disabled by default |
| `PORT` | HTTP listening port | Platform deployment; defaults to 8080 |

Never commit real values. Use unique credentials per environment and a new JWT key for production.
