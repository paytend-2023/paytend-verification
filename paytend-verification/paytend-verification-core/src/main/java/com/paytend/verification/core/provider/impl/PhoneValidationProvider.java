package com.paytend.verification.core.provider.impl;

import com.paytend.verification.core.validation.MobileValidator;
import com.paytend.verification.core.validation.PhoneNumberService;
import com.paytend.verification.core.provider.ProviderResult;
import com.paytend.verification.core.provider.VerificationProvider;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class PhoneValidationProvider implements VerificationProvider<String, Map<String, Object>> {

    private final MobileValidator validator = new MobileValidator(new PhoneNumberService());

    @Override
    public String providerName() {
        return "libphonenumber";
    }

    @Override
    public ProviderResult<Map<String, Object>> execute(String input) {
        MobileValidator.MobileInfo info = validator.validate(input);
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("phone_number_raw", info.getOriginalNumber());
        payload.put("phone_number_e164", info.getOriginalNumber());
        payload.put("country_code", info.getCountry());
        payload.put("line_type", info.getNumberType());
        payload.put("format_valid", info.isValid());
        return ProviderResult.<Map<String, Object>>builder()
            .payload(payload)
            .success(info.isValid())
            .sources(List.of(providerName()))
            .build();
    }
}
