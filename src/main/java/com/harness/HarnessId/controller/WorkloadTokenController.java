package com.harness.HarnessId.controller;

import com.harness.HarnessId.dto.WorkloadTokenEnrichRequest;
import com.harness.HarnessId.dto.WorkloadTokenRegisterRequest;
import com.harness.HarnessId.dto.WorkloadTokenResponse;
import com.harness.HarnessId.service.WorkloadTokenService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/v1/workload-tokens")
public class WorkloadTokenController {

    private final WorkloadTokenService workloadTokenService;

    public WorkloadTokenController(WorkloadTokenService workloadTokenService) {
        this.workloadTokenService = workloadTokenService;
    }

    /**
     * Register a new workload token.
     * POST /api/v1/workload-tokens/register
     */
    @PostMapping("/register")
    public ResponseEntity<WorkloadTokenResponse> register(
            @Valid @RequestBody WorkloadTokenRegisterRequest request) {
        log.info("Received request to register workload token for subject: {}", request.getSubject());
        WorkloadTokenResponse response = workloadTokenService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Enrich an existing workload token with additional claims. Issues a new token (new jti).
     * POST /api/v1/workload-tokens/enrich
     */
    @PostMapping("/enrich")
    public ResponseEntity<WorkloadTokenResponse> enrich(
            @Valid @RequestBody WorkloadTokenEnrichRequest request) {
        log.info("Received request to enrich workload token");
        WorkloadTokenResponse response = workloadTokenService.enrich(request);
        return ResponseEntity.ok(response);
    }
}
