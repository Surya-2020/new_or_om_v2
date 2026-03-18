package com.mercedesbenz.om.common.dto.bdi.createorder;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderConfigurations {

  private String baumuster;
  private String orderId;
  private String nationalSalesType;
  private List<OrderConfigEquipment> orderConfigEquipments;
}
