package com.paytend.verification.server.cache;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.paytend.verification.api.model.VerificationResponse;
import com.paytend.verification.core.cache.VerificationCacheStore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
@Primary
@ConditionalOnProperty(prefix = "paytend.verification.cache", name = "mode", havingValue = "redis")
public class RedisVerificationCacheStore implements VerificationCacheStore {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper().findAndRegisterModules();

    private final StringRedisTemplate redisTemplate;

    public RedisVerificationCacheStore(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public VerificationResponse get(String key) {
        String raw = redisTemplate.opsForValue().get(key);
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return OBJECT_MAPPER.readValue(raw, VerificationResponse.class);
        } catch (Exception ex) {
            redisTemplate.delete(key);
            return null;
        }
    }

    @Override
    public void put(String key, VerificationResponse response, Duration ttl) {
        try {
            redisTemplate.opsForValue().set(key, OBJECT_MAPPER.writeValueAsString(response), ttl);
        } catch (Exception ignored) {
            // Keep cache failures isolated from verification flow.
        }
    }
}
