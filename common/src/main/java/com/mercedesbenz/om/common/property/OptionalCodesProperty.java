package com.mercedesbenz.om.common.property;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "optional-codes")
public record OptionalCodesProperty(List<String> legacyCodeTypes) {
}
