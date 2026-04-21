package com.paytend.verification.core.handler;

import com.paytend.verification.api.enums.VerificationType;
import com.paytend.verification.api.model.VerificationResponse;
import com.paytend.verification.core.context.VerificationContext;

public interface VerificationHandler {

    VerificationType supports();

    VerificationResponse verify(VerificationContext context);
}
