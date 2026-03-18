package com.mercedesbenz.om.common.property;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "ccs")
public record CcsProperty(String scheme,
                          String baseUrl,
                          String apiKey,
                          String views,
                          String salesLevel,
                          String configuratorViews,
                          String healthUrl,
                          MasterDataConfig masterDataConfig,
                          BuildabilityConfig buildabilityConfig,
                          BuildabilityVehicle buildabilityVehicle,
                          ModelsConfig modelsConfig,
                          Alternatives alternatives,
                          OnlineCodeConfig onlineCodeConfig
) {

    public record MasterDataConfig(String urlBaseConfig,
                                   String urlSelectables,
                                   String urlSalesRefName,
                                   String urlConstraints) {
    }

    public record BuildabilityConfig(String url) {
    }
    
    public record BuildabilityVehicle(String url) {
    }

    public record ModelsConfig(String url) {
    }

    public record Alternatives(String url, int maxAlternatives) {
    }

    public record OnlineCodeConfig(String url, String urlConfiguration) {

    }
}
