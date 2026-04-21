package com.paytend.verification.api.model;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class BatchVerificationResponse {

    private List<BatchVerificationItemResponse> results = new ArrayList<>();
}
