package com.paytend.verification.core.support;

import com.paytend.verification.api.enums.VerificationErrorCode;
import com.paytend.verification.core.exception.VerificationException;

import java.util.Map;

public final class VerificationInputReader {

    private VerificationInputReader() {
    }

    public static String requiredString(Map<String, Object> input, String key) {
        Object value = input.get(key);
        if (value == null) {
            throw new VerificationException(VerificationErrorCode.VERIFICATION_INVALID_INPUT, "Missing required input: " + key);
        }
        String text = String.valueOf(value).trim();
        if (text.isEmpty()) {
            throw new VerificationException(VerificationErrorCode.VERIFICATION_INVALID_INPUT, "Blank required input: " + key);
        }
        return text;
    }
}
