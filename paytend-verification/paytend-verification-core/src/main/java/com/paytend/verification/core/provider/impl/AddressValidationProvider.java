package com.paytend.verification.core.provider.impl;

import com.paytend.verification.core.validation.AddressInfo;
import com.paytend.verification.core.validation.AddressInput;
import com.paytend.verification.core.validation.AddressValidator;
import com.paytend.verification.core.provider.ProviderResult;
import com.paytend.verification.core.provider.VerificationProvider;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class AddressValidationProvider implements VerificationProvider<String, Map<String, Object>> {

    private final AddressValidator addressValidator;

    public AddressValidationProvider(AddressValidator addressValidator) {
        this.addressValidator = addressValidator;
    }

    @Override
    public String providerName() {
        return "google_maps";
    }

    @Override
    public ProviderResult<Map<String, Object>> execute(String input) {
        AddressInfo info = addressValidator.validate(AddressInput.builder().address(input).build());
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("address_full", info.getFormattedAddress());
        payload.put("formatted_address", info.getFormattedAddress());
        payload.put("latitude", info.getLatitude());
        payload.put("longitude", info.getLongitude());
        return ProviderResult.<Map<String, Object>>builder()
            .payload(payload)
            .success(true)
            .sources(List.of(providerName()))
            .build();
    }
}
