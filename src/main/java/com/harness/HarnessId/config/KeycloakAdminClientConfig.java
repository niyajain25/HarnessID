package com.harness.HarnessId.config;

import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

@Configuration
public class KeycloakAdminClientConfig {

    private final KeycloakProperties keycloakProperties;

    public KeycloakAdminClientConfig(KeycloakProperties keycloakProperties) {
        this.keycloakProperties = keycloakProperties;
    }

    @Bean
    public Keycloak keycloakAdminClient() {
        KeycloakBuilder builder = KeycloakBuilder.builder()
                .serverUrl(keycloakProperties.getServerUrl())
                .realm("master") // Admin client authenticates against master realm
                .clientId(keycloakProperties.getAdmin().getClientId());

        // Check if using client credentials (clientId + clientSecret) or user credentials (username + password)
        if (StringUtils.hasText(keycloakProperties.getAdmin().getClientSecret())) {
            // Use Client Credentials Grant (clientId + clientSecret)
            // When clientSecret is set, Keycloak automatically uses client_credentials grant type
            builder.clientSecret(keycloakProperties.getAdmin().getClientSecret());
        } else if (StringUtils.hasText(keycloakProperties.getAdmin().getUsername())
                   && StringUtils.hasText(keycloakProperties.getAdmin().getPassword())) {
            builder.username(keycloakProperties.getAdmin().getUsername())
                   .password(keycloakProperties.getAdmin().getPassword());
        } else {
            throw new IllegalArgumentException(
                "Either clientSecret or (username and password) must be provided for Keycloak admin authentication"
            );
        }

        return builder.build();
    }
}