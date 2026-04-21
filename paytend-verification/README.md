# Paytend Verification

Verification 模块提供统一的数据核验入口，聚合现有 validation 能力并输出统一 schema。

说明:
- `BIC` 会在本地规则校验基础上，尝试补全银行名称、分支、国家、币种等信息
- `IP` 会先返回本地 `ip2region` 结果，并在参数服务可用时尝试补全更可靠的国家代码
- `executor` 层已支持统一缓存、基础指标、非严格模式 fallback
- 缓存后端支持 `memory` 与 `redis` 两种模式，默认是 `memory`

## Modules

- `paytend-verification-api`: 请求/响应协议、错误码、枚举
- `paytend-verification-core`: handler、provider、executor、一致性校验
- `paytend-verification-server`: Spring Boot 服务入口与 HTTP API

## Docs

- [API Examples](./docs/api-examples.md)
- [Local Run Checklist](./docs/local-run-checklist.md)

## Endpoints

- `POST /verification`
- `POST /verification/batch`
- `GET /verification/capabilities`

## Runtime Features

- 统一缓存:
  - 默认按 `type + input` 命中
  - 元数据会返回 `cacheHit`
  - 支持 `memory` 和 `redis`
- 统一降级:
  - 非严格模式下，provider 意外异常会返回 `degraded` 响应
  - 元数据会返回 `degraded`
- 基础指标:
  - `verification_request_total`
  - `verification_success_total`
  - `verification_failure_total`
  - `verification_latency_ms`
  - `verification_provider_fallback_total`
  - `verification_cache_hit_total`

## Key Config

```yaml
paytend:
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
      bic-ttl-seconds: 604800
```

Redis 模式示例:

```yaml
paytend:
  verification:
    cache:
      mode: redis

spring:
  data:
    redis:
      host: 127.0.0.1
      port: 6379
      database: 0
      timeout: 2s
```

## Supported Types

- `IBAN`
- `BIC`
- `PHONE`
- `ADDRESS`
- `NAME_MATCH`
- `CARD_BIN`
- `IP`
- `COUNTRY`
- `CURRENCY`
- `COMPOSITE`

## Example: phone

```json
{
  "type": "PHONE",
  "input": {
    "phone_number": "+33612345678"
  }
}
```

## Example: composite

```json
{
  "type": "COMPOSITE",
  "input": {
    "iban": "GB29NWBK60161331926819",
    "phone": "+447911123456",
    "ip": "8.8.8.8",
    "address": "10 Downing Street, London"
  }
}
```

## Example Response

```json
{
  "valid": true,
  "normalized": {},
  "enriched": {},
  "consistency": {
    "status": "matched",
    "details": []
  },
  "metadata": {
    "type": "phone",
    "version": "v1",
    "source": ["libphonenumber"],
    "cacheHit": false,
    "degraded": false
  },
  "confidenceScore": 0.93,
  "latencyMs": 32
}
```

## Delivery Notes

- 已验证:
  - `mvn -Dmaven.repo.local=$PWD/.m2-local -pl paytend-verification/paytend-verification-server -am test-compile -DskipTests`
  - `mvn -Dmaven.repo.local=$PWD/.m2-local -pl paytend-verification/paytend-verification-server -am test`
- 当前仍更适合进入团队联调与二次实现阶段，而不是直接视为生产完成版
