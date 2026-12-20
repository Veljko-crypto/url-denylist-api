# URL Denylist API

**Java 21 · Spring Boot · JDBC · MySQL 8 · Docker Compose**

A small defensive service that combines a shared threat feed with local policy. An operator can exempt a URL without changing the stored upstream snapshot.

## Request flow

```mermaid
flowchart TD
    A[GET /denylist] --> B[Read URLhaus text feed]
    B --> C{Newer than local snapshot?}
    C -->|Yes| D[Refresh MySQL rows]
    C -->|No| E[Read cached rows]
    D --> F[Exclude local exceptions]
    E --> F
    F --> G[Return filtered URLs]
```

The [service](src/main/java/com/example/backend/service/DenylistService.java) fetches the feed on every request to inspect its update timestamp. The cache saves database writes. Feed availability and format still affect request latency and success.

## Local walkthrough

Use Docker Compose and OpenSSL in a fresh checkout. Keep the generated passwords with the local volume.

```sh
test -f .env || printf 'MYSQL_PASSWORD=%s\nMYSQL_ROOT_PASSWORD=%s\n' "$(openssl rand -hex 24)" "$(openssl rand -hex 24)" > .env
docker compose up --build
```

In a second terminal, add a harmless example and read it back.

```sh
curl -i -X POST http://localhost/allowlist \
  -H 'Content-Type: application/json' \
  -d '["https://example.org/demo"]'
curl http://localhost/allowlist
```

| Endpoint | Behavior |
| --- | --- |
| `POST /allowlist` | Accepts a JSON array of URL strings. An empty list returns 400. |
| `GET /allowlist` | Returns distinct local exceptions. |
| `GET /denylist` | Reads the external feed and applies exceptions. Treat returned URLs as untrusted data. |

## Storage and boundaries

The [schema](src/main/resources/schema.sql) indexes a generated SHA-256 digest for uniqueness while retaining the full URL. Different spellings may represent different entries. The [controller](src/main/java/com/example/backend/controller/AllowlistController.java) accepts a batch in a single request.

Compose binds HTTP to loopback and keeps MySQL on the internal network. The application uses a dedicated database account. This demo has no HTTP authentication. Keep it local. The [integration script](src/test/run_tests.py) changes allowlist state and depends on a live feed. Use a disposable database and avoid opening feed entries.

Stop with `docker compose down`. The named volume persists across restarts.
