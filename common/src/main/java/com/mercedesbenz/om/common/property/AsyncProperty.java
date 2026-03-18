package com.mercedesbenz.om.common.property;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "async")
public record AsyncProperty(Executor executor) {

    public record Executor(int corePoolSize,
                           int maxPoolSize,
                           int queueCapacity) {
    }
}
