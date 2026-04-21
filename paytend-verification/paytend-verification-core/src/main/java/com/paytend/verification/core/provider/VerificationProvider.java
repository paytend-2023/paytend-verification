package com.paytend.verification.core.provider;

public interface VerificationProvider<I, R> {

    String providerName();

    ProviderResult<R> execute(I input);
}
