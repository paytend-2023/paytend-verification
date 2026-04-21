package com.paytend.verification.core.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({
    VerificationExecutionProperties.class,
    VerificationCacheProperties.class
})
public class VerificationCoreConfiguration {
}
