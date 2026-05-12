# Copilot Instructions

## Build & Test

```bash
# Build (skip tests)
./mvnw clean package -DskipTests

# Run all tests (requires test server at http://localhost:3000)
./mvnw test

# Run a single test method
./mvnw test -Dtest="OkHttpClientDemoApplicationTests#testGet"

# Run the application
./mvnw spring-boot:run
```

> **Note:** Integration tests call a live server at `http://localhost:3000`. Start that server before running the test suite. Tests will fail if it is not running.

## Architecture

This is a Spring Boot 4 / Java 17 demo project packaged as a WAR (deployable to external Tomcat via `ServletInitializer`, or run standalone).

The core abstraction is `OkHttpClientUtility` (`src/main/java/.../utilities/`), a Spring `@Component` that wraps OkHttp 5 and exposes five HTTP methods (GET / POST / PUT / PATCH / DELETE). All configuration—base URL and optional proxy—is read from `PropertyConfig`, which binds `application.properties` values via `@Value`.

```
OkHttpClientDemoApplication  ← Spring Boot entry point
ServletInitializer            ← WAR deployment hook
config/PropertyConfig         ← binds api.* properties via @Value
utilities/OkHttpClientUtility ← HTTP client wrapper (@Component)
```

Request flow: caller passes a relative path + data map → utility resolves full URL via `PropertyConfig.getApiUrl()` → builds the correct `RequestBody` → executes with a per-call `OkHttpClient` built by `buildClient()`.

## Key Conventions

### `OkHttpClientUtility` method signatures

Every public method comes in two overloads:
- **Without `contentType`** → defaults to `multipart/form-data`
- **With `contentType`** → dispatches to `buildBody()` which supports:
  - `"application/json"` – serialises the `Map` with Jackson `ObjectMapper`
  - `"application/x-www-form-urlencoded"` – manually percent-encodes with `URLEncoder`
  - anything else → falls back to `multipart/form-data`

Methods that target a specific resource append `"/" + id` to the path:
```java
// Resolves to: {api.url}/items/123
okHttpClientUtility.put("/items", "123", formData);
```

### `OkHttpClient` is created per-request
`buildClient()` is called inside each `executeRequest()` call; there is no shared singleton client instance. Timeouts are hard-coded at 30 s connect / 60 s read / 60 s write.

### Proxy toggle
Set `api.useProxy=true` in `application.properties` to route all traffic through the HTTP proxy defined by `api.proxyHost` and `api.port`.

### `application.properties` keys

| Key | Purpose |
|---|---|
| `api.url` | Base URL for all requests (e.g. `http://localhost:3000`) |
| `api.useProxy` | `true` / `false` – enable HTTP proxy |
| `api.proxyHost` | Proxy hostname or IP |
| `api.port` | Proxy port |

### Documentation language
All Javadoc and inline comments are written in **Traditional Chinese (繁體中文)**. Follow this convention when adding new comments.

### Spec documents
`doc/spec/` contains the original requirement specs (`spec00.md`–`spec02.md`) describing the expected request/response contracts for each HTTP method and content-type variant. Refer to them when verifying behaviour.
