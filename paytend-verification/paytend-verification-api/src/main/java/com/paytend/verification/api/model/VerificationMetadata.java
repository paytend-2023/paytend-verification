package com.paytend.verification.api.model;

import lombok.Data;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Data
public class VerificationMetadata {

    private String type;

    private String version;

    private List<String> source = new ArrayList<>();

    private Instant timestamp;

    private Boolean cacheHit = Boolean.FALSE;

    private Boolean degraded = Boolean.FALSE;
}
