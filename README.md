# Restaurant Management System — Secure Web Application

## 1. Project Overview

The Restaurant Management System is a secure web application
that allows authenticated users to view and search restaurant
information. Administrators can create, update and delete
restaurant records.

The project implements security features from Security Labs
1–9, selected OWASP ASVS requirements, OWASP Top 10
mitigations and four advanced security features.

## 2. Technology Stack

| Component | Technology |
|---|---|
| Frontend | React, Vite |
| Backend | Java 21, Spring Boot, Maven |
| Database | PostgreSQL, H2 (test) |
| Authentication | Password authentication, JWT, Google OIDC |
| Authorization | Role-Based Access Control (RBAC) |
| Password Hashing | Argon2id |
| Data Encryption | AES-GCM |
| Secure Communication | HTTPS |
| SAST | Semgrep |
| DAST | OWASP ZAP |

## 3. Functional Features

- User registration
- Username and password authentication
- Google Sign-In
- View restaurant records
- Search restaurants by ID, name and location
- Pagination and sorting
- Create, update and delete restaurants (ADMIN only)
- View authenticated account information
- Logout

### User Roles

| Operation | USER | ADMIN |
|---|---|---|
| View restaurants | Yes | Yes |
| Search restaurants | Yes | Yes |
| Create restaurants | No | Yes |
| Update restaurants | No | Yes |
| Delete restaurants | No | Yes |

## 4. Installation and Setup

### 4.1 Prerequisites

Install the following software:

- Java 21 or compatible JDK
- Maven
- Node.js 22
- Docker Desktop
- mkcert

On macOS:

```bash
brew install maven mkcert nss
```

Start Docker Desktop before continuing.

### 4.2 Clone the Repository

```bash
git clone https://github.com/Natcha-limsuwan/restaurant-project.git
cd restaurant-project
```

Access to the private repository is required.

### 4.3 Start PostgreSQL

```bash
docker run --name postgres_restaurant \
  -e POSTGRES_USER=manager \
  -e POSTGRES_PASSWORD=your_local_password \
  -p 5432:5432 \
  -d postgres
```

Replace `your_local_password` with your own database password.

If the container already exists, start it using:

```bash
docker start postgres_restaurant
```

### 4.4 Configure Backend Environment Variables

```bash
cd backend
cp .env.example .env
```

Configure the database credentials in `.env` to match
the PostgreSQL container.

Generate two different secret keys:

```bash
openssl rand -base64 32
openssl rand -base64 32
```

Use the generated values for:

- JWT_SECRET
- DB_SECRET

Keep DB_SECRET stable to preserve access to encrypted data.

Never commit the actual `.env` file or secret keys.

### 4.5 Configure HTTPS

From the backend directory:

```bash
mkcert -install
mkcert -pkcs12 localhost
mv localhost.p12 keystore.p12
```

The local development keystore uses the default
password `changeit`.

### 4.6 Start Backend

```bash
mvn spring-boot:run
```

Backend URL:

https://localhost:8443

Alternatively, run with the H2 test profile:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=test
```

The required keys and HTTPS certificate must still be configured.

### 4.7 Start Frontend

Open another terminal from the project root:

```bash
cd frontend
npm install
npm run dev
```

Frontend URL:

https://localhost:3001

Registration URL:

https://localhost:3001/register

### 4.8 Register a User

Registration requirements:

- Username: 4–100 characters
- Password: 8–128 characters
- Name: English letters only, maximum 100 characters

New accounts receive ROLE_USER by default.

### 4.9 Create a Test Administrator

Register a local account named `boss` first.

Open PostgreSQL:

```bash
docker exec -it postgres_restaurant \
  psql -U manager -d postgres
