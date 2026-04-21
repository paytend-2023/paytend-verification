package com.paytend.verification.core.provider.impl;

import com.paytend.verification.core.provider.ProviderResult;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CurrencyLocalProviderTest {

    private final CurrencyLocalProvider provider = new CurrencyLocalProvider();

    @Test
    void shouldResolveKnownCurrency() {
        ProviderResult<Map<String, Object>> result = provider.execute("eur");

        assertTrue(result.isSuccess());
        assertEquals("EUR", result.getPayload().get("currency_code"));
        assertEquals("Euro", result.getPayload().get("currency_name"));
    }

    @Test
    void shouldRejectUnknownCurrency() {
        ProviderResult<Map<String, Object>> result = provider.execute("zzz");

        assertFalse(result.isSuccess());
        assertEquals("UNKNOWN", result.getPayload().get("currency_name"));
    }
}
