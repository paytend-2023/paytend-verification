package com.paytend.verification.core.executor;

import com.paytend.verification.api.model.BatchVerificationRequest;
import com.paytend.verification.api.model.BatchVerificationResponse;
import com.paytend.verification.api.model.VerificationCapability;
import com.paytend.verification.api.model.VerificationRequest;
import com.paytend.verification.api.model.VerificationResponse;

import java.util.List;

public interface VerificationExecutor {

    VerificationResponse execute(VerificationRequest request);

    BatchVerificationResponse executeBatch(BatchVerificationRequest request);

    List<VerificationCapability> capabilities();
}
