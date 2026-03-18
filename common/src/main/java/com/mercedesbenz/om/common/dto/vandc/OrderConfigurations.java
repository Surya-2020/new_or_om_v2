package com.mercedesbenz.om.common.dto.vandc;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class OrderConfigurations {

  private String baumuster;
  private String orderId;
  private List<OrderConfigEquipment> orderConfigEquipments;
}
