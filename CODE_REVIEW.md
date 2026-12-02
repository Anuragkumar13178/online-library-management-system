# Code review and verification

Reviewed against the latest fetched `main` and this branch on 2026-12-02. The project already has a useful full-stack structure and working feature areas, so this review focused on correctness, security boundaries, concurrency, and evidence for the claims in the README.

## Priority findings

### Critical

- **Critical dependency advisories are present.** The OSV scan reported 13 critical advisory records across vulnerable Maven package versions. Representative packages and the required remediation planning are listed under the dependency scan findings below. No critical application-source issue was confirmed during the source review.

### High

- **Parallel borrowing could exceed a member's limit.** The service counted active loans before locking any member-specific row. Parallel requests for different books could both pass the count. Borrowing now locks the member row before checking the limit.
- **Parallel returns could restore inventory twice.** A return previously loaded and changed a loan without a database lock. Returns now lock the loan and book rows. The controller wraps the return and fine assessment in one transaction, so a failed fine write does not leave a returned loan without its required fine assessment.
- **Concurrent fine updates could use the same balance.** Payment and waiver operations now lock the fine row before applying changes.
- **Logout and password change did not revoke signed JWTs.** JWTs now carry a token version checked against the user's current database value. Logout and password change increment that version. Migration `V3` adds the column without changing existing rows' values.
- **Catalog quantity edits could race with borrowing.** Catalog updates now lock the book row before validating and saving inventory changes.
- **Backend dependency security needs remediation.** OSV Scanner 2.7.1 found known advisories in resolved Maven packages. Highest results included CVSS 9.8 in `spring-webmvc` 6.1.14 and `tomcat-embed-core` 10.1.31, CVSS 9.1 in `spring-security-web` 6.3.4, and CVSS 8.7 in Jackson Core 2.17.2. See the scan summary below. No dependency upgrades were applied because the current Spring Boot 3.3.5 baseline needs a reviewed migration to an actively maintained line; individual overrides would be difficult to validate safely. As of this review, Spring lists Boot 4.0 and 4.1 as actively maintained. A Boot 4 migration needs its own compatibility review and full integration verification.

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
| Java compatibility | **PASS** — `mvn --batch-mode verify` completed on Temurin OpenJDK 17.0.21.1; the project target remains Java 17. 38 tests ran, with 0 failures and 6 skipped. |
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
| Migrations | **NOT RUN against MySQL** — `V1`–`V3` are present and the additive baseline-upgrade tests exist, but all six MySQL 8.4 Testcontainers tests were skipped because Docker was unavailable. |
| HikariCP | Pool size, idle, timeout, lifetime, and validation settings are explicit in application properties and Compose. Values were reviewed but not load-tested. |
| API validation/errors | DTO constraints and API exception mapping are reviewed; unit tests cover 404, 400, and 403 mappings. |
| Docker | **NOT RUN** — the Docker CLI/engine is unavailable, so Compose config validation, image builds, service health, and the browser-to-API path were not exercised. The Compose and Docker files were inspected. |
| Frontend | **PASS** — local `pnpm test`: 5 tests passed; `pnpm build` completed. `pnpm audit` found no known vulnerabilities across production and development dependencies on 2026-12-02. Browser workflow tests are not present. |
| Maven dependency scan | **FAIL / FINDINGS** — OSV Scanner 2.7.1 completed the Maven manifest/transitive scan and reported 23 affected package versions with 99 advisory records: 13 critical, 35 high, 37 medium, 13 low, and 1 unknown. Counts are advisory records and include multiple advisories for the same package. OWASP Dependency-Check 13.0.0 did not produce a report: its NVD update failed because no NVD API key was configured. |
| CI workflow | **REVIEWED, NOT RUN on GitHub** — `quality-checks.yml` pins Java 17, caches Maven/pnpm, runs `mvn verify`, `pnpm test`, and `pnpm build`. The local equivalents passed where runnable; GitHub-hosted Actions were not triggered. The existing `deploy-frontend.yml` has no branch diff and remains unchanged. |
| Full branch diff | **PASS** — latest `origin/main` was fetched; `git diff --check origin/main...HEAD` passed. The deployment workflow is unchanged. |

### Maven dependency scan highlights

The OSV output contained multiple advisories per library. Representative highest findings and the fixed versions named by those advisories:

