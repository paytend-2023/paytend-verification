package com.paytend.verification.core.exception;

import com.paytend.verification.api.enums.VerificationErrorCode;

public class VerificationException extends RuntimeException {

    private final VerificationErrorCode code;

    public VerificationException(String message) {
        super(message);
        this.code = VerificationErrorCode.VERIFICATION_EXECUTION_ERROR;
    }

    public VerificationException(VerificationErrorCode code, String message) {
        super(message);
        this.code = code;
    }

    public VerificationErrorCode getCode() {
        return code;
    }
}
