package com.paytend.verification.core.validation;

/**
 * Generic validator contract.
 * Local replacement for com.paytend.common.validation.module.PtValidator.
 */
public interface PtValidator<I, R> {
    String name();
    R validate(I input);
}
