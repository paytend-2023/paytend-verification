package com.paytend.verification.core.provider.impl;

import com.paytend.verification.api.domain.CurrencyCodeEnum;
import com.paytend.verification.core.provider.ProviderResult;
import com.paytend.verification.core.provider.VerificationProvider;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Component
public class CurrencyLocalProvider implements VerificationProvider<String, Map<String, Object>> {

    @Override
    public String providerName() {
        return "iso4217_local";
    }

    @Override
    public ProviderResult<Map<String, Object>> execute(String input) {
        String currencyCode = input.trim().toUpperCase(Locale.ROOT);
        CurrencyCodeEnum currency = CurrencyCodeEnum.fromCode(currencyCode);
        boolean valid = currency != null;
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("currency_code", currencyCode);
        payload.put("currency_name", valid ? currency.getName() : "UNKNOWN");
        payload.put("currency_number_code", valid ? currency.getNumberCode() : null);
        payload.put("format_valid", valid);
        return ProviderResult.<Map<String, Object>>builder()
            .payload(payload)
            .success(valid)
            .sources(List.of(providerName()))
            .build();
    }
}
