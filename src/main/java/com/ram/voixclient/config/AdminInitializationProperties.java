package com.ram.voixclient.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.admin")
public record AdminInitializationProperties(
        boolean initializationEnabled,
        String email,
        String initialPassword
) {
}
