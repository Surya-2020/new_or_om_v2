package com.mercedesbenz.om.common.util.replication.option;

import com.mercedesbenz.om.common.service.CcsService;
import com.mercedesbenz.om.common.service.SteeringCodeService;

public interface OrderOptionUpdateTask {

  void executeWith(SteeringCodeService steeringCodeService, CcsService ccsService);
}
