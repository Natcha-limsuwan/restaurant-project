# Restaurant Application — Security Labs 1–9

## Project Overview

A restaurant management web application developed for Software Development Security Labs 1–9.

Authenticated users can view and search restaurant information. Administrators can create, update and delete restaurant records.

## Technology Stack

- Java 21
- Spring Boot
- Maven
- PostgreSQL (development)
- H2 (test)
- React and Vite
- JWT Authentication
- Google Identity Services

## Setup (macOS)

### 1. Prerequisites

Install Java 21, Maven, Node.js 22, Docker Desktop and mkcert.

```bash
brew install maven mkcert nss
```

Start Docker Desktop before running the application.

### 2. Start PostgreSQL

```bash
docker run --name postgres_restaurant \
  -e POSTGRES_USER=manager \
  -e POSTGRES_PASSWORD=your_local_password \
  -p 5432:5432 \
  -d postgres
```

Replace `your_local_password` with your own database password.

If the container already exists:

```bash
docker start postgres_restaurant
```

### 3. Configure Backend

```bash
cd backend
cp .env.example .env
```

Configure the database credentials in `.env` to match the PostgreSQL container.

Generate two different secret keys:

```bash
openssl rand -base64 32
openssl rand -base64 32
```

Set the generated values for:

- JWT_SECRET
- DB_SECRET

Keep DB_SECRET stable across restarts to preserve access to encrypted data.

### 4. Configure HTTPS

```bash
mkcert -install
mkcert -pkcs12 localhost
mv localhost.p12 keystore.p12
```

The default local development keystore password is `changeit`.

### 5. Run Backend

```bash
mvn spring-boot:run
```

Backend URL:

https://localhost:8443

Alternatively, use the H2 test profile:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=test
```

The required keys and HTTPS certificate must still be configured.

### 6. Run Frontend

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

### 7. Register a User

Registration requirements:

- Name: English letters only, maximum 100 characters
- Username: 4–100 characters
- Password: 8–128 characters

New users receive ROLE_USER by default.

### 8. Create an Administrator

Register a local account named `boss` first.

Open PostgreSQL:

```bash
docker exec -it postgres_restaurant psql -U manager -d postgres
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

Log out and log in again.

This operation is intended for local development and testing.

### 9. Configure Google Sign-In

1. Create a Web OAuth client in Google Cloud.
2. Configure the OAuth consent screen.
3. Set the audience to Internal if required by the KU organization.
4. Add https://localhost:3001 as an authorized JavaScript origin.
5. Set GOOGLE_CLIENT_ID in backend/.env.
6. Set VITE_GOOGLE_CLIENT_ID in frontend/.env.
7. Restart both backend and frontend.

The backend verifies Google ID tokens and issues a local JWT authentication cookie.

No Google client secret is required for this ID-token flow.

## Functional Features

- User registration
- Username and password login
- Google Sign-In
- View restaurant records
- Search restaurants by ID, name and location
- Pagination and sorting
- Create, update and delete restaurants
- Logout

### User Roles

| Operation | ROLE_USER | ROLE_ADMIN |
|---|---|---|
| View restaurants | Yes | Yes |
| Search restaurants | Yes | Yes |
| Create restaurants | No | Yes |
| Update restaurants | No | Yes |
| Delete restaurants | No | Yes |

## Lab Coverage

### Lab 1 — REST API

- Restaurant CRUD operations
- Search by ID, name and location
- JPA entities and repositories

### Lab 2 — Authentication

- UUID identifiers
- Data Transfer Objects (DTOs)
- Argon2id password hashing
- JWT authentication
- JWT signature and expiration verification
- JWT authentication filter

### Lab 3 — Authorization

- Role-Based Access Control (RBAC)
- ROLE_USER for reading restaurant records
- ROLE_ADMIN for managing restaurant records
- PostgreSQL and H2 database profiles

### Lab 4 — Input Validation and Error Handling

- Backend DTO validation
- Restaurant rating validation
- Username and password validation
- Centralized exception handling
- Appropriate HTTP error responses
- Duplicate username handling with EntityExistsException

### Lab 5 — Logging

- Successful and unsuccessful authentication events
- Roles of authenticated users
- Authorization failures
- Input validation failures
- Unexpected application errors
- Logout events

