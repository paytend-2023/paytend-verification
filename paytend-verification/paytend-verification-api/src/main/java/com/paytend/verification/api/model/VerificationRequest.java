package com.paytend.verification.api.model;

import com.paytend.verification.api.enums.VerificationType;
import lombok.Data;

import java.util.LinkedHashMap;
import java.util.Map;

@Data
public class VerificationRequest {

    private VerificationType type;

    private Map<String, Object> input = new LinkedHashMap<>();

    private VerificationOptions options = new VerificationOptions();
}
