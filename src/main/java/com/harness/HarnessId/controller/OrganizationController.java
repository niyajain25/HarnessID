package com.harness.HarnessId.controller;

import com.harness.HarnessId.dto.CreateOrganizationRequest;
import com.harness.HarnessId.dto.OrganizationResponse;
import com.harness.HarnessId.service.OrganizationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/organizations")
@RequiredArgsConstructor
@Slf4j
public class OrganizationController {

    private final OrganizationService organizationService;

    @PostMapping
    public ResponseEntity<OrganizationResponse> createOrganization(
            @RequestBody CreateOrganizationRequest request) {

        log.info("Received request to create organization: {} in realm: {}",
                request.getName(), request.getRealm());

        try {
            // Validate request
            if (request.getName() == null || request.getName().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(
                    OrganizationResponse.builder()
                        .message("Organization name is required")
                        .build()
                );
            }

            if (request.getRealm() == null || request.getRealm().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(
                    OrganizationResponse.builder()
                        .message("Realm is required")
                        .build()
                );
            }

            // Create organization and user group
            OrganizationResponse response = organizationService.createOrganization(request);

            log.info("Successfully created organization {} with ID {} and group with ID {}",
                    response.getName(), response.getOrganizationId(), response.getGroupId());

            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (Exception e) {
            log.error("Error creating organization: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                OrganizationResponse.builder()
                    .message("Error creating organization: " + e.getMessage())
                    .build()
            );
        }
    }
}