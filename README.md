# auth-api + data-api (Spring Boot, Postgres, Docker)

Two small Spring Boot services that run together with Postgres via `docker compose`.

```
client ──► auth-api :8080 ──(X-Internal-Token)──► data-api :8081
               │
               └──► postgres (users, processing_log)
```

| Service | Description |
|---|---|
| `auth-api` | Register/login (BCrypt + JWT). Protected `POST /api/process` calls `data-api` and stores a record in Postgres. |
| `data-api` | `POST /api/transform` reverses and uppercases the text. Returns 403 without a valid `X-Internal-Token`. |
| `postgres` | Stores `users` and `processing_log`. Tables are created by Flyway on startup. |

## Repository structure

```
/auth-api            Spring Boot project (Web, Security, JPA, Flyway)
/data-api            Spring Boot project (Web)
docker-compose.yml
README.md
```

Flyway migration: `auth-api/src/main/resources/db/migration/V1__init.sql`

## Requirements

Docker with Docker Compose. Java and Maven are **not** needed: the images are built inside Docker.
No environment variables have to be set, defaults are defined in `docker-compose.yaml`.

## Run

```bash
docker compose up -d --build
```

Wait a few seconds until the services are ready. To check the startup (optional):

```bash
docker compose logs -f auth-api    # wait for "Started AuthApiApplication"
```

## Test

```bash
# 1) Register -> 201
curl -i -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"inna@gmail.com","password":"pass"}'

# 2) Login -> 200 {"token":"..."}   (save the token)
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"inna@gmail.com","password":"pass"}'

# 3) Process -> {"result":"ANNI"} and a new row in processing_log
curl -X POST http://localhost:8080/api/process \
  -H "Authorization: Bearer <token>" -H "Content-Type: application/json" \
  -d '{"text":"inna"}'

# 4) Process without a token -> 401
curl -i -X POST http://localhost:8080/api/process \
  -H "Content-Type: application/json" -d '{"text":"inna"}'

# 5) data-api without the internal token -> 403
curl -i -X POST http://localhost:8081/api/transform \
  -H "Content-Type: application/json" -d '{"text":"inna"}'

# 6) data-api with the internal token -> 200 {"result":"ANNI"}
curl -i -X POST http://localhost:8081/api/transform \
  -H "X-Internal-Token: secret123" -H "Content-Type: application/json" \
  -d '{"text":"inna"}'
```

**Windows PowerShell:** `curl` is an alias for `Invoke-WebRequest` and breaks the JSON quotes.
Use `curl.exe`, Postman, or `Invoke-RestMethod`.

## Testing with Postman

1. `POST http://localhost:8080/api/auth/register`, Body → raw → JSON: `{"email":"inna@gmail.com","password":"pass"}`. Expected: 201.
2. `POST http://localhost:8080/api/auth/login`, same body. Copy the `token` from the response.
3. `POST http://localhost:8080/api/process`, Authorization → Bearer Token → paste the token, Body → raw → JSON: `{"text":"inna"}`. Expected: `{"result":"ANNI"}`.

### Testing data-api directly

`POST http://localhost:8081/api/transform`, Body → raw → JSON: `{"text":"inna"}`

- Without the header `X-Internal-Token`: 403 Forbidden.
- With the header `X-Internal-Token: secret123`: 200 `{"result":"ANNI"}`.

### Verify the database

```bash
# stored processing log
docker compose exec postgres psql -U appuser -d appdb -c "select * from processing_log;"

# passwords are stored as BCrypt hashes (they start with $2a$)
docker compose exec postgres psql -U appuser -d appdb -c "select email, password_hash from users;"
```

## API

| Method | Path | Auth | Responses |
|---|---|---|---|
| POST | `/api/auth/register` | none | 201, 400 invalid input, 409 email already registered |
| POST | `/api/auth/login` | none | 200 `{token}`, 401 invalid credentials |
| POST | `/api/process` | Bearer JWT | 200 `{result}`, 401 missing/invalid token, 502 data-api failure |
| POST | `/api/transform` (data-api) | `X-Internal-Token` | 200 `{result}`, 403 missing/invalid token |

## Configuration

Set through environment variables in `docker-compose.yml`:

| Variable | Used by | Notes |
|---|---|---|
| `POSTGRES_URL`, `POSTGRES_USER`, `POSTGRES_PASSWORD` | auth-api, postgres | |
| `JWT_SECRET` | auth-api | at least 32 characters |
| `INTERNAL_TOKEN` | auth-api, data-api | shared secret between the services |
| `DATA_API_URL` | auth-api | `http://data-api:8081` inside the Docker network |

The values in
