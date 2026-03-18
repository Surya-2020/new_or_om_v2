package com.mercedesbenz.om.common.util.replication.option;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.mercedesbenz.om.common.dto.cesar.OrderReplication;
import com.mercedesbenz.om.common.entity.Order;
import java.util.Collections;
import org.junit.jupiter.api.Test;

class OrderOptionTaskFactoryTest {

  @Test
  void should_createAfabOrderOptionUpdateTask() {
    // given
    Order order = Order.builder()
                       .build();
    // when
    OrderOptionUpdateTask result = OrderOptionTaskFactory.createAfabOrderOptionUpdateTask(order,
        Collections.emptyList());
    // then
    assertNotNull(result);
    assertInstanceOf(AfabOrderOptionUpdateTask.class, result);
  }

  @Test
  void should_createVandcOrderOptionUpdateTask() {
    // given
    Order order = Order.builder()
                       .build();
    // when
    OrderOptionUpdateTask result = OrderOptionTaskFactory
        .createVandcOrderOptionUpdateTask(order, Collections.emptyList(), "color");
    // then
    assertNotNull(result);
    assertInstanceOf(VandcOrderOptionUpdateTask.class, result);
  }
  
  @Test
  void should_createCesarOrderOptionUpdateTask() {
	// given
	Order order = Order.builder()
	                       .build();
	// when
	OrderOptionUpdateTask result = OrderOptionTaskFactory
	        .createCesarOrderOptionUpdateTask(order, Collections.emptyList(), new OrderReplication(), null);
	    // then
	assertNotNull(result);
	assertInstanceOf(CesarOptionUpdaterTask.class, result);
  }
}
