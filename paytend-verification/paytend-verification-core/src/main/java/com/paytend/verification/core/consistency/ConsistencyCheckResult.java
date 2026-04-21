package com.paytend.verification.core.consistency;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class ConsistencyCheckResult {

    private final String status;

    private final List<String> details;

    private final double score;
}
