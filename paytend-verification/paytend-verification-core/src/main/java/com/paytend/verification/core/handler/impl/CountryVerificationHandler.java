package com.paytend.verification.core.handler.impl;

import com.paytend.verification.api.enums.VerificationType;
import com.paytend.verification.api.model.VerificationResponse;
import com.paytend.verification.core.context.VerificationContext;
import com.paytend.verification.core.handler.VerificationHandler;
import com.paytend.verification.core.provider.ProviderResult;
import com.paytend.verification.core.provider.impl.CountryLocalProvider;
import com.paytend.verification.core.scoring.VerificationScoreCalculator;
import com.paytend.verification.core.support.VerificationInputReader;
import com.paytend.verification.core.support.VerificationResponseFactory;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class CountryVerificationHandler implements VerificationHandler {

    private final CountryLocalProvider provider;
    private final VerificationScoreCalculator scoreCalculator;

    public CountryVerificationHandler(CountryLocalProvider provider, VerificationScoreCalculator scoreCalculator) {
        this.provider = provider;
        this.scoreCalculator = scoreCalculator;
    }

    @Override
    public VerificationType supports() {
        return VerificationType.COUNTRY;
    }

    @Override
    public VerificationResponse verify(VerificationContext context) {
        String countryCode = VerificationInputReader.requiredString(context.getRequest().getInput(), "country_code");
        ProviderResult<Map<String, Object>> result = provider.execute(countryCode);
        Map<String, Object> normalized = new LinkedHashMap<>();
        normalized.put("country_code", result.getPayload().get("country_code"));
        Map<String, Object> enriched = new LinkedHashMap<>();
        enriched.put("country_name", result.getPayload().get("country_name"));
        enriched.put("region", result.getPayload().get("region"));
        enriched.put("format_valid", result.getPayload().get("format_valid"));
        return VerificationResponseFactory.success(
            supports(),
            result.isSuccess(),
            normalized,
            enriched,
            result.getSources(),
            scoreCalculator.calculate(result.isSuccess(), 0.70d, 0.80d)
        );
    }
}
