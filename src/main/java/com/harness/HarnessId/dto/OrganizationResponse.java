package com.harness.HarnessId.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrganizationResponse {
    private String organizationId;
    private String name;
    private String description;
    private String groupId;
    private String groupName;
    private String realm;
    private String message;
}