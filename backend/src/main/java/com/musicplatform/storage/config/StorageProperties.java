package com.musicplatform.storage.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** app.storage.* trong application.yml. */
@ConfigurationProperties(prefix = "app.storage")
public record StorageProperties(String endpoint, String accessKey, String secretKey, String bucket) {
}
