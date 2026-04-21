package com.paytend.verification.core.provider.impl;

import com.paytend.verification.core.validation.InternationalNameService;
import com.paytend.verification.core.provider.ProviderResult;
import com.paytend.verification.core.provider.VerificationProvider;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class NameMatchProvider implements VerificationProvider<Map<String, String>, Map<String, Object>> {

    @Override
    public String providerName() {
        return "international_name_service";
    }

    @Override
    public ProviderResult<Map<String, Object>> execute(Map<String, String> input) {
        String referenceName = input.getOrDefault("reference_name", "");
        String inputName = input.getOrDefault("input_name", "");
        boolean matched = InternationalNameService.checkAccountName(referenceName, inputName);
        Map<String, Object> payload = Map.of(
            "full_name", inputName,
            "normalized_name", inputName.trim().toLowerCase(),
            "reference_name", referenceName,
            "matched", matched
        );
        return ProviderResult.<Map<String, Object>>builder()
            .payload(payload)
            .success(matched)
            .sources(List.of(providerName()))
            .build();
    }
}
