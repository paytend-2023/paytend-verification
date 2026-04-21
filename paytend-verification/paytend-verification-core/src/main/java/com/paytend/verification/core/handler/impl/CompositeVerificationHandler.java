package com.paytend.verification.core.handler.impl;

import com.paytend.verification.api.enums.VerificationErrorCode;
import com.paytend.verification.api.enums.VerificationType;
import com.paytend.verification.api.model.ConsistencyResult;
import com.paytend.verification.api.model.VerificationOptions;
import com.paytend.verification.api.model.VerificationRequest;
import com.paytend.verification.api.model.VerificationResponse;
import com.paytend.verification.core.consistency.ConsistencyCheckResult;
import com.paytend.verification.core.consistency.VerificationConsistencyChecker;
import com.paytend.verification.core.context.VerificationContext;
import com.paytend.verification.core.exception.VerificationException;
import com.paytend.verification.core.handler.VerificationHandler;
import com.paytend.verification.core.scoring.VerificationScoreCalculator;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class CompositeVerificationHandler implements VerificationHandler {

    private static final Map<String, VerificationType> TYPE_MAPPING = Map.ofEntries(
        Map.entry("iban", VerificationType.IBAN),
        Map.entry("bic", VerificationType.BIC),
        Map.entry("phone", VerificationType.PHONE),
        Map.entry("phone_number", VerificationType.PHONE),
        Map.entry("address", VerificationType.ADDRESS),
        Map.entry("name_match", VerificationType.NAME_MATCH),
        Map.entry("card_bin", VerificationType.CARD_BIN),
        Map.entry("card_number", VerificationType.CARD_BIN),
        Map.entry("ip", VerificationType.IP),
        Map.entry("country_code", VerificationType.COUNTRY),
        Map.entry("currency_code", VerificationType.CURRENCY)
    );

    private final Map<VerificationType, VerificationHandler> handlers;
    private final VerificationConsistencyChecker consistencyChecker;
    private final VerificationScoreCalculator scoreCalculator;

    public CompositeVerificationHandler(List<VerificationHandler> handlers,
                                        VerificationConsistencyChecker consistencyChecker,
                                        VerificationScoreCalculator scoreCalculator) {
        this.handlers = handlers.stream()
            .filter(handler -> handler.supports() != VerificationType.COMPOSITE)
            .collect(Collectors.toMap(VerificationHandler::supports, Function.identity()));
        this.consistencyChecker = consistencyChecker;
        this.scoreCalculator = scoreCalculator;
    }

    @Override
    public VerificationType supports() {
        return VerificationType.COMPOSITE;
    }

    @Override
    public VerificationResponse verify(VerificationContext context) {
        Map<String, Object> input = context.getRequest().getInput();
        if (input == null || input.isEmpty()) {
            throw new VerificationException(VerificationErrorCode.VERIFICATION_INVALID_INPUT,
                "Composite verification requires at least one input field");
        }

        Map<String, Map<String, Object>> normalized = new LinkedHashMap<>();
        Map<String, Map<String, Object>> enriched = new LinkedHashMap<>();
        Set<String> sources = new LinkedHashSet<>();
        List<Double> scores = new ArrayList<>();
        boolean allValid = true;

        for (Map.Entry<String, Object> entry : input.entrySet().stream()
            .sorted(Comparator.comparing(Map.Entry::getKey))
            .toList()) {
            VerificationType type = TYPE_MAPPING.get(entry.getKey());
            if (type == null) {
                continue;
            }
            VerificationHandler handler = handlers.get(type);
            if (handler == null) {
                continue;
            }
            VerificationRequest subRequest = new VerificationRequest();
            subRequest.setType(type);
            subRequest.setOptions(defaultOptions(context));
            subRequest.setInput(buildSubInput(entry.getKey(), entry.getValue()));

            VerificationResponse subResponse = handler.verify(VerificationContext.builder()
                .request(subRequest)
                .startTime(Instant.now())
                .cacheEnabled(context.isCacheEnabled())
                .build());

            String key = type.name().toLowerCase();
            normalized.put(key, subResponse.getNormalized());
            enriched.put(key, subResponse.getEnriched());
            sources.addAll(subResponse.getMetadata().getSource());
            scores.add(subResponse.getConfidenceScore());
            allValid = allValid && subResponse.isValid();
        }

        if (normalized.isEmpty() && enriched.isEmpty()) {
            throw new VerificationException(VerificationErrorCode.VERIFICATION_INVALID_INPUT,
                "Composite verification did not find supported input fields");
        }

        ConsistencyCheckResult consistencyCheck = consistencyChecker.check(normalized, enriched);
        VerificationResponse response = new VerificationResponse();
        response.setValid(allValid);
        response.setNormalized(new LinkedHashMap<>(normalizedAsObjectMap(normalized)));
        response.setEnriched(new LinkedHashMap<>(normalizedAsObjectMap(enriched)));
        ConsistencyResult consistency = new ConsistencyResult();
        consistency.setStatus(consistencyCheck.getStatus());
        consistency.setDetails(consistencyCheck.getDetails());
        response.setConsistency(consistency);
        response.getMetadata().setType("composite");
        response.getMetadata().setVersion("v1");
        response.getMetadata().setSource(new ArrayList<>(sources));
        response.getMetadata().setTimestamp(Instant.now());
        response.setConfidenceScore(computeCompositeScore(allValid, scores, consistencyCheck.getScore()));
        return response;
    }

    private VerificationOptions defaultOptions(VerificationContext context) {
        if (context.getRequest().getOptions() != null) {
            return context.getRequest().getOptions();
        }
        return new VerificationOptions();
    }

    private Map<String, Object> buildSubInput(String key, Object value) {
        Map<String, Object> input = new LinkedHashMap<>();
        switch (key) {
            case "iban" -> input.put("iban", value);
            case "bic" -> input.put("bic", value);
            case "phone", "phone_number" -> input.put("phone_number", value);
            case "address" -> input.put("address", value);
            case "card_bin", "card_number" -> input.put("card_number", value);
            case "ip" -> input.put("ip", value);
            case "country_code" -> input.put("country_code", value);
            case "currency_code" -> input.put("currency_code", value);
            default -> {
            }
        }
        if ("name_match".equals(key) && value instanceof Map<?, ?> nameMap) {
            Object referenceName = nameMap.get("reference_name");
            Object inputName = nameMap.get("input_name");
            if (referenceName != null) {
                input.put("reference_name", referenceName);
            }
            if (inputName != null) {
                input.put("input_name", inputName);
            }
        }
        return input;
    }

    private double computeCompositeScore(boolean valid, List<Double> scores, double consistencyScore) {
        double avgScore = scores.stream().mapToDouble(Double::doubleValue).average().orElse(0.60d);
        return scoreCalculator.calculate(valid, avgScore, consistencyScore);
    }

    private Map<String, Object> normalizedAsObjectMap(Map<String, Map<String, Object>> source) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.putAll(source);
        return result;
    }
}
