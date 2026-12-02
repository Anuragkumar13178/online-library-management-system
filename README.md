# Northstar Online Library Management System

A campus library web app with member and librarian workspaces. The React interface talks to a Spring Boot REST API, which stores catalog, membership, loan, notification, fine, and audit data in MySQL.

## Features

- Member registration and JWT sign-in with BCrypt password hashing and role checks on the API.
- Book search, filtering, pagination, librarian catalog management, and inventory tracking.
- Transactional borrowing and returns, borrowing limits, due dates, loan history, and reminders.
- Fine assessment with a configurable daily amount and grace period, partial or full payments, and librarian waivers.
- In-app notifications, read state, preferences, announcements, scheduled reminders, and optional SMTP email.
- Database-backed audit records for sign-ins, catalog changes, member status changes, borrowing, returns, fine actions, and announcements.
- Librarian reports, metrics, overdue lists, and transaction CSV export.
- HikariCP connection pooling, Flyway migrations, Docker Compose, and a persistent MySQL volume.

## Architecture and technologies

- Frontend: React 18, TypeScript, Vite, React Router, Axios, Tailwind CSS, Recharts, and Lucide.
- Backend: Java 17, Spring Boot 3, Spring MVC, Spring Data JPA/Hibernate, Spring Security, Bean Validation, and JWT.
- Database: MySQL 8.4. HikariCP is Spring Boot's default connection pool.
- Deployment: Docker Compose with MySQL, the API, and an Nginx-hosted frontend.

`React pages → Axios → REST controllers → services → Spring Data repositories → JPA entities → MySQL`

## Project layout

```text
backend/       Spring Boot API, migrations, and Java tests
frontend/      React + TypeScript application
database/      Database reference and sample data
docker-compose.yml
.env.example
```

## Database model

The main tables are `users`, `books`, `transactions`, `notifications`, `notification_preferences`, and `search_history`. Fine records link one-to-one to a loan and store assessed amount, payments, balance, status, and assessment date. `audit_logs` records actor identifier, action, entity, description, timestamp, and an IP address when available. Audit endpoints are read-only and restricted to librarians.

## Prerequisites

- Docker Desktop with Compose for the full stack, or Java 17+, Maven 3.9+, Node.js 20+ with Corepack/pnpm for separate local services.
- A MySQL 8 database for a non-local backend profile.

## Docker setup

1. Copy `.env.example` to `.env` and replace the database and JWT values with unique strong secrets. Set demo passwords if you want seeded demo accounts. Do not use the example values for a public deployment.
2. Start the stack from the project root:

   ```powershell
   docker compose up --build
   ```

3. Open `http://localhost:5173`. The API listens on `http://localhost:8080`; its health check is `http://localhost:8080/actuator/health`.
4. Stop containers while keeping database data with `docker compose down`. `docker compose down -v` deletes the persistent database volume.

The MySQL service has a readiness check; the API runs Flyway before Hibernate validates the schema; the frontend waits for the API health check. Demo book and account data are only seeded when the database is empty and demo passwords are supplied.

## Local development

The repository's local profile uses an H2 file database at `backend/data/library`, Hibernate update mode, and disables Flyway. This preserves a convenient isolated development setup. Start the API in PowerShell:

```powershell
cd backend
$env:SPRING_PROFILES_ACTIVE = "local"
mvn spring-boot:run
```

Install frontend dependencies and start Vite in another terminal:

```powershell
cd frontend
corepack enable
pnpm install --frozen-lockfile
$env:VITE_API_URL = "http://localhost:8080/api"
pnpm dev
```

For a MySQL backend, configure `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, and `JWT_SECRET`, and leave Flyway enabled. Outside the local profile, database passwords and JWT secrets have no application default.

## Environment variables

| Variable | Purpose | Default |
|---|---|---|
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | JDBC connection | Local MySQL URL, `library`, password required |
| `DB_POOL_MAX_SIZE`, `DB_POOL_MIN_IDLE` | Hikari pool size | `10`, `2` |
| `DB_POOL_CONNECTION_TIMEOUT_MS` | Wait for a connection | `30000` |
| `DB_POOL_IDLE_TIMEOUT_MS`, `DB_POOL_MAX_LIFETIME_MS` | Idle/lifetime limits | `600000`, `1800000` |
| `JWT_SECRET`, `JWT_EXPIRATION_MS` | JWT signing and lifetime | Secret required, `86400000` ms |
| `DDL_AUTO` | Hibernate schema behavior | `validate` outside local profile |
| `FINE_PER_DAY`, `FINE_GRACE_DAYS` | Fine amount and grace period | `1.00`, `0` |
| `REMINDER_CRON`, `REMINDER_TIMEZONE` | Reminder schedule | Daily at 09:00, `Asia/Kolkata` |
| `MAIL_ENABLED`, `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `MAIL_FROM` | Optional SMTP delivery | Disabled |
| `CORS_ORIGIN` | Allowed browser origin | `http://localhost:5173` |
| `BORROWING_LIMIT`, `BORROWING_DAYS` | Loan rules | `5`, `14` |

