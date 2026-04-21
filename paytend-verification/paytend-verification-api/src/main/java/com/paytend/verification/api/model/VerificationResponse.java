package com.paytend.verification.api.model;

import lombok.Data;

import java.util.LinkedHashMap;
import java.util.Map;

@Data
public class VerificationResponse {

    private boolean valid;

    private Map<String, Object> normalized = new LinkedHashMap<>();

    private Map<String, Object> enriched = new LinkedHashMap<>();

    private ConsistencyResult consistency = new ConsistencyResult();

    private VerificationMetadata metadata = new VerificationMetadata();

    private Double confidenceScore;

    private Long latencyMs;
}
