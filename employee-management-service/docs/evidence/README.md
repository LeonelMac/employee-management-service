# Evidence checklist

Capture real results after running locally. Do not present this list as execution evidence.

1. `java -version` and `mvn -version` showing JDK 17.
2. `mvn clean verify` summary and JaCoCo HTML report.
3. `docker compose ps` and Flyway migration from startup logs.
4. Swagger UI in dev mode.
5. Postman runner results including 201, 200, 204, 400, 401, 403, 404.
6. Health endpoint UP and correlation ID in response and logs.
7. Docker full startup, if tested.
8. Jenkins pipeline and SonarQube quality gate, if actually configured and executed.

Redact tokens, credentials and personal data from screenshots. Use fictional records.
