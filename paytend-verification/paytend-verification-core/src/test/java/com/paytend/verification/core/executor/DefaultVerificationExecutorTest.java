package com.paytend.verification.core.executor;

import com.paytend.verification.api.enums.VerificationType;
import com.paytend.verification.api.model.BatchVerificationRequest;
import com.paytend.verification.api.model.BatchVerificationResponse;
import com.paytend.verification.api.model.VerificationCapability;
import com.paytend.verification.api.model.VerificationRequest;
import com.paytend.verification.api.model.VerificationResponse;
import com.paytend.verification.core.cache.InMemoryVerificationCacheStore;
import com.paytend.verification.core.cache.VerificationCacheService;
import com.paytend.verification.core.config.VerificationCacheProperties;
import com.paytend.verification.core.config.VerificationExecutionProperties;
import com.paytend.verification.core.context.VerificationContext;
import com.paytend.verification.core.handler.VerificationHandler;
import com.paytend.verification.core.metrics.VerificationMetricsRecorder;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DefaultVerificationExecutorTest {

    @Test
    void shouldRouteToMatchingHandler() {
        DefaultVerificationExecutor executor = new DefaultVerificationExecutor(List.of(new StubPhoneHandler()));
        VerificationRequest request = new VerificationRequest();
        request.setType(VerificationType.PHONE);
        request.setInput(new LinkedHashMap<>(java.util.Map.of("phone_number", "+33612345678")));

        VerificationResponse response = executor.execute(request);

        assertTrue(response.isValid());
        assertEquals("phone", response.getMetadata().getType());
        assertNotNull(response.getLatencyMs());
    }

    @Test
    void shouldReturnBatchPartialFailure() {
        DefaultVerificationExecutor executor = new DefaultVerificationExecutor(List.of(new StubPhoneHandler()));
        VerificationRequest validRequest = new VerificationRequest();
        validRequest.setType(VerificationType.PHONE);
        validRequest.setInput(new LinkedHashMap<>(java.util.Map.of("phone_number", "+33612345678")));

        VerificationRequest invalidRequest = new VerificationRequest();
        invalidRequest.setType(VerificationType.IBAN);

        BatchVerificationRequest batch = new BatchVerificationRequest();
        batch.setRequests(List.of(validRequest, invalidRequest));

        BatchVerificationResponse response = executor.executeBatch(batch);

        assertEquals(2, response.getResults().size());
        assertEquals("success", response.getResults().get(0).getStatus());
        assertEquals("failed", response.getResults().get(1).getStatus());
        assertNotNull(response.getResults().get(1).getError());
    }

    @Test
    void shouldExposeCapabilities() {
        DefaultVerificationExecutor executor = new DefaultVerificationExecutor(List.of(new StubPhoneHandler()));

        List<VerificationCapability> capabilities = executor.capabilities();

        assertEquals(1, capabilities.size());
        assertEquals("phone", capabilities.get(0).getType());
    }

    @Test
    void shouldRejectMissingType() {
        DefaultVerificationExecutor executor = new DefaultVerificationExecutor(List.of(new StubPhoneHandler()));

        assertThrows(RuntimeException.class, () -> executor.execute(new VerificationRequest()));
    }

    @Test
    void shouldUseCacheWhenEnabled() {
        CountingPhoneHandler handler = new CountingPhoneHandler();
        DefaultVerificationExecutor executor = new DefaultVerificationExecutor(List.of(handler));
        VerificationRequest request = new VerificationRequest();
        request.setType(VerificationType.PHONE);
        request.setInput(new LinkedHashMap<>(java.util.Map.of("phone_number", "+33612345678")));

        VerificationResponse first = executor.execute(request);
        VerificationResponse second = executor.execute(request);

        assertFalse(Boolean.TRUE.equals(first.getMetadata().getCacheHit()));
        assertTrue(Boolean.TRUE.equals(second.getMetadata().getCacheHit()));
        assertEquals(1, handler.invocationCount);
    }

    @Test
    void shouldTagRequestMetricWithCacheHitAccurately() {
        CountingPhoneHandler handler = new CountingPhoneHandler();
        SimpleMeterRegistry meterRegistry = new SimpleMeterRegistry();
        DefaultVerificationExecutor executor = new DefaultVerificationExecutor(
            List.of(handler),
            new VerificationCacheService(new InMemoryVerificationCacheStore(), new VerificationCacheProperties()),
            new VerificationMetricsRecorder(meterRegistry),
            new VerificationExecutionProperties()
        );
        VerificationRequest request = new VerificationRequest();
        request.setType(VerificationType.PHONE);
        request.setInput(new LinkedHashMap<>(java.util.Map.of("phone_number", "+33612345678")));

        executor.execute(request);
        executor.execute(request);

        assertEquals(1.0d, meterRegistry.get("verification_request_total")
            .tag("type", "phone")
            .tag("result", "received")
            .tag("cache_hit", "false")
            .counter()
            .count());
        assertEquals(1.0d, meterRegistry.get("verification_request_total")
            .tag("type", "phone")
            .tag("result", "received")
            .tag("cache_hit", "true")
            .counter()
            .count());
    }

    @Test
    void shouldFallbackWhenNonStrictHandlerFails() {
        DefaultVerificationExecutor executor = new DefaultVerificationExecutor(List.of(new ExplodingPhoneHandler()));
        VerificationRequest request = new VerificationRequest();
        request.setType(VerificationType.PHONE);
        request.setInput(new LinkedHashMap<>(java.util.Map.of("phone_number", "+33612345678")));

        VerificationResponse response = executor.execute(request);

        assertFalse(response.isValid());
        assertTrue(Boolean.TRUE.equals(response.getMetadata().getDegraded()));
        assertEquals("degraded", response.getConsistency().getStatus());
    }

    private static class StubPhoneHandler implements VerificationHandler {

        @Override
        public VerificationType supports() {
            return VerificationType.PHONE;
        }

        @Override
        public VerificationResponse verify(VerificationContext context) {
            VerificationResponse response = new VerificationResponse();
            response.setValid(true);
            response.getMetadata().setType("phone");
            response.getMetadata().setVersion("v1");
            response.getMetadata().setSource(List.of("stub"));
            response.getConsistency().setStatus("not_applicable");
            response.setConfidenceScore(0.95d);
            return response;
        }
    }

    private static class CountingPhoneHandler extends StubPhoneHandler {
        private int invocationCount;

        @Override
        public VerificationResponse verify(VerificationContext context) {
            invocationCount++;
            return super.verify(context);
        }
    }

    private static class ExplodingPhoneHandler implements VerificationHandler {

        @Override
        public VerificationType supports() {
            return VerificationType.PHONE;
        }

        @Override
        public VerificationResponse verify(VerificationContext context) {
            throw new IllegalStateException("provider unavailable");
        }
    }
}
