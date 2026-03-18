package com.mercedesbenz.om.dc.replication;

import com.mercedesbenz.om.common.dto.vandc.VanDCDataDto;
import lombok.Getter;

@Getter
public class VanBdiReplicationData implements ReplicationData<VanBdiReplicationHelper> {

  private final VanDCDataDto vanDCDataDto;

  private VanBdiReplicationData(VanDCDataDto vanDCDataDto) {
    this.vanDCDataDto = vanDCDataDto;
  }

  public static VanBdiReplicationData of(VanDCDataDto vanDCDataDto) {
    return new VanBdiReplicationData(vanDCDataDto);
  }

  @Override
  public String getCommissionNumber() {
    return vanDCDataDto.getCommissionNumber();
  }

  @Override
  public VanBdiReplicationHelper getReplicationHelper() {
    return VanBdiReplicationHelper.of(vanDCDataDto);
  }
}
