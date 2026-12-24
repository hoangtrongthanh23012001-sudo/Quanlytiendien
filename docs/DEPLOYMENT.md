# Cloud deployment

The application is packaged as a PHP/Apache Docker image. This keeps local XAMPP development compatible while allowing deployment to a container platform such as Railway or Render.

## Run locally with Docker

1. Copy `.env.example` to `.env`.
2. Replace the demo passwords in `.env`.
3. Start the application:

```bash
docker compose up -d --build
```

4. Open `http://localhost:8081`.
5. Stop the services with:

```bash
docker compose down
```

The application container connects to the MySQL/XAMPP instance on the host; Compose does not import SQL automatically. Select the database from `DB_NAME`, import `sql/schema.sql` once, then optionally import `sql/normalize-demo-data.sql` to create demo accounts. The schema file drops existing tables, so use it only for a fresh/demo database. The database remains persistent; use `docker compose down -v` only when intentionally resetting container storage.

Demo accounts after importing the normalization script:

- Admin: `ADMIN001` / `Admin@123`
- Customer: `KHDEMO01` / `Pass@123`

Generate blockchain keys after creating the `storage/keys` directory:

```bash
php scripts/generate_blockchain_keys.php
```

## Deploy to Railway

1. Create a new Railway project from this GitHub repository.
2. Add a MySQL service.
3. Add a service for this repository. Railway detects the `Dockerfile` automatically.
4. Set the application variables in the service secret store. `DB_NAME` takes precedence over Railway's `MYSQLDATABASE`; leave `DB_NAME` unset to use Railway's value, or set it to exactly the same database you will initialize:
   - `DB_HOST`: MySQL private host
   - `DB_NAME`: optional; if set, the database selected for this application
   - `DB_USER`: MySQL user
   - `DB_PASSWORD`: MySQL password
   - `DB_CONNECT_TIMEOUT`: `5`
   - `DB_READ_TIMEOUT`: `10`
5. In Railway's MySQL query tool, select the app's database and verify it with `SELECT DATABASE();`.
6. Only for a fresh/demo reset, export a backup if anything might need preserving, then import `sql/schema.sql` followed by `sql/normalize-demo-data.sql` into that selected database. The baseline drops and recreates tables; do not run it on a database whose contents must be retained. Do not mix it with the older root-level `quanlytiendien.sql` dump.
7. The fresh schema already includes face-login columns. For an existing database that is not being reset, check the columns first and run `sql/face_auth_migration.sql` only if they are missing. Re-register face login after a reset.
8. Set `FACE_DESCRIPTOR_KEY` as a Railway secret and keep it stable between deploys.
9. Generate a public domain for the application service.
10. Enable automatic deploys from the `main` branch.

Do not commit `.env`, private blockchain keys, production database exports, or real customer data.

## Deploy to Render

Render can build this repository from the `Dockerfile`. Use an external managed MySQL provider because Render does not provide a native MySQL service. Add the same `DB_*` variables in the Render environment settings, import `sql/schema.sql`, and configure the service health check to use `/health.php`.

## CI/CD

`.github/workflows/ci.yml` builds the Docker image and checks PHP syntax for every pull request and push to `main` or `develop`. The cloud provider then deploys the image from the connected repository after a successful build.
