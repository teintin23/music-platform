package com.musicplatform.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** app.jwt.* trong application.yml. Owner: [Hoàng Anh]. */
@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(String secret, long expirationMinutes) {

    public JwtProperties {
        if (secret == null || secret.getBytes(java.nio.charset.StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("app.jwt.secret must be at least 32 bytes (HS256)");
        }
        if (expirationMinutes <= 0) {
            expirationMinutes = 1440;
        }
    }
}
