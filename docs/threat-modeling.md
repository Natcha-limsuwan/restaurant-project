# Threat Modeling — Restaurant Management System

## 1. System Overview

The Restaurant Management System is a web application that allows authenticated users to view and search restaurant information. Administrators can additionally create, update, and delete restaurant records.

### System Components

- React frontend with HTTPS
- Spring Boot REST API with HTTPS
- PostgreSQL database
- Google Identity Provider
- JWT-based authentication
- Role-Based Access Control (RBAC)

### Data Flow Diagram

```mermaid
flowchart TD
    U[User / Admin]
    F[React Frontend]
    B[Spring Boot Backend]
    G[Google Identity Provider]
    D[(PostgreSQL Database)]
    L[(Application Logs)]

    U <-->|HTTPS| F
    F <-->|HTTPS / REST API / JWT Cookie| B
    F <-->|Google Sign-In| G
    B -->|Google ID Token Verification| G
    B <-->|JPA / JDBC| D
    B -->|Security Events| L
```

### Trust Boundaries

- TB1: User browser and web application
- TB2: Frontend and backend API
- TB3: Backend and database
- TB4: Application and external Google Identity Provider

## 2. Asset Identification

| ID | Asset | Security Objective |
|---|---|---|
| A01 | User credentials | Confidentiality |
| A02 | Personal information | Confidentiality and integrity |
| A03 | JWT and session data | Confidentiality and integrity |
| A04 | Restaurant records | Integrity and availability |
| A05 | Application secrets | Confidentiality |
| A06 | Security logs | Confidentiality and integrity |
| A07 | Application services | Availability |

## 3. Threat Modeling Methodology

The STRIDE methodology is used to identify security threats.

| Category | Description |
|---|---|
| Spoofing | Impersonating another user |
| Tampering | Unauthorized modification of data |
| Repudiation | Denying responsibility for an action |
| Information Disclosure | Unauthorized exposure of information |
| Denial of Service | Disruption of application availability |
| Elevation of Privilege | Obtaining unauthorized permissions |

## 4. Risk Assessment

Risk is evaluated using likelihood and impact.

Risk Score = Likelihood × Impact

### Likelihood and Impact

| Value | Likelihood | Impact |
|---|---|---|
| 1 | Low | Minor consequences |
| 2 | Medium | Moderate consequences |
| 3 | High | Severe consequences |

### Risk Matrix

| Likelihood / Impact | 1 (Low) | 2 (Medium) | 3 (High) |
|---|---|---|---|
| 1 (Low) | 1 - Low | 2 - Low | 3 - Medium |
| 2 (Medium) | 2 - Low | 4 - Medium | 6 - High |
| 3 (High) | 3 - Medium | 6 - High | 9 - High |

### Risk Priority

| Score | Priority |
|---|---|
| 1–2 | Low |
| 3–4 | Medium |
| 6–9 | High |

The scores represent estimated risks before mitigation. High-priority threats should receive mitigation before medium- and low-priority threats.

## 5. Threat Identification and Mitigation

| ID | STRIDE | Threat | Likelihood | Impact | Score | Priority | Mitigation |
|---|---|---|---:|---:|---:|---|---|
| T01 | S | Password guessing and brute-force attacks | 3 | 3 | 9 | High | Login rate limiting |
| T02 | S | Forged or stolen JWT | 3 | 3 | 9 | High | JWT signature verification, HTTPS, secure cookies and expiration |
| T03 | T | SQL injection | 3 | 3 | 9 | High | Spring Data JPA and input validation |
| T04 | T | Invalid or manipulated restaurant data | 3 | 2 | 6 | High | DTO validation and sort allowlist |
| T05 | R | Users denying security-related actions | 2 | 2 | 4 | Medium | Security event logging |
| T06 | I | Exposure of stored passwords | 2 | 3 | 6 | High | Argon2id password hashing |
| T07 | I | Exposure of personal information | 2 | 3 | 6 | High | AES-GCM encryption of user names |
| T08 | I | Exposure of application secrets | 2 | 3 | 6 | High | Environment variables and Git ignore rules |
| T09 | I | Sensitive information in error responses | 2 | 2 | 4 | Medium | Global exception handling |
| T10 | D | Excessive API requests | 3 | 2 | 6 | High | Backend API rate limiting |
| T11 | E | Regular users performing administrator operations | 3 | 3 | 9 | High | Backend RBAC |
| T12 | E | Privilege escalation during registration | 2 | 3 | 6 | High | Server-controlled default role |
| T13 | I | Unauthorized cross-origin response access | 2 | 3 | 6 | High | Explicit CORS origin allowlist |
| T14 | T | Cross-Site Request Forgery (CSRF) | 2 | 3 | 6 | High | SameSite cookies and Origin validation |
| T15 | S | Reuse of JWT after logout | 2 | 3 | 6 | High | Server-side token invalidation |
| T16 | S | Unauthorized use of inactive sessions | 2 | 3 | 6 | High | Session idle timeout |
| T17 | T | Clickjacking | 2 | 2 | 4 | Medium | X-Frame-Options: DENY |
| T18 | I | Interception of network traffic | 2 | 3 | 6 | High | HTTPS |
| T19 | S | Forged Google identity credentials | 2 | 3 | 6 | High | Google ID token verification |
| T20 | I | Unauthorized access to another user's account information | 2 | 3 | 6 | High | Authentication-based account lookup |

