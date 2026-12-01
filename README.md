# CV Studio — Angular 22 + Spring Boot 4.2 + Keycloak

A development starter for organization CV management. It includes a Keycloak OIDC login (local demo account `demo` / `demo`), Spring Security JWT resource-server auth, ownership/role checks, public share pages, editable CV data and sections, PDF export, PostgreSQL and a one-command Docker Compose stack.

> Demo credentials, wildcard CORS and Keycloak's `start-dev` mode are strictly for local development. Do not expose this setup to the internet or reuse its credentials in production.

## Run the whole stack

Requirements: Docker Compose v2.

```bash
docker compose up --build
```

- Angular: http://localhost:4200
- Spring API: http://localhost:8080/api/health
- Swagger UI: http://localhost:8080/swagger-ui/index.html
- Keycloak admin: http://localhost:8081 (admin / admin)
- Keycloak account realm: `cv-studio`; sign into the app using **demo / demo**

Keycloak imports `infra/keycloak/cv-studio-realm.json` on first startup. Allow a short time for Keycloak to become ready before using login. Log in to the app, create a CV, and publish it to enable its public link and PDF download.

## Run services locally

Start the dependencies first: `docker compose up -d postgres keycloak`. Then run the API with Java 21 and Maven 3.9+: `cd backend && mvn spring-boot:run`. Run Angular with Node.js 22.12+: `cd frontend && npm install && npm start`. For development outside Compose, Angular uses `http://localhost:8080` and Keycloak `http://localhost:8081`.

## Included features

- OIDC login/logout with Keycloak, authorization-code flow and PKCE S256.
- `CV_EDITOR` role required for protected operations, per-profile owner checks, and `CV_ADMIN` override.
- Public profile endpoint and share URL only for published CVs.
- Create, list/search, read, update and delete profiles; configurable layout and section visibility.
- Technical skill groups, personal information, introduction and multiple project experiences.
- PDF generation through PDFBox; share and download controls in the Angular UI.
- PostgreSQL in Compose, H2 test profile, API docs, health check, Dockerfiles and responsive editor/dashboard.

## Layout

- `frontend/` Angular app and Keycloak client integration.
- `backend/` Spring Boot API, domain, security, persistence and PDF service.
- `infra/keycloak/` local realm/client/user import.

Use a trusted OIDC provider and secret manager, TLS, backups, audit logging, rate limiting, CSRF/cookie strategy if sessions are introduced, and stricter document privacy controls before production deployment.
