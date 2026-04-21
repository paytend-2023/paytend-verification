package com.paytend.verification.core.cache;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.paytend.verification.api.enums.VerificationType;
import com.paytend.verification.api.model.VerificationRequest;
import com.paytend.verification.api.model.VerificationResponse;
import com.paytend.verification.core.config.VerificationCacheProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Map;
import java.util.TreeMap;

@Component
public class VerificationCacheService {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper().findAndRegisterModules();
    private final VerificationCacheStore cacheStore;
    private final VerificationCacheProperties properties;

    public VerificationCacheService(VerificationCacheStore cacheStore, VerificationCacheProperties properties) {
        this.cacheStore = cacheStore;
        this.properties = properties;
    }

    public VerificationResponse get(VerificationRequest request) {
        if (!properties.isEnabled()) {
            return null;
        }
        VerificationResponse response = cacheStore.get(buildKey(request));
        return response == null ? null : cloneResponse(response);
    }

    public void put(VerificationRequest request, VerificationResponse response) {
        if (!properties.isEnabled() || request == null || request.getType() == null || response == null) {
            return;
        }
        cacheStore.put(buildKey(request), cloneResponse(response), ttlFor(request.getType()));
    }

    private String buildKey(VerificationRequest request) {
        Map<String, Object> sortedInput = request.getInput() == null
            ? Map.of()
            : new TreeMap<>(request.getInput());
        return properties.getKeyPrefix() + ":" + request.getType().name().toLowerCase() + ":" + sortedInput;
    }

    private Duration ttlFor(VerificationType type) {
        return switch (type) {
            case IBAN -> Duration.ofSeconds(properties.getIbanTtlSeconds());
            case BIC -> Duration.ofSeconds(properties.getBicTtlSeconds());
            case CARD_BIN -> Duration.ofSeconds(properties.getCardBinTtlSeconds());
            case COUNTRY -> Duration.ofSeconds(properties.getCountryTtlSeconds());
            case CURRENCY -> Duration.ofSeconds(properties.getCurrencyTtlSeconds());
            case PHONE -> Duration.ofSeconds(properties.getPhoneTtlSeconds());
            case ADDRESS -> Duration.ofSeconds(properties.getAddressTtlSeconds());
            case IP -> Duration.ofSeconds(properties.getIpTtlSeconds());
            case NAME_MATCH -> Duration.ofSeconds(properties.getNameMatchTtlSeconds());
            case COMPOSITE -> Duration.ofSeconds(properties.getCompositeTtlSeconds());
        };
    }

    private VerificationResponse cloneResponse(VerificationResponse response) {
        return OBJECT_MAPPER.convertValue(response, VerificationResponse.class);
    }
}
