# Deploying on Railway

The root `Dockerfile` builds the Spring Boot application. Create an app service from the GitHub repository and add MySQL and Redis services to the same Railway project. Configure the app service with the variables listed in [Configuration](configuration.md), using Railway references for the database credentials and private hosts.

Set `DB_URL` to the MySQL service host, port, and database; set `REDIS_HOST` and `REDIS_PORT` from the Redis service. Set a unique `APP_JWT_SECRET`, `ADMIN_EMAIL`, and strong `ADMIN_PASSWORD`. Railway supplies `PORT`. Leave SMTP disabled unless you have configured credentials.

After deploy, visit the generated domain and `/api/health`. Keep secrets only in Railway Variables. Configure backups before storing important data; basic single-node databases may not include them automatically. Review current plan and usage limits in Railway before deployment.
