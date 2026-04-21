package com.paytend.verification.core.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "paytend.verification.cache")
public class VerificationCacheProperties {

    private boolean enabled = true;

    private String mode = "memory";

    private String keyPrefix = "verification";

    private long ibanTtlSeconds = 604800;

    private long bicTtlSeconds = 604800;

    private long cardBinTtlSeconds = 604800;

    private long countryTtlSeconds = 604800;

    private long currencyTtlSeconds = 604800;

    private long phoneTtlSeconds = 86400;

    private long addressTtlSeconds = 86400;

    private long ipTtlSeconds = 86400;

    private long nameMatchTtlSeconds = 86400;

    private long compositeTtlSeconds = 86400;
}