Passwords and authentication tokens are not intentionally written to application logs.

### Lab 6 — Pagination

- Zero-based page index
- Configurable page size
- Maximum page size of 100
- Validated pagination parameters
- Explicit sorting field allowlist

### Lab 7 — Database Encryption

- Application-level AES-GCM encryption of user names
- Random initialization vectors
- Database encryption key configured through environment variables
- Argon2id password hashing

Database-wide Transparent Data Encryption (TDE) is not enabled.

### Lab 8 — Frontend Security

- React frontend
- HTTPS communication
- Explicit CORS origin configuration
- Credentialed requests
- Secure authentication cookie
- HttpOnly
- Secure
- SameSite=Strict
- __Host-token cookie
- Origin validation for CSRF protection
- Authenticated account information endpoint
- Logout with server-side token invalidation
- HTTP security headers

### Lab 9 — Google Authentication

- Google Identity Services
- Backend Google ID token verification
- Google account identification using verified subject
- Local JWT authentication cookie
- Default ROLE_USER assignment

## Additional Exception Handling and Logging

### JwtUtil

JWT parsing and validation exceptions are propagated instead of being silently ignored.

### JwtAuthFilter

Authentication exceptions are delegated through HandlerExceptionResolver to centralized exception handling.

The security context is cleared when authentication fails.

### GlobalExceptionHandler

Handles authentication, authorization, validation and application exceptions using appropriate HTTP status codes.

### Authorization Logging

Successful password and Google authentication events include the authenticated user's roles.

Authorization failures are also logged.

### Duplicate Username Handling

UserService throws EntityExistsException when an existing username is detected.

GlobalExceptionHandler handles the exception and returns HTTP 400.

## Manual Verification Checklist

| Test | Expected Result |
|---|---|
| Invalid registration input | HTTP 400 |
| Duplicate username | HTTP 400 |
| Valid registration | HTTP 200 |
| Invalid password | HTTP 401 |
| Valid login | Authentication cookie issued |
| Authenticated account information | Username and roles returned |
| USER reads restaurants | HTTP 200 |
| USER creates, updates or deletes restaurants | HTTP 403 |
| ADMIN manages restaurants | Successful response |
| Missing restaurant | HTTP 404 |
| Invalid restaurant rating | HTTP 400 |
| Invalid page size | HTTP 400 |
| Invalid sort field | HTTP 400 |
| Unapproved CORS origin | Request rejected |
| Invalid or expired JWT | HTTP 401 |
| Token replay after logout | HTTP 401 |
| Valid Google login | Authentication cookie issued |
| Invalid Google credential | Authentication rejected |

Inspect the PostgreSQL user_info table to verify that user names are encrypted and passwords are hashed.

Inspect backend/log/restaurant-api.log to verify authentication events, user roles and authorization failures.

The application has been run locally and selected security features have been manually tested during development. The checklist describes expected results and does not claim that every test has been executed against the current version.

## Project Structure

```text
restaurant-project/
├── backend/
│   ├── src/
│   ├── pom.xml
│   └── .env.example
├── frontend/
│   ├── src/
│   ├── package.json
│   └── vite.config.js
├── .gitignore
└── README.md
```

## Security Design and Limitations

- Authentication returns a secure cookie instead of exposing JWT in the response body.
- Both cookie-based and bearer-token authentication are supported.
- For cookie-authenticated unsafe requests in Postman, include Origin: https://localhost:3001.
- Authenticated but unauthorized requests return HTTP 403.
- JWT exceptions are delegated to centralized exception handling.
- Origin validation and SameSite cookies provide CSRF protection.
- User names are encrypted using AES-GCM with random initialization vectors.
- Google accounts are identified using verified Google subjects.
- Automatic linking to existing local email accounts is not supported.
- JWT expiration is configured to one hour.
- Token management uses in-memory storage.
- Restarting the backend invalidates existing sessions.
- Frontend security headers are configured for the Vite development server.
- Production deployment security has not been verified.
- Full automated integration test coverage has not been established.

## Secret Management

Do not commit sensitive files or credentials:

- .env files
- Database passwords
- JWT signing keys
- Database encryption keys
- Private keys
- TLS keystores
- Application logs
- Authentication tokens

Sensitive configuration must be provided through local environment variables.