See `.env.example` for a Docker-ready variable list.

## Authentication and access

Register at `POST /api/auth/register`, then sign in at `POST /api/auth/login`. Send the returned token as `Authorization: Bearer <token>`. Librarian APIs use backend role checks; hiding a page in the frontend is not the security boundary. The API is stateless. Sign-out is recorded server-side, while the browser removes its session token. Sign-in attempts are limited in memory per application process and client IP.

## API overview

| Method | Route | Access | Purpose |
|---|---|---|---|
| `POST` | `/api/auth/register`, `/login`, `/logout` | Public, public, signed in | Register, sign in, record sign-out |
| `GET` | `/api/books` | Public | Search, filter, sort, and paginate books |
| `POST`, `PUT`, `DELETE` | `/api/books[/{id}]` | Librarian | Catalog management |
| `POST` | `/api/transactions/borrow` | Member | Borrow a book |
| `PUT` | `/api/transactions/{id}/return` | Owner or librarian | Return a loan |
| `GET` | `/api/transactions/my` | Signed in | Current user's loan history |
| `GET` | `/api/fines/my` | Signed in | Current user's assessed fine records |
| `GET` | `/api/fines` | Librarian | Fine register |
| `PUT` | `/api/fines/{id}/payment`, `/waive` | Librarian | Record a payment or waiver |
| `GET` | `/api/notifications`, `/preferences` | Signed in | Notification history and preferences |
| `POST` | `/api/notifications` | Librarian | Send an in-app announcement |
| `POST` | `/api/notifications/email-test` | Signed in | Send a test email to the signed-in user's address, if SMTP is configured |
| `GET` | `/api/audit-logs?page=0&size=25` | Librarian | Paginated audit log; optional `action` and `entityType` filters |
| `GET` | `/api/reports/dashboard`, `/overdue`, `/member-activity`, `/transactions.csv` | Librarian | Summary, overdue list, paginated borrowing activity, CSV export |

Request DTOs use Bean Validation. Errors return a JSON message without a stack trace. Catalog title and availability reporting, trend charts, and the most-borrowed and genre endpoints are also available under `/api/reports`.

## Borrowing and fine rules

Borrowing serializes the member's borrowing-limit check and locks the book row before decrementing inventory. Returns lock the loan and book rows, and the return and fine assessment run in one transaction. A fine is assessed at `FINE_PER_DAY` for each calendar day after the due date plus `FINE_GRACE_DAYS`; returning on time creates no fine. Reading a fine list or the librarian dashboard refreshes current overdue assessments, and a unique loan link prevents a second fine record for the same loan. Fine updates lock their row so concurrent payments cannot spend the same balance twice. Librarians can record partial payments until the balance reaches zero, or waive the remaining balance. Waivers and payments are audited.

## Notifications and email

The scheduled job sends in-app due-soon and overdue reminders and assesses overdue fines. Reminder time and timezone are configurable. Repeated reminders for a loan event are checked against the member, type, and stable due-date message. Announcements honor member announcement preferences. SMTP delivery is optional and remains disabled unless enabled and a sender is configured. The email test endpoint sends only to the signed-in user's own address; no test email is reported as sent when SMTP is absent.

## Audit logging

Librarians can view `/api/audit-logs` in the dashboard and filter by action or entity type. Records avoid passwords, tokens, and request bodies. IP addresses are stored only when the server provides one. Current records describe important actions but do not store a full before-and-after snapshot for every catalog or profile field.

## Database migrations and existing data

Flyway migration files live in `backend/src/main/resources/db/migration`. `V1` builds the initial schema for a new database; `V2` adds fines and audit logs; `V3` adds a token version used to revoke signed-in sessions after logout or password change. For an existing nonempty installation with no Flyway history, `baseline-on-migrate` marks it as version 1, then applies `V2` and `V3` without deleting or recreating existing tables. Before upgrading a real database:

