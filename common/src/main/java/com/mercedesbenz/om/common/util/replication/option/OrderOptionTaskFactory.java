package com.mercedesbenz.om.common.util.replication.option;

import com.mercedesbenz.om.common.dto.cesar.OrderReplication;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.service.MasterDataService;
import java.util.List;

public class OrderOptionTaskFactory {

  private OrderOptionTaskFactory() {
  }

  public static OrderOptionUpdateTask createAfabOrderOptionUpdateTask(Order order,
      List<String> listOfAfabCodes) {
    return new AfabOrderOptionUpdateTask(order, listOfAfabCodes);
  }

  public static OrderOptionUpdateTask createVandcOrderOptionUpdateTask(Order order,
      List<String> listOfCodes, String color) {
    return new VandcOrderOptionUpdateTask(order, listOfCodes, color);
  }

  public static OrderOptionUpdateTask createCesarOrderOptionUpdateTask(
      Order order,
      List<String> listOfCesarCodes,
      OrderReplication cesarReplicationDto,
      MasterDataService masterDataService
  ) {
    return new CesarOptionUpdaterTask(
        order,
        listOfCesarCodes,
        cesarReplicationDto,
        masterDataService
    );
  }
}
