package com.paytend.verification.core.provider.impl;

import com.paytend.verification.core.provider.ProviderResult;
import com.paytend.verification.core.provider.VerificationProvider;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Component
public class CountryLocalProvider implements VerificationProvider<String, Map<String, Object>> {

    private static final Set<String> ISO_COUNTRIES = Set.of(Locale.getISOCountries());

    @Override
    public String providerName() {
        return "java_locale_country";
    }

    @Override
    public ProviderResult<Map<String, Object>> execute(String input) {
        String countryCode = input.trim().toUpperCase(Locale.ROOT);
        boolean valid = ISO_COUNTRIES.contains(countryCode);
        Locale locale = valid ? Locale.of("", countryCode) : null;
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("country_code", countryCode);
        payload.put("country_name", valid ? locale.getDisplayCountry(Locale.ENGLISH) : "UNKNOWN");
        payload.put("region", resolveRegion(countryCode));
        payload.put("format_valid", valid);
        return ProviderResult.<Map<String, Object>>builder()
            .payload(payload)
            .success(valid)
            .sources(List.of(providerName()))
            .build();
    }

    private String resolveRegion(String countryCode) {
        return switch (countryCode) {
            case "GB", "FR", "DE", "ES", "IT", "NL", "BE", "IE", "PT", "CH", "PL", "SE", "NO", "DK", "FI" -> "EUROPE";
            case "US", "CA", "MX" -> "NORTH_AMERICA";
            case "CN", "JP", "KR", "SG", "HK", "IN", "MY", "TH", "VN", "ID", "PH" -> "ASIA";
            case "AU", "NZ" -> "OCEANIA";
            case "BR", "AR", "CL", "CO", "PE", "UY", "PY" -> "SOUTH_AMERICA";
            case "ZA", "NG", "KE", "EG", "MA", "GH" -> "AFRICA";
            default -> "UNKNOWN";
        };
    }
}
