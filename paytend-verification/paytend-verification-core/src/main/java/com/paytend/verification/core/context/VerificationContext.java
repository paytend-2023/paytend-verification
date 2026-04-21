package com.paytend.verification.core.context;

import com.paytend.verification.api.model.VerificationRequest;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;

@Getter
@Builder
public class VerificationContext {

    private final VerificationRequest request;

    private final Instant startTime;

    private final boolean cacheEnabled;
}
