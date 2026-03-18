package com.mercedesbenz.om.common.service.impl;

import com.mercedesbenz.om.common.dto.vandc.VanDCDataDto;
import com.mercedesbenz.om.common.entity.FailedVandcMessage;
import com.mercedesbenz.om.common.repository.FailedVandcMessageRepository;
import com.mercedesbenz.om.common.service.FailedVandcReplicationService;
import java.time.ZonedDateTime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class FailedVandcMessageServiceImpl implements FailedVandcReplicationService {

  private final FailedVandcMessageRepository repository;

  @Override
  @Transactional(propagation = Propagation.REQUIRES_NEW)
  public void handleMessageProcessingError(VanDCDataDto vanDCData, Long orderId,
      String description) {
    log.info("Store VanDCData for commissionNumber={} because or replication error={}",
        vanDCData.getCommissionNumber(), description);

    FailedVandcMessage failedVandcMessageFor = createFailedMessageFor(vanDCData,
        orderId, description);

    repository.save(failedVandcMessageFor);

  }

  @Override
  public void deleteOldEntries() {
    var date = ZonedDateTime.now()
                            .minusDays(30);
    var deleted = repository.deleteByCreatedDateBefore(date);
    log.info("{} records were deleted till {}", deleted, date);
  }

  private static FailedVandcMessage createFailedMessageFor(VanDCDataDto vanDCData,
      Long orderId,
      String description) {
    return FailedVandcMessage.builder()
                             .commissionNumber(vanDCData.getCommissionNumber())
                             .description(description)
                             .orderId(orderId)
                             .vanDCData(vanDCData)
                             .build();
  }
}
