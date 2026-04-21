package com.paytend.verification.core.handler.impl;

import com.paytend.verification.api.enums.VerificationType;
import com.paytend.verification.api.model.VerificationRequest;
import com.paytend.verification.api.model.VerificationResponse;
import com.paytend.verification.core.consistency.VerificationConsistencyChecker;
import com.paytend.verification.core.context.VerificationContext;
import com.paytend.verification.core.handler.VerificationHandler;
import com.paytend.verification.core.scoring.VerificationScoreCalculator;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CompositeVerificationHandlerTest {

    @Test
    void shouldAggregateSubResults() {
        CompositeVerificationHandler handler = new CompositeVerificationHandler(
            List.of(
                new StubHandler(VerificationType.IBAN, "iban", "GB"),
                new StubHandler(VerificationType.PHONE, "phone", "GB"),
                new StubHandler(VerificationType.IP, "ip", "GB")
            ),
            new VerificationConsistencyChecker(),
            new VerificationScoreCalculator()
        );

        VerificationRequest request = new VerificationRequest();
        request.setType(VerificationType.COMPOSITE);
        request.setInput(new LinkedHashMap<>(Map.of(
            "iban", "GB29NWBK60161331926819",
            "phone", "+447911123456",
            "ip", "8.8.8.8"
        )));

        VerificationResponse response = handler.verify(VerificationContext.builder()
            .request(request)
            .startTime(Instant.now())
            .cacheEnabled(true)
            .build());

        assertTrue(response.isValid());
        assertEquals("matched", response.getConsistency().getStatus());
        assertTrue(response.getNormalized().containsKey("iban"));
        assertTrue(response.getEnriched().containsKey("ip"));
    }

    private static class StubHandler implements VerificationHandler {

        private final VerificationType type;
        private final String key;
        private final String countryCode;

        private StubHandler(VerificationType type, String key, String countryCode) {
            this.type = type;
            this.key = key;
            this.countryCode = countryCode;
        }

        @Override
        public VerificationType supports() {
            return type;
        }

        @Override
        public VerificationResponse verify(VerificationContext context) {
            VerificationResponse response = new VerificationResponse();
            response.setValid(true);
            response.setConfidenceScore(0.9d);
            response.getMetadata().setType(type.name().toLowerCase());
            response.getMetadata().setVersion("v1");
            response.getMetadata().setSource(List.of("stub"));
            response.getConsistency().setStatus("not_applicable");
            response.setNormalized(new LinkedHashMap<>(Map.of(
                key, "value",
                "country_code", countryCode
            )));
            response.setEnriched(new LinkedHashMap<>(Map.of(
                "country_code", countryCode
            )));
            return response;
        }
    }
}
