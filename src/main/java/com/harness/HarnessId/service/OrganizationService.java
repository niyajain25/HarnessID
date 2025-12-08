package com.harness.HarnessId.service;

import com.harness.HarnessId.config.KeycloakProperties;
import jakarta.ws.rs.core.Response;
import lombok.extern.slf4j.Slf4j;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.OrganizationResource;
import org.keycloak.admin.client.resource.OrganizationsResource;
import org.keycloak.representations.idm.OrganizationRepresentation;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class OrganizationService {

    private final Keycloak keycloakAdminClient;
    private final KeycloakProperties keycloakProperties;

    public OrganizationService(Keycloak keycloakAdminClient, KeycloakProperties keycloakProperties) {
        this.keycloakAdminClient = keycloakAdminClient;
        this.keycloakProperties = keycloakProperties;
    }

    /**
     * Create a new organization in Keycloak
     */
    public OrganizationRepresentation createOrganization(OrganizationRepresentation request) {
        log.info("Creating organization with name: {}", request.getName());

        OrganizationsResource organizationsResource = keycloakAdminClient
                .realm(keycloakProperties.getRealm())
                .organizations();

        // Sanitize the name before creating
        String sanitizedName = sanitizeOrganizationName(request.getName());
        log.info("Sanitized organization name: {} -> {}", request.getName(), sanitizedName);
        request.setName(sanitizedName);

        // Set alias if not provided
        if (request.getAlias() == null || request.getAlias().isEmpty()) {
            request.setAlias(sanitizedName);
        } else {
            request.setAlias(sanitizeOrganizationName(request.getAlias()));
        }

        Response response = organizationsResource.create(request);

        if (response.getStatus() != 201) {
            String errorBody = response.hasEntity() ? response.readEntity(String.class) : "No error details";
            log.error("Failed to create organization. Status: {}, Error: {}", response.getStatus(), errorBody);
            response.close();
            throw new RuntimeException("Failed to create organization. Status: " + response.getStatus() + ", Error: " + errorBody);
        }

        String location = response.getLocation().getPath();
        String orgId = location.substring(location.lastIndexOf('/') + 1);
        response.close();

        log.info("Organization created successfully with ID: {}", orgId);

        return getOrganizationById(orgId);
    }

    /**
     * Sanitize organization name to comply with Keycloak naming rules
     * - No spaces allowed
     * - Replace spaces with hyphens
     * - Convert to lowercase for consistency
     */
    private String sanitizeOrganizationName(String name) {
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException("Organization name cannot be null or empty");
        }

        return name.trim()
                .replaceAll("\\s+", "-")  // Replace spaces with hyphens
                .toLowerCase();           // Convert to lowercase
    }

    /**
     * Get organization by ID
     */
    public OrganizationRepresentation getOrganizationById(String organizationId) {
        log.info("Fetching organization with ID: {}", organizationId);

        OrganizationResource orgResource = keycloakAdminClient
                .realm(keycloakProperties.getRealm())
                .organizations()
                .get(organizationId);

        return orgResource.toRepresentation();
    }

    /**
     * Get all organizations
     */
    public List<OrganizationRepresentation> getAllOrganizations() {
        log.info("Fetching all organizations");

        return keycloakAdminClient
                .realm(keycloakProperties.getRealm())
                .organizations()
                .getAll();
    }

    /**
     * Update organization
     */
    public OrganizationRepresentation updateOrganization(String organizationId, OrganizationRepresentation request) {
        log.info("Updating organization with ID: {}", organizationId);

        OrganizationResource orgResource = keycloakAdminClient
                .realm(keycloakProperties.getRealm())
                .organizations()
                .get(organizationId);

        // Sanitize name if provided
        if (request.getName() != null && !request.getName().isEmpty()) {
            request.setName(sanitizeOrganizationName(request.getName()));
        }

        // Sanitize alias if provided
        if (request.getAlias() != null && !request.getAlias().isEmpty()) {
            request.setAlias(sanitizeOrganizationName(request.getAlias()));
        }

        orgResource.update(request);

        log.info("Organization updated successfully: {}", organizationId);

        return getOrganizationById(organizationId);
    }

    /**
     * Delete organization
     */
    public void deleteOrganization(String organizationId) {
        log.info("Deleting organization with ID: {}", organizationId);

        keycloakAdminClient
                .realm(keycloakProperties.getRealm())
                .organizations()
                .get(organizationId)
                .delete();

        log.info("Organization deleted successfully: {}", organizationId);
    }
}