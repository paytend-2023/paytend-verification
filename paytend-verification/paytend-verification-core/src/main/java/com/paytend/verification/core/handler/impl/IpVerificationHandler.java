package com.paytend.verification.core.handler.impl;

import com.paytend.verification.api.enums.VerificationType;
import com.paytend.verification.api.model.VerificationResponse;
import com.paytend.verification.core.context.VerificationContext;
import com.paytend.verification.core.handler.VerificationHandler;
import com.paytend.verification.core.provider.ProviderResult;
import com.paytend.verification.core.provider.impl.IpCountryEnrichmentProvider;
import com.paytend.verification.core.provider.impl.IpLocalProvider;
import com.paytend.verification.core.scoring.VerificationScoreCalculator;
import com.paytend.verification.core.support.VerificationInputReader;
import com.paytend.verification.core.support.VerificationResponseFactory;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class IpVerificationHandler implements VerificationHandler {

    private final IpLocalProvider provider;
    private final IpCountryEnrichmentProvider enrichmentProvider;
    private final VerificationScoreCalculator scoreCalculator;

    public IpVerificationHandler(IpLocalProvider provider,
                                 IpCountryEnrichmentProvider enrichmentProvider,
                                 VerificationScoreCalculator scoreCalculator) {
        this.provider = provider;
        this.enrichmentProvider = enrichmentProvider;
        this.scoreCalculator = scoreCalculator;
    }

    @Override
    public VerificationType supports() {
        return VerificationType.IP;
    }

    @Override
    public VerificationResponse verify(VerificationContext context) {
        String ip = VerificationInputReader.requiredString(context.getRequest().getInput(), "ip");
        ProviderResult<Map<String, Object>> result = provider.execute(ip);
        Map<String, Object> externalEnriched = enrichmentProvider.enrich(ip);
        Map<String, Object> normalized = new LinkedHashMap<>();
        normalized.put("ip", result.getPayload().get("ip"));
        Map<String, Object> enriched = new LinkedHashMap<>();
        enriched.put("country_code", externalEnriched.getOrDefault("country_code", result.getPayload().get("country_code")));
        enriched.put("city", result.getPayload().get("city"));
        enriched.put("isp", result.getPayload().get("isp"));
        enriched.put("asn", result.getPayload().get("asn"));
        enriched.put("region_text", result.getPayload().get("region_text"));
        return VerificationResponseFactory.success(
            supports(),
            true,
            normalized,
            enriched,
            result.getSources(),
            scoreCalculator.calculate(true, 0.60d, 0.80d)
        );
    }
}
