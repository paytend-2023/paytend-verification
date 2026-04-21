package com.paytend.verification.core.handler.impl;

import com.paytend.verification.api.enums.VerificationType;
import com.paytend.verification.api.model.VerificationResponse;
import com.paytend.verification.core.context.VerificationContext;
import com.paytend.verification.core.handler.VerificationHandler;
import com.paytend.verification.core.provider.ProviderResult;
import com.paytend.verification.core.provider.impl.BicBankEnrichmentProvider;
import com.paytend.verification.core.provider.impl.BicLocalVerificationProvider;
import com.paytend.verification.core.scoring.VerificationScoreCalculator;
import com.paytend.verification.core.support.VerificationInputReader;
import com.paytend.verification.core.support.VerificationResponseFactory;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class BicVerificationHandler implements VerificationHandler {

    private final BicLocalVerificationProvider provider;
    private final BicBankEnrichmentProvider enrichmentProvider;
    private final VerificationScoreCalculator scoreCalculator;

    public BicVerificationHandler(BicLocalVerificationProvider provider,
                                  BicBankEnrichmentProvider enrichmentProvider,
                                  VerificationScoreCalculator scoreCalculator) {
        this.provider = provider;
        this.enrichmentProvider = enrichmentProvider;
        this.scoreCalculator = scoreCalculator;
    }

    @Override
    public VerificationType supports() {
        return VerificationType.BIC;
    }

    @Override
    public VerificationResponse verify(VerificationContext context) {
        String bic = VerificationInputReader.requiredString(context.getRequest().getInput(), "bic");
        ProviderResult<Map<String, Object>> result = provider.execute(bic);
        Map<String, Object> normalized = new LinkedHashMap<>();
        normalized.put("bic", result.getPayload().get("bic"));
        normalized.put("country_code", result.getPayload().get("country_code"));
        Map<String, Object> enriched = new LinkedHashMap<>();
        enriched.put("is_active", result.getPayload().get("is_active"));
        enriched.put("format_valid", result.getPayload().get("format_valid"));
        enriched.putAll(enrichmentProvider.enrich(String.valueOf(result.getPayload().get("bic"))));
        return VerificationResponseFactory.success(
            supports(),
            result.isSuccess(),
            normalized,
            enriched,
            result.getSources(),
            scoreCalculator.calculate(result.isSuccess(), 0.60d, 0.80d)
        );
    }
}
