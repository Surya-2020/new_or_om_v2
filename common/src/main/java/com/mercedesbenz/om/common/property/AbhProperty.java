package com.mercedesbenz.om.common.property;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "abh")
public record AbhProperty(String scheme,
                          String baseUrl,
                          String apiKey,
                          ReleasesProperty releases,
                          HealthProperty health) {


    public record ReleasesProperty(String url) {
    }

    public record HealthProperty(String url) {
    }
}