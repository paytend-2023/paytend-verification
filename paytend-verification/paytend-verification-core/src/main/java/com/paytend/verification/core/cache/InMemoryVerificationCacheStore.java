package com.paytend.verification.core.cache;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.paytend.verification.api.model.VerificationResponse;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class InMemoryVerificationCacheStore implements VerificationCacheStore {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper().findAndRegisterModules();

    private final Map<String, CacheEntry> cache = new ConcurrentHashMap<>();

    @Override
    public VerificationResponse get(String key) {
        CacheEntry entry = cache.get(key);
        if (entry == null) {
            return null;
        }
        if (entry.isExpired()) {
            cache.remove(key);
            return null;
        }
        return OBJECT_MAPPER.convertValue(entry.getResponse(), VerificationResponse.class);
    }

    @Override
    public void put(String key, VerificationResponse response, Duration ttl) {
        cache.put(key, new CacheEntry(
            OBJECT_MAPPER.convertValue(response, VerificationResponse.class),
            Instant.now().plus(ttl)
        ));
    }

    @Getter
    @AllArgsConstructor
    private static class CacheEntry {

        private final VerificationResponse response;

        private final Instant expiresAt;

        private boolean isExpired() {
            return expiresAt.isBefore(Instant.now());
        }
    }
}
