# POS System — Agent Guide

This guide gives an AI agent (or new developer) everything needed to work safely on this codebase. Read it before making any changes.

## 1. What the project is

A **Point of Sale (POS) backend** built with Spring Boot. It exposes a small REST API for managing:

- **Products** (linked to categories)
- **Categories**
- **Dining tables** (for a restaurant POS)
- **Cashiers** (staff)
- **Users** (email/password/roles) with **JWT authentication** — register, login, and a `me` endpoint

A minimal frontend (`index.html` at the project root) talks to the cashier endpoints.

> Teaching-style codebase: comments inside the code (in **Khmer**) explain concepts for students. Preserve these comments — they are intentional.

## 2. Tech stack

| Area | Choice |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot **4.0.8-SNAPSHOT** (snapshot parent, resolved from `repo.spring.io/snapshot`) |
| Build | Maven (`./mvnw` wrapper) |
| Web | `spring-boot-starter-webmvc` (REST controllers) |
| Persistence | **Both** `spring-boot-starter-data-jpa` AND `spring-boot-starter-jdbc` are on the classpath |
| Database | MySQL (`com.mysql:mysql-connector-j`) |
| Code gen | Lombok (`@Data`) with annotation processor wired into `maven-compiler-plugin` |
| Validation | `jakarta.validation` (`@Valid`, `@NotBlank`, `@Size`, etc.) |
| API docs | SpringDoc OpenAPI (Swagger UI via `springdoc-openapi-starter-webmvc-ui`) |
| JWT | `io.jsonwebtoken:jjwt` 0.12.6 (`jjwt-api`, `jjwt-impl`, `jjwt-jackson`) |
| Passwords | `spring-security-crypto` — `BCryptPasswordEncoder` bean; **no full Spring Security** |
| JSON | Jackson **3** (`tools.jackson.*`, Spring Boot 4 default) |
| Dev | `spring-boot-devtools` (auto-restart) |

## 3. How to run

Config is read from `src/main/resources/application.properties`, which falls back to the `.env` file values. Server runs on **port 8089**.

```bash
# run the app (auto-restarts on change via devtools)
./mvnw spring-boot:run

# run tests
./mvnw test

# build (skips tests not configured; tests run by default)
./mvnw package
```

Swagger UI: `http://localhost:8089/swagger-ui.html`

### Database setup
- DB name: `db_11_1`, host `127.0.0.1`, port **3308**, user `root`, password `rootpass` (see `.env`).
- Credentials come from env-var placeholders in `application.properties`:
  `jdbc:mysql://${DB_HOST:localhost}:${DB_PORT:3308}/${DB_NAME:db_11_1}`
- `spring.jpa.hibernate.ddl-auto=update` — Hibernate auto-creates/updates tables for the **JPA entities** only. Tables handled via `JdbcTemplate` (e.g. `tb_cashiers`) are **not** auto-created.

### Frontend
- `index.html` is a static page served by your editor's Live Server (CORS allows `http://127.0.0.1:5500` and `http://localhost:5500`). It calls `http://localhost:8089/cashier`. Note: `/api/**` endpoints now require a Bearer token (see section 6).

### JWT config (in `application.properties`)
- `jwt.secret` = base64-encoded secret (at least 256 bits); `jwt.expiration` = ms (default 86400000 = 1 day). Both have env-var fallbacks (`JWT_SECRET`, `JWT_EXPIRATION`).

## 4. Project layout

```
pos_sys/
├── index.html                 # static cashier-management frontend
├── pom.xml
├── .env                       # local DB credentials (gitignored)
└── src/main/java/com/example/pos_sys/
    ├── PosSysApplication.java # @SpringBootApplication entry point
    ├── config/                # WebConfig (CORS + JWT interceptor), JwtInterceptor,
    │                          # OpenApiConfig (Swagger bearer scheme), SecurityConfig (BCrypt)
    ├── controllers/           # all REST endpoints (incl. AuthController, MeController)
    ├── models/                # JPA entities: Product, Category, Table, Users
    ├── repositories/          # Spring Data JPA repos (Product, Category, Table, User)
    ├── dtos/products/         # ProductRequestDTO, ProductResponseDTO
    ├── dtos/users/            # RegisterRequestDTO, LoginRequestDTO
    ├── mappers/               # ProductMapper, UserMapper
    ├── services/              # JwtService, UserService, OrderService
    └── enums/TableStatus.java # AVAILABLE, OCCUPIED
```

## 5. Architecture: THREE coexisting patterns

Controllers deliberately demonstrate **different styles**. Match the pattern already used in the file you are editing; do not "unify" them.

