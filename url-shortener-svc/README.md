# URL Shortener (Spring Boot + JDK 25)

A small but useful learning project: a URL shortener REST API backed by a
**PostgreSQL + Redis** combination.

- **PostgreSQL** is the durable source of truth (Spring Data JPA / Hibernate).
- **Redis** is a cache-aside layer for the redirect hot path, so repeated clicks don't hit
  the database for every lookup.

It demonstrates patterns you'll use in real projects:

| Concept | Where it's used |
|---|---|
| JPA entity mapping | [ShortUrl.java](src/main/java/com/learning/urlshortener/model/ShortUrl.java) |
| Spring Data JPA repository | [ShortUrlRepository.java](src/main/java/com/learning/urlshortener/repository/ShortUrlRepository.java) |
| Indexed dedup lookup (`findByOriginalUrlHash`) | [ShortUrlRepository.java](src/main/java/com/learning/urlshortener/repository/ShortUrlRepository.java) |
| Atomic counter (`UPDATE ... click_count + 1`) | [ShortUrlRepository.incrementClickCount](src/main/java/com/learning/urlshortener/repository/ShortUrlRepository.java) |
| Collision-safe insert + retry | [UrlShortenerService.createShortUrl](src/main/java/com/learning/urlshortener/service/UrlShortenerService.java) |
| Redis cache-aside redirects | [UrlCache.java](src/main/java/com/learning/urlshortener/repository/UrlCache.java) |
| Lazy expiry (`expiresAt`) | [ShortUrl.isExpired](src/main/java/com/learning/urlshortener/model/ShortUrl.java) |

## Tech stack

- JDK 25, Spring Boot 3.5.x, Maven
- Spring Data JPA + Hibernate, PostgreSQL driver
- Upstash Redis via REST API over HTTPS (Spring `RestClient`)
- springdoc-openapi (Swagger UI)

## One-time setup

### 1. Install JDK 25
Confirm with `java -version` (should report 25). Maven uses `JAVA_HOME`.

### 2. PostgreSQL
Create a database (default name `url_shortener_db`):

```sql
CREATE DATABASE url_shortener_db;
```

Schema is auto-created on startup (`spring.jpa.hibernate.ddl-auto=update`).

### 3. Redis (Upstash, REST API)
This project talks to Redis through the **Upstash REST API over HTTPS (port 443)** rather
than the Redis TCP protocol (port 6379), which is blocked on many corporate networks.

Create a free database at [Upstash](https://upstash.io/), then copy the two values from the
database's **REST API** section into `.env`:
- `UPSTASH_REDIS_REST_URL` (e.g. `https://<name>.upstash.io`)
- `UPSTASH_REDIS_REST_TOKEN`

Leave them blank to run **without** a cache - PostgreSQL still serves every request.

### 4. Configure `.env`
Copy `.env.example` to `.env` and set your connection details:

```env
DATASOURCE_URL=jdbc:postgresql://localhost:5432/url_shortener_db
DATASOURCE_USERNAME=postgres
DATASOURCE_PASSWORD=
UPSTASH_REDIS_REST_URL=https://<name>.upstash.io
UPSTASH_REDIS_REST_TOKEN=<your-rest-token>
```

## Running

```bat
mvnw spring-boot:run
```

## Try it

Swagger UI: http://localhost:8080/swagger-ui.html

```bash
# Create a short URL
curl -X POST http://localhost:8080/api/v1/urls \
  -H "Content-Type: application/json" \
  -d "{\"url\":\"https://www.postgresql.org/\",\"ttlDays\":7}"

# -> { "shortCode": "Ab3xQ9z", "shortLink": "http://localhost:8080/Ab3xQ9z", ... }

# Visit the short link (302 redirect + atomic click increment, served via Redis cache)
curl -i http://localhost:8080/Ab3xQ9z

# View stats
curl http://localhost:8080/api/v1/urls/Ab3xQ9z

# List all (admin helper)
curl http://localhost:8080/api/v1/urls

# Delete
curl -X DELETE http://localhost:8080/api/v1/urls/Ab3xQ9z
```

Inspect rows directly with `psql`:
```bash
psql -d url_shortener_db -c "SELECT short_code, original_url, click_count FROM short_urls;"
```

## Tests

```bat
mvnw test
```

The integration test runs end-to-end against the configured PostgreSQL and Redis, so make
sure both are reachable (via your `.env`) before running it.

## Endpoints

| Method | Path | Description |
|---|---|---|
| POST | `/api/v1/urls` | Create (or reuse) a short URL |
| GET | `/api/v1/urls/{code}` | Get stats for a short URL |
| GET | `/api/v1/urls?limit=50` | List short URLs |
| DELETE | `/api/v1/urls/{code}` | Delete a short URL |
| GET | `/{code}` | Redirect to the original URL (302) |
