# Library API

Spring Boot 3 API targeting Java 17. For the complete local, Docker, migration, API, and security guide, see the repository [README](../README.md).

## Local profile

The local profile uses the H2 file database under `backend/data/`, Hibernate `update`, and disables Flyway:

```powershell
$env:SPRING_PROFILES_ACTIVE = "local"
mvn spring-boot:run
```

## Production-style MySQL profile

Set `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, and a strong `JWT_SECRET` (at least 32 bytes). Leave Flyway enabled and set `DDL_AUTO=validate`. Flyway applies SQL under `src/main/resources/db/migration` before Hibernate validates the schema. HikariCP settings and SMTP options are listed in the root `.env.example`.

Run the Java tests with `mvn test`.

