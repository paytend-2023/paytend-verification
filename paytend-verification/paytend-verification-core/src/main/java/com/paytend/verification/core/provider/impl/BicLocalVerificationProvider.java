package com.paytend.verification.core.provider.impl;

import com.paytend.verification.core.provider.ProviderResult;
import com.paytend.verification.core.provider.VerificationProvider;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
import java.util.Map;

@Component
public class BicLocalVerificationProvider implements VerificationProvider<String, Map<String, Object>> {

    @Override
    public String providerName() {
        return "local_bic_rules";
    }

    @Override
    public ProviderResult<Map<String, Object>> execute(String input) {
        String normalized = input.replace(" ", "").toUpperCase(Locale.ROOT);
        boolean formatValid = normalized.matches("^[A-Z]{6}[A-Z0-9]{2}([A-Z0-9]{3})?$");
        String countryCode = normalized.length() >= 6 ? normalized.substring(4, 6) : "";
        Map<String, Object> payload = Map.of(
            "bic", normalized,
            "country_code", countryCode,
            "format_valid", formatValid,
            "is_active", Boolean.TRUE
        );
        return ProviderResult.<Map<String, Object>>builder()
            .payload(payload)
            .success(formatValid)
            .sources(List.of(providerName()))
            .build();
    }
}
