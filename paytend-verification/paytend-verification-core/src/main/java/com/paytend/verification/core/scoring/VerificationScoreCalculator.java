package com.paytend.verification.core.scoring;

import org.springframework.stereotype.Component;

@Component
public class VerificationScoreCalculator {

    public double calculate(boolean valid, double sourceWeight, double consistencyScore) {
        double formatValidity = valid ? 1.0d : 0.0d;
        return round(0.40d * formatValidity + 0.35d * sourceWeight + 0.25d * consistencyScore);
    }

    private double round(double score) {
        return Math.round(score * 1000.0d) / 1000.0d;
    }
}
