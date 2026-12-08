# Security policy

## Reporting a vulnerability

Please do not open a public issue for a suspected security vulnerability. Contact the repository owner privately through GitHub, include the affected route or component, reproduction steps, and a potential impact. Avoid including real user data or credentials.

This project is a learning project and is not intended to protect production workloads without a security review. Do not use real attendee data or production credentials in bug reports.

## Deployment checklist

- Set a unique, randomly generated `APP_JWT_SECRET` and strong admin password.
- Keep `.env` and all service credentials out of Git.
- Use HTTPS and restrict database access to the application network.
- Configure database backups before storing important data.
- Keep dependencies and the Java runtime updated.
- Disable SMTP unless it is explicitly configured.
