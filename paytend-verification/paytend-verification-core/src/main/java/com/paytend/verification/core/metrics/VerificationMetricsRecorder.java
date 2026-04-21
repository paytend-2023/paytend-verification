package com.paytend.verification.core.metrics;

import com.paytend.verification.api.enums.VerificationType;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Tags;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

@Component
public class VerificationMetricsRecorder {

    private final MeterRegistry meterRegistry;

    public VerificationMetricsRecorder(ObjectProvider<MeterRegistry> meterRegistryProvider) {
        this.meterRegistry = meterRegistryProvider.getIfAvailable();
    }

    public VerificationMetricsRecorder(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
    }

    public void recordRequest(VerificationType type, boolean cacheHit) {
        increment("verification_request_total", type, "received", cacheHit);
    }

    public void recordSuccess(VerificationType type, boolean cacheHit) {
        increment("verification_success_total", type, "success", cacheHit);
    }

    public void recordFailure(VerificationType type, boolean cacheHit) {
        increment("verification_failure_total", type, "failed", cacheHit);
    }

    public void recordFallback(VerificationType type) {
        increment("verification_provider_fallback_total", type, "fallback", false);
    }

    public void recordLatency(VerificationType type, long latencyMs, boolean cacheHit) {
        if (meterRegistry == null) {
            return;
        }
        meterRegistry.timer("verification_latency_ms", tags(type, "completed", cacheHit))
            .record(latencyMs, java.util.concurrent.TimeUnit.MILLISECONDS);
    }

    public void recordCacheHit(VerificationType type) {
        increment("verification_cache_hit_total", type, "cache_hit", true);
    }

    private void increment(String metricName, VerificationType type, String result, boolean cacheHit) {
        if (meterRegistry == null) {
            return;
        }
        meterRegistry.counter(metricName, tags(type, result, cacheHit)).increment();
    }

    private Tags tags(VerificationType type, String result, boolean cacheHit) {
        return Tags.of(
            "type", type.name().toLowerCase(),
            "result", result,
            "cache_hit", String.valueOf(cacheHit)
        );
    }
}
