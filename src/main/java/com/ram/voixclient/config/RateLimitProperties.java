package com.ram.voixclient.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.rate-limit")
public record RateLimitProperties(
        Limit login,
        Limit registration,
        Limit write,
        Limit admin
) {
    public record Limit(int maxAttempts, int windowMinutes) {
    }
}