| Controller | Pattern | Base path |
|---|---|---|
| `UserController` | Demo only — returns hardcoded maps, **no DB access** | `/user` |
| `CashiersController` | Raw `JdbcTemplate` + `Map<String,Object>` bodies, **no model class** | `/cashier` |
| `CategoryController` | `JdbcTemplate` + `BeanPropertyRowMapper` into the `Category` entity | `/api/category` |
| `TableController` | Spring Data JPA repository + entity directly (no DTO) | `/api/table` |
| `ProductController` | JPA repository + **DTOs + Mapper** (the "full" pattern) | `/api/products` |
| `AuthController` | Service (`UserService`) + DTOs + JPA repo + **JWT** | `/api/auth` |
| `MeController` | Reads Bearer token, returns current user | `/api/me` |

The `ProductController` is the reference implementation of the layered approach: controller → DTO (`ProductRequestDTO`/`ProductResponseDTO`) → mapper (`ProductMapper`) → repository → entity. The mapper resolves `category_id` to a `Category` entity via `CategoryRepository` and throws `EntityNotFoundException` when missing.

The auth flow: `AuthController` (register/login) → `UserService` (BCrypt hash + validation) → `UserRepository` → `JwtService` (issues/parses tokens). The `JwtService` signs tokens with the secret from `jwt.secret` and embeds `subject = email`, plus `id` and `roles` claims.

## 6. Critical conventions (MUST follow)

1. **Response shape**: controllers return `Map<String, Object>` (not `ResponseEntity`). Keys are typically `status` (`"Success"`/`"Error"`) and either `data` or `message`. No real HTTP status codes are used — everything returns HTTP 200. **Keep this style.**
2. **Table naming**: DB tables are prefixed `tb_` → `tb_products`, `tb_categories`, `tb_table`, `tb_cashiers`.
3. **Field naming is inconsistent by design** — preserve per-file:
   - `Product` uses snake_case: `product_name`, `category_name`, `category_id` (also in DTOs).
   - `Table` uses camelCase: `tableName`.
4. **Validation**: DTOs/entities carry `jakarta.validation` annotations (e.g. `@NotBlank`, `@Size(max=100)`, `@DecimalMin`, `@Digits`, `@NotNull`). Controllers use `@Valid` on `@RequestBody`.
5. **Lombok**: entities/DTOs use `@Data`. `@ToString.Exclude` / `@EqualsAndHashCode.Exclude` are used on lazy relations (`Product.category`) to avoid cycles.
6. **Comments**: existing code comments are in Khmer for teaching. Do not strip them; add similar lightweight comments where helpful.
7. **Lazy relations**: `Product.category` is `FetchType.LAZY`. When serializing responses, map it to a DTO (flat fields) rather than returning the entity, to avoid lazy-loading/serialization issues.
8. **JWT auth**: every `/api/**` endpoint except `/api/auth/login`, `/api/auth/register`, and Swagger docs requires an `Authorization: Bearer <token>` header. `JwtInterceptor` (a `HandlerInterceptor`, not Spring Security) rejects missing/invalid tokens with `{"status":"Error","message":...}` (HTTP 200, matching the response style). If you add a new public endpoint, add it to `WebConfig.addInterceptors` → `excludePathPatterns`.
9. **Passwords** are BCrypt-hashed (`PasswordEncoder`) — never store plaintext. Never log or return the password field.
10. **SecurityContext/Session**: there is NO Spring Security filter chain, `SecurityContext`, `@PreAuthorize`, or `UserDetails` — the interceptor only validates the token. Don't rely on `@AuthenticationPrincipal`; read the `Authorization` header yourself if a controller needs token data.

## 7. API reference

> **Auth note:** all endpoints below **require** `Authorization: Bearer <token>` except `/api/auth/login`, `/api/auth/register`, and the Swagger UI/doc endpoints. In Swagger, use the **Authorize** button (adds the header automatically).

### Auth (`/api/auth`) — public
| Method | Path | Notes |
|---|---|---|
| POST | `/api/auth/register` | body: `RegisterRequestDTO` `{email, password, confirmPassword}` → returns `{token, tokenType, id, email}` |
| POST | `/api/auth/login` | body: `LoginRequestDTO` `{email, password}` → returns `{status, token, tokenType, id, email, roles}` |

### Me (`/api/me`) — requires token
| Method | Path | Notes |
|---|---|---|
| GET | `/api/me` | reads `Authorization` header, extracts claims, returns `{status, id, email, roles}` |

### Product (`/api/products`)
| Method | Path | Notes |
|---|---|---|
| GET | `/api/products` | list all |
| GET | `/api/products/{id}` | one product |
| POST | `/api/products` | body: `ProductRequestDTO` `{product_name, category_id, price}` |
| PUT | `/api/products/{id}` | update |
| DELETE | `/api/products/{id}` | delete |

