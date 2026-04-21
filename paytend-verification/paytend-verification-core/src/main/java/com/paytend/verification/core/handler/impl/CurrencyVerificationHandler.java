package com.paytend.verification.core.handler.impl;

import com.paytend.verification.api.enums.VerificationType;
import com.paytend.verification.api.model.VerificationResponse;
import com.paytend.verification.core.context.VerificationContext;
import com.paytend.verification.core.handler.VerificationHandler;
import com.paytend.verification.core.provider.ProviderResult;
import com.paytend.verification.core.provider.impl.CurrencyLocalProvider;
import com.paytend.verification.core.scoring.VerificationScoreCalculator;
import com.paytend.verification.core.support.VerificationInputReader;
import com.paytend.verification.core.support.VerificationResponseFactory;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class CurrencyVerificationHandler implements VerificationHandler {

    private final CurrencyLocalProvider provider;
    private final VerificationScoreCalculator scoreCalculator;

    public CurrencyVerificationHandler(CurrencyLocalProvider provider, VerificationScoreCalculator scoreCalculator) {
        this.provider = provider;
        this.scoreCalculator = scoreCalculator;
    }

    @Override
    public VerificationType supports() {
        return VerificationType.CURRENCY;
    }

    @Override
    public VerificationResponse verify(VerificationContext context) {
        String currencyCode = VerificationInputReader.requiredString(context.getRequest().getInput(), "currency_code");
        ProviderResult<Map<String, Object>> result = provider.execute(currencyCode);
        Map<String, Object> normalized = new LinkedHashMap<>();
        normalized.put("currency_code", result.getPayload().get("currency_code"));
        Map<String, Object> enriched = new LinkedHashMap<>();
        enriched.put("currency_name", result.getPayload().get("currency_name"));
        enriched.put("currency_number_code", result.getPayload().get("currency_number_code"));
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
