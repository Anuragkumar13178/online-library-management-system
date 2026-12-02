# Maven Dependency Security Baseline

Captured before dependency changes on 2026-12-02 from branch `testing-reliability-improvements` at commit `969b4f0`.

## Scan and tree inputs

- Complete Maven tree: ``mvn --batch-mode dependency:tree -Dverbose -DoutputFile=target/dependency-tree-complete.txt`` (274 lines).
- Effective Maven model used to identify Boot-managed versions: ``mvn --batch-mode help:effective-pom -Doutput=target/effective-pom.xml``.
- OSV Scanner 2.7.1 scanned ``backend/pom.xml`` and its resolved Maven dependency graph using ``osv-scanner scan source backend --format json``. Exit code 1 indicates findings.
- Severity is based on each OSV group maximum CVSS score: critical >= 9.0, high >= 7.0, medium >= 4.0, low > 0, unknown when no score is published.

## Baseline totals

- Affected package versions: 23
- Advisory records: 99
- Unique advisory IDs: 99
- Unique CVE aliases: 99
- Duplicate advisory IDs: 0
- Severity totals:
- CRITICAL: 13
- HIGH: 35
- LOW: 13
- MEDIUM: 37
- UNKNOWN: 1

## Affected packages and management

| Package | Resolved version | Directness | Maven scope | Version source |
|---|---:|---|---|---|
| `ch.qos.logback:logback-core` | 1.5.11 | Transitive | compile | Boot dependency management |
| `com.fasterxml.jackson.core:jackson-core` | 2.17.2 | Transitive | compile | Boot dependency management |
| `com.fasterxml.jackson.core:jackson-databind` | 2.17.2 | Transitive | compile | Boot dependency management |
| `io.micrometer:micrometer-core` | 1.13.6 | Transitive | compile | Boot dependency management |
| `net.minidev:json-smart` | 2.5.1 | Transitive | test | Boot dependency management |
| `org.apache.commons:commons-compress` | 1.24.0 | Transitive | test | Not managed by Boot |
| `org.apache.logging.log4j:log4j-api` | 2.23.1 | Transitive | compile | Boot dependency management |
| `org.apache.tomcat.embed:tomcat-embed-core` | 10.1.31 | Transitive | compile | Boot dependency management |
| `org.apache.tomcat.embed:tomcat-embed-jasper` | 10.1.31 | Direct | compile | Boot dependency management |
| `org.assertj:assertj-core` | 3.25.3 | Transitive | test | Boot dependency management |
| `org.springframework:spring-context` | 6.1.14 | Transitive | compile | Boot dependency management |
| `org.springframework:spring-core` | 6.1.14 | Transitive | compile | Boot dependency management |
| `org.springframework:spring-expression` | 6.1.14 | Transitive | compile | Boot dependency management |
| `org.springframework:spring-web` | 6.1.14 | Transitive | compile | Boot dependency management |
| `org.springframework:spring-webmvc` | 6.1.14 | Transitive | compile | Boot dependency management |
| `org.springframework.boot:spring-boot` | 3.3.5 | Transitive | compile | Boot dependency management |
| `org.springframework.boot:spring-boot-autoconfigure` | 3.3.5 | Transitive | compile | Boot dependency management |
| `org.springframework.boot:spring-boot-starter-actuator` | 3.3.5 | Direct | compile | Boot dependency management |
| `org.springframework.data:spring-data-commons` | 3.3.5 | Transitive | compile | Boot dependency management |
| `org.springframework.security:spring-security-core` | 6.3.4 | Transitive | compile | Boot dependency management |
| `org.springframework.security:spring-security-crypto` | 6.3.4 | Transitive | compile | Boot dependency management |
| `org.springframework.security:spring-security-web` | 6.3.4 | Transitive | compile | Boot dependency management |
| `org.xmlunit:xmlunit-core` | 2.9.1 | Transitive | test | Boot dependency management |

## Full advisory mapping

One row is one unique OSV advisory ID affecting the resolved package version. Multiple fixes mean the advisory covers separate release lines.