| Resolved package | Current version | Highest reported CVSS | Example advisory and remediation |
|---|---:|---:|---|
| `org.apache.tomcat.embed:tomcat-embed-core` | 10.1.31 | 9.8 | CVE-2026-65905; advisory lists 10.1.58 as fixed. Other Tomcat advisories in the same scan list later fixes, up to 10.1.58. |
| `org.springframework:spring-webmvc` | 6.1.14 | 9.8 | CVE-2026-47884; the advisory lists Spring Framework 7.0.9 as fixed. |
| `org.springframework.security:spring-security-web` | 6.3.4 | 9.1 | CVE-2026-22732; the advisory lists 6.5.9 / 7.0.4 as fixed. |
| `com.fasterxml.jackson.core:jackson-core` | 2.17.2 | 8.7 | CVE-2026-68494; the advisory lists 2.18.8, 2.21.4, and 3.1.4 as fixed. |
| `org.springframework.boot:spring-boot-starter-actuator` | 3.3.5 | 8.2 | CVE-2026-22733; the advisory lists Spring Boot 3.5.12 / 4.0.4 as fixed. |
| `com.fasterxml.jackson.core:jackson-databind` | 2.17.2 | 8.1 | CVE-2026-54512 / CVE-2026-54513; the advisories list Jackson 2.18.8 or newer compatible lines as fixed. |

These remediation versions come from the scan's individual advisories and are not blanket upgrade instructions. Spring Boot manages several of these transitive versions together. Follow the official [Spring Boot support status](https://github.com/spring-projects/spring-boot/wiki) and [4.0 migration guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide) when planning a supported-line migration. The scan result is a dependency signal, not proof that every advisory is exploitable in this app; review the affected code paths and applicability before remediation.

## Remaining work and limits

- Run Docker/Testcontainers on a Docker-enabled runner and execute all six MySQL tests, including clean and existing-schema Flyway migration, locking, returns, and fine transactions.
- Extend HTTP tests to notification preferences, audit access, and transaction rollback behavior.
- Add scheduler tests with a controllable clock and broader UI coverage for fines, notifications, and dashboard loading/error/empty states.
- Complete a supported Spring Boot migration to address the OSV findings, then rerun Java 17 tests, MySQL integration tests, Docker Compose, frontend audit, and CI before merge. Obtain an NVD API key if an OWASP Dependency-Check report is required. Review deployed TLS before describing the system as production-ready.

## Reliability work in this update

- Duplicate account registration now returns a conflict response rather than a generic client error.
- Added MySQL 8.4 Testcontainers coverage for Flyway state/baseline upgrade, relational constraints, borrowing locks, double return, and fine/payment concurrency. These tests compiled but were skipped locally because Docker is unavailable.
- Added MockMvc checks for authentication workflows, role checks, token invalidation, validation failures, and concurrency behavior; existing unit and H2 tests remain in place.
- Added Vitest/React Testing Library tests for sign-in fields, login errors, role navigation, catalog search/borrowing, and returning a loan. A separate GitHub Actions workflow runs backend tests and frontend test/build checks.
- Added Docker build-context exclusions, restart policies, configurable frontend CORS origin, and basic static-response security headers in Nginx.
- Final verification on 2026-12-02: Java 17 `mvn --batch-mode verify` passed (38 tests, 0 failures, 6 MySQL tests skipped); the WAR was packaged. `pnpm test` passed all 5 tests, `pnpm build` passed, and `pnpm audit` reported no known frontend vulnerabilities.
- Docker/Compose and MySQL integration checks were not run because Docker is unavailable. OSV Maven scan completed with 99 advisory records across 23 affected packages; OWASP Dependency-Check failed before analysis because the NVD API key was missing. The critical/high dependency findings mean this branch is not ready to merge until the dependency baseline is migrated and verified.

## Portfolio assessment

The project shows a strong student portfolio range: a typed React client, a Spring Security API, relational modeling, migrations, role-based workflows, and a concrete concurrency test. The most valuable next portfolio step is a reproducible MySQL-backed CI workflow plus screenshots and a short architecture walkthrough. Describe the deployment as a Docker Compose setup that has been reviewed; do not describe it as production-verified until the missing MySQL and Docker checks have been completed.

