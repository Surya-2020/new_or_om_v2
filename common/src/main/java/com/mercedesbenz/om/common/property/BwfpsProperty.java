package com.mercedesbenz.om.common.property;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "bwfps")
public record BwfpsProperty(long rcvprn,
                            long recipntNo,
                            long minDeliveryDays,
                            long bbkpConfigurationDays,
                            List<String> logoCodesLF2,
                            List<String> logoCodesLFA,
                            List<String> transportationCodes,
                            List<String> returnCosts) {
}
