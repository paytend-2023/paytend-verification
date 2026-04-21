package com.paytend.verification.core.handler.impl;

import com.paytend.verification.api.enums.VerificationType;
import com.paytend.verification.api.model.VerificationResponse;
import com.paytend.verification.core.context.VerificationContext;
import com.paytend.verification.core.handler.VerificationHandler;
import com.paytend.verification.core.provider.ProviderResult;
import com.paytend.verification.core.provider.impl.AddressValidationProvider;
import com.paytend.verification.core.scoring.VerificationScoreCalculator;
import com.paytend.verification.core.support.VerificationInputReader;
import com.paytend.verification.core.support.VerificationResponseFactory;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class AddressVerificationHandler implements VerificationHandler {

    private final AddressValidationProvider provider;
    private final VerificationScoreCalculator scoreCalculator;

    public AddressVerificationHandler(AddressValidationProvider provider, VerificationScoreCalculator scoreCalculator) {
        this.provider = provider;
        this.scoreCalculator = scoreCalculator;
    }

    @Override
    public VerificationType supports() {
        return VerificationType.ADDRESS;
    }

    @Override
    public VerificationResponse verify(VerificationContext context) {
        String address = VerificationInputReader.requiredString(context.getRequest().getInput(), "address");
        ProviderResult<Map<String, Object>> result = provider.execute(address);
        Map<String, Object> normalized = new LinkedHashMap<>();
        normalized.put("address_full", result.getPayload().get("address_full"));
        Map<String, Object> enriched = new LinkedHashMap<>();
        enriched.put("formatted_address", result.getPayload().get("formatted_address"));
        enriched.put("latitude", result.getPayload().get("latitude"));
        enriched.put("longitude", result.getPayload().get("longitude"));
        return VerificationResponseFactory.success(
            supports(),
            true,
            normalized,
            enriched,
            result.getSources(),
            scoreCalculator.calculate(true, 0.80d, 0.80d)
        );
    }
}
