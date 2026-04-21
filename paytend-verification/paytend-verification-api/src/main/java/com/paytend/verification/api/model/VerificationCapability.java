package com.paytend.verification.api.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class VerificationCapability {

    private String type;

    private String description;
}
