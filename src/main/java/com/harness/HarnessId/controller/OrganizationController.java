package com.harness.HarnessId.controller;

import com.harness.HarnessId.service.IdentityProviderService;
import com.harness.HarnessId.service.OrganizationService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.keycloak.representations.idm.IdentityProviderRepresentation;
import org.keycloak.representations.idm.OrganizationRepresentation;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/organizations")
public class OrganizationController {

    private final OrganizationService organizationService;
    private final IdentityProviderService identityProviderService;

    public OrganizationController(OrganizationService organizationService,
                                   IdentityProviderService identityProviderService) {
        this.organizationService = organizationService;
        this.identityProviderService = identityProviderService;
    }

    /**
     * Create a new organization (Harness Account)
     * POST /api/v1/organizations
     */
    @PostMapping
    public ResponseEntity<OrganizationRepresentation> createOrganization(
            @Valid @RequestBody OrganizationRepresentation request) {
        log.info("Received request to create organization: {}", request.getName());

        OrganizationRepresentation response = organizationService.createOrganization(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get organization by ID
     * GET /api/v1/organizations/{organizationId}
     */
    @GetMapping("/{organizationId}")
    public ResponseEntity<OrganizationRepresentation> getOrganization(
            @PathVariable String organizationId) {
        log.info("Received request to get organization: {}", organizationId);

        OrganizationRepresentation response = organizationService.getOrganizationById(organizationId);
        return ResponseEntity.ok(response);
    }

    /**
     * Get all organizations
     * GET /api/v1/organizations
     */
    @GetMapping
    public ResponseEntity<List<OrganizationRepresentation>> getAllOrganizations() {
        log.info("Received request to get all organizations");

        List<OrganizationRepresentation> response = organizationService.getAllOrganizations();
        return ResponseEntity.ok(response);
    }

    /**
     * Update organization
     * PUT /api/v1/organizations/{organizationId}
     */
    @PutMapping("/{organizationId}")
    public ResponseEntity<OrganizationRepresentation> updateOrganization(
            @PathVariable String organizationId,
            @Valid @RequestBody OrganizationRepresentation request) {
        log.info("Received request to update organization: {}", organizationId);

        OrganizationRepresentation response = organizationService.updateOrganization(organizationId, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Delete organization
     * DELETE /api/v1/organizations/{organizationId}
     */
    @DeleteMapping("/{organizationId}")
    public ResponseEntity<Void> deleteOrganization(@PathVariable String organizationId) {
        log.info("Received request to delete organization: {}", organizationId);

        organizationService.deleteOrganization(organizationId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Get all identity providers for an organization
     * GET /api/v1/organizations/{organizationId}/identity-providers
     */
    @GetMapping("/{organizationId}/identity-providers")
    public ResponseEntity<List<IdentityProviderRepresentation>> getOrganizationIdentityProviders(
            @PathVariable String organizationId) {
        log.info("Received request to get identity providers for organization {}", organizationId);

        List<IdentityProviderRepresentation> response = identityProviderService.getOrganizationIdentityProviders(organizationId);
        return ResponseEntity.ok(response);
    }
}