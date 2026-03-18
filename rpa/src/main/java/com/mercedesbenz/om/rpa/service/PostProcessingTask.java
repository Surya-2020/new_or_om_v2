package com.mercedesbenz.om.rpa.service;

import com.mercedesbenz.om.common.dto.rpa.RpaResult;
import com.mercedesbenz.om.common.entity.Order;

public interface PostProcessingTask {

  void execute(Order order, RpaResult result);
}