## 6. Mitigation Implementation Checklist

| ID | Implementation | Status | Verification |
|---|---|---|---|
| T01 | LoginRateLimitFilter | Implemented | Attempts 6 and 7 returned HTTP 429 |
| T02 | JwtUtil and secure authentication cookie | Implemented | Invalid and expired tokens rejected |
| T03 | RestaurantRepository | Implemented | SQL injection test returned HTTP 404 |
| T04 | RestaurantRequest and RestaurantController | Implemented | Invalid rating and sort field returned HTTP 400 |
| T05 | Application security logging | Partial | Six security event categories verified; complete audit trail not implemented |
| T06 | Argon2PasswordEncoder | Implemented | Password hash inspected in database |
| T07 | AttributeEncryptor | Implemented | Encrypted user name inspected in database |
| T08 | Environment variables and .gitignore | Implemented | Selected secret values checked against committed source |
| T09 | GlobalExceptionHandler | Implemented | HTTP 400, 401, 403 and 404 responses verified |
| T10 | ApiRateLimitFilter | Implemented | Requests 101–105 returned HTTP 429 |
| T11 | SecurityConfig | Implemented | Regular user POST request returned HTTP 403 |
| T12 | UserService | Implemented | Default ROLE_USER assignment reviewed |
| T13 | CORS configuration | Implemented | Unapproved origin rejected |
| T14 | CsrfOriginFilter and SameSite cookie | Implemented | Configuration reviewed; dedicated CSRF attack test pending |
| T15 | JwtUtil token invalidation | Implemented | Replayed token returned HTTP 401 after logout |
| T16 | JwtUtil idle timeout | Implemented | Timeout verified using a temporary 30-second setting |
| T17 | Spring Security and Vite headers | Implemented | Response headers inspected |
| T18 | HTTPS configuration | Implemented | HTTPS connections verified locally |
| T19 | GoogleIdTokenVerifier | Implemented | Successful Google login verified; forged token test pending |
| T20 | Authentication-based /api/auth/me | Partial | Modified username parameter did not change returned identity |

### Implementation Summary

| Status | Number of Threats |
|---|---:|
| Implemented | 18 |
| Partially mitigated | 2 |
| Total | 20 |

The implementation status describes the presence of the selected security controls. It does not indicate that every possible attack has been tested or prevented.

## 7. Remaining Risks and Limitations

| Risk or Control | Status |
|---|---|
| Distributed rate limiting | Not implemented |
| Persistent session and token management | Not implemented |
| Database-wide Transparent Data Encryption | Not implemented |
| Multi-factor authentication | Not implemented |
| Comprehensive Content Security Policy | Not implemented |
| Comprehensive authenticated DAST | Not performed |
| Complete object-level authorization testing | Not verified |
| Tamper-resistant centralized audit logging | Not implemented |

Restaurant records are shared application data rather than individually owned resources. The application enforces role-based permissions and restricts the account information endpoint to the authenticated identity. However, comprehensive object-level authorization has not been demonstrated.

Login rate limiting allows five password login attempts per IP address within a 60-second fixed window. Backend API rate limiting allows 100 authenticated restaurant API requests per user within a 60-second fixed window.

JWT expiration is configured to one hour, while the session idle timeout is configured to 15 minutes. Rate limiting and token management use in-memory storage and are intended for a single-server environment.

The frontend security headers are configured through the Vite development server. Equivalent production web server configuration would be required for deployment.

The final Semgrep scan reported zero findings and zero errors within the selected ruleset. OWASP ZAP baseline scans reported zero failures but retained warnings. These scans do not guarantee the absence of vulnerabilities.

The threat model is a retrospective assessment of the implemented system. Risk ratings are estimated rather than measured, and successful security tests do not guarantee the absence of vulnerabilities.