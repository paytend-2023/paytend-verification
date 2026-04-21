package com.paytend.verification.core.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "paytend.verification.execution")
public class VerificationExecutionProperties {

    private boolean cacheEnabled = true;

    private boolean fallbackEnabled = true;

    private boolean defaultStrictMode = false;
}
