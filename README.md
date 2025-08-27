# Mini Shop (Spring Boot 3.5.5, Java 21)

A mini e‑commerce backend with products, user‑scoped cart, and JWT auth.  
Tech: Spring Boot 3.5, Java 21 (Amazon Corretto), Spring Data JPA, Spring Security, Flyway, PostgreSQL, OpenAPI/Swagger.

---

## 🚀 Quick Start

### Option A — Run DB with Docker Compose, app on your host (recommended for dev)
```bash
# from project root
docker compose up -d           # starts Postgres on host port 5433
./mvnw spring-boot:run         # or: mvn spring-boot:run
```

App: `http://localhost:8080`  
Swagger UI: `http://localhost:8080/swagger-ui.html`

### Option B — Run both app + DB in Docker (optional)
```bash
docker compose up -d --build
```

---

## ⚙️ Configuration

**`src/main/resources/application.properties`** (dev defaults)
```properties
server.port=8080
spring.datasource.url=jdbc:postgresql://localhost:5433/minishop
spring.datasource.username=postgres
spring.datasource.password=postgres

spring.jpa.hibernate.ddl-auto=validate
spring.flyway.enabled=true
spring.flyway.locations=classpath:db/migration

# JWT (dev)
jwt.secret=change-me-please-change-me-please-change-me
jwt.expiration=3600000  # ms (1 hour)

# Swagger
springdoc.api-docs.path=/v3/api-docs
springdoc.swagger-ui.path=/swagger-ui.html
```

Override via env vars when running in Docker:
- `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`
- `JWT_SECRET`, `JWT_EXPIRATION`

---

## 🗃️ Database & Migrations (Flyway)

- `V1__init.sql` – products schema & seed (example)
- `V2__users_and_cart.sql` – `users`, `cart_items`
- `V3__add_updated_at_to_users.sql` – adds `updated_at`
- `V4__seed_users.sql` – enables `pgcrypto`, seeds:
  - `admin@example.com` / `admin123` (ADMIN)
  - `user@example.com`  / `user123`  (USER)
- `V5__users_role_check.sql` – CHECK constraint for roles (optional)

> Flyway runs automatically at startup.

---

## 🔐 Auth Flow (JWT)

1. **Login** (or register then login)
   - Swagger UI → expand **Auth** → **POST /api/auth/login** → *Try it out*:
     ```json
     { "email": "admin@example.com", "password": "admin123" }
     ```
   - Copy the `token` from the response.

2. **Authorize Swagger**
   - Click the green **Authorize** button (top-right).
   - In **bearerAuth**, paste the token (if UI doesn’t auto‑prefix, paste as `Bearer <token>`).
   - Secured endpoints will now send `Authorization: Bearer <token>` automatically.

---

## 📡 Endpoints

### Public
- `POST /api/auth/register` – register user
- `POST /api/auth/login` – login, returns JWT
- `GET  /api/products` – list products (pagination/filtering/sort)
- `GET  /api/products/{id}` – product details
- Swagger/OpenAPI: `/swagger-ui/**`, `/v3/api-docs/**`

### Secured (JWT required)
- **Cart**
  - `POST /api/cart/add` – `{ "productId": 1, "quantity": 2 }`
  - `GET  /api/cart` – current user’s cart
  - `PUT  /api/cart/item/{id}` – `{ "quantity": 5 }`
  - `DELETE /api/cart/item/{id}`
- **Admin (ROLE_ADMIN)**
  - `POST   /api/admin/products` – create
  - `PUT    /api/admin/products/{id}` – update
  - `DELETE /api/admin/products/{id}` – delete

**Cart security model**
- JWT required for all cart ops.
- User id taken from JWT; service queries by `(id AND userId)` to enforce ownership.
- DB constraint: `UNIQUE (user_id, product_id)`; `CHECK (quantity > 0)`.

---

## 🧱 Architecture

