package com.paytend.verification.core.validation;

import org.springframework.stereotype.Component;

/**
 * Address validator using Google Maps geocoding.
 * Local replacement for com.paytend.common.validation.module.AddressValidator.
 *
 * TODO: inject GoogleMapsService or REST client for actual geocoding.
 * Currently returns the input address as-is with zero coordinates when
 * no external service is configured.
 */
@Component
public class AddressValidator implements PtValidator<AddressInput, AddressInfo> {

    @Override
    public String name() { return "ADDR"; }

    @Override
    public AddressInfo validate(AddressInput input) {
        // Placeholder — real implementation should call Google Maps Geocoding API
        String addr = input.getAddress();
        if (addr == null || addr.isBlank()) {
            return new AddressInfo(null, 0, 0);
        }
        return new AddressInfo(addr.trim(), 0, 0);
    }
}
