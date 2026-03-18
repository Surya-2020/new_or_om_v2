package com.mercedesbenz.om.dc.service;

import com.mercedesbenz.om.common.dto.vandc.VanDCDataDto;
import com.mercedesbenz.om.common.entity.VanDCData;

import java.util.List;

public interface VandcReplicationService {

  void replicate(List<VanDCDataDto> vanDCDataList);

  VanDCDataDto getFromVanDCTable(Long id);
}
