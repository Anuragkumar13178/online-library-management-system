# Code review and verification

Reviewed on 2026-12-02 against the latest fetched `origin/main` and the complete `testing-reliability-improvements` branch diff, including the current working changes. The remediation preserves the Java 17 target and existing JWT, BCrypt, Spring Security, JPA, Flyway, MySQL, and HTTP API behavior covered by the runnable tests.

## Verification results

| Check | Result | Evidence / limit |
|---|---|---|
| Java 17 and backend | **PASS** | Temurin OpenJDK 17.0.21.1; `mvn --batch-mode clean verify`; 38 tests, 0 failures/errors, WAR packaged. The Java release target remains 17. |
| JWT and authorization | **PASS** | `JwtFilterTest` (5) and HTTP workflow/role/token revocation cases in `LibraryConcurrencyIntegrationTest` passed. |
| Borrow/return concurrency | **PASS, H2** | H2-backed parallel borrowing-limit, last-copy locking, and return tests passed. This does not substitute for MySQL locking/isolation verification. |
| Fine and payment transactions | **PASS, unit/H2** | Fine rules and repeated assessment/concurrent payment tests passed. MySQL transaction behavior was not exercised. |
| MySQL Testcontainers and Flyway V1–V3 | **NOT RUN** | All six `MySqlIntegrationTest` cases were skipped because no Docker executable/engine is available. Migration, MySQL locking, return, and fine transaction behavior against MySQL is unverified. |
| Docker Compose, images, full application health and frontend path | **NOT RUN** | Docker CLI is not installed. No compose validation, image build, startup, health check, browser-through-frontend check, or container cleanup could be performed. |
| Frontend tests and production build | **PASS** | `pnpm test`: 5 passed. `pnpm build`: TypeScript and Vite production build succeeded. |
| Frontend dependency audit | **PASS** | `pnpm audit --audit-level=low`: “No known vulnerabilities found”. |
| Maven dependency audit | **PASS** | OSV Scanner 2.7.1 final run against backend POM returned exit code 0 and JSON `results: []`. The before scan had 23 affected package versions and 99 distinct advisory records (13 critical, 35 high, 37 medium, 13 low, 1 unknown). |
| GitHub Actions | **PARTIAL / NOT RUN** | `quality-checks.yml` was inspected; equivalent Java 17 Maven and pnpm checks passed locally, but no GitHub-hosted run was triggered. `deploy-frontend.yml` is unchanged. |
| Diff hygiene | **PASS** | Deployment workflow unchanged; no diff whitespace errors. No push or merge was performed. |

## Dependency remediation

The complete before-remediation tree and all advisory records are preserved in [`DEPENDENCY_SECURITY_BASELINE.md`](DEPENDENCY_SECURITY_BASELINE.md). The original graph had 23 vulnerable versions, of which 21 package names were managed by the Spring Boot BOM; Commons Compress was an unmanaged test-scope dependency. The 99 records represented 99 unique OSV IDs/CVE aliases, not duplicate records. The final scan reports zero affected packages/advisories and therefore zero current critical, high, or medium findings in the scanned Maven graph. OSV does not establish exploitability or code-path reachability for each historical advisory; after remediation there are no matched packages for those advisories. Test-scope components are not packaged for application runtime.

The branch changes the Spring Boot parent from 3.3.5 to 4.1.3, with the related aligned Spring Framework, Security, Spring Data, Hibernate, Tomcat, Jackson, logging, and Flyway versions supplied by Boot dependency management. Representative resolved changes (baseline → final dependency tree):

