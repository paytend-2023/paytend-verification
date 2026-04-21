package com.paytend.verification.core.handler.impl;

import com.paytend.verification.api.enums.VerificationType;
import com.paytend.verification.api.model.VerificationResponse;
import com.paytend.verification.core.context.VerificationContext;
import com.paytend.verification.core.handler.VerificationHandler;
import com.paytend.verification.core.provider.ProviderResult;
import com.paytend.verification.core.provider.impl.IbanLocalVerificationProvider;
import com.paytend.verification.core.scoring.VerificationScoreCalculator;
import com.paytend.verification.core.support.VerificationInputReader;
import com.paytend.verification.core.support.VerificationResponseFactory;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class IbanVerificationHandler implements VerificationHandler {

    private final IbanLocalVerificationProvider provider;
    private final VerificationScoreCalculator scoreCalculator;

    public IbanVerificationHandler(IbanLocalVerificationProvider provider, VerificationScoreCalculator scoreCalculator) {
        this.provider = provider;
        this.scoreCalculator = scoreCalculator;
    }

    @Override
    public VerificationType supports() {
        return VerificationType.IBAN;
    }

    @Override
    public VerificationResponse verify(VerificationContext context) {
        String iban = VerificationInputReader.requiredString(context.getRequest().getInput(), "iban");
        ProviderResult<Map<String, Object>> result = provider.execute(iban);
        Map<String, Object> normalized = new LinkedHashMap<>();
        normalized.put("iban", result.getPayload().get("iban"));
        normalized.put("iban_normalized", result.getPayload().get("iban_normalized"));
        normalized.put("country_code", result.getPayload().get("country_code"));
        Map<String, Object> enriched = new LinkedHashMap<>();
        enriched.put("format_valid", result.getPayload().get("format_valid"));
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
