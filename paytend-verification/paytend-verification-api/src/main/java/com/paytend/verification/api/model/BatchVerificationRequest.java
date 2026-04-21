package com.paytend.verification.api.model;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class BatchVerificationRequest {

    private List<VerificationRequest> requests = new ArrayList<>();
}
