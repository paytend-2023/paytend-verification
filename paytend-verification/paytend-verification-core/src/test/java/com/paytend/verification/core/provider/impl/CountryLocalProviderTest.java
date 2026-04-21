package com.paytend.verification.core.provider.impl;

import com.paytend.verification.core.provider.ProviderResult;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CountryLocalProviderTest {

    private final CountryLocalProvider provider = new CountryLocalProvider();

    @Test
    void shouldResolveKnownCountry() {
        ProviderResult<Map<String, Object>> result = provider.execute("gb");

        assertTrue(result.isSuccess());
        assertEquals("GB", result.getPayload().get("country_code"));
        assertEquals("United Kingdom", result.getPayload().get("country_name"));
    }

    @Test
    void shouldRejectUnknownCountry() {
        ProviderResult<Map<String, Object>> result = provider.execute("zz");

        assertFalse(result.isSuccess());
        assertEquals("UNKNOWN", result.getPayload().get("country_name"));
    }
}
