package com.paytend.verification.server.advice;

import com.paytend.verification.api.domain.R;
import com.paytend.verification.core.exception.VerificationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(basePackages = "com.paytend.verification.server")
public class VerificationExceptionHandler {

    @ExceptionHandler(VerificationException.class)
    public R<Void> handleVerificationException(VerificationException ex) {
        R<Void> response = R.badRequest(ex.getCode().name() + ": " + ex.getMessage());
        return response;
    }
}
