# Security Audit - RAM Voix Client

Date: 2026-07-20

## 1. Executive Summary

Security hardening was performed on the existing RAM Voix Client Spring Boot application. The pass removed hardcoded credentials from active configuration and Java code, added server-side rate limiting, strengthened Spring Security headers/session/logout behavior, added server-side validation, added safe error pages, and introduced security-focused automated tests.

The application is materially safer than before, but this is not a guarantee that no vulnerabilities remain. Production deployment still requires environment configuration, least-privilege database credentials, secret rotation, HTTPS, and ongoing dependency scanning.

## 2. Scope Reviewed

Reviewed:

- Spring Boot configuration
- Spring Security configuration
- Authentication success/failure flow
- Data initialization
- Controllers
- Services
- JPA entities and repositories
- Thymeleaf templates
- Static JavaScript/CSS
- README and Git ignore rules
- Maven dependencies and test setup

No upload feature, JSON API, custom SQL query, or native query was found in the current codebase.

## 3. Files And Modules Inspected

- `pom.xml`
- `.gitignore`
- `README.md`
- `src/main/resources/application.properties`
- `src/main/java/com/ram/voixclient/**`
- `src/main/resources/templates/**`
- `src/main/resources/static/**`

## 4. Vulnerabilities Found

### Critical - Hardcoded PostgreSQL Password

OWASP: A07 Identification and Authentication Failures, A05 Security Misconfiguration.

Evidence: `src/main/resources/application.properties`, variable `spring.datasource.password`, contained a hardcoded value. The value is redacted here.

Fix applied: Replaced with `spring.datasource.password=${DB_PASSWORD}`. Added `.env.example` with placeholder-only values. Updated `.gitignore`.

Remaining risk: If this value was ever committed or shared, it must be rotated. Removing it from the latest file does not remove it from Git history.

### Critical - Hardcoded Initial Administrator Password

OWASP: A07 Identification and Authentication Failures.

Evidence: `src/main/java/com/ram/voixclient/config/DataInitializer.java`, admin password assignment, contained a hardcoded value. The value is redacted here.

Fix applied: Admin initialization now reads `ADMIN_EMAIL` and `ADMIN_INITIAL_PASSWORD` from environment configuration only when `ADMIN_INITIALIZATION_ENABLED=true`. Existing admin users are not overwritten.

Remaining risk: The previous initial admin password must be rotated wherever it was used.

### High - Missing Login Rate Limiting

OWASP: A07 Identification and Authentication Failures.

Evidence: Login route had no server-side failed-attempt limit.

Fix applied: Added strict rate limiting for `/login` using normalized email + client IP. The 6th failed attempt after 5 failures is blocked with HTTP 429 and `Retry-After`.

Remaining risk: In-memory rate limiting does not survive application restarts and is not shared across multiple instances. Production clusters should use Redis or another shared store.

### High - Missing Write Endpoint Rate Limiting

OWASP: A04 Insecure Design.

Evidence: Registration, votes, idea submission, and admin write actions had no server-side rate limit.

Fix applied: Added configurable rate limits for registration, client write endpoints, votes, and admin write endpoints.

Remaining risk: Limits should be tuned after observing production traffic.

### Medium - Insufficient Server-Side Validation

OWASP: A03 Injection, A04 Insecure Design.

Evidence: Some controllers accepted raw `@RequestParam` values without DTO-level validation.

Fix applied: Added validated form DTOs, positive ID checks, max lengths, email normalization, and service-layer validation.

Remaining risk: Additional modules not currently exposed in the UI, such as flight information and reviews, will need controller-level validation if activated later.

### Medium - Security Headers Not Explicitly Configured

OWASP: A05 Security Misconfiguration.

Evidence: CSP, Referrer-Policy, Permissions-Policy and frame protections were not explicitly configured.

Fix applied: Added Content-Security-Policy, nosniff, Referrer-Policy, X-Frame-Options DENY, and Permissions-Policy.

Remaining risk: HSTS is disabled in local HTTP configuration and should be enabled only behind production HTTPS.

### Medium - Production Error Details Needed Explicit Hardening

OWASP: A05 Security Misconfiguration.

Evidence: Error handling did not include custom safe pages for common errors.

Fix applied: Added safe pages for 400, 403, 404, 429, and 500, and disabled stack/message exposure through server error properties.

Remaining risk: Operational logs may still contain framework-level SQL constraint names during local test failures; production logging should be reviewed and tuned.

### Low - README Exposed Insecure Local Credentials

OWASP: A05 Security Misconfiguration.

Evidence: README documented concrete local database/admin credentials. Values are redacted here.

Fix applied: README now documents environment variables and placeholders only.

Remaining risk: Prior copies of documentation must be checked if shared.

### Informational - No Custom SQL Concatenation Found

OWASP: A03 Injection.

