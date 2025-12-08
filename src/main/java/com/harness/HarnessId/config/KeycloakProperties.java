package com.harness.HarnessId.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "keycloak")
public class KeycloakProperties {

    private String serverUrl;
    private String realm;
    private String resource;
    private Admin admin = new Admin();

    @Data
    public static class Admin {
        private String clientId;
        private String clientSecret;
        private String username;
        private String password;
    }
}