```

Run:

```sql
UPDATE user_info
SET role = 'ROLE_ADMIN'
WHERE username = 'boss';
```

Exit PostgreSQL:

```text
\q
```

Log out and log in again to use the administrator account.

This operation is intended for local development and testing.

### 4.10 Configure Google Sign-In

1. Create a Web OAuth client in Google Cloud.
2. Configure the OAuth consent screen.
3. Use Internal audience if required by the KU organization.
4. Add the following authorized JavaScript origin:

   https://localhost:3001

5. Configure GOOGLE_CLIENT_ID in backend/.env.
6. Configure VITE_GOOGLE_CLIENT_ID in frontend/.env.
7. Restart both backend and frontend.

The application verifies Google ID tokens on the backend.
A Google client secret is not required for this ID-token flow.

## 5. Implemented Security Features

| Security Feature | Implementation |
|---|---|
| Password Authentication | Argon2id password hashing |
| Social SSO | Google ID token verification |
| Authorization | Backend RBAC |
| Account Access Control | Authentication-based account lookup |
| Input Validation | DTO validation |
| SQL Injection Protection | Spring Data JPA repository methods |
| Sort Injection Protection | Explicit sort field allowlist |
| Environment Variables | External credentials and secret keys |
| CORS | Explicit allowed frontend origin |
| CSRF Protection | SameSite cookies and Origin validation |
| Error Handling | GlobalExceptionHandler |
| Security Logging | Authentication, authorization and validation events |
| Data Encryption | AES-GCM encryption of user names |
| HTTPS | Local TLS certificates |
| Secure Cookies | HttpOnly, Secure, SameSite=Strict, __Host-token |
| HTTP Security Headers | Spring Security and Vite headers |
| Pagination | Bounded page size and validated page index |
| JWT Management | Signature verification and token invalidation |

## 6. Advanced Security Features

### 6.1 Login Rate Limiting

- Maximum five password login attempts per IP address.
- Fixed window of 60 seconds.
- Excessive attempts return HTTP 429.
- Requests are allowed again after the window resets.

Implementation: LoginRateLimitFilter.java

### 6.2 Backend API Rate Limiting

- Maximum 100 authenticated restaurant API requests
  per user within a 60-second fixed window.
- Excessive requests return HTTP 429.

Implementation: ApiRateLimitFilter.java

### 6.3 Login Idle Timeout

- Sessions expire after 15 minutes of inactivity.
- Activity timestamps are maintained on the backend.
- Inactive sessions require reauthentication.

Implementation: JwtUtil.java

### 6.4 JWT Expiration and Management

- JWT expiration is configured to one hour.
- JWT signatures and expiration are verified.
- Tokens are invalidated on logout.
- Reusing an invalidated token returns HTTP 401.

Implementation: JwtUtil.java

## 7. Security Testing

### 7.1 Manual Security Testing Results

| Test | Observed Result | Status |
|---|---|---|
| Password login | Successful authentication | PASS |
| Invalid password | HTTP 401 | PASS |
| Google login | Successful authentication | PASS |
| Unauthorized restaurant creation | HTTP 403 | PASS |
| Invalid restaurant rating | HTTP 400 | PASS |
| SQL injection search test | HTTP 404 | PASS |
| Invalid sort field | HTTP 400 | PASS |
| Unapproved CORS origin | HTTP 403 | PASS |
| Login rate limiting | Attempts 6–7 returned HTTP 429 | PASS |
| API rate limiting | Requests 101–105 returned HTTP 429 | PASS |
| Idle timeout | Inactive session rejected | PASS |
| JWT expiration | ExpiredJwtException and HTTP 401 | PASS |
| Token replay after logout | HTTP 401 | PASS |
| Account parameter manipulation | Returned authenticated identity only | PASS |
| Security logging | Six event categories verified | PASS |
| Sensitive data in logs | No matches for selected secret patterns | PASS |
| HTTP security headers | Headers inspected in browser | PASS |

The idle timeout and JWT expiration tests used temporary
shorter timeout values. Normal configuration was restored
after testing.

These results apply only to the tested scenarios.

### 7.2 SAST — Semgrep

Final scan results:

| Metric | Result |
|---|---|
| Files scanned | 36 |
| Rules executed | 74 |
| Findings | 0 |
| Errors | 0 |

Report:

[Final Semgrep Report](reports/semgrep-final-report.json)

### 7.3 DAST — OWASP ZAP

| Scan | PASS | WARN | FAIL |
|---|---:|---:|---:|
| Frontend before header improvements | 57 | 11 | 0 |
| Frontend after header improvements | 61 | 7 | 0 |
| Backend final baseline | 67 | 1 | 0 |

Reports:

- [Frontend Initial Report](reports/zap-frontend-report.html)
- [Frontend Improved Report](reports/zap-frontend-after-report.html)
- [Backend Final Report](reports/zap-backend-final-report.html)

The backend warning concerns non-storable content.
The backend baseline scan was unauthenticated and
protected endpoints returned HTTP 401.

ZAP baseline scans are passive and do not establish
comprehensive security coverage.

## 8. Security Documentation

- [Threat Modeling](docs/threat-modeling.md)
- [Security Design Principles](docs/security-design-principles.md)
- [OWASP ASVS and Top 10 Mapping](docs/owasp-mapping.md)

The threat model contains 20 identified threats,
risk priorities and a mitigation implementation checklist.

## 9. Project Structure

```text
restaurant-project/
├── backend/
├── frontend/
├── docs/
│   ├── threat-modeling.md
│   ├── security-design-principles.md
│   └── owasp-mapping.md
├── reports/
│   ├── Semgrep reports
│   └── OWASP ZAP reports
├── .gitignore
└── README.md
```

## 10. Security Limitations

- Rate limiting and token management use in-memory storage.
- Restarting the backend invalidates existing sessions.
- Distributed rate limiting is not implemented.
- Multi-factor authentication is not implemented.
- Compromised password checking is not implemented.
- Database-wide Transparent Data Encryption is not enabled.
- Only selected sensitive database fields are encrypted.
- Comprehensive Content Security Policy is not implemented.
- Comprehensive authenticated DAST is not performed.
- Complete object-level authorization testing is not verified.
- Centralized security alerting is not implemented.
- Frontend security headers are configured for the Vite
  development server.
- Production deployment security has not been verified.
- Full automated integration test coverage is not established.

Restaurant records are shared application data rather than
individually owned resources.

The project implements selected OWASP ASVS controls but
does not claim full ASVS compliance.

Zero SAST findings and zero DAST failures do not guarantee
that the application is free from vulnerabilities.

## 11. Secret Management

Do not commit:

- .env files
- Database credentials
- JWT signing secrets
- Database encryption keys
- Private keys and local TLS keystores
- Application logs
- Authentication tokens

Use local environment configuration and keep sensitive
information outside version control.

## 12. References

- OWASP ASVS:
  https://owasp.org/www-project-application-security-verification-standard/

- OWASP Top 10:
  https://owasp.org/Top10/2025/

- Semgrep:
  https://semgrep.dev/

- OWASP ZAP:
  https://www.zaproxy.org/