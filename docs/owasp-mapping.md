# OWASP Security Mapping

## 1. Overview

This document maps the security requirements and implemented
security controls of the Restaurant Management System to:

- OWASP ASVS 5.0.0
- OWASP Top 10:2025

The mapping represents selected security controls rather
than full compliance with the OWASP standards.

## 2. OWASP ASVS Security Requirements

| ID | ASVS Reference | Security Requirement |
|---|---|---|
| SR01 | V1 - Encoding and Sanitization | Prevent injection attacks using parameterized queries. |
| SR02 | V2 - Validation and Business Logic | Validate untrusted input on the backend. |
| SR03 | V3 - Web Frontend Security | Configure secure cookies, CORS, CSRF protection and HTTP security headers. |
| SR04 | V4 - API and Web Service Security | Protect APIs and restrict excessive requests. |
| SR05 | V6 - Authentication | Implement secure password authentication and prevent brute-force attacks. |
| SR06 | V7 - Session Management | Enforce session timeout and invalidate sessions after logout. |
| SR07 | V8 - Authorization | Enforce backend access control and least privilege. |
| SR08 | V9 - Self-contained Tokens | Verify JWT signatures and expiration. |
| SR09 | V10 - OAuth and OIDC | Verify external identity credentials. |
| SR10 | V11 - Cryptography | Use secure cryptographic algorithms and protect keys. |
| SR11 | V12 - Secure Communication | Protect browser-to-server communication using HTTPS. |
| SR12 | V13 - Configuration | Protect credentials and security configuration. |
| SR13 | V14 - Data Protection | Protect sensitive stored information. |
| SR14 | V15 - Secure Coding and Architecture | Apply secure coding practices and security testing. |
| SR15 | V16 - Security Logging and Error Handling | Record security events and return safe error responses. |

## 3. ASVS Implementation Mapping

| Requirement | Implementation | Threat ID | Verification |
|---|---|---|---|
| SR01 | Spring Data JPA repository methods | T03 | SQL injection test returned HTTP 404 |
| SR02 | DTO validation and sort allowlist | T04 | Invalid rating and sort field returned HTTP 400 |
| SR03 | Secure cookies, CORS allowlist, Origin validation and security headers | T13, T14, T17 | Headers inspected and unapproved origin rejected |
| SR04 | ApiRateLimitFilter | T10 | Requests 101-105 returned HTTP 429 |
| SR05 | Argon2id and LoginRateLimitFilter | T01, T06 | Password hash inspected and excessive login attempts rejected |
| SR06 | Idle timeout and server-side token invalidation | T15, T16 | Idle session and logged-out token rejected |
| SR07 | RBAC and authentication-based account lookup | T11, T12, T20 | Unauthorized POST returned HTTP 403 |
| SR08 | JwtUtil and JWT authentication filters | T02 | Expired JWT rejected |
| SR09 | GoogleIdTokenVerifier | T19 | Google login succeeded |
| SR10 | Argon2id, AES-GCM and HS256 | T02, T06, T07 | Implementation reviewed |
| SR11 | HTTPS configuration | T18 | HTTPS connections verified locally |
| SR12 | Environment variables and Git ignore rules | T08 | Selected secrets checked against committed source |
| SR13 | Password hashing and user name encryption | T06, T07 | Stored database values inspected |
| SR14 | Centralized security controls, Semgrep and OWASP ZAP | Multiple | Security testing reports generated |
| SR15 | Application logging and GlobalExceptionHandler | T05, T09 | Security events and error responses verified |

## 4. Selected ASVS Requirement-Level Mapping

