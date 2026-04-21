package com.paytend.verification.core.validation;

import org.springframework.stereotype.Component;

/**
 * Mobile phone number validator.
 * Local replacement for com.paytend.common.validation.module.MobileValidator.
 */
@Component
public class MobileValidator implements PtValidator<String, MobileValidator.MobileInfo> {

    private final PhoneNumberService phoneNumberService;

    public MobileValidator(PhoneNumberService phoneNumberService) {
        this.phoneNumberService = phoneNumberService;
    }

    @Override
    public String name() { return "MOBILE"; }

    @Override
    public MobileInfo validate(String input) {
        return getMobileInfo(input);
    }

    public MobileInfo getMobileInfo(String phoneNumber) {
        var number = phoneNumberService.parsePhoneNumber(phoneNumber);
        if (number == null) {
            return new MobileInfo(phoneNumber, false, "UNKNOWN", "UNKNOWN", "UNKNOWN", "Invalid number", -1);
        }
        return new MobileInfo(
            phoneNumber,
            phoneNumberService.isValidPhoneNumber(phoneNumber),
            phoneNumberService.getCountryForPhoneNumber(phoneNumber),
            phoneNumberService.getPhoneNumberType(phoneNumber),
            phoneNumberService.formatInternational(phoneNumber),
            phoneNumberService.formatNational(phoneNumber),
            phoneNumberService.getCountryCode(phoneNumber)
        );
    }

    public static class MobileInfo {
        private String originalNumber;
        private boolean valid;
        private String country;
        private String numberType;
        private String internationalFormat;
        private String nationalFormat;
        private int countryCode;

        public MobileInfo(String originalNumber, boolean valid, String country,
                          String numberType, String internationalFormat,
                          String nationalFormat, int countryCode) {
            this.originalNumber = originalNumber;
            this.valid = valid;
            this.country = country;
            this.numberType = numberType;
            this.internationalFormat = internationalFormat;
            this.nationalFormat = nationalFormat;
            this.countryCode = countryCode;
        }

        public String getOriginalNumber()      { return originalNumber; }
        public boolean isValid()               { return valid; }
        public String getCountry()             { return country; }
        public String getNumberType()          { return numberType; }
        public String getInternationalFormat() { return internationalFormat; }
        public String getNationalFormat()      { return nationalFormat; }
        public int getCountryCode()            { return countryCode; }
    }
}
