package com.mercedesbenz.om.common.service;

import com.mercedesbenz.om.common.dto.cesar.OrderReplication;
import com.mercedesbenz.om.common.dto.rpa.AfabDataReplicationDto;
import com.mercedesbenz.om.common.entity.Order;

public interface OrderOptionsUpdateService {

  void updateOptions(Order order, DcReplicationObtainedOptions dcReplicationObtainedOptions);

  void updateOptions(Order order, AfabDataReplicationDto replicationDto);

  void updateOptions(Order order, OrderReplication replicationData);
}
