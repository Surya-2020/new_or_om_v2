package com.mercedesbenz.om.common.service.impl;

import static java.util.Objects.nonNull;

import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.service.VanDCDataService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
class OrderAmendmentVersionService {

  private static final String INIT_VERSION = "1";
  private final VanDCDataService vanDCDataService;

  String getVersionNumber(Order order) {
    vanDCDataService.getFor(order.getNumber())
                    .ifPresent(vanDCDataDto -> {
                    	if(nonNull(vanDCDataDto.getVersionNumber())) {
                    		order.setVersionNumber(vanDCDataDto.getVersionNumber());	
                    	}                
                    });
    final String version = nonNull(order.getVersionNumber())
        ? String.valueOf(incrementCurrentVersion(order))
        : INIT_VERSION;
    log.info("Version number for order with commission number={} is {}", order.getNumber(),
        version);
    return version;
  }

  private static int incrementCurrentVersion(Order order) {
    return Integer.parseInt(order.getVersionNumber());
  }

}
