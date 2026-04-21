package com.paytend.verification.core.validation;

import com.google.i18n.phonenumbers.NumberParseException;
import com.google.i18n.phonenumbers.PhoneNumberUtil;
import com.google.i18n.phonenumbers.Phonenumber;
import org.springframework.stereotype.Component;

/**
 * Phone number utilities based on Google libphonenumber.
 * Local replacement for com.paytend.common.validation.service.PhoneNumberService.
 */
@Component
public class PhoneNumberService {

    private static final PhoneNumberUtil UTIL = PhoneNumberUtil.getInstance();

    public Phonenumber.PhoneNumber parsePhoneNumber(String phoneNumber) {
        try {
            return UTIL.parse(phoneNumber, "ZZ");
        } catch (NumberParseException e) {
            return null;
        }
    }

    public boolean isValidPhoneNumber(String phoneNumber) {
        Phonenumber.PhoneNumber n = parsePhoneNumber(phoneNumber);
        return n != null && UTIL.isValidNumber(n);
    }

    public String getCountryForPhoneNumber(String phoneNumber) {
        Phonenumber.PhoneNumber n = parsePhoneNumber(phoneNumber);
        return n != null ? UTIL.getRegionCodeForNumber(n) : "UNKNOWN";
    }

    public String getPhoneNumberType(String phoneNumber) {
        Phonenumber.PhoneNumber n = parsePhoneNumber(phoneNumber);
        return n != null ? UTIL.getNumberType(n).name() : "UNKNOWN";
    }

    public String formatInternational(String phoneNumber) {
        Phonenumber.PhoneNumber n = parsePhoneNumber(phoneNumber);
        return n != null ? UTIL.format(n, PhoneNumberUtil.PhoneNumberFormat.INTERNATIONAL) : "Invalid number";
    }

    public String formatNational(String phoneNumber) {
        Phonenumber.PhoneNumber n = parsePhoneNumber(phoneNumber);
        return n != null ? UTIL.format(n, PhoneNumberUtil.PhoneNumberFormat.NATIONAL) : "Invalid number";
    }

    public int getCountryCode(String phoneNumber) {
        Phonenumber.PhoneNumber n = parsePhoneNumber(phoneNumber);
        return n != null ? n.getCountryCode() : -1;
    }
}
