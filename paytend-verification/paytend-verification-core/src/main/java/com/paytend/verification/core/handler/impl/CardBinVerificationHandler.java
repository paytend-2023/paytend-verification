package com.paytend.verification.core.handler.impl;

import com.paytend.verification.api.enums.VerificationType;
import com.paytend.verification.api.model.VerificationResponse;
import com.paytend.verification.core.context.VerificationContext;
import com.paytend.verification.core.handler.VerificationHandler;
import com.paytend.verification.core.provider.ProviderResult;
import com.paytend.verification.core.provider.impl.CardBinLocalProvider;
import com.paytend.verification.core.scoring.VerificationScoreCalculator;
import com.paytend.verification.core.support.VerificationInputReader;
import com.paytend.verification.core.support.VerificationResponseFactory;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class CardBinVerificationHandler implements VerificationHandler {

    private final CardBinLocalProvider provider;
    private final VerificationScoreCalculator scoreCalculator;

    public CardBinVerificationHandler(CardBinLocalProvider provider, VerificationScoreCalculator scoreCalculator) {
        this.provider = provider;
        this.scoreCalculator = scoreCalculator;
    }

    @Override
    public VerificationType supports() {
        return VerificationType.CARD_BIN;
    }

    @Override
    public VerificationResponse verify(VerificationContext context) {
        String cardNumber = VerificationInputReader.requiredString(context.getRequest().getInput(), "card_number");
        ProviderResult<Map<String, Object>> result = provider.execute(cardNumber);
        Map<String, Object> normalized = new LinkedHashMap<>();
        normalized.put("card_bin", result.getPayload().get("card_bin"));
        normalized.put("card_scheme", result.getPayload().get("card_scheme"));
        Map<String, Object> enriched = new LinkedHashMap<>();
        enriched.put("card_type", result.getPayload().get("card_type"));
        enriched.put("card_funding", result.getPayload().get("card_funding"));
        enriched.put("issuer_name", result.getPayload().get("issuer_name"));
        enriched.put("country_code", result.getPayload().get("country_code"));
        enriched.put("luhn_valid", result.getPayload().get("luhn_valid"));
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
