package com.mercedesbenz.om.dc.service.impl;

import com.mercedesbenz.om.common.dto.vandc.VanDCDataDto;
import com.mercedesbenz.om.common.entity.VanDCData;
import com.mercedesbenz.om.common.mapper.VanDCDataMapper;
import com.mercedesbenz.om.common.order.status.TransferPathProvider;
import com.mercedesbenz.om.common.service.VanDCDataService;
import com.mercedesbenz.om.dc.replication.VanDcReplicationData;
import com.mercedesbenz.om.dc.service.OrderReplicationService;
import com.mercedesbenz.om.dc.service.VandcReplicationService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class VandcReplicationServiceImpl implements VandcReplicationService {

  private final VanDCDataService vanDCDataService;
  private final OrderReplicationService replicationService;
  private final TransferPathProvider transferPathProvider;

  @Override
  @Transactional
  public void replicate(List<VanDCDataDto> vanDCDataList) {
    List<VanDCDataDto> saved = vanDCDataService.saveRelevantVanDCReplicationData(vanDCDataList);
    log.info("Number of saved Afab data messages:{}", saved.size());
    saved.stream()
         .filter(this::isForVanDcReplication)
         .forEach(this::replicate);
  }

  @Override
  public VanDCDataDto getFromVanDCTable(Long id) {
    VanDCData vanDCData = vanDCDataService.findById(id);
    VanDCDataDto vanDCDataDto = VanDCDataMapper.INSTANCE.toDto(vanDCData);
    vanDCDataDto.getOrderConfigurations().setOrderConfigEquipments(vanDCData.getOrderConfigEquipments());
    vanDCDataDto.getAfab().setActionArray(vanDCData.getActionArray());
    vanDCDataDto.getAfab().setTranspSecData193(vanDCData.getTranspsecData193());
    vanDCDataDto.getAfab().setTranspCostData551(vanDCData.getTransportCostData());
    vanDCDataDto.getAfab().setAfabMessages(vanDCData.getAfabMessages());
    return vanDCDataDto;
  }

  private void replicate(VanDCDataDto vanDCDataDto) {
    VanDcReplicationData replicationData = VanDcReplicationData.of(vanDCDataDto);
    replicationService.replicate(replicationData);
  }

  private boolean isForVanDcReplication(VanDCDataDto vanDCDataDto) {
    boolean isRpaTransferPath = transferPathProvider
        .isCustomerNumberInRpaTransferPath(vanDCDataDto.getCustomerNumber());
    if (!isRpaTransferPath) {
      log.info(
          "VanDCDataDto with commissionNumber={} is not for GOR replication",
          vanDCDataDto.getCommissionNumber());
    }
    return isRpaTransferPath;
  }
}
