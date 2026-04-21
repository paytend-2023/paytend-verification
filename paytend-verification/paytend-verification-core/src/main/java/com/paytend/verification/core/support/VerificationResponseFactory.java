package com.paytend.verification.core.support;

import com.paytend.verification.api.enums.VerificationType;
import com.paytend.verification.api.model.ConsistencyResult;
import com.paytend.verification.api.model.VerificationResponse;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public final class VerificationResponseFactory {

    private VerificationResponseFactory() {
    }

    public static VerificationResponse success(
        VerificationType type,
        boolean valid,
        Map<String, Object> normalized,
        Map<String, Object> enriched,
        List<String> sources,
        Double confidenceScore
    ) {
        VerificationResponse response = new VerificationResponse();
        response.setValid(valid);
        response.setNormalized(normalized);
        response.setEnriched(enriched);
        response.getMetadata().setType(type.name().toLowerCase());
        response.getMetadata().setVersion("v1");
        response.getMetadata().setSource(sources);
        response.getMetadata().setTimestamp(Instant.now());
        response.getMetadata().setCacheHit(Boolean.FALSE);
        response.getMetadata().setDegraded(Boolean.FALSE);
        ConsistencyResult consistency = new ConsistencyResult();
        consistency.setStatus("not_applicable");
        response.setConsistency(consistency);
        response.setConfidenceScore(confidenceScore);
        return response;
    }

    public static VerificationResponse fallback(VerificationType type, String source, Double confidenceScore) {
        VerificationResponse response = success(
            type,
            false,
            Map.of(),
            Map.of(),
            List.of(source),
            confidenceScore
        );
        response.getMetadata().setDegraded(Boolean.TRUE);
        response.getConsistency().setStatus("degraded");
        return response;
    }
}
