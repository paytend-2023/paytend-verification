package com.paytend.verification.core.consistency;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class VerificationConsistencyChecker {

    public ConsistencyCheckResult check(Map<String, Map<String, Object>> normalizedByType,
                                        Map<String, Map<String, Object>> enrichedByType) {
        List<String> details = new ArrayList<>();

        compareCountry("iban", normalizedByType.get("iban"), "phone", normalizedByType.get("phone"), details,
            "iban_phone_country_mismatch");
        compareCountry("iban", normalizedByType.get("iban"), "ip", enrichedByType.get("ip"), details,
            "iban_ip_country_mismatch");
        compareCountry("phone", normalizedByType.get("phone"), "address", enrichedByType.get("address"), details,
            "phone_address_country_mismatch");
        compareCountry("country", normalizedByType.get("country"), "phone", normalizedByType.get("phone"), details,
            "country_phone_mismatch");
        compareCurrencyCountry(normalizedByType.get("currency"), normalizedByType.get("country"), details);

        if (details.isEmpty()) {
            if (normalizedByType.size() + enrichedByType.size() <= 1) {
                return new ConsistencyCheckResult("not_applicable", List.of(), 0.80d);
            }
            return new ConsistencyCheckResult("matched", List.of(), 1.0d);
        }

        return new ConsistencyCheckResult("mismatched", details, 0.20d);
    }

    private void compareCountry(String leftName,
                                Map<String, Object> left,
                                String rightName,
                                Map<String, Object> right,
                                List<String> details,
                                String errorCode) {
        String leftCountry = getCountry(left);
        String rightCountry = getCountry(right);
        if (isComparable(leftCountry) && isComparable(rightCountry) && !leftCountry.equalsIgnoreCase(rightCountry)) {
            details.add(errorCode);
        }
    }

    private String getCountry(Map<String, Object> data) {
        if (data == null) {
            return null;
        }
        Object value = data.get("country_code");
        return value == null ? null : String.valueOf(value).trim();
    }

    private boolean isComparable(String country) {
        return country != null && !country.isBlank() && !"UNKNOWN".equalsIgnoreCase(country);
    }

    private void compareCurrencyCountry(Map<String, Object> currency,
                                        Map<String, Object> country,
                                        List<String> details) {
        String currencyCode = getValue(currency, "currency_code");
        String countryCode = getValue(country, "country_code");
        if (currencyCode == null || countryCode == null || currencyCode.isBlank() || countryCode.isBlank()) {
            return;
        }
        if ("UNKNOWN".equalsIgnoreCase(currencyCode) || "UNKNOWN".equalsIgnoreCase(countryCode)) {
            return;
        }
        if (!isCurrencyLikelyForCountry(currencyCode, countryCode)) {
            details.add("currency_country_mismatch");
        }
    }

    private boolean isCurrencyLikelyForCountry(String currencyCode, String countryCode) {
        return switch (countryCode.toUpperCase()) {
            case "GB" -> "GBP".equals(currencyCode);
            case "US" -> "USD".equals(currencyCode);
            case "CN" -> "CNY".equals(currencyCode);
            case "JP" -> "JPY".equals(currencyCode);
            case "CH" -> "CHF".equals(currencyCode);
            case "CA" -> "CAD".equals(currencyCode);
            case "AU" -> "AUD".equals(currencyCode);
            case "NZ" -> "NZD".equals(currencyCode);
            case "SG" -> "SGD".equals(currencyCode);
            case "HK" -> "HKD".equals(currencyCode);
            case "IN" -> "INR".equals(currencyCode);
            case "SE" -> "SEK".equals(currencyCode);
            case "NO" -> "NOK".equals(currencyCode);
            case "DK" -> "DKK".equals(currencyCode);
            case "PL" -> "PLN".equals(currencyCode);
            case "TR" -> "TRY".equals(currencyCode);
            case "AE" -> "AED".equals(currencyCode);
            case "SA" -> "SAR".equals(currencyCode);
            case "ZA" -> "ZAR".equals(currencyCode);
            case "BR" -> "BRL".equals(currencyCode);
            case "MX" -> "MXN".equals(currencyCode);
            case "AR" -> "ARS".equals(currencyCode);
            case "KR" -> "KRW".equals(currencyCode);
            case "TH" -> "THB".equals(currencyCode);
            case "MY" -> "MYR".equals(currencyCode);
            case "ID" -> "IDR".equals(currencyCode);
            case "PH" -> "PHP".equals(currencyCode);
            case "VN" -> "VND".equals(currencyCode);
            case "FR", "DE", "IT", "ES", "NL", "BE", "IE", "PT", "AT", "FI", "GR", "LU", "LT", "LV", "EE", "SK", "SI", "CY", "MT", "HR" ->
                "EUR".equals(currencyCode);
            default -> true;
        };
    }

    private String getValue(Map<String, Object> data, String key) {
        if (data == null) {
            return null;
        }
        Object value = data.get(key);
        return value == null ? null : String.valueOf(value).trim();
    }
}
