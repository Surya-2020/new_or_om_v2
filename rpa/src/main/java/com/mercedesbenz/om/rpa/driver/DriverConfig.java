package com.mercedesbenz.om.rpa.driver;

import com.mercedesbenz.om.rpa.manager.ManagerProperties;
import com.mercedesbenz.om.rpa.property.CredentialsProvider;
import com.mercedesbenz.om.rpa.property.DriverProperty;
import com.mercedesbenz.om.rpa.service.JobName;
import java.util.Map;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DriverConfig {

  @Bean
  Map<JobName, MaybeUninitializedDriver> createDriverByTaskName(DriverProperty driverProperty) {

    CredentialsProvider creationCredentialsProvider = ManagerProperties::getCreationUserCredentials;
    CredentialsProvider amendmentCredentialsProvider = ManagerProperties::getAmendmentUserCredentials;
    CredentialsProvider replicationCredentialsProvider = ManagerProperties::getReplicationUserCredentials;
    return Map.of(
        JobName.CREATE_ALPHA, BasicDriver.create(driverProperty, replicationCredentialsProvider),
        JobName.CREATE_BETA, BasicDriver.create(driverProperty, creationCredentialsProvider),
        JobName.AMEND_ALPHA, BasicDriver.create(driverProperty, amendmentCredentialsProvider),
        JobName.AMEND_BETA, BasicDriver.create(driverProperty, amendmentCredentialsProvider),
        JobName.REPLICATE_ALPHA, BasicDriver.create(driverProperty, replicationCredentialsProvider),
        JobName.REPLICATE_BETA, BasicDriver.create(driverProperty, creationCredentialsProvider));
  }
}
