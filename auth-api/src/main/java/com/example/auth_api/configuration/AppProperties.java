package com.example.auth_api.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppProperties(Jwt jwt, DataApi dataApi) {
    public record Jwt(String secret, long expirationMinutes) {}
    public record DataApi(String url, String internalToken) {}
}
