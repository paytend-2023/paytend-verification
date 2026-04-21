package com.paytend.verification.core.handler.impl;

import com.paytend.verification.api.enums.VerificationType;
import com.paytend.verification.api.model.VerificationResponse;
import com.paytend.verification.core.context.VerificationContext;
import com.paytend.verification.core.handler.VerificationHandler;
import com.paytend.verification.core.provider.ProviderResult;
import com.paytend.verification.core.provider.impl.NameMatchProvider;
import com.paytend.verification.core.scoring.VerificationScoreCalculator;
import com.paytend.verification.core.support.VerificationInputReader;
import com.paytend.verification.core.support.VerificationResponseFactory;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class NameMatchVerificationHandler implements VerificationHandler {

    private final NameMatchProvider provider;
    private final VerificationScoreCalculator scoreCalculator;

    public NameMatchVerificationHandler(NameMatchProvider provider, VerificationScoreCalculator scoreCalculator) {
        this.provider = provider;
        this.scoreCalculator = scoreCalculator;
    }

    @Override
    public VerificationType supports() {
        return VerificationType.NAME_MATCH;
    }

    @Override
    public VerificationResponse verify(VerificationContext context) {
        String referenceName = VerificationInputReader.requiredString(context.getRequest().getInput(), "reference_name");
        String inputName = VerificationInputReader.requiredString(context.getRequest().getInput(), "input_name");
        ProviderResult<Map<String, Object>> result = provider.execute(Map.of(
            "reference_name", referenceName,
            "input_name", inputName
        ));
        Map<String, Object> normalized = new LinkedHashMap<>();
        normalized.put("full_name", result.getPayload().get("full_name"));
        normalized.put("normalized_name", result.getPayload().get("normalized_name"));
        Map<String, Object> enriched = new LinkedHashMap<>();
        enriched.put("reference_name", result.getPayload().get("reference_name"));
        enriched.put("matched", result.getPayload().get("matched"));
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
