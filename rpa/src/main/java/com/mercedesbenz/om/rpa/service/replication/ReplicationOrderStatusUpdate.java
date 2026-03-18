package com.mercedesbenz.om.rpa.service.replication;

import com.mercedesbenz.om.common.dto.rpa.AfabDataReplicationDto;
import com.mercedesbenz.om.common.entity.Order;

public interface ReplicationOrderStatusUpdate {

  void updateStatus(Order order, AfabDataReplicationDto replicationDto);

}
