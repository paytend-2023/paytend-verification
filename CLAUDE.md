# Validation Service — CLAUDE.md

## Identity

| Field | Value |
|-------|-------|
| Service | paytend-verification-server |
| Layer | L4-PC (Platform Capability) |
| Port | 9921 |
| Java | 17 |
| Spring Boot | 3.2.6 |
| Repo | genesis-pc / Validation |

## Architecture Position

This service is an **L4-PC Platform Capability**. It provides domain-agnostic data verification (IBAN, BIC, phone, address, IP, card BIN, country, currency, name matching, composite). It **MUST NOT** contain business logic, money movement, or domain orchestration.

## Project Structure

```
Validation/
├── pom.xml                         # Root parent (standalone, spring-boot-starter-parent)
├── Dockerfile                      # Multi-stage: Maven build → JRE Alpine runtime
├── docker-compose.yml              # verification-server + Redis
├── buildspec.yml                   # AWS CodeBuild (test/Ireland)
├── buildspec-prod.yml              # AWS CodeBuild (prod/Frankfurt)
└── paytend-verification/
    ├── pom.xml                     # Aggregator POM
    ├── paytend-verification-api/   # Enums, DTOs, request/response models
    ├── paytend-verification-core/  # Handlers, providers, executor, cache, scoring
    └── paytend-verification-server/# Spring Boot app, controller, Redis cache store
```

## Handler → Provider → Executor Pattern

```
Controller
  └→ VerificationExecutor.execute(request)
       ├→ cache check (if enabled)
       ├→ VerificationHandler.verify(context)    — one per VerificationType
       │    └→ VerificationProvider.verify(input) — actual validation logic
       ├→ metrics recording
       └→ cache put (if enabled)
```

- **Handler** (`VerificationHandler`): orchestrates one verification type — calls provider, builds normalized/enriched output, computes score
- **Provider** (`VerificationProvider`): performs the actual validation (local algorithm or external API call)
- **Executor** (`DefaultVerificationExecutor`): dispatches to the correct handler, manages cache, metrics, fallback
- **CompositeHandler**: routes multi-field requests through the executor (not directly to handlers)

## Supported Verification Types

| Type | Handler | Provider |
|------|---------|----------|
| IBAN | IbanVerificationHandler | IbanLocalVerificationProvider (Mod-97) |
| BIC | BicVerificationHandler | BicLocalVerificationProvider, BicBankEnrichmentProvider |
| PHONE | PhoneVerificationHandler | PhoneValidationProvider (libphonenumber) |
| ADDRESS | AddressVerificationHandler | AddressValidationProvider |
| NAME_MATCH | NameMatchVerificationHandler | NameMatchProvider (ICU4J) |
| CARD_BIN | CardBinVerificationHandler | CardBinLocalProvider |
| IP | IpVerificationHandler | IpLocalProvider, IpCountryEnrichmentProvider |
| COUNTRY | CountryVerificationHandler | CountryLocalProvider |
| CURRENCY | CurrencyVerificationHandler | CurrencyLocalProvider |
| COMPOSITE | CompositeVerificationHandler | (delegates to executor) |

## Non-Negotiable Rules

1. **Valid semantics must be derived from data** — never hardcode `valid=true`
2. **IBAN must use ISO 13616 Mod-97** — the `IbanLocalVerificationProvider` implements the full algorithm with country-length table
3. **Composite verification must go through the executor** — not directly to handlers — to get cache, metrics, and fallback
4. **Error responses must be structured** — `VerificationError` with `code`, `message`, `retryable`
5. **Confidence scores** — must reflect actual validation quality (0.0–1.0)
6. **Cache strategy** — configurable per type via `VerificationCacheProperties`

## Fully Standalone — Zero External Paytend Dependencies

This service has **NO dependency** on `paytend-base`, `paytend-common-*`, or AWS CodeArtifact.
All previously shared capabilities have been internalized:

| Capability | Local Package | Replaces |
|------------|--------------|----------|
| `R<T>` response wrapper | `api.domain.R` | `paytend-base.domain.R` |
| `CurrencyCodeEnum` (ISO 4217) | `api.domain.CurrencyCodeEnum` | `paytend-base.enums.CurrencyCodeEnum` |
| IP geolocation | `core.validation.IpRegionUtils` | `paytend-base.utils.ip.*` |
| Phone validation | `core.validation.PhoneNumberService` / `MobileValidator` | `paytend-common-validation` |
| Address validation | `core.validation.AddressValidator` | `paytend-common-validation` |
| BIC/SWIFT validation | `core.validation.BicValidator` | `paytend-common-validation` |
| Name matching | `core.validation.InternationalNameService` | `paytend-common-validation` |
| Metrics | Direct Micrometer (no wrapper) | `paytend-common-monitoring` |

Direct library dependencies (from Maven Central):
- `libphonenumber` — phone validation
- `icu4j` — Unicode normalization for name matching
- `commons-codec` — Soundex phonetic matching
- `commons-text` — Levenshtein distance
- `ip2region` — offline IP geolocation
- `micrometer-core` — metrics

## Data Standards (ISO Compliance)

| Field | Standard |
|-------|----------|
| IBAN | ISO 13616 (Mod-97 check digit) |
| BIC/SWIFT | ISO 9362 |
| Currency | ISO 4217 |
| Country | ISO 3166-1 alpha-2 |
| Phone | E.164 |

## API Endpoints

| Method | Path | Description |
|--------|------|-------------|
| POST | `/verification` | Single verification |
| POST | `/verification/batch` | Batch verification |
| GET | `/verification/capabilities` | List supported types |
| GET | `/actuator/health` | Health check |
| GET | `/actuator/prometheus` | Prometheus metrics |

## Development Commands

```bash
# Build (no external auth needed — all dependencies from Maven Central)
mvn clean package

# Run tests
mvn test

# Docker (local)
docker-compose up --build

# Run standalone
java -jar paytend-verification/paytend-verification-server/target/paytend-verification-server.jar
```

## Adding a New Verification Type

1. Add enum value in `VerificationType`
2. Create `XxxProvider implements VerificationProvider` in `provider/impl/`
3. Create `XxxVerificationHandler implements VerificationHandler` in `handler/impl/`
4. Add entry in `CompositeVerificationHandler.TYPE_MAPPING` if composite support needed
5. Add cache TTL in `VerificationCacheProperties`
6. Add tests for both provider and handler

## Change Checklist

- [ ] No business logic (L4-PC is domain-agnostic)
- [ ] Valid field derived from actual data, never hardcoded
- [ ] Confidence score reflects real validation quality
- [ ] Structured error responses with retryable flag
- [ ] Cache TTL configured for new types
- [ ] Tests cover provider logic and handler orchestration
- [ ] ISO standards followed for all data fields
