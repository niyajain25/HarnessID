package com.harness.HarnessId.service;

import com.harness.HarnessId.config.KeycloakProperties;
import jakarta.ws.rs.core.Response;
import lombok.extern.slf4j.Slf4j;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.IdentityProviderResource;
import org.keycloak.admin.client.resource.IdentityProvidersResource;
import org.keycloak.admin.client.resource.OrganizationResource;
import org.keycloak.representations.idm.IdentityProviderRepresentation;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class IdentityProviderService {

    private final Keycloak keycloakAdminClient;
    private final KeycloakProperties keycloakProperties;

    public IdentityProviderService(Keycloak keycloakAdminClient, KeycloakProperties keycloakProperties) {
        this.keycloakAdminClient = keycloakAdminClient;
        this.keycloakProperties = keycloakProperties;
    }

    /**
     * Create a new identity provider in the realm and optionally link it to an organization
     */
    public IdentityProviderRepresentation createIdentityProvider(IdentityProviderRepresentation idpRequest,
                                                                  String organizationId) {
        log.info("Creating identity provider with alias: {}", idpRequest.getAlias());

        IdentityProvidersResource idpsResource = keycloakAdminClient
                .realm(keycloakProperties.getRealm())
                .identityProviders();

        Response response = idpsResource.create(idpRequest);

        if (response.getStatus() != 201) {
            String errorBody = response.hasEntity() ? response.readEntity(String.class) : "No error details";
            log.error("Failed to create identity provider. Status: {}, Error: {}", response.getStatus(), errorBody);
            response.close();
            throw new RuntimeException("Failed to create identity provider. Status: " + response.getStatus() + ", Error: " + errorBody);
        }

        response.close();
        log.info("Identity provider created successfully with alias: {}", idpRequest.getAlias());

        // Link to organization if organizationId is provided
        if (organizationId != null && !organizationId.isEmpty()) {
            linkIdentityProviderToOrganization(organizationId, idpRequest.getAlias());
        }

        return getIdentityProviderByAlias(idpRequest.getAlias());
    }

    /**
     * Get identity provider by alias
     */
    public IdentityProviderRepresentation getIdentityProviderByAlias(String alias) {
        log.info("Fetching identity provider with alias: {}", alias);

        IdentityProviderResource idpResource = keycloakAdminClient
                .realm(keycloakProperties.getRealm())
                .identityProviders()
                .get(alias);

        return idpResource.toRepresentation();
    }

    /**
     * Get all identity providers in the realm
     */
    public List<IdentityProviderRepresentation> getAllIdentityProviders() {
        log.info("Fetching all identity providers");

        return keycloakAdminClient
                .realm(keycloakProperties.getRealm())
                .identityProviders()
                .findAll();
    }

    /**
     * Update identity provider
     */
    public IdentityProviderRepresentation updateIdentityProvider(String alias, IdentityProviderRepresentation idpRequest) {
        log.info("Updating identity provider with alias: {}", alias);

        IdentityProviderResource idpResource = keycloakAdminClient
                .realm(keycloakProperties.getRealm())
                .identityProviders()
                .get(alias);

        idpResource.update(idpRequest);

        log.info("Identity provider updated successfully: {}", alias);

        return getIdentityProviderByAlias(alias);
    }

    /**
     * Delete identity provider
     */
    public void deleteIdentityProvider(String alias) {
        log.info("Deleting identity provider with alias: {}", alias);

        keycloakAdminClient
                .realm(keycloakProperties.getRealm())
                .identityProviders()
                .get(alias)
                .remove();

        log.info("Identity provider deleted successfully: {}", alias);
    }

    /**
     * Link identity provider to an organization
     */
    public void linkIdentityProviderToOrganization(String organizationId, String idpAlias) {
        log.info("Linking identity provider {} to organization {}", idpAlias, organizationId);

        OrganizationResource orgResource = keycloakAdminClient
                .realm(keycloakProperties.getRealm())
                .organizations()
                .get(organizationId);

        // Add identity provider to organization
        Response response = orgResource.identityProviders().addIdentityProvider(idpAlias);

        if (response.getStatus() != 204 && response.getStatus() != 201) {
            String errorBody = response.hasEntity() ? response.readEntity(String.class) : "No error details";
            log.error("Failed to link identity provider to organization. Status: {}, Error: {}",
                     response.getStatus(), errorBody);
            response.close();
            throw new RuntimeException("Failed to link identity provider to organization. Status: "
                                     + response.getStatus() + ", Error: " + errorBody);
        }

        response.close();
        log.info("Identity provider {} linked successfully to organization {}", idpAlias, organizationId);
    }

    /**
     * Unlink identity provider from organization
     */
    public void unlinkIdentityProviderFromOrganization(String organizationId, String idpAlias) {
        log.info("Unlinking identity provider {} from organization {}", idpAlias, organizationId);

        OrganizationResource orgResource = keycloakAdminClient
                .realm(keycloakProperties.getRealm())
                .organizations()
                .get(organizationId);

        orgResource.identityProviders()
                .get(idpAlias)
                .delete();

        log.info("Identity provider {} unlinked successfully from organization {}", idpAlias, organizationId);
    }

    /**
     * Get all identity providers linked to an organization
     */
    public List<IdentityProviderRepresentation> getOrganizationIdentityProviders(String organizationId) {
        log.info("Fetching identity providers for organization {}", organizationId);

        OrganizationResource orgResource = keycloakAdminClient
                .realm(keycloakProperties.getRealm())
                .organizations()
                .get(organizationId);

        return orgResource.identityProviders().getIdentityProviders();
    }
}