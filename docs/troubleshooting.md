# Troubleshooting

## App cannot connect to MySQL

Check that the database service is running and that `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` point to it. In Docker Compose, use the service hostname rather than `localhost` from inside the app container.

## Login fails for every account

Confirm `ADMIN_EMAIL` and `ADMIN_PASSWORD` were set before the admin seed ran, or register an attendee and use those credentials. A configured failure limit may temporarily reject repeated attempts; wait for the login window to expire.

## Redis connection errors

Check `REDIS_HOST`, `REDIS_PORT`, and, when enabled, username/password. The Redis service must be reachable from the app container.

## Email does not arrive

Email is disabled by default. Set `MAIL_ENABLED=true` and valid SMTP host, port, username, password, and sender. Check app logs for delivery errors; failed delivery does not undo a completed registration.

Remove credentials, JWTs, ticket codes, and personal data before sharing logs in an issue.
