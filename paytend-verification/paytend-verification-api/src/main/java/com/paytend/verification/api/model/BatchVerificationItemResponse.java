package com.paytend.verification.api.model;

import lombok.Data;

@Data
public class BatchVerificationItemResponse {

    private Integer index;

    private String status;

    private VerificationResponse result;

    private VerificationError error;
}