| OSV advisory | CVE alias | Affected package | Resolved version | Severity (CVSS) | Fixed version(s) in advisory | Summary |
|---|---|---|---:|---|---|---|
| [GHSA-25qh-j22f-pwp8](https://osv.dev/GHSA-25qh-j22f-pwp8) | CVE-2025-11226 | `ch.qos.logback:logback-core` | 1.5.11 | MEDIUM (5.9) | 1.5.19, 1.3.16 | QOS.CH logback-core is vulnerable to Arbitrary Code Execution through file processing |
| [GHSA-6v67-2wr5-gvf4](https://osv.dev/GHSA-6v67-2wr5-gvf4) | CVE-2024-12801 | `ch.qos.logback:logback-core` | 1.5.11 | LOW (2.4) | 1.5.13, 1.3.15 | QOS.CH logback-core Server-Side Request Forgery vulnerability |
| [GHSA-jhq6-gfmj-v8fx](https://osv.dev/GHSA-jhq6-gfmj-v8fx) | CVE-2026-10532 | `ch.qos.logback:logback-core` | 1.5.11 | LOW (2.9) | 1.5.34 | Logback vulnerable to Object Injection through HardenedObjectInputStream modules |
| [GHSA-p47f-322f-whfh](https://osv.dev/GHSA-p47f-322f-whfh) | CVE-2026-9828 | `ch.qos.logback:logback-core` | 1.5.11 | LOW (1.2) | 1.5.33 | QOS.CH Sarl logback logback-core has a deserialization of untrusted data vulnerability |
| [GHSA-pr98-23f8-jwxv](https://osv.dev/GHSA-pr98-23f8-jwxv) | CVE-2024-12798 | `ch.qos.logback:logback-core` | 1.5.11 | MEDIUM (5.9) | 1.5.13, 1.3.15 | QOS.CH logback-core Expression Language Injection vulnerability |
| [GHSA-qqpg-mvqg-649v](https://osv.dev/GHSA-qqpg-mvqg-649v) | CVE-2026-1225 | `ch.qos.logback:logback-core` | 1.5.11 | LOW (1.8) | 1.5.25 | Logback allows an attacker to instantiate classes already present on the class path |
| [GHSA-72hv-8253-57qq](https://osv.dev/GHSA-72hv-8253-57qq) | CVE-2026-18401 | `com.fasterxml.jackson.core:jackson-core` | 2.17.2 | MEDIUM (6.9) | 3.1.0, 2.21.1, 2.18.6 | jackson-core: Number Length Constraint Bypass in Async Parser Leads to Potential DoS Condition |
| [GHSA-7hhh-6rmp-j9qf](https://osv.dev/GHSA-7hhh-6rmp-j9qf) | CVE-2026-89425 | `com.fasterxml.jackson.core:jackson-core` | 2.17.2 | HIGH (7.5) | 2.21.7, 2.22.3, 3.1.7, 3.2.3, 2.18.11 | jackson-core: UTF8DataInputJsonParser._reportInvalidToken() missing maxErrorTokenLength limit -> unbounded StringBuilder growth (DoS) |
| [GHSA-p6pp-m3f8-5c89](https://osv.dev/GHSA-p6pp-m3f8-5c89) | CVE-2026-89407 | `com.fasterxml.jackson.core:jackson-core` | 2.17.2 | HIGH (7.5) | 2.18.11, 2.21.7, 2.22.3, 3.1.7, 3.2.2 |  jackson-core: ReDoS: quadratic backtracking in NumberInput.PATTERN_FLOAT via looksLikeValidNumber() |
| [GHSA-r7wm-3cxj-wff9](https://osv.dev/GHSA-r7wm-3cxj-wff9) | CVE-2026-68494 | `com.fasterxml.jackson.core:jackson-core` | 2.17.2 | HIGH (8.7) | 2.18.8, 2.21.4, 3.1.4 | jackson-core: Async parser maxNumberLength bypass via chunked digit accumulation (incomplete fix for GHSA-72hv-8253-57qq) |
| [GHSA-3pjw-73gf-8qr5](https://osv.dev/GHSA-3pjw-73gf-8qr5) | CVE-2026-59888 | `com.fasterxml.jackson.core:jackson-databind` | 2.17.2 | MEDIUM (6.5) | 2.18.8, 2.21.4, 3.1.4 | jackson-databind: @JsonIgnore on a Record property is bypassed with a PropertyNamingStrategy |
| [GHSA-5gvw-p9qm-jgwh](https://osv.dev/GHSA-5gvw-p9qm-jgwh) | CVE-2026-59889 | `com.fasterxml.jackson.core:jackson-databind` | 2.17.2 | MEDIUM (6.5) | 2.21.5, 3.1.5, 2.18.9, 2.22.1, 3.2.1 | jackson-databind: @JsonView bypassed for @JsonUnwrapped container properties on deserialization |
| [GHSA-5jmj-h7xm-6q6v](https://osv.dev/GHSA-5jmj-h7xm-6q6v) | CVE-2026-54515 | `com.fasterxml.jackson.core:jackson-databind` | 2.17.2 | MEDIUM (5.3) | 3.1.4, 2.18.9, 2.21.5, 2.22.1 | jackson-databind has case-insensitive deserialization bypasses per-property @JsonIgnoreProperties |
| [GHSA-cxp5-3px4-pw24](https://osv.dev/GHSA-cxp5-3px4-pw24) | CVE-2026-91777 | `com.fasterxml.jackson.core:jackson-databind` | 2.17.2 | HIGH (7.5) | 2.21.7, 3.1.7, 3.2.3, 2.18.11, 2.22.3 | jackson-databind quadratic forward-reference completion  |
| [GHSA-gx83-3vf8-gh7j](https://osv.dev/GHSA-gx83-3vf8-gh7j) | CVE-2026-83557 | `com.fasterxml.jackson.core:jackson-databind` | 2.17.2 | MEDIUM (5.6) | 3.1.6, 3.2.2, 2.18.10, 2.21.6, 2.22.2 | jackson-databind: Comparable missing from DefaultBaseTypeLimitingValidator's unsafe base types (incomplete PolymorphicTypeValidator denylist) |
| [GHSA-hgj6-7826-r7m5](https://osv.dev/GHSA-hgj6-7826-r7m5) | CVE-2026-54514 | `com.fasterxml.jackson.core:jackson-databind` | 2.17.2 | MEDIUM (5.3) | 2.18.8, 2.21.4, 3.1.4 | jackson-databind: InetSocketAddress deserialization triggers eager DNS resolution (SSRF) |
| [GHSA-j3rv-43j4-c7qm](https://osv.dev/GHSA-j3rv-43j4-c7qm) | CVE-2026-54512 | `com.fasterxml.jackson.core:jackson-databind` | 2.17.2 | HIGH (8.1) | 2.18.8, 3.1.4, 2.21.4 | jackson-databind has a PolymorphicTypeValidator bypass via generic type parameters that allows arbitrary class instantiation |
| [GHSA-q4xh-88c3-wmh7](https://osv.dev/GHSA-q4xh-88c3-wmh7) | CVE-2026-68497 | `com.fasterxml.jackson.core:jackson-databind` | 2.17.2 | HIGH (7.5) | 3.2.2, 3.1.6, 2.18.10, 2.21.6, 2.22.2 | jackson-databind: Duration XMLGregorianCalendar Unbounded Number Parse DoS |
| [GHSA-rmj7-2vxq-3g9f](https://osv.dev/GHSA-rmj7-2vxq-3g9f) | CVE-2026-54513 | `com.fasterxml.jackson.core:jackson-databind` | 2.17.2 | HIGH (8.1) | 2.18.8, 2.21.4, 3.1.4 | jackson-databind has an array subtype allowlist bypass in BasicPolymorphicTypeValidator (allowIfSubTypeIsArray) |
| [GHSA-vvgp-rfg2-7rr6](https://osv.dev/GHSA-vvgp-rfg2-7rr6) | CVE-2026-77310 | `com.fasterxml.jackson.core:jackson-databind` | 2.17.2 | MEDIUM (5.3) | 2.18.9, 2.21.5, 2.22.1, 3.1.5, 3.2.1 | jackson-databind: Incomplete fix for CVE-2026-54514: eager DNS resolution (SSRF) still present in InetAddress deserialization |
| [GHSA-wjgm-6hv5-3cvf](https://osv.dev/GHSA-wjgm-6hv5-3cvf) | CVE-2026-19032 | `com.fasterxml.jackson.core:jackson-databind` | 2.17.2 | MEDIUM (5.3) | 3.1.6, 3.2.2, 2.18.10, 2.21.6, 2.22.2 | jackson-databind: Path Deserialization Missing Scheme Allowlist for FileSystemProvider Resolution |
| [GHSA-wv8q-qhhj-9h54](https://osv.dev/GHSA-wv8q-qhhj-9h54) | CVE-2026-91776 | `com.fasterxml.jackson.core:jackson-databind` | 2.17.2 | HIGH (7.5) | 2.18.11, 2.21.7, 2.22.3, 3.1.7, 3.2.3 | jackson-databind retains every unknown raw type ID  |
| [GHSA-g3pr-3p32-fp23](https://osv.dev/GHSA-g3pr-3p32-fp23) | CVE-2026-40984 | `io.micrometer:micrometer-core` | 1.13.6 | HIGH (7.5) | 1.16.6, 1.15.12 | Micrometer HTTP server instrumentations DoS |
| [GHSA-pq2g-wx69-c263](https://osv.dev/GHSA-pq2g-wx69-c263) | CVE-2024-57699 | `net.minidev:json-smart` | 2.5.1 | HIGH (7.5) | 2.5.2 | Netplex Json-smart Uncontrolled Recursion vulnerability |
| [GHSA-4265-ccf5-phj5](https://osv.dev/GHSA-4265-ccf5-phj5) | CVE-2024-26308 | `org.apache.commons:commons-compress` | 1.24.0 | MEDIUM (6.7) | 1.26.0 | Apache Commons Compress: OutOfMemoryError unpacking broken Pack200 file |
| [GHSA-4g9r-vxhx-9pgx](https://osv.dev/GHSA-4g9r-vxhx-9pgx) | CVE-2024-25710 | `org.apache.commons:commons-compress` | 1.24.0 | MEDIUM (5.9) | 1.26.0 | Apache Commons Compress: Denial of service caused by an infinite loop for a corrupted DUMP file |
| [GHSA-qv9r-c865-cp47](https://osv.dev/GHSA-qv9r-c865-cp47) | CVE-2026-49844 | `org.apache.logging.log4j:log4j-api` | 2.23.1 | MEDIUM (6.3) | 2.25.5, 2.26.1 | Apache Log4j API: Improper encoding of non-finite floating-point values during MapMessage JSON serialization |
| [GHSA-23hv-mwm6-g8jf](https://osv.dev/GHSA-23hv-mwm6-g8jf) | CVE-2025-55668 | `org.apache.tomcat.embed:tomcat-embed-core` | 10.1.31 | MEDIUM (6.5) | 11.0.8, 10.1.42, 9.0.106 | Apache Tomcat Session Fixation vulnerability |
| [GHSA-25xr-qj8w-c4vf](https://osv.dev/GHSA-25xr-qj8w-c4vf) | CVE-2025-53506 | `org.apache.tomcat.embed:tomcat-embed-core` | 10.1.31 | HIGH (7.5) | 11.0.9, 10.1.43, 9.0.107 | Apache Tomcat Coyote vulnerable to Denial of Service via excessive HTTP/2 streams |
| [GHSA-27hp-xhwr-wr2m](https://osv.dev/GHSA-27hp-xhwr-wr2m) | CVE-2024-56337 | `org.apache.tomcat.embed:tomcat-embed-core` | 10.1.31 | HIGH (7.2) | 11.0.2, 10.1.34, 9.0.98 | Apache Tomcat Time-of-check Time-of-use (TOCTOU) Race Condition vulnerability |
| [GHSA-3p2h-wqq4-wf4h](https://osv.dev/GHSA-3p2h-wqq4-wf4h) | CVE-2025-31650 | `org.apache.tomcat.embed:tomcat-embed-core` | 10.1.31 | MEDIUM (6.6) | 9.0.104, 10.1.40, 11.0.6 | Apache Tomcat Denial of Service via invalid HTTP priority header |
| [GHSA-42wg-hm62-jcwg](https://osv.dev/GHSA-42wg-hm62-jcwg) | CVE-2025-49124 | `org.apache.tomcat.embed:tomcat-embed-core` | 10.1.31 | MEDIUM (4.8) | 11.0.8, 10.1.42, 9.0.106 | Apache Tomcat installer for Windows has an untrusted search path vulnerability |
| [GHSA-563x-q5rq-57qp](https://osv.dev/GHSA-563x-q5rq-57qp) | CVE-2026-24880 | `org.apache.tomcat.embed:tomcat-embed-core` | 10.1.31 | HIGH (7.5) | 9.0.116, 10.1.52, 11.0.20 | Apache Tomcat has an HTTP Request/Response Smuggling vulnerability |
| [GHSA-5j33-cvvr-w245](https://osv.dev/GHSA-5j33-cvvr-w245) | CVE-2024-50379 | `org.apache.tomcat.embed:tomcat-embed-core` | 10.1.31 | CRITICAL (9.8) | 11.0.2, 10.1.34, 9.0.98 | Apache Tomcat Time-of-check Time-of-use (TOCTOU) Race Condition vulnerability |
| [GHSA-5m62-pw8w-7w9f](https://osv.dev/GHSA-5m62-pw8w-7w9f) | CVE-2026-43515 | `org.apache.tomcat.embed:tomcat-embed-core` | 10.1.31 | CRITICAL (9.1) | 9.0.118, 10.1.55, 11.0.22 | Apache Tomcat - Security constraints not correctly applied |
| [GHSA-5mp6-jrq3-r938](https://osv.dev/GHSA-5mp6-jrq3-r938) | CVE-2026-43513 | `org.apache.tomcat.embed:tomcat-embed-core` | 10.1.31 | HIGH (7.5) | 9.0.118, 10.1.55, 11.0.22 | Apache Tomcat: LockOutRealm treats user names as case-sensitive |
| [GHSA-5v3h-fjv2-54fg](https://osv.dev/GHSA-5v3h-fjv2-54fg) | CVE-2026-55956 | `org.apache.tomcat.embed:tomcat-embed-core` | 10.1.31 | MEDIUM (6.5) | 11.0.23, 10.1.56, 9.0.119 | Apache Tomcat has an Improper Authorization vulnerability |
| [GHSA-7895-gffq-w6jq](https://osv.dev/GHSA-7895-gffq-w6jq) | CVE-2026-55957 | `org.apache.tomcat.embed:tomcat-embed-core` | 10.1.31 | HIGH (7.3) | 11.0.5, 10.1.37, 9.0.101 | Apache Tomcat has a Missing Critical Step in Authentication vulnerability |
| [GHSA-83qj-6fr2-vhqg](https://osv.dev/GHSA-83qj-6fr2-vhqg) | CVE-2025-24813 | `org.apache.tomcat.embed:tomcat-embed-core` | 10.1.31 | CRITICAL (9.8) | 11.0.3, 10.1.35, 9.0.99 | Apache Tomcat: Potential RCE and/or information disclosure and/or information corruption with partial PUT |
| [GHSA-9m3c-qcxr-9x87](https://osv.dev/GHSA-9m3c-qcxr-9x87) | CVE-2026-25854 | `org.apache.tomcat.embed:tomcat-embed-core` | 10.1.31 | MEDIUM (6.9) | 9.0.116, 10.1.53, 11.0.20 | Apache Tomcat has an Open Redirect vulnerability |
| [GHSA-9m89-8frq-c98c](https://osv.dev/GHSA-9m89-8frq-c98c) | CVE-2026-43514 | `org.apache.tomcat.embed:tomcat-embed-core` | 10.1.31 | LOW (3.7) | 9.0.118, 10.1.55, 11.0.22 | Apache Tomcat - AJP secret compared in non-constant time |
| [GHSA-9xv2-5v5q-p794](https://osv.dev/GHSA-9xv2-5v5q-p794) | CVE-2026-65905 | `org.apache.tomcat.embed:tomcat-embed-core` | 10.1.31 | CRITICAL (9.8) | 11.0.25, 10.1.58, 9.0.121 | Apache Tomcat's DIGEST authenticator has an Authentication Bypass by Capture-replay vulnerability |
| [GHSA-ff77-26x5-69cr](https://osv.dev/GHSA-ff77-26x5-69cr) | CVE-2025-31651 | `org.apache.tomcat.embed:tomcat-embed-core` | 10.1.31 | LOW (2.7) | 9.0.104, 10.1.40, 11.0.6 | Apache Tomcat Rewrite rule bypass |
| [GHSA-fpj8-gq4v-p354](https://osv.dev/GHSA-fpj8-gq4v-p354) | CVE-2025-66614 | `org.apache.tomcat.embed:tomcat-embed-core` | 10.1.31 | CRITICAL (9.1) | 11.0.15, 10.1.50, 9.0.113 | Apache Tomcat - Client certificate verification bypass |
| [GHSA-fv25-8xcx-gqjc](https://osv.dev/GHSA-fv25-8xcx-gqjc) | CVE-2026-42498 | `org.apache.tomcat.embed:tomcat-embed-core` | 10.1.31 | HIGH (7.3) | 9.0.118, 10.1.55, 11.0.22 | Apache Tomcat - WebSocket authentication header exposure |
| [GHSA-gcx9-497g-6cp6](https://osv.dev/GHSA-gcx9-497g-6cp6) | CVE-2026-65182 | `org.apache.tomcat.embed:tomcat-embed-core` | 10.1.31 | CRITICAL (9.1) | 11.0.25, 10.1.58, 9.0.121 | Apache Tomcat has an Improper Access Control, Incorrect Authorization vulnerability |
| [GHSA-gqp3-2cvr-x8m3](https://osv.dev/GHSA-gqp3-2cvr-x8m3) | CVE-2025-48989 | `org.apache.tomcat.embed:tomcat-embed-core` | 10.1.31 | HIGH (7.5) | 11.0.10, 10.1.44, 9.0.108 | Apache Tomcat Improper Resource Shutdown or Release vulnerability |
| [GHSA-gx5v-xp9w-j4cg](https://osv.dev/GHSA-gx5v-xp9w-j4cg) | CVE-2026-41284 | `org.apache.tomcat.embed:tomcat-embed-core` | 10.1.31 | HIGH (7.5) | 9.0.118, 10.1.55, 11.0.22 | Apache Tomcat: Unbounded read in WebDAV LOCK and  PROPFIND handling |
| [GHSA-h2fw-rfh5-95r3](https://osv.dev/GHSA-h2fw-rfh5-95r3) | CVE-2025-46701 | `org.apache.tomcat.embed:tomcat-embed-core` | 10.1.31 | LOW (1.7) | 9.0.105, 10.1.41, 11.0.7 | Apache Tomcat - CGI security constraint bypass |
| [GHSA-h3gc-qfqq-6h8f](https://osv.dev/GHSA-h3gc-qfqq-6h8f) | CVE-2025-48988 | `org.apache.tomcat.embed:tomcat-embed-core` | 10.1.31 | HIGH (8.7) | 11.0.8, 10.1.42, 9.0.106 | Apache Tomcat - DoS in multipart upload |
| [GHSA-h3x4-894j-xpx5](https://osv.dev/GHSA-h3x4-894j-xpx5) | CVE-2026-68525 | `org.apache.tomcat.embed:tomcat-embed-core` | 10.1.31 | CRITICAL (9.1) | 11.0.25, 10.1.58, 9.0.121 | Apache Tomcat's FORM authentication process has an Incorrect Authorization vulnerability |
| [GHSA-h6fc-48rj-7qqh](https://osv.dev/GHSA-h6fc-48rj-7qqh) | CVE-2026-43512 | `org.apache.tomcat.embed:tomcat-embed-core` | 10.1.31 | CRITICAL (9.8) | 9.0.118, 10.1.55, 11.0.22 | Apache Tomcat - Digest authenticator will authenticate any unknown user |
| [GHSA-h792-v28v-ppgr](https://osv.dev/GHSA-h792-v28v-ppgr) | CVE-2026-53404 | `org.apache.tomcat.embed:tomcat-embed-core` | 10.1.31 | HIGH (7.3) | 11.0.23, 10.1.56, 9.0.119 | Apache Tomcat's rewrite valve has an Always-Incorrect Control Flow Implementation vulnerability |
| [GHSA-hgrr-935x-pq79](https://osv.dev/GHSA-hgrr-935x-pq79) | CVE-2025-61795 | `org.apache.tomcat.embed:tomcat-embed-core` | 10.1.31 | MEDIUM (5.3) | 11.0.12, 10.1.47, 9.0.110 | Apache Tomcat Vulnerable to Improper Resource Shutdown or Release |
| [GHSA-mgp5-rv84-w37q](https://osv.dev/GHSA-mgp5-rv84-w37q) | CVE-2026-24734 | `org.apache.tomcat.embed:tomcat-embed-core` | 10.1.31 | HIGH (7.5) | 11.0.18, 10.1.52, 9.0.115 | Apache Tomcat has an Improper Input Validation vulnerability |
| [GHSA-mqg3-r7h5-24x4](https://osv.dev/GHSA-mqg3-r7h5-24x4) | CVE-2026-55276 | `org.apache.tomcat.embed:tomcat-embed-core` | 10.1.31 | CRITICAL (9.1) | 11.0.23, 10.1.56, 9.0.119 | Apache Tomcat has an Always-Incorrect Control Flow Implementation vulnerability |
| [GHSA-r29c-68gh-xp6x](https://osv.dev/GHSA-r29c-68gh-xp6x) | CVE-2026-41293 | `org.apache.tomcat.embed:tomcat-embed-core` | 10.1.31 | CRITICAL (9.8) | 9.0.118, 10.1.55, 11.0.22 | Apache Tomcat - HTTP/2 request headers not validated |
| [GHSA-rv64-5gf8-9qq8](https://osv.dev/GHSA-rv64-5gf8-9qq8) | CVE-2026-34483 | `org.apache.tomcat.embed:tomcat-embed-core` | 10.1.31 | HIGH (7.5) | 9.0.116, 10.1.54, 11.0.21 | Apache Tomcat has an Improper Encoding or Escaping of Output vulnerability in the JsonAccessLogValve |
| [GHSA-vfww-5hm6-hx2j](https://osv.dev/GHSA-vfww-5hm6-hx2j) | CVE-2025-55754 | `org.apache.tomcat.embed:tomcat-embed-core` | 10.1.31 | CRITICAL (9.6) | 11.0.11, 10.1.45, 9.0.109 | Apache Tomcat Vulnerable to Improper Neutralization of Escape, Meta, or Control Sequences |
| [GHSA-wc4r-xq3c-5cf3](https://osv.dev/GHSA-wc4r-xq3c-5cf3) | CVE-2025-49125 | `org.apache.tomcat.embed:tomcat-embed-core` | 10.1.31 | MEDIUM (6.3) | 11.0.8, 10.1.42, 9.0.106 | Apache Tomcat - Security constraint bypass for pre/post-resources |
| [GHSA-wmwf-9ccg-fff5](https://osv.dev/GHSA-wmwf-9ccg-fff5) | CVE-2025-55752 | `org.apache.tomcat.embed:tomcat-embed-core` | 10.1.31 | HIGH (7.7) | 11.0.11, 10.1.45, 9.0.109 | Apache Tomcat Vulnerable to Relative Path Traversal |
| [GHSA-wr62-c79q-cv37](https://osv.dev/GHSA-wr62-c79q-cv37) | CVE-2025-52520 | `org.apache.tomcat.embed:tomcat-embed-core` | 10.1.31 | HIGH (7.5) | 11.0.9, 10.1.43, 9.0.107 | Apache Tomcat Catalina is vulnerable to DoS attack through bypassing of size limits |
| [GHSA-x4m4-345f-5h5g](https://osv.dev/GHSA-x4m4-345f-5h5g) | CVE-2026-34487 | `org.apache.tomcat.embed:tomcat-embed-core` | 10.1.31 | HIGH (7.5) | 9.0.117, 10.1.54, 11.0.21 | Apache Tomcat vulnerable to Insertion of Sensitive Information into Log File |
| [GHSA-f632-9449-3j4w](https://osv.dev/GHSA-f632-9449-3j4w) | CVE-2024-52318 | `org.apache.tomcat.embed:tomcat-embed-jasper` | 10.1.31 | MEDIUM (6.1) | 11.0.1, 10.1.32, 9.0.97 | Apache Tomcat - XSS in generated JSPs |
| [GHSA-rqfh-9r24-8c9r](https://osv.dev/GHSA-rqfh-9r24-8c9r) | CVE-2026-24400 | `org.assertj:assertj-core` | 3.25.3 | HIGH (8.2) | 3.27.7 | AssertJ has XML External Entity (XXE) vulnerability when parsing untrusted XML via isXmlEqualTo assertion |
| [GHSA-4wp7-92pw-q264](https://osv.dev/GHSA-4wp7-92pw-q264) | CVE-2025-22233 | `org.springframework:spring-context` | 6.1.14 | LOW (3.1) | 6.2.7, 6.1.20 | Spring Framework DataBinder Case Sensitive Match Exception |
| [GHSA-659m-px2c-25wj](https://osv.dev/GHSA-659m-px2c-25wj) | CVE-2026-41848 | `org.springframework:spring-core` | 6.1.14 | LOW (3.7) | 7.0.8, 6.2.19 | Spring Framework Denial of Service via AntPathMatcher |
| [GHSA-jmp9-x22r-554x](https://osv.dev/GHSA-jmp9-x22r-554x) | CVE-2025-41249 | `org.springframework:spring-core` | 6.1.14 | HIGH (7.5) | 6.2.11 | Spring Framework annotation detection mechanism may result in improper authorization |
| [GHSA-9f52-rjqv-25qv](https://osv.dev/GHSA-9f52-rjqv-25qv) | CVE-2026-41852 | `org.springframework:spring-expression` | 6.1.14 | LOW (3.7) | 7.0.8, 6.2.19 | Spring Framework Arbitrary Method Invocation in SpEL Expressions |
| [GHSA-r5w3-xv2f-j59q](https://osv.dev/GHSA-r5w3-xv2f-j59q) | CVE-2026-41850 | `org.springframework:spring-expression` | 6.1.14 | HIGH (7.5) | 7.0.8, 6.2.19 | Spring Framework Algorithmic Denial of Service via SpEL Expressions |
| [GHSA-wxpp-56q6-5pcg](https://osv.dev/GHSA-wxpp-56q6-5pcg) | CVE-2026-41851 | `org.springframework:spring-expression` | 6.1.14 | MEDIUM (5.3) | 7.0.8, 6.2.19 | Spring Framework Denial of Service via Unbounded Cache in SpEL |
| [GHSA-6r3c-xf4w-jxjm](https://osv.dev/GHSA-6r3c-xf4w-jxjm) | CVE-2025-41234 | `org.springframework:spring-web` | 6.1.14 | MEDIUM (6.5) | 6.2.8, 6.1.21 | Spring Framework vulnerable to a reflected file download (RFD) |
| [GHSA-3chg-m5w7-qfv5](https://osv.dev/GHSA-3chg-m5w7-qfv5) | CVE-2026-41845 | `org.springframework:spring-webmvc` | 6.1.14 | HIGH (7.1) | 7.0.8, 6.2.19 | Spring Framework Cross-site Scripting via JavaScriptUtils |
| [GHSA-4773-3jfm-qmx3](https://osv.dev/GHSA-4773-3jfm-qmx3) | CVE-2026-22737 | `org.springframework:spring-webmvc` | 6.1.14 | MEDIUM (5.9) | 7.0.6, 6.2.17 | Spring Framework Improper Path Limitation with Script View Templates |
| [GHSA-6hcq-hmm3-jj3c](https://osv.dev/GHSA-6hcq-hmm3-jj3c) | CVE-2026-22735 | `org.springframework:spring-webmvc` | 6.1.14 | LOW (2.6) | 7.0.6, 6.2.17 | Spring MVC and WebFlux has Server Sent Event stream corruption |
| [GHSA-6p4f-wcwh-5vvm](https://osv.dev/GHSA-6p4f-wcwh-5vvm) | CVE-2026-22745 | `org.springframework:spring-webmvc` | 6.1.14 | MEDIUM (5.3) | 7.0.7, 6.2.18 | Spring MVC and WebFlux applications are vulnerable to Denial of Service attacks when resolving static resources |
| [GHSA-72pg-x5f8-j25j](https://osv.dev/GHSA-72pg-x5f8-j25j) | CVE-2026-41843 | `org.springframework:spring-webmvc` | 6.1.14 | MEDIUM (5.9) | 7.0.8, 6.2.19 | Spring Framework Path Traversal via Versioned Static Resources in Spring MVC and WebFlux |
| [GHSA-957g-f97v-vppc](https://osv.dev/GHSA-957g-f97v-vppc) | CVE-2026-41846 | `org.springframework:spring-webmvc` | 6.1.14 | MEDIUM (5.9) | 7.0.8, 6.2.19 | Spring Framework Cross-site Scripting via JSP Form Tags |
| [GHSA-cjpg-rgq5-fr37](https://osv.dev/GHSA-cjpg-rgq5-fr37) | CVE-2026-41853 | `org.springframework:spring-webmvc` | 6.1.14 | MEDIUM (5.3) | 7.0.8, 6.2.19 | Spring Framework Multipart Request Smuggling in Spring MVC and WebFlux |
| [GHSA-h3qp-gqrc-q736](https://osv.dev/GHSA-h3qp-gqrc-q736) | CVE-2026-41844 | `org.springframework:spring-webmvc` | 6.1.14 | MEDIUM (4.2) | 7.0.8, 6.2.19 | Spring Framework Open Redirect in Spring MVC and WebFlux |
| [GHSA-mq64-j8f9-9gcj](https://osv.dev/GHSA-mq64-j8f9-9gcj) | CVE-2026-41841 | `org.springframework:spring-webmvc` | 6.1.14 | MEDIUM (5.9) | 7.0.8, 6.2.19 | Spring Framework Information Disclosure via Static Resource Cache in Spring MVC and WebFlux |
| [GHSA-pc63-qcmh-9cmg](https://osv.dev/GHSA-pc63-qcmh-9cmg) | CVE-2026-47884 | `org.springframework:spring-webmvc` | 6.1.14 | CRITICAL (9.8) | 7.0.9 | Spring Framework Improper Path Limitation in XsltView |
| [GHSA-r936-gwx5-v52f](https://osv.dev/GHSA-r936-gwx5-v52f) | CVE-2025-41242 | `org.springframework:spring-webmvc` | 6.1.14 | MEDIUM (5.9) | 6.2.10 | Spring Framework MVC Applications Path Traversal Vulnerability |
| [GHSA-wg35-8jpf-2xv3](https://osv.dev/GHSA-wg35-8jpf-2xv3) | CVE-2026-22741 | `org.springframework:spring-webmvc` | 6.1.14 | LOW (3.1) | 7.0.7, 6.2.18 | Spring MVC and WebFlux applications are vulnerable to cache poisoning when resolving static resources. |
| [GHSA-x23c-287f-qqv5](https://osv.dev/GHSA-x23c-287f-qqv5) | CVE-2026-41842 | `org.springframework:spring-webmvc` | 6.1.14 | HIGH (7.5) | 7.0.8, 6.2.19 | Spring Framework Denial of Service via Versioned Resources in Spring MVC and WebFlux |
| [GHSA-rc42-6c7j-7h5r](https://osv.dev/GHSA-rc42-6c7j-7h5r) | CVE-2025-22235 | `org.springframework.boot:spring-boot` | 3.3.5 | HIGH (7.3) | 3.3.11, 3.4.5 | Spring Boot EndpointRequest.to() creates wrong matcher if actuator endpoint is not exposed |
| [GHSA-wwpq-f5c3-7hvx](https://osv.dev/GHSA-wwpq-f5c3-7hvx) | CVE-2026-40973 | `org.springframework.boot:spring-boot` | 3.3.5 | HIGH (7) | 4.0.6, 3.5.14 | Spring Boot accepts predictable temp directory without ownership verification |
| [GHSA-ggg2-9786-hwc8](https://osv.dev/GHSA-ggg2-9786-hwc8) | CVE-2026-41001 | `org.springframework.boot:spring-boot-autoconfigure` | 3.3.5 | MEDIUM (5.3) | 4.0.7, 3.5.15 | Spring Boot: Predictable Temp Directory in Artemis Auto-configuration |
| [GHSA-mgvc-8q2h-5pgc](https://osv.dev/GHSA-mgvc-8q2h-5pgc) | CVE-2026-22733 | `org.springframework.boot:spring-boot-starter-actuator` | 3.3.5 | HIGH (8.2) | 4.0.4, 3.5.12 | Spring Boot has an Authentication Bypass under Actuator CloudFoundry endpoints |
| [GHSA-5m4m-73w9-8433](https://osv.dev/GHSA-5m4m-73w9-8433) | CVE-2026-41721 | `org.springframework.data:spring-data-commons` | 3.3.5 | MEDIUM (5.9) | 4.0.6, 3.5.12 | Spring Data Commons: Denial of Service via excessive memory allocation in projection binding |
| [GHSA-5vpf-xvv7-c8vh](https://osv.dev/GHSA-5vpf-xvv7-c8vh) | CVE-2026-41711 | `org.springframework.data:spring-data-commons` | 3.3.5 | MEDIUM (5.9) | 4.0.6, 3.5.12 | Spring Data Commons: StackOverflowException when parsing Sort parameters (DoS) |
| [GHSA-9fw2-h3hf-293r](https://osv.dev/GHSA-9fw2-h3hf-293r) | CVE-2026-41716 | `org.springframework.data:spring-data-commons` | 3.3.5 | HIGH (7.5) | 4.0.6, 3.5.12 | Spring Data Commons: Heap exhaustion from unbounded property-lookup cache retaining crafted string keys |
| [GHSA-q3v6-hm2v-pw99](https://osv.dev/GHSA-q3v6-hm2v-pw99) | CVE-2024-38827 | `org.springframework.security:spring-security-core` | 6.3.4 | MEDIUM (6.3) | 5.7.14, 5.8.16, 6.0.14, 6.1.12, 6.2.8, 6.3.5 | Spring Framework has Authorization Bypass for Case Sensitive Comparisons |
| [GHSA-vxf7-qj7q-83fh](https://osv.dev/GHSA-vxf7-qj7q-83fh) | CVE-2026-22746 | `org.springframework.security:spring-security-core` | 6.3.4 | LOW (3.7) | 6.5.10, 7.0.5 | Spring Security Vulnerable to User Attribute Enumeration when Using DaoAuthenticationProvider |
| [GHSA-mg83-c7gq-rv5c](https://osv.dev/GHSA-mg83-c7gq-rv5c) | CVE-2025-22228 | `org.springframework.security:spring-security-crypto` | 6.3.4 | HIGH (7.4) | 6.3.8, 6.4.4, 6.2.10, 6.1.14, 6.0.16, 5.8.18, 5.7.16 | Spring Security Does Not Enforce Password Length |
| [GHSA-293q-567p-wmwq](https://osv.dev/GHSA-293q-567p-wmwq) | CVE-2026-47838 | `org.springframework.security:spring-security-web` | 6.3.4 | MEDIUM (6.8) | 6.5.11 | Spring Security Vulnerable to Unauthorized User Impersonation when Using X.509 Client Certificates |
| [GHSA-mf92-479x-3373](https://osv.dev/GHSA-mf92-479x-3373) | CVE-2026-22732 | `org.springframework.security:spring-security-web` | 6.3.4 | CRITICAL (9.1) | 6.5.9, 7.0.4 | Spring Security HTTP Headers Are not Written Under Some Conditions |
| [GHSA-x2r2-rvhq-2mqv](https://osv.dev/GHSA-x2r2-rvhq-2mqv) | CVE-2026-41706 | `org.springframework.security:spring-security-web` | 6.3.4 | MEDIUM (6.1) | 7.0.6, 6.5.11 | Spring Security: Open Redirect via Unvalidated Post-Login Redirect URL Stored in CookieRequestCache |
| [GHSA-chfm-68vv-pvw5](https://osv.dev/GHSA-chfm-68vv-pvw5) | CVE-2024-31573 | `org.xmlunit:xmlunit-core` | 2.9.1 | UNKNOWN (n/a) | 2.10.0 | XMLUnit for Java has Insecure Defaults when Processing XSLT Stylesheets |

## Interpretation

The OSV report contains 99 unique advisory IDs across 23 affected package versions; the count is not duplicate rows. The scanner includes test-scope findings, which are identified in the package table. Boot-managed Spring, Tomcat, Jackson, logging, and Actuator versions come from the Spring Boot parent BOM. ``commons-compress`` is an unmanaged Testcontainers transitive dependency in test scope. Direct affected application dependencies include Actuator and Jasper; the remaining affected packages are transitive.

## After-remediation verification (2026-12-02)

- Final command: `osv-scanner scan source backend --format json --output-file <temporary-json-file>` using OSV Scanner 2.7.1.
- Result: **PASS**, exit code 0; JSON contained `"results": []`.
- Before → after: 23 → 0 affected package versions; 99 → 0 advisory records; critical 13 → 0, high 35 → 0, medium 37 → 0, low 13 → 0, unknown 1 → 0.
- The original 99 records were 99 unique OSV IDs and 99 unique CVE aliases, with zero duplicate OSV IDs. The scanner report is a dependency match, not a proof of exploitability. In the old graph, compile-scope Spring/Boot/Security/Tomcat/Jackson/metrics/logging advisories were in runtime dependencies; AssertJ, XMLUnit, json-smart, and Commons Compress findings were test scope. No vulnerable Maven package remains matched in the final scan.
- Final graph generated with `mvn --batch-mode dependency:tree -Dverbose -DoutputFile=target/dependency-tree-post.txt`. It resolves Boot 4.1.3, Spring Framework 7.0.11, Security 7.1.3, Spring Data Commons 4.1.3, Hibernate 7.4.15.Final, Tomcat 11.0.27, Jackson 3.1.8 and Jackson 2.21.8 (the latter retained by JJWT), Logback 1.5.38, Micrometer 1.17.3, Log4j API 2.25.5, Flyway 12.4.0, Commons Compress 1.28.0, AssertJ 3.27.7, XMLUnit 2.11.0, and json-smart 2.6.1.
- Java 17 `mvn --batch-mode clean verify`: **PASS**, 38 tests, no failures/errors; the six MySQL Testcontainers tests were skipped because Docker is unavailable. Frontend: `pnpm test` 5 passed, `pnpm build` passed, and `pnpm audit --audit-level=low` reported no known vulnerabilities.
- Docker Compose, image builds, full application health checks, MySQL migrations V1–V3, and MySQL concurrency/transaction behavior: **NOT RUN**. No Docker executable/engine is available in this environment.