| Dependency | Before | After |
|---|---:|---:|
| Spring Boot | 3.3.5 | 4.1.3 |
| Spring Framework MVC | 6.1.14 | 7.0.11 |
| Spring Security Web | 6.3.4 | 7.1.3 |
| Spring Data Commons | 3.3.5 | 4.1.3 |
| Hibernate ORM | 6.5.3.Final | 7.4.15.Final |
| Tomcat Embed Core | 10.1.31 | 11.0.27 |
| Jackson 2 Databind / Core (JJWT runtime) | 2.17.2 | 2.21.8 |
| Jackson 3 Databind / Core (Boot MVC JSON) | — | 3.1.8 |
| Logback Core | 1.5.11 | 1.5.38 |
| Micrometer Core | 1.13.6 | 1.17.3 |
| Log4j API | 2.23.1 | 2.25.5 |
| Flyway Core | 10.20.1 | 12.4.0 |
| Commons Compress (test scope) | 1.24.0 | 1.28.0 |
| AssertJ / XMLUnit / json-smart (test scope) | 3.25.3 / 2.9.1 / 2.5.1 | 3.27.7 / 2.11.0 / 2.6.1 |

Exact original resolved versions and all advisory-to-package/version/fixed-version mappings are in the baseline report. Boot 4 dependency alignment was preferred over independent overrides. Its starter split required `starter-webmvc`, explicit Jackson/Flyway starters and split test starters. Source compatibility fixes replace nullable `Specification.where(null)` with a true no-op predicate and update the moved MockMvc annotation package. The HTTP concurrency tests now use the Boot-configured Jackson 3 mapper. The observed API JSON date values remain ISO-8601 strings in the passing HTTP test.

## Spring Boot / Java compatibility decision

The official Spring support wiki lists 4.0 and 4.1 as actively maintained; Boot 4.1's system requirements list Java 17 as the minimum. The team therefore did not hold the project on an unsupported Boot 3 line or override a hand-picked set of versions. Boot 4 migration documentation calls out starter/module changes and the Jackson 3 default; these were applied and exercised by the local backend suite. See [support status](https://github.com/spring-projects/spring-boot/wiki), [Boot 4.1 system requirements](https://docs.spring.io/spring-boot/4.1/system-requirements.html), and [Boot 4 migration guide](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-4.0-Migration-Guide).

This is a framework major-version migration and can affect integrations not covered by unit/H2 tests. The MySQL/Testcontainers tests and complete containerized application remain required before claiming full merge readiness. No Spring Boot 4.x incompatibility with Java 17 was observed in compile, tests, or packaging.

## Other code review notes

- Borrowing locks the member before checking the borrowing limit and locks inventory while reserving a copy. Return processing locks loan/book state and keeps fine assessment within the transaction. H2 concurrency tests passed.
- Fine assessment is idempotent for the tested repeated call; concurrent payment tests prevent overpayment. MySQL behavior remains unverified.
- JWT validation checks signature/current user state/token version; logout and password changes revoke prior tokens. BCrypt is configured by Spring Security and its unit test passed.
- Audit persistence intentionally catches write failures and logs a warning, so audit history is not guaranteed or tamper-proof. It has no complete before/after snapshots.
- Authentication throttling is per-process memory and does not coordinate across replicas. Browser JWTs are stored in `sessionStorage`, so successful script injection can read them. These are residual application risks independent of this dependency scan.
- No API endpoint or business feature was intentionally changed. MySQL schema migrations were not edited by this remediation.

## Exact verification commands

```powershell
# With JAVA_HOME set to Temurin 17.0.21.1
cd backend
mvn --batch-mode clean verify
mvn --batch-mode dependency:tree -Dverbose -DoutputFile=target/dependency-tree-post.txt

cd ..\frontend
pnpm test
pnpm build
pnpm audit --audit-level=low

cd ..
osv-scanner scan source backend --format json --output-file <temporary-json-file>
```

Docker/Compose commands were not run because `docker` is not installed. `quality-checks.yml` runs `mvn --batch-mode verify`, `pnpm install --frozen-lockfile`, `pnpm test`, and `pnpm build` on push/PR. It pins Java 17 and has not been edited in this remediation; deploy workflow has no branch diff.

## Merge-readiness decision

**NOT READY for a pull request yet.** Java 17, backend (non-Docker), frontend, and dependency scan checks pass. Required Docker Compose/full-app verification and six MySQL integration tests were not run in this environment, and GitHub Actions was not triggered. Run those checks in a Docker-enabled runner and inspect their results before opening a PR. No claims of MySQL/Flyway or container health verification are made.
