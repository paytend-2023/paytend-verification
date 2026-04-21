package com.paytend.verification.server;

import com.paytend.verification.core.config.VerificationCoreConfiguration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

@SpringBootApplication(scanBasePackages = "com.paytend.verification")
@Import(VerificationCoreConfiguration.class)
public class VerificationServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(VerificationServerApplication.class, args);
    }
}
