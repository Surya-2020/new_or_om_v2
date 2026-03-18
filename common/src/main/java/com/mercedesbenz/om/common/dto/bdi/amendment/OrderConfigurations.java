package com.mercedesbenz.om.common.dto.bdi.amendment;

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
  private String nationalSalesType;
  private String orderId;
  private List<OrderConfigEquipment> orderConfigEquipments;
}
