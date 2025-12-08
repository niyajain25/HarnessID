package com.harness.HarnessId.controller;

import com.harness.HarnessId.service.IdentityProviderService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.keycloak.representations.idm.IdentityProviderRepresentation;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/identity-providers")
public class IdentityProviderController {

    private final IdentityProviderService identityProviderService;

    public IdentityProviderController(IdentityProviderService identityProviderService) {
        this.identityProviderService = identityProviderService;
    }

    /**
     * Create a new identity provider and optionally associate with organization
     * POST /api/v1/identity-providers?organizationId={organizationId}
     */
    @PostMapping
    public ResponseEntity<IdentityProviderRepresentation> createIdentityProvider(
            @Valid @RequestBody IdentityProviderRepresentation request,
            @RequestParam(required = false) String organizationId) {
        log.info("Received request to create identity provider: {} for organization: {}",
                request.getAlias(), organizationId);

        IdentityProviderRepresentation response = identityProviderService.createIdentityProvider(request, organizationId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get identity provider by alias
     * GET /api/v1/identity-providers/{alias}
     */
    @GetMapping("/{alias}")
    public ResponseEntity<IdentityProviderRepresentation> getIdentityProvider(@PathVariable String alias) {
        log.info("Received request to get identity provider: {}", alias);

        IdentityProviderRepresentation response = identityProviderService.getIdentityProviderByAlias(alias);
        return ResponseEntity.ok(response);
    }

    /**
     * Get all identity providers
     * GET /api/v1/identity-providers
     */
    @GetMapping
    public ResponseEntity<List<IdentityProviderRepresentation>> getAllIdentityProviders() {
        log.info("Received request to get all identity providers");

        List<IdentityProviderRepresentation> response = identityProviderService.getAllIdentityProviders();
        return ResponseEntity.ok(response);
    }

    /**
     * Update identity provider
     * PUT /api/v1/identity-providers/{alias}
     */
    @PutMapping("/{alias}")
    public ResponseEntity<IdentityProviderRepresentation> updateIdentityProvider(
            @PathVariable String alias,
            @Valid @RequestBody IdentityProviderRepresentation request) {
        log.info("Received request to update identity provider: {}", alias);

        IdentityProviderRepresentation response = identityProviderService.updateIdentityProvider(alias, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Delete identity provider
     * DELETE /api/v1/identity-providers/{alias}
     */
    @DeleteMapping("/{alias}")
    public ResponseEntity<Void> deleteIdentityProvider(@PathVariable String alias) {
        log.info("Received request to delete identity provider: {}", alias);

        identityProviderService.deleteIdentityProvider(alias);
        return ResponseEntity.noContent().build();
    }

    /**
     * Link identity provider to organization
     * POST /api/v1/identity-providers/{alias}/link?organizationId={organizationId}
     */
    @PostMapping("/{alias}/link")
    public ResponseEntity<Void> linkToOrganization(
            @PathVariable String alias,
            @RequestParam String organizationId) {
        log.info("Received request to link identity provider {} to organization {}", alias, organizationId);

        identityProviderService.linkIdentityProviderToOrganization(organizationId, alias);
        return ResponseEntity.noContent().build();
    }

    /**
     * Unlink identity provider from organization
     * DELETE /api/v1/identity-providers/{alias}/link?organizationId={organizationId}
     */
    @DeleteMapping("/{alias}/link")
    public ResponseEntity<Void> unlinkFromOrganization(
            @PathVariable String alias,
            @RequestParam String organizationId) {
        log.info("Received request to unlink identity provider {} from organization {}", alias, organizationId);

        identityProviderService.unlinkIdentityProviderFromOrganization(organizationId, alias);
        return ResponseEntity.noContent().build();
    }




}