**Packages**
```
com.example.minishop
├─ auth/                          # authentication / registration
│  ├─ AuthService.java
│  └─ dto/                        # auth-related DTOs
│     ├─ LoginRequest.java
│     ├─ RegisterRequest.java
│     └─ AuthResponse.java
├─ config/                        # application config
│  ├─ CorsConfig.java
│  ├─ OpenApiConfig.java
│  └─ SecurityConfig.java
├─ controller/                    # all REST controllers
│  ├─ AuthController.java
│  ├─ ProductController.java
│  ├─ AdminProductController.java
│  └─ CartController.java
├─ models/                        # JPA entities (domain models)
│  ├─ Product.java
│  ├─ CartItem.java
│  └─ User.java
├─ repository/                    # Spring Data repositories
│  ├─ ProductRepository.java
│  ├─ CartItemRepository.java
│  └─ UserRepository.java
├─ security/                      # low-level security components
│  ├─ JwtAuthFilter.java
│  ├─ JwtService.java
│  └─ UserPrincipal.java
├─ service/                       # business services
│  ├─ ProductService.java
│  └─ CartService.java
├─ util/                          # utilities & shared support
│  ├─ Role.java                   # enum; stored as VARCHAR in DB
│  ├─ ProductFilter.java
│  ├─ ProductSpecifications.java
│  └─ SecurityUtils.java
└─ web/                           # web-layer concerns
   ├─ ApiExceptionHandler.java
   ├─ GlobalExceptionHandler.java
   └─ ResourceNotFoundException.java
```



**Key decisions**
- **Role as Java enum**, stored as `VARCHAR` via `@Enumerated(EnumType.STRING)`.
- **JWT**: HS256, `uid` and `roles` claims; `JwtAuthFilter` validates on every request.
- **Cart isolation**: enforced in repository methods (`findByIdAndUserId`, `findByUserId`).
- **Flyway** for strict schema control; Hibernate runs with `ddl-auto=validate`.

---

## ✅ Tests

Run everything:
```bash
mvn test
```

Types:
- **Unit** (Mockito): `CartServiceTest`, `ProductServiceTest`
- **MVC slice** (security roles, 401/403/201): `AdminProductControllerTest`
- **Integration** (Testcontainers + MockMvc): Auth → add to cart → get cart

> Requires Docker running for Testcontainers.

---

## 🐳 Docker

**Dockerfile** (multi‑stage) builds the app JAR and runs it on Corretto 21.

Build:
```bash
docker build -t mini-shop:dev .
```

Run against DB on host (compose exposes 5433):
```bash
docker run --rm -p 8080:8080 --name mini-shop \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://host.docker.internal:5433/minishop \
  -e SPRING_DATASOURCE_USERNAME=postgres \
  -e SPRING_DATASOURCE_PASSWORD=postgres \
  -e JWT_SECRET="change-me-please-change-me-please-change-me" \
  -e JWT_EXPIRATION=3600000 \
  mini-shop:dev
```

Or run both services via **docker-compose**:
```bash
docker compose up -d --build
```

---

## 🧪 Sample cURL

**Bash / WSL / Git Bash**
```bash
# login
curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"user@example.com","password":"user123"}'

# add to cart
TOKEN=... # paste token
curl -s -X POST http://localhost:8080/api/cart/add \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"productId":1,"quantity":2}'
```

**PowerShell**
```powershell
$body = @{ email = "user@example.com"; password = "user123" } | ConvertTo-Json
$resp = Invoke-RestMethod -Uri 'http://localhost:8080/api/auth/login' -Method Post -ContentType 'application/json' -Body $body
$token = $resp.token

Invoke-RestMethod -Uri 'http://localhost:8080/api/cart' -Headers @{ Authorization = "Bearer $token" }
```

---

## 🧭 Known Gaps / Future Work

- Refresh tokens, token revocation/blacklist.
- More product filters & specs; full‑text search.
- Pagination for cart; totals endpoint.
- Product images & file storage.
- Rate limiting & audit logging.
- More robust error codes & i18n.
- CI workflow (build, test, image push).

---

## 📝 Self‑Assessment

**Challenges**
- Aligning Flyway schema with evolving entities (caught by `ddl-auto=validate`).
- Flyway 11 requiring `flyway-database-postgresql` module.
- Docker networking/ports on Windows (5432 conflicts).

**Decisions**
- Strict schema via Flyway, no Hibernate auto DDL.
- JWT stateless auth, user id in claims, role as enum string.
- Ownership enforced at query level to avoid info leakage (404 on unauthorized access).

**Improvements with more time**
- End‑to‑end tests for admin product CRUD.
- Domain events for stock checks, reserved inventory.
- Observability (metrics, tracing).

---

## 📂 Project Layout

```
mini-shop/
├─ README.md                 # ← this file (root)
├─ pom.xml
├─ Dockerfile
├─ docker-compose.yml
├─ src/
│  ├─ main/
│  │  ├─ java/com/example/minishop/...
│  │  └─ resources/
│  │     └─ db/migration/V1__...sql (etc.)
│  └─ test/java/com/example/minishop/...
└─ ...
```
