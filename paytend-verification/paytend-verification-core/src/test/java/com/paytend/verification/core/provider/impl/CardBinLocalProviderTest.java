package com.paytend.verification.core.provider.impl;

import com.paytend.verification.core.provider.ProviderResult;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CardBinLocalProviderTest {

    private final CardBinLocalProvider provider = new CardBinLocalProvider();

    @Test
    void shouldDetectVisaAndLuhn() {
        ProviderResult<Map<String, Object>> result = provider.execute("4111111111111111");

        assertTrue(result.isSuccess());
        assertEquals("VISA", result.getPayload().get("card_scheme"));
        assertEquals(Boolean.TRUE, result.getPayload().get("luhn_valid"));
    }

    @Test
    void shouldRejectNonNumericCardInput() {
        ProviderResult<Map<String, Object>> result = provider.execute("abcd1234");

        assertFalse(result.isSuccess());
        assertEquals("UNKNOWN", result.getPayload().get("card_scheme"));
    }
}
