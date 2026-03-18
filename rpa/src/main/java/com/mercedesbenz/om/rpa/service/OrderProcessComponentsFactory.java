package com.mercedesbenz.om.rpa.service;

import com.mercedesbenz.om.common.dto.rpa.RpaResult;
import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.rpa.manager.BaseManager;
import com.mercedesbenz.om.rpa.script.Script;

public interface OrderProcessComponentsFactory<U extends RpaResult> {

  BaseManager createManager(OrderTask orderTask);

  Script<U> createScript();

  PostProcessingTask createOrderStatusUpdate();

  boolean isFor(OrderTask orderTask);

  AfabInput createInput(Order order);
}
