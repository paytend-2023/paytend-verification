package com.paytend.verification.core.provider.impl;

import com.paytend.verification.core.provider.ProviderResult;
import com.paytend.verification.core.provider.VerificationProvider;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
import java.util.Map;

@Component
public class IbanLocalVerificationProvider implements VerificationProvider<String, Map<String, Object>> {

    @Override
    public String providerName() {
        return "local_iban_rules";
    }

    @Override
    public ProviderResult<Map<String, Object>> execute(String input) {
        String normalized = input.replace(" ", "").toUpperCase(Locale.ROOT);
        boolean formatValid = normalized.matches("^[A-Z]{2}[0-9A-Z]{13,32}$");
        String countryCode = normalized.length() >= 2 ? normalized.substring(0, 2) : "";
        Map<String, Object> payload = Map.of(
            "iban", input,
            "iban_normalized", normalized,
            "country_code", countryCode,
            "format_valid", formatValid
        );
        return ProviderResult.<Map<String, Object>>builder()
            .payload(payload)
            .success(formatValid)
            .sources(List.of(providerName()))
            .build();
    }
}
