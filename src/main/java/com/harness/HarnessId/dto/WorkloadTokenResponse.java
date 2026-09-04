package com.harness.HarnessId.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkloadTokenResponse {

    private String token;

    /**
     * JWT ID (jti) of the issued workload token.
     */
    private String jti;

    private long expiresIn;

    private long expiresAt;
}