| ASVS 5.0.0 ID | Level | Control | Implementation Status |
|---|---|---|---|
| 6.3.1 | L1 | Protection against automated password attacks | Partial - IP-based login rate limiting implemented |
| 7.2.1 | L1 | Backend session token verification | Implemented |
| 7.2.2 | L1 | Dynamically generated session tokens | Implemented |
| 7.2.4 | L1 | Session token renewal and previous token termination | Partial - new JWT issued at login; previous session termination on reauthentication not verified |
| 16.2.5 | L2 | Protection of sensitive information in logs | Partial - selected secret patterns checked |
| 16.3.1 | L2 | Authentication event logging | Partial - successful and unsuccessful login events verified |
| 16.3.2 | L2 | Logging failed authorization attempts | Implemented for tested authorization failures |
| 16.3.3 | L2 | Logging security control violations | Partial - validation failures logged; complete anti-abuse logging not verified |
| 16.3.4 | L2 | Logging unexpected errors and security control failures | Partial - centralized exception logging implemented |

The requirement-level mapping covers selected controls.
It does not establish full ASVS Level 1 or Level 2 compliance.

## 5. OWASP Top 10:2025 Mapping

| Category | Security Risk | Implemented Controls | Status |
|---|---|---|---|
| A01:2025 | Broken Access Control | RBAC, backend authorization, authenticated account lookup, CSRF protection | Partial |
| A02:2025 | Security Misconfiguration | Explicit CORS origin, secure cookies, security headers, environment variables | Partial |
| A03:2025 | Software Supply Chain Failures | No dedicated supply chain security verification | Not verified |
| A04:2025 | Cryptographic Failures | HTTPS, Argon2id, AES-GCM and signed JWT | Partial |
| A05:2025 | Injection | Spring Data JPA, DTO validation and sort allowlist | Mitigated in tested cases |
| A06:2025 | Insecure Design | Threat modeling, least privilege, defense in depth and rate limiting | Partial |
| A07:2025 | Authentication Failures | Password authentication, Google OIDC, rate limiting, JWT expiration and idle timeout | Partial |
| A08:2025 | Software or Data Integrity Failures | JWT signature verification and Google ID token verification | Partial |
| A09:2025 | Security Logging and Alerting Failures | Authentication, authorization, validation and logout logging | Partial |
| A10:2025 | Mishandling of Exceptional Conditions | GlobalExceptionHandler, safe error responses and invalid token rejection | Mitigated in tested cases |

## 6. Advanced Security Features

| Feature | Implementation | Verification |
|---|---|---|
| Login rate limiting | Five attempts per IP address per 60 seconds | Attempts 6 and 7 returned HTTP 429 |
| Backend API rate limiting | 100 authenticated restaurant API requests per user per 60 seconds | Requests 101-105 returned HTTP 429 |
| Login idle timeout | 15-minute inactivity timeout | Tested using a temporary 30-second timeout |
| JWT expiration and management | One-hour expiration, signature verification and server-side invalidation | Expired token and token replay after logout returned HTTP 401 |

## 7. Remaining Security Gaps

- Multi-factor authentication is not implemented.
- Compromised password checking is not implemented.
- Comprehensive Content Security Policy is not implemented.
- Dedicated software supply chain verification is not performed.
- Distributed rate limiting is not implemented.
- Persistent token management is not implemented.
- Centralized security monitoring and alerting are not implemented.
- Comprehensive authenticated DAST is not performed.
- Comprehensive object-level authorization testing is not verified.
- Production HTTPS and deployment security are not verified.

## 8. Security Assessment Summary

The application implements selected controls from OWASP
ASVS and addresses multiple OWASP Top 10 security risks.

Security controls have been evaluated through source code
review, manual security testing, Semgrep SAST and OWASP
ZAP baseline DAST.

The results demonstrate the effectiveness of selected
controls within the tested scenarios. They do not establish
complete OWASP compliance or guarantee that the application
is free from vulnerabilities.

## 9. References

- OWASP ASVS 5.0.0:
  https://owasp.org/www-project-application-security-verification-standard/

- OWASP ASVS Requirement Definitions:
  https://github.com/OWASP/ASVS/tree/v5.0.0

- OWASP Top 10:2025:
  https://owasp.org/Top10/2025/