### Category (`/api/category`)
| Method | Path | Notes |
|---|---|---|
| GET | `/api/category` | all (via `JdbcTemplate`) |
| POST | `/api/category` | body: `Category` `{category_name}` |
| PUT | `/api/category/{id}` | update |
| DELETE | `/api/category/{id}` | delete (checks affected rows) |

### Table (`/api/table`)
| Method | Path | Notes |
|---|---|---|
| GET | `/api/table` | all |
| GET | `/api/table/{id}` | one |
| POST | `/api/table` | body: `Table` `{tableName, status}` (status defaults `AVAILABLE`) |
| PUT | `/api/table/{id}` | update (sets id from path) |
| DELETE | `/api/table/{id}` | delete |

### Cashier (`/cashier`) — JdbcTemplate + Map body, no entity
| Method | Path | Notes |
|---|---|---|
| GET | `/cashier` | list all rows from `tb_cashiers` |
| POST | `/cashier` | body: `{fullname, phone, username}` |
| PUT | `/cashier/{id}` | update |
| DELETE | `/cashier/{id}` | delete |

### User (`/user`) — demo endpoints, no DB
GET/POST/PUT/DELETE `/user` return placeholder data. Do not rely on these.

## 8. Data model

```
tb_categories:  id (PK), category_name (unique-ish, not null, max 100)
tb_products:    id (PK), product_name (not null, max 100),
                category_id (FK -> tb_categories, not null), price (DECIMAL(12,2), not null)
tb_table:       id (PK), table_name (not null, max 50), status (ENUM: AVAILABLE|OCCUPIED, default AVAILABLE)
tb_cashiers:    id, fullname, phone, username   -- no JPA entity, managed via JdbcTemplate
tb_users:       id (PK), email (unique, not null, max 100),
                password (BCrypt hash, not null, max 255), roles (not null, max 50)
```

- `tb_categories`, `tb_products`, `tb_table`, and `tb_users` are managed by Hibernate (DDL auto-update).
- `tb_cashiers` must exist manually in MySQL (JdbcTemplate does not create it).

## 9. Known gotchas for agents

- **Don't remove either JDBC or JPA** — the pom keeps both on purpose (there is even a comment suggesting JPA "replace" JDBC, but both are currently used by different controllers).
- **Spring Boot parent is a SNAPSHOT** — offline/broken network may prevent dependency resolution; repositories block includes `spring-snapshots`.
- **`.env` is gitignored** — never commit real DB credentials; the checked-in defaults are dev-only.
- **`CashiersController`/`CategoryController` return raw maps** — there are no `ResponseEntity`/`@ResponseStatus`; validation is loose (the cashier POST does no field validation).
- **`Table` entity overrides `id` from path on PUT** (so a client-supplied id in the body is ignored for create via `setId(null)`).
- **`Product` POST/PUT** return `"message"` without a `"status"` key on success (slight inconsistency with GET responses) — match existing behavior per-endpoint.
- **Jackson 3, not Jackson 2** — Spring Boot 4 auto-configures `tools.jackson.databind.ObjectMapper`. Inject that type; `com.fasterxml.jackson.databind.ObjectMapper` has **no bean** and the app will fail to start (`No qualifying bean of type 'com.fasterxml.jackson.databind.ObjectMapper'`).
- **JWT secret must be base64 and ≥ 256 bits** for HS384 (`Keys.hmacShaKeyFor` throws otherwise). Keep it out of source control; it's read from `jwt.secret`/`JWT_SECRET`.
- **`JwtInterceptor` returns HTTP 200 with `status:"Error"`** on auth failures (to match the response-map convention), so frontends must check the `status` key, not the HTTP code.
- **Login failures deliberately say "Email or Password is incorrect"** (no user-enumeration).
- **No full Spring Security** — only `spring-security-crypto` for hashing. Auth is enforced by `JwtInterceptor`. If you add full Spring Security later, expect it to conflict with the current Map-response/200-everything style.

## 10. Workflow for making changes

1. Locate the controller for the feature; read it fully to learn which data-access pattern it uses.
2. Follow the response-map and naming conventions in section 6.
3. If adding a JPA entity, add model + repository + optionally DTO/mapper (follow `ProductController`).
4. If adding a JdbcTemplate endpoint, use `JdbcTemplate` with parameterized `?` placeholders (never string-concatenated SQL).
5. Remember **every `/api/**` endpoint is token-protected by default** — if the new endpoint must be public, add it to `excludePathPatterns` in `WebConfig.addInterceptors`.
6. Rebuild/verify with `./mvnw test` and run with `./mvnw spring-boot:run`. Test a protected endpoint without a token to confirm the interceptor rejects it.
