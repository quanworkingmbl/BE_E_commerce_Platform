package com.ecommerce.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
@ConfigurationProperties(prefix = "app.media")
@Getter
@Setter
public class MediaProperties {
    private String uploadDir = "uploads";
    private long maxSizeBytes = 10 * 1024 * 1024;
    private List<String> allowedContentTypes = List.of(
            "image/jpeg", "image/png", "image/gif", "image/webp"
    );
}
