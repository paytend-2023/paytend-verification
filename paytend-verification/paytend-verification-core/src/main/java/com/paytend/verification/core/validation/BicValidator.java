package com.paytend.verification.core.validation;

import org.springframework.stereotype.Component;

/**
 * BIC/SWIFT validator.
 * Local replacement for com.paytend.common.validation.module.BicValidator.
 *
 * TODO: inject CurrencyCloud or SWIFT API client for real bank lookup.
 * Currently performs local format validation only.
 */
@Component
public class BicValidator implements PtValidator<SwiftInput, SwiftInfo> {

    private static final java.util.regex.Pattern BIC_PATTERN =
        java.util.regex.Pattern.compile("^[A-Z]{6}[A-Z0-9]{2}([A-Z0-9]{3})?$");

    @Override
    public String name() { return "BIC"; }

    @Override
    public SwiftInfo validate(SwiftInput input) {
        String bic = input.getIdentifierValue();
        if (bic == null || !BIC_PATTERN.matcher(bic.toUpperCase()).matches()) {
            return null;
        }
        SwiftInfo info = new SwiftInfo();
        info.setBicSwift(bic.toUpperCase());
        info.setBankCountryISO(bic.substring(4, 6).toUpperCase());
        return info;
    }
}
