package com.paytend.verification.api.model;

import lombok.Data;

@Data
public class VerificationOptions {

    private Boolean enrich = Boolean.TRUE;

    private Boolean useCache = Boolean.TRUE;

    private Boolean strictMode = Boolean.FALSE;
}
