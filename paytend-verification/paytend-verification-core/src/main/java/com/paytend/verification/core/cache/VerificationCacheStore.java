package com.paytend.verification.core.cache;

import com.paytend.verification.api.model.VerificationResponse;

import java.time.Duration;

public interface VerificationCacheStore {

    VerificationResponse get(String key);

    void put(String key, VerificationResponse response, Duration ttl);
}
