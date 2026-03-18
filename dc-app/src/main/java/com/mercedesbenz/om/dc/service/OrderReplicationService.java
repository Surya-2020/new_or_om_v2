package com.mercedesbenz.om.dc.service;

import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.dc.replication.ReplicationData;
import java.util.Optional;

public interface OrderReplicationService {

  Optional<Order> replicate(ReplicationData<?> replicationData);

  void triggerVanDCReplication(long brandId, String commissionNumberFrom,
      String commissionNumberTo);

}
