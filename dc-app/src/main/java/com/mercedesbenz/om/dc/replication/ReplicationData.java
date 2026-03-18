package com.mercedesbenz.om.dc.replication;

import com.mercedesbenz.om.common.dto.vandc.VanDCDataDto;

public interface ReplicationData<T extends VanDcReplicationHelper> {

  String getCommissionNumber();

  T getReplicationHelper();

  VanDCDataDto getVanDCDataDto();
}
