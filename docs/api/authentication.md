# Authentication API

All request and response bodies are JSON. Passwords are hashed with BCrypt; clients receive a signed JWT access token after a successful login.

## Create an attendee

`POST /api/auth/register`

```json
{"fullName":"Alex Example","email":"alex@example.com","password":"a-unique-password"}
```

The password must be 12–72 UTF-8 bytes. Registration creates an attendee; it cannot grant the admin role.

## Log in

`POST /api/auth/login`

```json
{"email":"alex@example.com","password":"a-unique-password"}
```

The response contains `accessToken`. Send it as `Authorization: Bearer <accessToken>` on protected requests. Tokens are stateless; log out by deleting the token on the client. Failed logins are rate-limited per normalized email when Redis is available/configured.
