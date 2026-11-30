# Architecture

REST adapter -> EmployeeQuery / EmployeeMutation -> EmployeeService -> EmployeeRepository <- persistence adapter -> Panache / Hibernate -> MySQL.

The domain and application packages contain only Java dependencies. CDI wiring is in EmployeeConfiguration. Request mapping distinguishes omitted properties from explicit nulls; only optional names can be cleared. The pure service validates the merged command and computes age through an injected UTC Clock. Write transactions are owned by the REST boundary; any other future inbound adapter must apply the same transaction policy. Persistence uses managed entities, optimistic versioning, and flush before returning. Mapping keeps API models and JPA entities separate.

## SOLID

- SRP: REST mapping, application orchestration and persistence are separated.
- OCP: add persistence implementations behind EmployeeRepository without changing the service.
- LSP: replacements must preserve repository semantics, including not-found and atomic write contracts.
- ISP: separate query and mutation ports for consumers.
- DIP: application depends on EmployeeRepository abstraction; CDI resolves infrastructure.

## Decisions

- POST accepts object or array, always returns array. Max 100 and all-or-nothing validation and transaction.
- PUT supports full or partial update as specifically requested; omitted properties are retained. Only optional names allow explicit null. No empty update.
- DELETE physically removes data; active can be changed independently. Inactive employees remain visible.
- Age is derived, not stored, and optional input is checked against birth date. No invented minimum employment age or uniqueness of names.
- Search covers first and middle names, case-insensitive substring, not SQL wildcard patterns. A contains query may scan; an index alone does not solve this. Consider full-text search only if requirements change.
- GET without parameters returns all per assessment; optional page and size (max 200) are recommended in production. No production-scale load claims.
- Optimistic locking detects concurrent writes, not stale clients across separate requests; ETags would be an extension.
- JWT verification uses RS256 public key, issuer, audience and expiration; role-based access. Local key/token helper is demo-only, not a production identity provider or OAuth authorization server.
- Health checks use SmallRye; HTTP logs allow only a sanitized correlation header and omit authorization, cookies, query and body. Requests rejected before REST may not carry correlation ID or a Problem Details body.
- H2 integration tests verify application wiring and ORM; they do not prove MySQL/Flyway compatibility. Validate with Docker and Postman.
- CI builds and scans a local image; registry and deployment require external credentials and target infrastructure. No OpenShift manifests in scope.

- Quarkus 3.40 manages JUnit 6; a standalone JUnit 5 Maven POM reuses the pure unit tests to satisfy the assessment without duplicating tests.
