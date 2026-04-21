# Verification Local Run Checklist

## 1. Minimum local goal

Run the service and verify these endpoints:

- `GET /verification/capabilities`
- `POST /verification` with `PHONE`
- `POST /verification` with `COUNTRY`
- `POST /verification` with `COMPOSITE`

## 2. Recommended local configuration

Put these in the server config when external enrichers are available:

```yaml
paytend:
  validation:
    google:
      api-key: ${GOOGLE_API_KEY:}
    iban:
      kun:
        username: ${IBAN_USERNAME:}
        password: ${IBAN_PASSWORD:}
    swift:
      username: ${SWIFT_USERNAME:}
      api-key: ${SWIFT_API_KEY:}
  parameter:
    base-url: ${PARAMETER_BASE_URL:http://localhost:8080}
    api-version: ${PARAMETER_API_VERSION:v2}
  verification:
    execution:
      cache-enabled: true
      fallback-enabled: true
      default-strict-mode: false
    cache:
      enabled: true
      mode: memory
      key-prefix: paytend:verification
      phone-ttl-seconds: 86400
      address-ttl-seconds: 86400
      bic-ttl-seconds: 604800
```

Use Redis cache in local integration tests when needed:

```yaml
paytend:
  verification:
    cache:
      mode: redis

spring:
  data:
    redis:
      host: ${REDIS_HOST:127.0.0.1}
      port: ${REDIS_PORT:6379}
      database: ${REDIS_DATABASE:0}
      timeout: 2s
```

## 3. What should still work without external config

- `PHONE`
- `COUNTRY`
- `CURRENCY`
- `CARD_BIN`
- `IP` with local fallback
- `BIC` local format validation
- `COMPOSITE` based on available sub-results

## 4. What improves when external config is present

- `ADDRESS` becomes real Google geocoding
- `BIC` gains bank enrichment
- `IP` gains parameter-service country enrichment

## 5. Suggested smoke test order

1. Check `/verification/capabilities`
2. Verify `PHONE`
3. Verify `COUNTRY`
4. Verify `CURRENCY`
5. Verify `COMPOSITE`
6. Verify `BIC`
7. Verify `ADDRESS`

## 6. Known current limitations

- `IBAN` currently focuses on validation and normalization, not full bank enrichment
- `CARD_BIN` still uses local rules instead of Visa/Mastercard live lookup
- Redis mode has configuration and bean coverage, but no end-to-end integration test against a real Redis instance yet
- Some tests still print scoring debug numbers from existing logic; this does not affect pass/fail

## 7. Verified in this workspace

- `mvn -Dmaven.repo.local=$PWD/.m2-local -pl paytend-verification/paytend-verification-server -am test-compile -DskipTests`
- `mvn -Dmaven.repo.local=$PWD/.m2-local -pl paytend-verification/paytend-verification-server -am test`
