package com.paytend.verification.core.consistency;

import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class VerificationConsistencyCheckerTest {

    private final VerificationConsistencyChecker checker = new VerificationConsistencyChecker();

    @Test
    void shouldReturnMatchedWhenCountriesAlign() {
        Map<String, Map<String, Object>> normalized = new LinkedHashMap<>();
        normalized.put("iban", Map.of("country_code", "GB"));
        normalized.put("phone", Map.of("country_code", "GB"));

        ConsistencyCheckResult result = checker.check(normalized, Map.of());

        assertEquals("matched", result.getStatus());
        assertEquals(0, result.getDetails().size());
    }

    @Test
    void shouldReturnMismatchWhenCountriesDiffer() {
        Map<String, Map<String, Object>> normalized = new LinkedHashMap<>();
        normalized.put("iban", Map.of("country_code", "GB"));
        normalized.put("phone", Map.of("country_code", "FR"));

        ConsistencyCheckResult result = checker.check(normalized, Map.of());

        assertEquals("mismatched", result.getStatus());
        assertEquals("iban_phone_country_mismatch", result.getDetails().get(0));
    }

    @Test
    void shouldReturnNotApplicableWhenOnlyOneInputExists() {
        Map<String, Map<String, Object>> normalized = new LinkedHashMap<>();
        normalized.put("iban", Map.of("country_code", "GB"));

        ConsistencyCheckResult result = checker.check(normalized, Map.of());

        assertEquals("not_applicable", result.getStatus());
    }
}
