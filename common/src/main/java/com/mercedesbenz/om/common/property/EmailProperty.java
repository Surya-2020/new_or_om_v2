package com.mercedesbenz.om.common.property;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "email")
public record EmailProperty(String sender,
                            String encoding,
                            BWFPS bwfps,
                            sales sales) {
    public record BWFPS(String recipient) {
    }
    
    public record sales(String recipients) {
    }

}
