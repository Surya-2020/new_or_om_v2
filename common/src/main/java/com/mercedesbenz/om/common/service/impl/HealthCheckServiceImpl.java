package com.mercedesbenz.om.common.service.impl;

import static com.mercedesbenz.om.common.util.OmConstants.PROCESS_HEALTHCHECK;

import com.mercedesbenz.om.common.service.AbhService;
import com.mercedesbenz.om.common.service.CcsService;
import com.mercedesbenz.om.common.service.HealthCheckService;
import com.mercedesbenz.om.common.util.LogUtil;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class HealthCheckServiceImpl implements HealthCheckService {
  private final CcsService ccsService;
  private final AbhService abhService;

  public void checkHealth() {
    var ccsResponse = ccsService.getHealth();
    if( ccsResponse != null && ccsResponse.getStatus().equals("OK")) {
      log.info("#CCS_GREEN");
    }
    var abhResponse = abhService.getHealth();
    if( abhResponse.equals("\"OK\"")) {
      log.info("#ABH_GREEN");
    }
    if( abhResponse.equals("NOT_FOUND")) {
      log.error("#ABH_RED");
    }
  }
}
