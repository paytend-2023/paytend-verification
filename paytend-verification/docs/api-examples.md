# Verification API Examples

## Base URL

```text
http://localhost:9921
```

## 1. Capabilities

```bash
curl -X GET 'http://localhost:9921/verification/capabilities'
```

## 2. Phone Verification

```bash
curl -X POST 'http://localhost:9921/verification' \
  -H 'Content-Type: application/json' \
  -d '{
    "type": "PHONE",
    "input": {
      "phone_number": "+33612345678"
    }
  }'
```

Use strict mode when you want provider exceptions to surface as request failures instead of fallback responses:

```bash
curl -X POST 'http://localhost:9921/verification' \
  -H 'Content-Type: application/json' \
  -d '{
    "type": "PHONE",
    "input": {
      "phone_number": "+33612345678"
    },
    "options": {
      "strictMode": true,
      "useCache": true,
      "enrich": true
    }
  }'
```

## 3. BIC Verification

```bash
curl -X POST 'http://localhost:9921/verification' \
  -H 'Content-Type: application/json' \
  -d '{
    "type": "BIC",
    "input": {
      "bic": "DEUTDEFF"
    }
  }'
```

## 4. Country Verification

```bash
curl -X POST 'http://localhost:9921/verification' \
  -H 'Content-Type: application/json' \
  -d '{
    "type": "COUNTRY",
    "input": {
      "country_code": "GB"
    }
  }'
```

## 5. Currency Verification

```bash
curl -X POST 'http://localhost:9921/verification' \
  -H 'Content-Type: application/json' \
  -d '{
    "type": "CURRENCY",
    "input": {
      "currency_code": "EUR"
    }
  }'
```

## 6. Batch Verification

```bash
curl -X POST 'http://localhost:9921/verification/batch' \
  -H 'Content-Type: application/json' \
  -d '{
    "requests": [
      {
        "type": "PHONE",
        "input": {
          "phone_number": "+33612345678"
        }
      },
      {
        "type": "COUNTRY",
        "input": {
          "country_code": "GB"
        }
      },
      {
        "type": "CURRENCY",
        "input": {
          "currency_code": "EUR"
        }
      }
    ]
  }'
```

## 7. Composite Verification

```bash
curl -X POST 'http://localhost:9921/verification' \
  -H 'Content-Type: application/json' \
  -d '{
    "type": "COMPOSITE",
    "input": {
      "iban": "GB29NWBK60161331926819",
      "phone": "+447911123456",
      "ip": "8.8.8.8",
      "country_code": "GB",
      "currency_code": "GBP"
    }
  }'
```

## 8. Composite Verification With Mismatch

```bash
curl -X POST 'http://localhost:9921/verification' \
  -H 'Content-Type: application/json' \
  -d '{
    "type": "COMPOSITE",
    "input": {
      "iban": "GB29NWBK60161331926819",
      "phone": "+33612345678",
      "country_code": "GB",
      "currency_code": "EUR"
    }
  }'
```

Expected consistency detail examples:

- `iban_phone_country_mismatch`
- `currency_country_mismatch`

## 10. Cache Metadata Example

Repeated requests with the same input can return:

```json
{
  "metadata": {
    "type": "phone",
    "version": "v1",
    "source": ["libphonenumber", "cache"],
    "cacheHit": true,
    "degraded": false
  }
}
```

## 11. Degraded Response Example

When fallback is enabled and a provider fails unexpectedly, the response can degrade instead of failing the whole request:

```json
{
  "valid": false,
  "consistency": {
    "status": "degraded",
    "details": []
  },
  "metadata": {
    "type": "phone",
    "version": "v1",
    "source": ["internal_fallback"],
    "cacheHit": false,
    "degraded": true
  },
  "confidenceScore": 0.2
}
```

## 9. Name Match

```bash
curl -X POST 'http://localhost:9921/verification' \
  -H 'Content-Type: application/json' \
  -d '{
    "type": "NAME_MATCH",
    "input": {
      "reference_name": "Thomas Jackson",
      "input_name": "Tom Jackson"
    }
  }'
```
