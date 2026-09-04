package com.harness.HarnessId.service;

import com.harness.HarnessId.config.WorkloadTokenProperties;
import com.harness.HarnessId.dto.WorkloadTokenEnrichRequest;
import com.harness.HarnessId.dto.WorkloadTokenRegisterRequest;
import com.harness.HarnessId.dto.WorkloadTokenResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WorkloadTokenServiceTest {

    private WorkloadTokenService workloadTokenService;

    @BeforeEach
    void setUp() {
        WorkloadTokenProperties properties = new WorkloadTokenProperties();
        properties.setIssuer("https://id.harness.io/harnessid");
        properties.setSigningSecret("local-dev-harnessid-workload-token-secret-key");
        properties.setDefaultTtlSeconds(3600);
        workloadTokenService = new WorkloadTokenService(properties);
    }

    @Test
    void registerReturnsJtiMatchingJwtClaim() {
        WorkloadTokenRegisterRequest request = new WorkloadTokenRegisterRequest();
        request.setSubject("pipeline:stage:step");
        request.setAudience("https://sts.amazonaws.com");
        request.setAccountIdentifier("acc1");
        request.setClaims(Map.of("token_mode", "STANDARD"));

        WorkloadTokenResponse response = workloadTokenService.register(request);

        assertNotNull(response.getToken());
        assertNotNull(response.getJti());
        assertEquals(3600, response.getExpiresIn());
        assertTrue(response.getExpiresAt() > 0);

        Map<String, Object> claims = workloadTokenService.parseClaims(response.getToken());
        assertEquals(response.getJti(), claims.get("jti"));
        assertEquals("pipeline:stage:step", claims.get("sub"));
        assertEquals("acc1", claims.get("accountIdentifier"));
        assertEquals("STANDARD", claims.get("token_mode"));
    }

    @Test
    void enrichReturnsNewJtiInResponseAndJwt() {
        WorkloadTokenRegisterRequest registerRequest = new WorkloadTokenRegisterRequest();
        registerRequest.setSubject("workload-1");
        registerRequest.setAudience("https://audience.example");
        WorkloadTokenResponse registered = workloadTokenService.register(registerRequest);

        WorkloadTokenEnrichRequest enrichRequest = new WorkloadTokenEnrichRequest();
        enrichRequest.setToken(registered.getToken());
        enrichRequest.setClaims(Map.of("pipelineId", "p1", "stepId", "s1"));

        WorkloadTokenResponse enriched = workloadTokenService.enrich(enrichRequest);

        assertNotNull(enriched.getJti());
        assertNotEquals(registered.getJti(), enriched.getJti());
        assertNotEquals(registered.getToken(), enriched.getToken());

        Map<String, Object> claims = workloadTokenService.parseClaims(enriched.getToken());
        assertEquals(enriched.getJti(), claims.get("jti"));
        assertEquals("workload-1", claims.get("sub"));
        assertEquals("p1", claims.get("pipelineId"));
        assertEquals("s1", claims.get("stepId"));
    }

    @Test
    void enrichRejectsInvalidToken() {
        WorkloadTokenEnrichRequest enrichRequest = new WorkloadTokenEnrichRequest();
        enrichRequest.setToken("not-a-jwt");

        assertThrows(IllegalArgumentException.class, () -> workloadTokenService.enrich(enrichRequest));
    }
}
