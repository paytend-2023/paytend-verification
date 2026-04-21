package com.paytend.verification.core.provider.impl;

import com.paytend.verification.core.validation.IpRegionUtils;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class IpCountryEnrichmentProvider {

    public Map<String, Object> enrich(String ip) {
        try {
            String region = IpRegionUtils.getCityInfo(ip);
            if (region == null || region.isBlank() || "XX XX".equals(region)) {
                return Map.of();
            }
            // ip2region format: country|region|province|city|isp
            String[] parts = region.split("\\|");
            String country = parts.length > 0 ? parts[0].trim() : "";
            if (country.isEmpty() || "0".equals(country)) {
                return Map.of();
            }
            return Map.of("country_code", country);
        } catch (Exception ex) {
            return Map.of();
        }
    }
}
