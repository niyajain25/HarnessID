package com.harness.HarnessId.service;

import com.harness.HarnessId.dto.CreateOrganizationRequest;
import com.harness.HarnessId.dto.OrganizationResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.representations.idm.GroupRepresentation;
import org.keycloak.representations.idm.OrganizationRepresentation;
import org.springframework.stereotype.Service;

import jakarta.ws.rs.core.Response;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrganizationService {

    private final Keycloak keycloak;

    public OrganizationResponse createOrganization(CreateOrganizationRequest request) {
        try {
            // Get the realm resource
            RealmResource realmResource = keycloak.realm(request.getRealm());

            // Create organization using Keycloak's organization feature
            OrganizationRepresentation organization = new OrganizationRepresentation();
            organization.setName(request.getName());

            // Set organization attributes
            Map<String, String> attributes = new HashMap<>();
            if (request.getDescription() != null) {
                attributes.put("description", request.getDescription());
            }
            organization.setAttributes(attributes);

            // Create the organization
            Response orgResponse = realmResource.organizations().create(organization);

            String organizationId = null;
            if (orgResponse.getStatus() == 201) {
                // Extract organization ID from location header
                String location = orgResponse.getHeaderString("Location");
                if (location != null) {
                    organizationId = location.substring(location.lastIndexOf('/') + 1);
                }
                log.info("Organization created successfully with ID: {}", organizationId);
            } else {
                log.error("Failed to create organization. Status: {}", orgResponse.getStatus());
                throw new RuntimeException("Failed to create organization. Status: " + orgResponse.getStatus());
            }
            orgResponse.close();

            // Create a user group with the same name as the organization
            GroupRepresentation group = new GroupRepresentation();
            group.setName(request.getName());

            // Set group attributes to link with organization
            Map<String, java.util.List<String>> groupAttributes = new HashMap<>();
            if (organizationId != null) {
                groupAttributes.put("organizationId", java.util.List.of(organizationId));
            }
            if (request.getDescription() != null) {
                groupAttributes.put("description", java.util.List.of(request.getDescription()));
            }
            group.setAttributes(groupAttributes);

            // Create the group
            Response groupResponse = realmResource.groups().add(group);

            String groupId = null;
            if (groupResponse.getStatus() == 201) {
                // Extract group ID from location header
                String location = groupResponse.getHeaderString("Location");
                if (location != null) {
                    groupId = location.substring(location.lastIndexOf('/') + 1);
                }
                log.info("User group created successfully with ID: {} and name: {}", groupId, request.getName());
            } else {
                log.error("Failed to create user group. Status: {}", groupResponse.getStatus());
                throw new RuntimeException("Failed to create user group. Status: " + groupResponse.getStatus());
            }
            groupResponse.close();

            // Return the response
            return OrganizationResponse.builder()
                    .organizationId(organizationId)
                    .name(request.getName())
                    .description(request.getDescription())
                    .groupId(groupId)
                    .groupName(request.getName())
                    .realm(request.getRealm())
                    .message("Organization and user group created successfully")
                    .build();

        } catch (Exception e) {
            log.error("Error creating organization and user group: {}", e.getMessage(), e);
            throw new RuntimeException("Error creating organization and user group: " + e.getMessage(), e);
        }
    }
}