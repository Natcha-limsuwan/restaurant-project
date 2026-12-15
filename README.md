# Restaurant Application — Security Labs 1–9

Java 21, Maven, Spring Boot, PostgreSQL (dev), H2 (test), React/Vite.

## Setup (macOS)
1. Install Java 21, Maven, Node.js 22, Docker Desktop and mkcert (`brew install maven mkcert nss`). Start Docker Desktop.
2. Run `docker run --name postgres_restaurant -e POSTGRES_USER=manager -e POSTGRES_PASSWORD=your_local_password -p 5432:5432 -d postgres`.
3. `cd backend`; copy `.env.example` to `.env`. Set the database password to match Docker. Run `openssl rand -base64 32` twice and set JWT_SECRET and DB_SECRET to the two different values. Keep the DB key stable across restarts.
4. Run `mkcert -install` then `mkcert -pkcs12 localhost`; rename `localhost.p12` to `keystore.p12`. Default password changeit.
5. Run `mvn spring-boot:run`. For H2 instead: `mvn spring-boot:run -Dspring-boot.run.profiles=test` (still requires keys and certificate).
6. In another terminal `cd frontend`, `npm install`, `npm run dev`. Open https://localhost:3001/register. Register with letters-only name, username >=4 and password >=8 characters.
7. Promote a test user: `docker exec -it postgres_restaurant psql -U manager -d postgres` then `UPDATE user_info SET role='ROLE_ADMIN' WHERE username='boss';` (register boss first). Log in again.
8. Google: create a Web OAuth client in Google Cloud, set audience Internal if using KU organization, add https://localhost:3001 as authorized JavaScript origin. Set GOOGLE_CLIENT_ID in backend/.env and VITE_GOOGLE_CLIENT_ID in frontend/.env, restart both. No client secret is required for this ID-token flow.

## Lab coverage
1. REST CRUD and search by ID/name/location, JPA entities and repositories.
2. UUID, DTO, Argon2id, signed JWT, bearer filter.
3. PostgreSQL/H2 profiles, RBAC (USER read, ADMIN write).
4. Validation, centralized exception handling, duplicate username EntityExistsException.
5. Login success/failure, roles, authorization denials, validation and unexpected errors logged; no passwords or tokens in logs.
6. Pagination (offset is zero-based page index), bounded size and sort allowlist.
7. Application-level AES-GCM encryption of user name, password remains hashed. TDE is a separate alternative described in the lab; not enabled for PostgreSQL here.
8. HTTPS, React pages, credentialed CORS, HttpOnly Secure SameSite Strict host cookie, /me, logout with server-side token invalidation.
9. Google Identity Services ID token verification and local JWT cookie.

## Manual verification checklist (not executed in generation environment)
- Signup invalid input -> 400; duplicate username -> 400; valid signup -> 200.
- Invalid login -> 401; successful login -> cookie; /me returns username and roles.
- USER GET -> 200, POST/PUT/DELETE -> 403; ADMIN writes -> 200.
- Missing restaurant -> 404; invalid rating -> 400; pageSize=101 -> 400.
- Check log/restaurant-api.log for roles and denied access.
- Inspect user_info in PostgreSQL: name encrypted, password Argon2 hash.
- Logout then replay old token -> 401; invalid/expired JWT -> 401.
- Google login with configured client -> local cookie; invalid credential -> rejected.

## Design deviations and limitations
- Final login returns cookie, not a JWT in JSON, following Lab 8. Both cookie and bearer extraction are supported. For Postman cookie-authenticated unsafe requests include Origin: https://localhost:3001.
- Authenticated but forbidden requests return 403 rather than the Lab 3 screenshot's 401. JWT exceptions propagate to advice; filter exceptions are delegated through HandlerExceptionResolver because MVC advice does not automatically catch servlet-filter exceptions.
- Added strict origin validation for cookie CSRF protection; stateless JWT alone does not prevent CSRF. AES-GCM with random IV replaces ambiguous AES default mode. Google users are keyed by verified subject; no automatic linking to existing local email accounts and no fixed dummy password.
- Token registry is in memory, so restarting the server invalidates sessions; use a shared store in multi-instance production. No production deployment or real Google credentials included.
- Maven is unavailable in the generation environment; build and integration tests have not been executed. Run the checklist before submitting.
