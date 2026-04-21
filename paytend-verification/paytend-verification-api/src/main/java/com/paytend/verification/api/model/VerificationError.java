package com.paytend.verification.api.model;

import com.paytend.verification.api.enums.VerificationErrorCode;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class VerificationError {

    private VerificationErrorCode code;

    private String message;
}
