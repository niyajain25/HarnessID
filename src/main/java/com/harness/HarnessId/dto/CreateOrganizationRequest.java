package com.harness.HarnessId.dto;

import lombok.Data;

@Data
public class CreateOrganizationRequest {
    private String name;
    private String description;
    private String realm;
}