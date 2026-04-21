package com.paytend.verification.core.provider.impl;

import com.paytend.verification.core.validation.SwiftInfo;
import com.paytend.verification.core.validation.SwiftInput;
import com.paytend.verification.core.validation.BicValidator;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class BicBankEnrichmentProvider {

    private final BicValidator bicValidator;

    public BicBankEnrichmentProvider(BicValidator bicValidator) {
        this.bicValidator = bicValidator;
    }

    public Map<String, Object> enrich(String bic) {
        try {
            SwiftInfo info = bicValidator.validate(SwiftInput.builder()
                .identifierType("bic_swift")
                .identifierValue(bic)
                .build());
            if (info == null) {
                return Map.of();
            }
            Map<String, Object> enriched = new LinkedHashMap<>();
            putIfNotBlank(enriched, "bank_name", info.getBankName());
            putIfNotBlank(enriched, "branch_code", info.getBankBranch());
            putIfNotBlank(enriched, "bank_address", info.getBankAddress());
            putIfNotBlank(enriched, "bank_city", info.getBankCity());
            putIfNotBlank(enriched, "bank_state", info.getBankState());
            putIfNotBlank(enriched, "postal_code", info.getBankPostCode());
            putIfNotBlank(enriched, "country_code", info.getBankCountryISO());
            putIfNotBlank(enriched, "country_name", info.getBankCountry());
            putIfNotBlank(enriched, "currency_code", info.getCurrency());
            return enriched;
        } catch (Exception ex) {
            return Map.of();
        }
    }

    private void putIfNotBlank(Map<String, Object> map, String key, String value) {
        if (value != null && !value.isBlank()) {
            map.put(key, value);
        }
    }
}
