package com.mercedesbenz.om.rpa.driver;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.mercedesbenz.om.rpa.property.DriverProperty;
import com.mercedesbenz.om.rpa.service.JobName;
import java.util.Map;
import org.junit.jupiter.api.Test;

class DriverConfigTest {

  @Test
  void should_createDriverByTaskName() {
    // given
    DriverConfig driverConfig = new DriverConfig();
    DriverProperty driverProperty = new DriverProperty();
    // when
    Map<JobName, MaybeUninitializedDriver> result = driverConfig
        .createDriverByTaskName(driverProperty);
    // then
    assertNotNull(result);
    assertEquals(6, result.size());
    assertThat(result).containsKeys(JobName.values());
  }
}
