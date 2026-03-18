package com.mercedesbenz.om.rpa.manager;

import static com.mercedesbenz.om.rpa.property.ConfigConstants.ENHANCED_AMENDMENT_CONFIG_NAME;

import com.mercedesbenz.om.rpa.driver.Driver;
import com.mercedesbenz.om.rpa.driver.DriverDispatcher;
import com.mercedesbenz.om.rpa.property.RpaProperty;
import com.mercedesbenz.om.rpa.service.OrderTask;
import com.mercedesbenz.om.rpa.util.ConfigPages;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ManagerProvider {


  private final DriverDispatcher driverDispatcher;
  private final RpaProperty rpaProperty;


  public BaseManager getCreationManagerFor(OrderTask orderTask, String name) {
    ConfigPages configPages = rpaProperty.getConfigList()
                                         .getCreateConfigPagesFor(name.toLowerCase());
    return new BaseManager(rpaProperty, getDriverFor(orderTask), configPages);
  }


  public BaseManager getAmendmentManagerFor(OrderTask orderTask) {
    ConfigPages configPages = rpaProperty.getConfigList()
                                         .getDefaultAmendmentConfigPages();
    return new BaseManager(rpaProperty, getDriverFor(orderTask), configPages);
  }

  public BaseManager getEnhanceAmendmentManagerFor(OrderTask orderTask) {
    ConfigPages configPages = rpaProperty
        .getConfigList()
        .getAmendmentConfigPagesFor(ENHANCED_AMENDMENT_CONFIG_NAME);
    return new BaseManager(rpaProperty, getDriverFor(orderTask), configPages);
  }

  public BaseManager getReplicationManagerFor(OrderTask orderTask) {
    ConfigPages configPages = rpaProperty.getConfigList()
                                         .getDefaultReplicateConfigPages();
    return new BaseManager(rpaProperty, getDriverFor(orderTask), configPages);
  }

  private Driver getDriverFor(OrderTask orderTask) {
    return driverDispatcher.getDriverFor(orderTask.getJobName());
  }
}
