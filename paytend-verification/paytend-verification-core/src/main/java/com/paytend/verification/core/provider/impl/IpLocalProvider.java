package com.paytend.verification.core.provider.impl;

import com.paytend.verification.core.validation.IpRegionUtils;
import com.paytend.verification.core.provider.ProviderResult;
import com.paytend.verification.core.provider.VerificationProvider;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class IpLocalProvider implements VerificationProvider<String, Map<String, Object>> {

    @Override
    public String providerName() {
        return "ip2region_local";
    }

    @Override
    public ProviderResult<Map<String, Object>> execute(String input) {
        String region = IpRegionUtils.getCityInfo(input);
        String address = IpRegionUtils.getRealAddressByIP(input);
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("ip", input);
        payload.put("region_text", region);
        payload.put("address_text", address);
        fillLocation(payload, region);
        return ProviderResult.<Map<String, Object>>builder()
            .payload(payload)
            .success(true)
            .sources(List.of(providerName()))
            .build();
    }

    private void fillLocation(Map<String, Object> payload, String region) {
        String[] parts = region.split("\\|");
        payload.put("country_code", "UNKNOWN");
        payload.put("city", parts.length >= 3 ? parts[2] : "UNKNOWN");
        payload.put("isp", parts.length >= 4 ? parts[3] : "UNKNOWN");
        payload.put("asn", "UNKNOWN");
    }
}
