# Security Design Principles

## Restaurant Management System

The following security design principles are applied to reduce security risks in the application.

| Principle | Description | Implementation |
|---|---|---|
| Least Privilege | Grant only the permissions necessary for a user's responsibilities. | ROLE_USER can read restaurant records, while ROLE_ADMIN can manage them. |
| Fail-Safe Defaults | Deny access unless it is explicitly permitted. | Protected endpoints require authentication, and administrator operations require ROLE_ADMIN. |
| Complete Mediation | Verify permissions whenever a protected resource is accessed. | Spring Security checks authentication and role permissions for protected API requests. |
| Defense in Depth | Use multiple layers of security rather than relying on a single control. | HTTPS, JWT verification, secure cookies, RBAC, input validation, CSRF protection and rate limiting. |
| Economy of Mechanism | Keep security mechanisms manageable and understandable. | Centralized SecurityConfig, reusable security filters and GlobalExceptionHandler. |
| Open Design | Security should not depend on keeping the implementation secret. | Standard algorithms such as Argon2id, AES-GCM and HS256 are used while cryptographic keys remain confidential. |
| Separation of Privilege | Require multiple independent conditions for sensitive operations. | Restaurant modification requires both valid authentication and administrator authorization. |
| Minimize Attack Surface | Reduce unnecessary exposure of application resources. | Restricted CORS origins, limited public authentication endpoints and allowed sorting fields. |
| Secure by Default | Apply secure settings without requiring users to configure them. | New accounts receive ROLE_USER, and authentication cookies use Secure, HttpOnly and SameSite=Strict. |
| Fail Securely | Handle failures without exposing sensitive information or granting unauthorized access. | Centralized error responses and rejection of invalid or expired JWTs. |
| Accountability | Record important security-related activities. | Login, authentication failures, authorization failures, validation failures and logout are recorded in application logs. |

## Implementation Limitations

These principles are applied within the scope of the current application. Complete mediation has been verified for selected endpoints, while comprehensive object-level authorization testing remains incomplete. Security logging is implemented but does not provide a tamper-resistant audit trail.

The implementation uses local HTTPS, in-memory rate limiting and in-memory token management. Additional controls would be necessary for a distributed production deployment.