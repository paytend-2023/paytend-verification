package com.paytend.verification.core.executor;

import com.paytend.verification.api.enums.VerificationErrorCode;
import com.paytend.verification.api.model.BatchVerificationItemResponse;
import com.paytend.verification.api.model.BatchVerificationRequest;
import com.paytend.verification.api.model.BatchVerificationResponse;
import com.paytend.verification.api.model.VerificationCapability;
import com.paytend.verification.api.model.VerificationError;
import com.paytend.verification.api.model.VerificationRequest;
import com.paytend.verification.api.model.VerificationResponse;
import com.paytend.verification.core.cache.InMemoryVerificationCacheStore;
import com.paytend.verification.core.cache.VerificationCacheService;
import com.paytend.verification.core.config.VerificationCacheProperties;
import com.paytend.verification.core.config.VerificationExecutionProperties;
import com.paytend.verification.core.context.VerificationContext;
import com.paytend.verification.core.exception.VerificationException;
import com.paytend.verification.core.handler.VerificationHandler;
import com.paytend.verification.core.metrics.VerificationMetricsRecorder;
import com.paytend.verification.core.support.VerificationResponseFactory;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class DefaultVerificationExecutor implements VerificationExecutor {

    private final Map<Object, VerificationHandler> handlers;
    private final VerificationCacheService cacheService;
    private final VerificationMetricsRecorder metricsRecorder;
    private final VerificationExecutionProperties executionProperties;

    public DefaultVerificationExecutor(List<VerificationHandler> handlers) {
        VerificationExecutionProperties executionProperties = new VerificationExecutionProperties();
        this.handlers = handlers.stream()
            .collect(Collectors.toMap(VerificationHandler::supports, Function.identity()));
        this.cacheService = new VerificationCacheService(new InMemoryVerificationCacheStore(), new VerificationCacheProperties());
        this.metricsRecorder = new VerificationMetricsRecorder((io.micrometer.core.instrument.MeterRegistry) null);
        this.executionProperties = executionProperties;
    }

    public DefaultVerificationExecutor(List<VerificationHandler> handlers,
                                       VerificationCacheService cacheService,
                                       VerificationMetricsRecorder metricsRecorder,
                                       VerificationExecutionProperties executionProperties) {
        this.handlers = handlers.stream()
            .collect(Collectors.toMap(VerificationHandler::supports, Function.identity()));
        this.cacheService = cacheService;
        this.metricsRecorder = metricsRecorder;
        this.executionProperties = executionProperties;
    }

    @Override
    public VerificationResponse execute(VerificationRequest request) {
        if (request == null || request.getType() == null) {
            throw new VerificationException(VerificationErrorCode.VERIFICATION_INVALID_INPUT, "Verification type is required");
        }
        VerificationHandler handler = handlers.get(request.getType());
        if (handler == null) {
            throw new VerificationException(VerificationErrorCode.VERIFICATION_TYPE_UNSUPPORTED, "Unsupported verification type: " + request.getType());
        }
        Instant start = Instant.now();
        boolean cacheEnabled = executionProperties.isCacheEnabled()
            && (request.getOptions() == null || request.getOptions().getUseCache() == null || Boolean.TRUE.equals(request.getOptions().getUseCache()));
        if (cacheEnabled) {
            VerificationResponse cachedResponse = cacheService.get(request);
            if (cachedResponse != null) {
                metricsRecorder.recordRequest(request.getType(), true);
                cachedResponse.setLatencyMs(Duration.between(start, Instant.now()).toMillis());
                cachedResponse.getMetadata().setTimestamp(Instant.now());
                cachedResponse.getMetadata().setCacheHit(Boolean.TRUE);
                if (!cachedResponse.getMetadata().getSource().contains("cache")) {
                    cachedResponse.getMetadata().getSource().add("cache");
                }
                metricsRecorder.recordCacheHit(request.getType());
                metricsRecorder.recordSuccess(request.getType(), true);
                metricsRecorder.recordLatency(request.getType(), cachedResponse.getLatencyMs(), true);
                return cachedResponse;
            }
        }
        metricsRecorder.recordRequest(request.getType(), false);
        VerificationContext context = VerificationContext.builder()
            .request(request)
            .startTime(start)
            .cacheEnabled(cacheEnabled)
            .build();
        try {
            VerificationResponse response = handler.verify(context);
            response.setLatencyMs(Duration.between(start, Instant.now()).toMillis());
            if (response.getMetadata().getTimestamp() == null) {
                response.getMetadata().setTimestamp(Instant.now());
            }
            response.getMetadata().setCacheHit(Boolean.FALSE);
            if (cacheEnabled) {
                cacheService.put(request, response);
            }
            metricsRecorder.recordSuccess(request.getType(), false);
            metricsRecorder.recordLatency(request.getType(), response.getLatencyMs(), false);
            return response;
        } catch (VerificationException ex) {
            metricsRecorder.recordFailure(request.getType(), false);
            throw ex;
        } catch (Exception ex) {
            metricsRecorder.recordFailure(request.getType(), false);
            boolean strictMode = request.getOptions() != null && request.getOptions().getStrictMode() != null
                ? Boolean.TRUE.equals(request.getOptions().getStrictMode())
                : executionProperties.isDefaultStrictMode();
            if (strictMode || !executionProperties.isFallbackEnabled()) {
                throw new VerificationException(VerificationErrorCode.VERIFICATION_EXECUTION_ERROR, ex.getMessage());
            }
            VerificationResponse fallbackResponse = VerificationResponseFactory.fallback(
                request.getType(),
                "internal_fallback",
                0.20d
            );
            fallbackResponse.setLatencyMs(Duration.between(start, Instant.now()).toMillis());
            metricsRecorder.recordFallback(request.getType());
            metricsRecorder.recordLatency(request.getType(), fallbackResponse.getLatencyMs(), false);
            return fallbackResponse;
        }
    }

    @Override
    public BatchVerificationResponse executeBatch(BatchVerificationRequest request) {
        BatchVerificationResponse response = new BatchVerificationResponse();
        if (request == null || request.getRequests() == null) {
            return response;
        }
        for (int i = 0; i < request.getRequests().size(); i++) {
            BatchVerificationItemResponse item = new BatchVerificationItemResponse();
            item.setIndex(i);
            try {
                item.setResult(execute(request.getRequests().get(i)));
                item.setStatus("success");
            } catch (VerificationException ex) {
                item.setStatus("failed");
                item.setError(new VerificationError(ex.getCode(), ex.getMessage()));
            } catch (Exception ex) {
                item.setStatus("failed");
                item.setError(new VerificationError(VerificationErrorCode.VERIFICATION_EXECUTION_ERROR, ex.getMessage()));
            }
            response.getResults().add(item);
        }
        return response;
    }

    @Override
    public List<VerificationCapability> capabilities() {
        return handlers.values().stream()
            .sorted(Comparator.comparing(handler -> handler.supports().name()))
            .map(handler -> new VerificationCapability(
                handler.supports().name().toLowerCase(),
                "verification handler for " + handler.supports().name().toLowerCase()
            ))
            .toList();
    }
}