Evidence: Repositories use Spring Data JPA derived queries. No `@Query`, native SQL, `EntityManager`, or `JdbcTemplate` usage was found.

Fix applied: No code fix required.

Remaining risk: Future custom queries must avoid user-input concatenation.

## 5. Fixes Applied

- Replaced DB URL, username, and password with environment placeholders.
- Disabled SQL logging by default.
- Disabled detailed error output.
- Added `.env.example` with placeholders only.
- Expanded `.gitignore` for local secrets and logs.
- Removed hardcoded admin password from Java code.
- Added configurable admin initialization.
- Added in-memory rate limiting for login and sensitive POST routes.
- Added `Retry-After` response header on limit blocks.
- Added login success reset and failure tracking.
- Added Spring Security headers and secure session/logout settings.
- Added validation DTOs for registration, idea submission, votes, admin category and prohibited-word forms.
- Added input normalization helpers.
- Added safe error templates.
- Added H2-backed security tests.

## 6. Remaining Risks

- In-memory rate limiting should be replaced with distributed storage for multi-instance production deployments.
- No full OWASP Dependency-Check scan was completed in this pass.
- No full browser/manual penetration test was completed.
- No Git history rewrite was performed.
- Existing PostgreSQL schema may need migration if production uses `JPA_DDL_AUTO=validate`.
- Modules `Avis`, `Notification`, and `InformationVol` are not fully exposed in the UI and need fresh review when enabled.

## 7. Manual Actions Required

1. Rotate any credentials that were previously hardcoded.
2. Configure all required environment variables.
3. Create a least-privilege PostgreSQL user.
4. Use HTTPS in production.
5. Set `SECURE_COOKIES=true` in production HTTPS.
6. Decide on a migration tool such as Flyway or Liquibase.
7. Run a dependency vulnerability scan in CI.
8. Review Git history if the project will be published.

## 8. Environment Variables Required

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `ADMIN_INITIALIZATION_ENABLED`
- `ADMIN_EMAIL`
- `ADMIN_INITIAL_PASSWORD`
- `RATE_LIMIT_LOGIN_MAX_ATTEMPTS`
- `RATE_LIMIT_LOGIN_WINDOW_MINUTES`
- `RATE_LIMIT_REGISTRATION_MAX_ATTEMPTS`
- `RATE_LIMIT_REGISTRATION_WINDOW_MINUTES`
- `RATE_LIMIT_WRITE_MAX_ATTEMPTS`
- `RATE_LIMIT_WRITE_WINDOW_MINUTES`
- `RATE_LIMIT_ADMIN_MAX_ATTEMPTS`
- `RATE_LIMIT_ADMIN_WINDOW_MINUTES`
- `SECURE_COOKIES`
- `SESSION_TIMEOUT`

## 9. Production Deployment Recommendations

- Use a dedicated PostgreSQL user with only required privileges.
- Keep `spring.jpa.show-sql=false`.
- Prefer schema migrations over Hibernate `update`.
- Enable HTTPS and secure cookies.
- Put rate limiting behind a shared backing store if the app scales horizontally.
- Store secrets in the deployment platform secret manager.
- Monitor authentication failures and rate-limit blocks.

## 10. Dependency Scan Results

Manual dependency review was performed from `pom.xml`, and `mvn dependency:tree -Dscope=runtime` completed successfully. Runtime dependencies are standard Spring Boot 3.3.5 starters, Spring Security 6.3.4, Hibernate 6.5.3.Final, Thymeleaf 3.1.2, PostgreSQL JDBC 42.7.4, and Lombok.

Automated OWASP Dependency-Check was not run in this pass. This remains a required production/CI action.

## 11. Test Results

`mvn test` passed after hardening. `mvn clean verify` also passed.

Covered by automated tests:

- five failed login attempts allowed
- next login attempt blocked
- Retry-After header on rate-limit block
- successful login behavior
- rate limit expiry/reset in unit test
- CSRF rejection
- CLIENT denied from ADMIN endpoint
- protected vote endpoint rate-limited

## 12. Final Security Checklist

- [x] Hardcoded DB password removed from active config
- [x] Hardcoded admin password removed from Java code
- [x] Admin password BCrypt hashing preserved
- [x] CSRF remains enabled
- [x] Login rate limiting added
- [x] Sensitive write endpoint rate limiting added
- [x] Thymeleaf escaping preserved
- [x] No `th:utext` found
- [x] No unsafe JavaScript `innerHTML` found
- [x] Security headers configured
- [x] Safe error pages added
- [x] Tests added and passing for selected security behavior
- [ ] Production HTTPS/HSTS configured in infrastructure
- [ ] Distributed rate-limit store configured for multi-instance deployments
- [ ] Dependency vulnerability scan completed
- [ ] Historical secrets rotated and Git history reviewed
