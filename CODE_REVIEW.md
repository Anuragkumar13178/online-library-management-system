# Code review and verification

Reviewed against the latest fetched `main` and this branch on 2026-12-02. The project already has a useful full-stack structure and working feature areas, so this review focused on correctness, security boundaries, concurrency, and evidence for the claims in the README.

## Priority findings

### Critical

- No confirmed critical issue was found in the reviewed paths.

### High

- **Parallel borrowing could exceed a member's limit.** The service counted active loans before locking any member-specific row. Parallel requests for different books could both pass the count. Borrowing now locks the member row before checking the limit.
- **Parallel returns could restore inventory twice.** A return previously loaded and changed a loan without a database lock. Returns now lock the loan and book rows. The controller wraps the return and fine assessment in one transaction, so a failed fine write does not leave a returned loan without its required fine assessment.
- **Concurrent fine updates could use the same balance.** Payment and waiver operations now lock the fine row before applying changes.
- **Logout and password change did not revoke signed JWTs.** JWTs now carry a token version checked against the user's current database value. Logout and password change increment that version. Migration `V3` adds the column without changing existing rows' values.
- **Catalog quantity edits could race with borrowing.** Catalog updates now lock the book row before validating and saving inventory changes.

### Medium

- **The sign-in throttle map had no firm size cap.** Expired entries are pruned and the oldest entry is evicted when the per-process map reaches its cap. The throttle is still local to each application process, so it does not provide coordinated limits across replicas.
- **Some malformed requests and role failures could fall through to generic error handling.** Explicit 400 and 403 responses now cover malformed request values, constraint violations, and access denial. HTTP Basic and form login are disabled; the API accepts bearer JWT authentication.
- **Overdue reminder work loaded the entire loan history.** The scheduled job now queries only open loans that are overdue or due within the reminder window.
- **The overdue report could say “all on time” after a failed request.** The page now displays loading and error states separately from the genuine empty state.
- **Some field lengths were only checked by the database.** Request DTOs now reject oversized names, email addresses, phone values, book fields, image URLs, and descriptions before persistence.

### Low

- `AuditService` catches database errors and logs a warning rather than failing the business request. This keeps normal library actions available during audit storage problems, but means the audit log is not a tamper-proof or guaranteed-complete compliance record. Audit records also do not contain full before-and-after field snapshots.
- The web client stores JWTs in `sessionStorage`. A successful script injection could read the active token; output handling and dependency maintenance remain important.
- Several dashboard sections still need more complete automated loading/error-state coverage.

## Verification matrix

| Area | Evidence and result |
|---|---|
| Authentication and JWT | `JwtFilter` verifies signed claims, looks up the current account and role, rejects inactive accounts, and checks token version. Unit tests cover valid, invalid, inactive, and revoked tokens. |
| Password hashing | Registration calls the configured BCrypt `PasswordEncoder`; login uses `matches`. A unit test checks the configured encoder creates a BCrypt hash and verifies matching and nonmatching passwords. |
| Role authorization | `@EnableMethodSecurity`, controller `@PreAuthorize` rules, and route rules are present. MockMvc checks cover member versus librarian access and member visibility in the frontend. |
| Borrowing limit | H2-backed concurrent requests for one member and two books pass: only one succeeds at limit 1. |
| Borrow transaction and inventory lock | H2-backed concurrent borrowing for the last copy passes: one loan is created and the available count reaches zero. This uses a real Spring transaction and JPA pessimistic locks. |
| Return processing | H2-backed parallel returns pass: only one return succeeds and inventory increments once. Fine assessment shares the controller transaction. |
| Fine calculation and grace period | Unit tests cover due-date boundaries and configured grace days. |
| Payments, waivers, duplicate fines | Unit tests cover partial/full payment and waiver behavior. H2-backed tests assess the same loan twice and confirm one fine record, then race two payments and confirm the remaining balance is not overpaid. MySQL migration/isolation behavior still needs integration coverage. |
| Reminders and preferences | Source confirms the scheduler checks due/overdue preferences and stable-message deduplication. No clock-controlled scheduler test exists yet. |
| Audit | Audit writes and librarian-only, read-only audit queries are present. Audit storage failure behavior is the limitation described above. |
| Migrations | `V1`–`V3` are present and the new `V3` migration is additive. A MySQL 8.4 Testcontainers suite checks migration state and baseline upgrade; Docker was unavailable here, so those tests were skipped. |
| HikariCP | Pool size, idle, timeout, lifetime, and validation settings are explicit in application properties and Compose. Values were reviewed but not load-tested. |
| API validation/errors | DTO constraints and API exception mapping are reviewed; unit tests cover 404, 400, and 403 mappings. |
| Docker | Compose, Dockerfiles, volume persistence, dependency health checks, and frontend proxy configuration were inspected. Docker is not installed here, so Compose could not be started or validated by the Docker CLI. Build contexts exclude local dependencies and secrets; services restart after unexpected exits. |
| Frontend | Local `pnpm test`: 5 tests passed. Coverage checks required sign-in fields, login errors, role-specific navigation, catalog search/borrow, and loan return. `pnpm build` succeeds. `pnpm audit` found no known vulnerabilities across production and development dependencies on 2026-12-02. Browser workflow tests are not present. |

## Remaining work and limits

- Run Flyway against a disposable MySQL 8.4 database, including an existing-schema baseline upgrade. The H2 concurrency tests are not substitutes for MySQL isolation and lock behavior.
- Extend HTTP tests to notification preferences, audit access, and transaction rollback behavior.
- Add scheduler tests with a controllable clock and broader UI coverage for fines, notifications, and dashboard loading/error/empty states.
- Run the MySQL Testcontainers suite and Compose stack in a Docker-enabled environment to verify migrations, locking, health checks, persistence, and Nginx proxy behavior.
- Scan Maven dependencies against a vulnerability database and review a deployed TLS configuration before describing the system as production-ready. The frontend `pnpm audit` reported no known vulnerabilities on 2026-12-02.

## Reliability work in this update

- Duplicate account registration now returns a conflict response rather than a generic client error.
- Added MySQL 8.4 Testcontainers coverage for Flyway state/baseline upgrade, relational constraints, borrowing locks, double return, and fine/payment concurrency. These tests compiled but were skipped locally because Docker is unavailable.
- Added MockMvc checks for authentication workflows, role checks, token invalidation, validation failures, and concurrency behavior; existing unit and H2 tests remain in place.
- Added Vitest/React Testing Library tests for sign-in fields, login errors, role navigation, catalog search/borrowing, and returning a loan. A separate GitHub Actions workflow runs backend tests and frontend test/build checks.
- Added Docker build-context exclusions, restart policies, configurable frontend CORS origin, and basic static-response security headers in Nginx.
- Local verification on 2026-12-02: `mvn --batch-mode verify` passed 38 tests with 6 Docker-dependent MySQL tests skipped; the WAR package was built. Java 27 was used, while the project targets Java 17. CI pins Java 17; rerun locally on Java 17 before release.
- Local frontend verification on 2026-12-02: `pnpm test` passed all 5 UI tests, `pnpm build` passed, and `pnpm audit` reported no known vulnerabilities. Docker Compose and the MySQL integration tests were not run because Docker is unavailable.

## Portfolio assessment

The project shows a strong student portfolio range: a typed React client, a Spring Security API, relational modeling, migrations, role-based workflows, and a concrete concurrency test. The most valuable next portfolio step is a reproducible MySQL-backed CI workflow plus screenshots and a short architecture walkthrough. Describe the deployment as a Docker Compose setup that has been reviewed; do not describe it as production-verified until the missing MySQL and Docker checks have been completed.

