package com.paytend.verification.core.handler.impl;

import com.paytend.verification.api.enums.VerificationType;
import com.paytend.verification.api.model.VerificationResponse;
import com.paytend.verification.core.context.VerificationContext;
import com.paytend.verification.core.handler.VerificationHandler;
import com.paytend.verification.core.provider.ProviderResult;
import com.paytend.verification.core.provider.impl.PhoneValidationProvider;
import com.paytend.verification.core.scoring.VerificationScoreCalculator;
import com.paytend.verification.core.support.VerificationInputReader;
import com.paytend.verification.core.support.VerificationResponseFactory;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class PhoneVerificationHandler implements VerificationHandler {

    private final PhoneValidationProvider provider;
    private final VerificationScoreCalculator scoreCalculator;

    public PhoneVerificationHandler(PhoneValidationProvider provider, VerificationScoreCalculator scoreCalculator) {
        this.provider = provider;
        this.scoreCalculator = scoreCalculator;
    }

    @Override
    public VerificationType supports() {
        return VerificationType.PHONE;
    }

    @Override
    public VerificationResponse verify(VerificationContext context) {
        String phoneNumber = VerificationInputReader.requiredString(context.getRequest().getInput(), "phone_number");
        ProviderResult<Map<String, Object>> result = provider.execute(phoneNumber);
        Map<String, Object> normalized = new LinkedHashMap<>();
        normalized.put("phone_number_raw", result.getPayload().get("phone_number_raw"));
        normalized.put("phone_number_e164", result.getPayload().get("phone_number_e164"));
        normalized.put("country_code", result.getPayload().get("country_code"));
        Map<String, Object> enriched = new LinkedHashMap<>();
        enriched.put("line_type", result.getPayload().get("line_type"));
        enriched.put("format_valid", result.getPayload().get("format_valid"));
        return VerificationResponseFactory.success(
            supports(),
            result.isSuccess(),
            normalized,
            enriched,
            result.getSources(),
            scoreCalculator.calculate(result.isSuccess(), 0.80d, 0.80d)
        );
    }
}
