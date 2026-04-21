package com.paytend.verification.api.model;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class ConsistencyResult {

    private String status;

    private List<String> details = new ArrayList<>();
}
