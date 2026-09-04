package com.harness.HarnessId.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.HashMap;
import java.util.Map;

@Data
public class WorkloadTokenEnrichRequest {

    @NotBlank(message = "token is required")
    private String token;

    private String audience;

    private Long expiresInSeconds;

    private String accountIdentifier;

    private String orgIdentifier;

    private String projectIdentifier;

    private Map<String, Object> claims = new HashMap<>();
}
