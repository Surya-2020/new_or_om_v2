package com.mercedesbenz.om.dc.replication;

import com.mercedesbenz.om.common.dto.vandc.VanDCDataDto;
import lombok.Getter;

@Getter
public class VanDcReplicationData implements ReplicationData<VanDcReplicationHelper> {

  private final VanDCDataDto vanDCDataDto;

  private VanDcReplicationData(VanDCDataDto vanDCDataDto) {
    this.vanDCDataDto = vanDCDataDto;
  }

  public static VanDcReplicationData of(VanDCDataDto vanDCDataDto) {
    return new VanDcReplicationData(vanDCDataDto);
  }

  @Override
  public String getCommissionNumber() {
    return vanDCDataDto.getCommissionNumber();
  }

  @Override
  public VanDcReplicationHelper getReplicationHelper() {
    return VanDcReplicationHelper.create(vanDCDataDto);
  }


}
