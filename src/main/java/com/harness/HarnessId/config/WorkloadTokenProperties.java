package com.harness.HarnessId.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "harnessid.workload-token")
public class WorkloadTokenProperties {

    /**
     * Issuer claim written into workload tokens.
     */
    private String issuer = "https://id.harness.io/harnessid";

    /**
     * HMAC secret used to sign workload tokens (HS256). Must be at least 32 bytes.
     */
    private String signingSecret = "local-dev-harnessid-workload-token-secret-key";

    /**
     * Default lifetime for newly registered tokens, in seconds.
     */
    private long defaultTtlSeconds = 3600;
}