1. Take and verify a database backup.
2. Check that the existing base tables match the entity schema used by this application.
3. Start the new application with `DDL_AUTO=validate`; Flyway applies the fine/audit migration and Hibernate checks the resulting schema.
4. If Flyway reports an unexpected baseline or schema mismatch, stop startup and review the migration history and backup before changing data.

Production startup does not use Hibernate `update`. Local H2 development deliberately does.

## Tests and build

Run backend tests:

```powershell
cd backend
mvn test
```

Build the frontend:

```powershell
cd frontend
corepack enable
pnpm install --frozen-lockfile
pnpm build
```

The frontend has Vitest/React Testing Library checks for required sign-in fields, login failures, member/librarian navigation, catalog search and borrowing, and returning a loan. Run them with `pnpm test`. Backend tests include HTTP registration/login, role access, token revocation, API validation, fine rules, and H2-backed concurrency checks. `MySqlIntegrationTest` uses MySQL 8.4 Testcontainers to cover Flyway and database constraints/locking; it is skipped when Docker is unavailable. GitHub Actions is configured to run backend tests and frontend tests/build on pushes and pull requests. Browser-based end-to-end tests have not been added yet.

### Latest verification (2026-12-02)

| Check | Result |
|---|---|
| Java 17 backend `mvn --batch-mode verify` | **PASS** — 38 tests, no failures; six MySQL tests skipped because Docker is unavailable; WAR packaged. |
| MySQL migrations and Testcontainers | **NOT RUN** — Docker is unavailable, so Flyway V1–V3 were not executed against MySQL in this verification. |
| Docker Compose validation, image builds, and full-stack health checks | **NOT RUN** — Docker is unavailable. |
| Frontend `pnpm test` and `pnpm build` | **PASS** — 5 UI tests passed and the production build completed. |
| Frontend `pnpm audit` | **PASS** — no known vulnerabilities reported. |
| Maven dependency security scan | **FAIL / FINDINGS** — OSV Scanner completed and reported vulnerable Maven packages; see [`CODE_REVIEW.md`](CODE_REVIEW.md). OWASP Dependency-Check could not update its NVD data because no NVD API key was configured and returned no report. |
| GitHub Actions | **NOT RUN** — the workflow was inspected, and its commands were run locally where possible; no GitHub-hosted run was triggered. |

The code review and verification matrix is in [`CODE_REVIEW.md`](CODE_REVIEW.md).

## Deployment and security notes

Use unique production database credentials and a randomly generated JWT secret of at least 32 bytes. Restrict `CORS_ORIGIN` to the deployed frontend, use TLS for external database and browser connections, and keep SMTP and database credentials in the platform's secret store. Docker includes database/API health checks and persistent storage. The auth throttle is per-process memory, so it resets on restart and does not coordinate multiple API replicas. Logout and password changes increment the user's token version and invalidate all of that user's active JWTs. JWT storage in browser session storage means a successful script injection could access a token; continue to apply output encoding and input validation. `pnpm audit` reported no known frontend vulnerabilities on 2026-12-02. OSV Scanner reported backend Maven dependency advisories, including critical and high severity results. A dependency upgrade requires a separate compatibility change; no dependency versions were changed during this verification. No formal penetration test has been done.

PDF reports, payment gateway integration, password reset email, book availability waitlists/alerts, durable distributed login throttling, and full before/after audit diffs are not implemented. SMTP credentials and an external production account were not available for live-delivery verification.

## Screenshots

No screenshots are included yet. Add current application screenshots here after running the app locally.

## Known limitations

- The backend passed `mvn --batch-mode verify` on an actual Temurin Java 17 JDK. Six MySQL/Testcontainers tests were skipped because Docker is not installed; MySQL migration and locking behavior remains unverified.
- Docker Compose validation, image builds, health checks, Nginx behavior, and frontend-to-API operation were not executed because Docker is unavailable.
- There are no browser-driven end-to-end tests. UI tests cover authentication, role-based navigation, catalog search/borrowing, and returns; fine, notification, and dashboard UI states still need broader coverage.
- The in-memory authentication throttle does not coordinate across multiple backend instances. JWTs in `sessionStorage` remain readable by injected scripts.
- `pnpm audit` found no known frontend vulnerabilities on 2026-12-02. OSV Scanner reported backend Maven advisories; an OWASP Dependency-Check run failed before analysis because an NVD API key was missing. No formal penetration test has been performed. See [`CODE_REVIEW.md`](CODE_REVIEW.md) for the source review and verification limits.

