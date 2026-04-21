package com.paytend.verification.server.controller;

import com.paytend.verification.api.domain.R;
import com.paytend.verification.api.model.BatchVerificationRequest;
import com.paytend.verification.api.model.BatchVerificationResponse;
import com.paytend.verification.api.model.VerificationCapability;
import com.paytend.verification.api.model.VerificationRequest;
import com.paytend.verification.api.model.VerificationResponse;
import com.paytend.verification.core.executor.VerificationExecutor;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/verification")
public class VerificationController {

    private final VerificationExecutor verificationExecutor;

    public VerificationController(VerificationExecutor verificationExecutor) {
        this.verificationExecutor = verificationExecutor;
    }

    @PostMapping
    public R<VerificationResponse> verify(@Valid @RequestBody VerificationRequest request) {
        return R.ok(verificationExecutor.execute(request));
    }

    @PostMapping("/batch")
    public R<BatchVerificationResponse> verifyBatch(@Valid @RequestBody BatchVerificationRequest request) {
        return R.ok(verificationExecutor.executeBatch(request));
    }

    @GetMapping("/capabilities")
    public R<List<VerificationCapability>> capabilities() {
        return R.ok(verificationExecutor.capabilities());
    }
}
