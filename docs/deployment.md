# ContractorOS deployment and recovery

## Release

GitHub Actions runs the backend workflow suite against H2 and an isolated PostgreSQL service on every push and pull request. It also builds the Vite frontend. The workflow uses synthetic records.

1. Create a Neon PostgreSQL project in Singapore and a private Cloudflare R2 bucket. Use a bucket-scoped application token. Rehearse with disposable resources before pointing the live app at migrated data.
2. Create the Render service from the repository blueprint. Set `DATABASE_JDBC_URL` to the direct Neon JDBC URL, for example `jdbc:postgresql://HOST/DB?sslmode=verify-full&sslfactory=org.postgresql.ssl.DefaultJavaSSLFactory`, and set the database credentials and R2 values. Set `FRONTEND_ORIGIN` to the frontend's HTTPS origin without a trailing slash. The blueprint sets the cloud profile and generates the JWT secret. Keep that secret stable across redeploys.
3. Build the Cloudflare frontend with `VITE_API_BASE_URL` ending in `/api` and `VITE_REGISTRATION_ENABLED=false`. Once the first release is verified, set `CONTRACTOROS_FRONTEND_DEPLOY_ENABLED=true`, `VITE_API_BASE_URL`, and `CLOUDFLARE_ACCOUNT_ID` in GitHub Actions variables. Enter the scoped Workers deployment token as the `CLOUDFLARE_API_TOKEN` secret. Use the GitHub workflow to deploy this Worker so it waits for CI.
4. Check login and a direct link to the daily register. Compare both the confirmed Hisab and the next preview with the source. Test an existing attachment and verify that an unrelated account cannot open it. Restart the backend and repeat the checks.

The cloud profile closes public contractor registration by default. Staff can sign in using imported accounts. Payroll dates use the India time zone in the backend container.

## Migration

The approved window for dated business entries is 1 November through 5 December 2026, inclusive. The local H2 database contains the records in this window. The full backup also holds the older local PostgreSQL database and its quotation attachment for recovery.

Run `scripts/ImportH2.java` with Java 21 or later and the app's H2 and PostgreSQL JDBC JARs on the classpath. Pass the backed-up `.mv.db` path followed by `2026-11-01 2026-12-05`. Set `MIGRATION_POSTGRES_URL`, `MIGRATION_POSTGRES_USER`, and `MIGRATION_POSTGRES_PASSWORD` for a fresh PostgreSQL target initialized by Flyway.

The importer keeps account, worker, project, and wage-rate records needed for the entries, including the projects' original start dates. It verifies the selected rows and both confirmed Hisab snapshots before committing and preserves the target's Flyway history. Use the same filename and relative path in R2 when copying an attachment referenced by an imported record.

## Backup and restore

The scheduled workflow creates an age-encrypted archive of a PostgreSQL dump and the R2 objects at about 3 a.m. India time. Enable it with `CONTRACTOROS_BACKUPS_ENABLED=true` after configuring the variables and secrets in the backup workflow. Use a database backup account, a read-only R2 token, and separate credentials for the destination. Keep the private age key offline and set 30-day retention at the backup destination. The workflow uses the PostgreSQL 18 client. Use a client at least as recent as the database server.

For recovery, first decrypt an archive into a private temporary directory. Restore `database.dump` with `pg_restore --no-owner --no-privileges --exit-on-error` into an empty recovery database. Upload the contents of `uploads/` to a private recovery bucket using the same keys. Point an isolated app at both restored resources and verify a confirmed Hisab, the next opening balance, and an attachment. Check for newer transactions before switching live traffic to a recovered database.

Render restarts the app with its existing configuration. Flyway applies pending schema migrations at startup, and the app reconnects to Neon and R2. A routine restart leaves the recovery archive unused.
