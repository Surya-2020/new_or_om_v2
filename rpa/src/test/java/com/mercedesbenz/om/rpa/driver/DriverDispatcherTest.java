package com.mercedesbenz.om.rpa.driver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.rpa.service.JobName;
import java.util.Map;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DriverDispatcherTest {

  @Mock
  private Map<JobName, MaybeUninitializedDriver> driverByJobName;
  @InjectMocks
  private DriverDispatcher driverDispatcher;



  @ParameterizedTest
  @EnumSource(JobName.class)
  void should_getDriverFor(JobName jobName) {
    // given
    BasicDriver driver = mock(BasicDriver.class);
    when(driver.initialize()).thenReturn(driver);
    when(driverByJobName.get(jobName)).thenReturn(driver);
    // when
    Driver result = driverDispatcher.getDriverFor(jobName);
    // then
    assertEquals(driver, result);
  }
}
