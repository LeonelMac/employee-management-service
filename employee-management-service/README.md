# Employee Management Service

Java 17 / Quarkus 3.40.1.2 LTS. Employee REST API built with hexagonal architecture, MySQL, Hibernate ORM/Panache, Flyway, JWT, OpenAPI, JUnit/Mockito, Docker and Jenkins.

## 1. Prerequisites and project creation

Install JDK 17, Maven 3.9+, Git, Docker with Compose v2, IntelliJ IDEA and Postman. Run `java -version`, `mvn -version`, `git --version`, `docker compose version`. Maven must report Java 17. Use the delivered source directory as the project root. IntelliJ: File > Open > select `pom.xml` or the root folder > Load Maven project > Project SDK 17. No Maven wrapper is included; install Maven first. To generate an equivalent empty skeleton (not necessary for the delivered source):

```bash
mvn io.quarkus.platform:quarkus-maven-plugin:3.40.1.2:create -DprojectGroupId=com.example -DprojectArtifactId=employee-management-service -DjavaVersion=17 -Dextensions=rest-jackson,hibernate-orm-panache,jdbc-mysql,flyway,hibernate-validator,smallrye-openapi,smallrye-jwt,smallrye-health,logging-json -DnoCode
```

## 2. Run automated tests first

```bash
mvn clean verify
mvn -f unit-tests/pom.xml clean test
```

Quarkus 3.40 uses JUnit 6. The standalone `unit-tests/pom.xml` runs the same framework-independent unit tests with JUnit 5 and Mockito, meeting the literal assessment requirement without downgrading Quarkus or duplicating test code. The main POM runs them with its managed JUnit version plus REST integration tests. Tests use H2 in memory, no Docker or local keys required. Mockito unit tests exercise pure business logic; `@QuarkusTest` uses REST Assured and simulated identities. View `target/surefire-reports` and `target/jacoco-report/index.html`. The test public key has no private counterpart in the repository. MySQL migrations and genuine JWT signature validation need the manual run below.

## 3. Create local configuration and keys

Linux/macOS: `cp .env.example .env`. Windows PowerShell: `Copy-Item .env.example .env`.

```bash
java tools/LocalJwt.java init
java tools/LocalJwt.java ADMIN
java tools/LocalJwt.java READER
```

Keys are generated locally and ignored by Git. The helper prints one-hour RS256 tokens; copy them directly into Postman, never into Git or screenshots. It is only a local demonstration issuer. It hardcodes the default issuer/audience; keep these defaults for the demo. Production must use a real identity provider and managed public keys, never ship the signing key with the API.

## 4. Start MySQL and Quarkus in dev mode

```bash
docker compose up -d mysql
docker compose ps
```

Wait until MySQL is healthy. In macOS/Linux from the project root:

```bash
export DB_PASSWORD=employee_dev_password
export JWT_PUBLIC_KEY="file:$(pwd)/keys/public.pem"
mvn quarkus:dev
```

In Windows PowerShell:

```powershell
$env:DB_PASSWORD = 'employee_dev_password'
$env:JWT_PUBLIC_KEY = ([System.Uri]::new((Resolve-Path keys/public.pem).Path)).AbsoluteUri
mvn quarkus:dev
```

If you changed `.env`, export the matching DB_USER and DB_PASSWORD. Flyway creates the table; Hibernate validates the schema. `http://localhost:8080/q/health` should return UP. `http://localhost:8080/q/swagger-ui` serves Swagger in dev mode. `http://localhost:8080/q/openapi` serves the static contract. If port 3306 or 8080 is busy, change the compose mapping and corresponding DB_URL or Quarkus HTTP port and Postman baseUrl. Never use the demonstration passwords outside local development.

## 5. Postman

Import `postman/employee-api.collection.json` and `postman/local.environment.json`, select the environment, set `adminToken` and `readerToken` locally. Run the collection in order; the create request saves `employeeId`, subsequent requests reuse it. Do not export populated environments. Health is public; employees require a valid token. Use Swagger's Authorize dialog with a demo token for interactive calls. Batch records remain after the run; they are fictional. See `docs/api-contract.yaml` for the API-first contract (identical to the runtime static spec in `src/main/resources/META-INF/openapi.yaml`).

| Method | Path | Result |
|---|---|---|
| GET | /employees | 200 array |
| GET | /employees/{id} | 200 object or 404 |
| POST | /employees | 201 array; object or array request |
| PUT | /employees/{id} | 200 object; full or partial |
| DELETE | /employees/{id} | 204; physical deletion |
| GET | /employees/search?name=luc | 200 array |

Optional page and size on list/search must both be supplied. Active defaults to true. Dates use dd-MM-yyyy; age is derived at UTC. API rejects unknown fields, empty updates, inconsistent ages, invalid dates, blank required values and batches over 100. IDs and creation time are server-managed. Error responses are sanitized; HTTP security errors generated before REST can have no JSON body.

## 6. Run everything in Docker

Stop `mvn quarkus:dev` to free port 8080. Generate keys and copy .env as above, then:

```bash
docker compose --profile full up -d --build
docker compose ps
docker compose logs -f api
```

Run Postman again. Swagger UI is dev-only; OpenAPI and health remain available. Container runs as a non-root user and mounts only the public key. Stop with `docker compose --profile full down`. Do not add `-v` unless you intentionally want to delete your local database. For a local JAR run without Docker API, use `mvn clean package`, export DB credentials and JWT_PUBLIC_KEY, then `java -jar target/quarkus-app/quarkus-run.jar`.

## 7. CI/CD and quality

Jenkinsfile requires a Linux agent with JDK 17, Maven, Docker CLI/daemon and Trivy (available and updated vulnerability DB). Configure a Multibranch Pipeline or Pipeline from SCM with your private repository. Stages: checkout, verify (including standalone JUnit 5 tests), optional Sonar analysis and Quality Gate, Docker build and high/critical image vulnerability scan. Sonar needs Jenkins SonarQube plugin, server named SonarQube, secure token and webhook; enable RUN_SONAR. Without Jenkins, run `mvn clean verify` and `docker build -t employee-management-service:local .`. For a configured Sonar server, set SONAR_HOST_URL and SONAR_TOKEN in environment then run `mvn sonar:sonar -Dsonar.projectKey=employee-management-service`. Do not commit the token. There is no registry push or deployment because no external target was specified. The quality gate and scan must actually run before claiming success.

## 8. Git Flow and delivery

Create a private empty repository, without pre-generated files, after reviewing the source. Example from root:

```bash
git init -b main
git add .
git commit -m "chore: initialize employee management service"
git switch -c develop
git switch -c feature/employee-api
```

The delivered files are an initial snapshot, not a fabricated history. Future changes go in focused feature commits and PRs to develop; release through main. Use `git status` before committing; make sure `.env`, `keys/` and `target/` are ignored. Add your actual remote via `git remote add origin <PRIVATE_REPOSITORY_URL>` and push the required branches. Share access privately with evaluators. See `docs/evidence/README.md` for real evidence to capture.

## 9. Design and verification limits

See `docs/architecture.md` for SOLID, transaction boundaries and tradeoffs. Source is a proposed implementation: Maven/Quarkus, Docker, MySQL, Jenkins and Sonar were not executable in the generation environment. The project must be built and verified locally before submission. No coverage percentage, deployment, scan or successful test execution is claimed. Local JWT helper and framework-free domain can be checked with JDK alone. Tests use H2 and do not substitute for the MySQL smoke test.
