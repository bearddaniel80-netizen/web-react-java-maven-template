package example.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "e2e")
public record Properties(String baseUrl, String seleniumUrl) {}