# Teddit

**Teddit** is a Reddit-inspired full-stack community discussion application built with Java, Spring Boot, React, TypeScript and Keycloak.

> Development project. Some write operations still require a secure mapping between the authenticated Keycloak identity and the internal Teddit user.

## Technology stack

| Layer | Technology |
|---|---|
| Backend | Java 21, Spring Boot 4, Spring Data JPA |
| Frontend | React 19, TypeScript, Vite |
| Authentication | Spring Security, Keycloak, JWT (OAuth2/OIDC, PKCE) |
| Development database | H2 |
| Testing | JUnit, Mockito, MockMvc, H2 integration tests |
| Container runtime | Podman (Keycloak) |

## Features

- Community creation, membership and browsing APIs
- Post creation, reading, updating, deletion and paginated feeds
- Paginated posts by community
- Comments and voting APIs
- Post summaries with score and comment count
- React home feed, community pages, post details, navigation and dark theme
- Keycloak login integration and JWT verification in Spring Security
- Unit, controller and integration tests

## Project layout

```text
.
|-- src/                  # Spring Boot application and tests
|-- pom.xml               # Maven configuration
|-- frontend/             # React + TypeScript application
|-- README.md
`-- .gitignore
```

## Local setup

### Requirements

- Java 21 and Maven
- Node.js and npm compatible with the Vite version in `frontend/package.json`
- Podman (or another container runtime) for Keycloak

### Keycloak

Run a local Keycloak container using an approved, supported image tag. For example, after selecting a Keycloak image version:

```powershell
podman run -d --name teddit-keycloak -p 127.0.0.1:8080:8080 -e KC_BOOTSTRAP_ADMIN_USERNAME=admin -e KC_BOOTSTRAP_ADMIN_PASSWORD=admin quay.io/keycloak/keycloak:<VERSION> start-dev
```

Replace `<VERSION>` with the version used by your environment. The example credentials are **for local development only**. Create realm `teddit` and a public OIDC client `teddit-frontend` using Authorization Code with PKCE S256. Configure redirect URIs for `http://localhost:5173/*`.

### Backend

The Maven project currently lives at repository root:

```powershell
mvn clean test
mvn spring-boot:run
```

The backend is configured for `http://localhost:8081` in local development. Check `src/main/resources/application.properties` for database and Keycloak issuer settings. The H2 database is in-memory; development seed data are provided in `src/main/resources/data.sql`. Test configuration in `src/test/resources/application-test.properties` disables seed data for isolated tests.

Do not use the seeded users or placeholder passwords as real authentication credentials. Keycloak identities and Teddit database users must be linked securely.

### Frontend

```powershell
cd frontend
Copy-Item .env.example .env
npm install
npm run build
npm run dev
```

Open `http://localhost:5173`. The frontend expects Spring Boot at `http://localhost:8081` and Keycloak at `http://localhost:8080` unless configured otherwise in `.env`.

## API examples

| Method | Endpoint | Description |
|---|---|---|
| GET | `/communities` | List communities |
| GET | `/communities/{id}` | Community details |
| GET | `/posts?page=0&size=10` | Paginated posts |
| GET | `/posts/summaries?page=0&size=10` | Posts with scores and comment counts |
| GET | `/communities/{communityId}/posts?page=0&size=10` | Posts in a community |
| GET | `/posts/{postId}` | Post details |
| GET | `/posts/{postId}/comments` | Comments on a post |

Additional write endpoints are defined in `src/main/resources/TedditSwagger.yml`.

## Testing

Run all backend tests with `mvn clean test`. Run frontend type checking and production build with `npm run build` from `frontend/`.

## Current limitations and roadmap

- Finish secure Keycloak `sub` to Teddit user association and remove hard-coded user IDs from controllers.
- Complete authenticated post, comment and vote workflows in the frontend.
- Optimize aggregate feed queries and add server-side popularity sorting.
- Replace in-memory H2 with persistent PostgreSQL and managed schema migrations.
- Add database foreign keys, concurrency protections and end-to-end security tests.

## Security notes

Never commit `.env` files, secrets, tokens, database credentials or private keys. Local development settings and Keycloak `start-dev` are not production configurations.
