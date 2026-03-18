package com.mercedesbenz.om.rpa.manager;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.mercedesbenz.om.common.entity.AfabOrderQueue;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.enumeration.QueueType;
import com.mercedesbenz.om.rpa.driver.Driver;
import com.mercedesbenz.om.rpa.driver.DriverDispatcher;
import com.mercedesbenz.om.rpa.property.RpaProperty;
import com.mercedesbenz.om.rpa.service.JobName;
import com.mercedesbenz.om.rpa.service.OrderTask;
import com.mercedesbenz.om.rpa.util.ConfigPages;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ManagerProviderTest {

  @Mock
  private DriverDispatcher driverDispatcher;
  @Mock
  private RpaProperty rpaProperty;
  @Mock
  private Driver driver;
  @InjectMocks
  private ManagerProvider managerProvider;

  @Test
  void should_getCreationManagerForGivenTaskAndName() {
    // given
    JobName jobName = JobName.CREATE_ALPHA;
    OrderTask orderTask = OrderTask.of(jobName, null, Order.builder()
                                                           .build());
    RpaProperty.ConfigList configList = mock(RpaProperty.ConfigList.class);
    when(rpaProperty.getConfigList()).thenReturn(configList);
    String name = "name";
    when(driverDispatcher.getDriverFor(jobName)).thenReturn(driver);

    // when
    BaseManager result = managerProvider.getCreationManagerFor(orderTask, name);

    // then
    assertNotNull(result);
    verify(driverDispatcher).getDriverFor(jobName);
    verify(configList).getCreateConfigPagesFor(name);
  }

  @Test
  void should_getAmendmentManager() {
    // given
    JobName jobName = JobName.CREATE_ALPHA;
    OrderTask orderTask = OrderTask.of(jobName, null, Order.builder()
                                                           .build());
    ConfigPages config = mock(ConfigPages.class);
    RpaProperty.ConfigList configList = mock(RpaProperty.ConfigList.class);
    when(rpaProperty.getConfigList()).thenReturn(configList);
    when(configList.getDefaultAmendmentConfigPages()).thenReturn(config);
    when(driverDispatcher.getDriverFor(jobName)).thenReturn(driver);

    // when
    BaseManager result = managerProvider.getAmendmentManagerFor(orderTask);

    // then
    assertNotNull(result);
    verify(driverDispatcher).getDriverFor(jobName);
  }

  @Test
  void should_getEnhancedAmendmentManager() {
    // given
    JobName jobName = JobName.CREATE_ALPHA;
    OrderTask orderTask = OrderTask.of(jobName, null, Order.builder()
                                                           .build());
    ConfigPages config = mock(ConfigPages.class);
    RpaProperty.ConfigList configList = mock(RpaProperty.ConfigList.class);
    when(rpaProperty.getConfigList()).thenReturn(configList);
    when(configList.getAmendmentConfigPagesFor("enhanced")).thenReturn(config);
    when(driverDispatcher.getDriverFor(jobName)).thenReturn(driver);

    // when
    BaseManager result = managerProvider.getEnhanceAmendmentManagerFor(orderTask);

    // then
    assertNotNull(result);
    verify(driverDispatcher).getDriverFor(jobName);
  }

  @Test
  void should_getReplicationManager() {
    // given
    JobName jobName = JobName.CREATE_ALPHA;
    OrderTask orderTask = OrderTask.of(jobName, AfabOrderQueue.builder()
                                                              .type(QueueType.FULL_REPLICATION)
                                                              .build(), Order.builder()
                                                                                 .build());
    ConfigPages config = mock(ConfigPages.class);
    RpaProperty.ConfigList configList = mock(RpaProperty.ConfigList.class);
    when(rpaProperty.getConfigList()).thenReturn(configList);
    when(configList.getDefaultReplicateConfigPages()).thenReturn(config);
    when(driverDispatcher.getDriverFor(jobName)).thenReturn(driver);

    // when
    BaseManager result = managerProvider.getReplicationManagerFor(orderTask);

    // then
    assertNotNull(result);
    verify(driverDispatcher).getDriverFor(jobName);
  }
}
