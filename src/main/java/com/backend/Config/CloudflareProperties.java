package com.backend.Config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@Getter
@Setter
@ConfigurationProperties(prefix = "cloudflare")
public class CloudflareProperties {
    private String public_development_url;
    private String api;
    private String custom_domain;
    private String access_key;
    private String secret_key;
}
