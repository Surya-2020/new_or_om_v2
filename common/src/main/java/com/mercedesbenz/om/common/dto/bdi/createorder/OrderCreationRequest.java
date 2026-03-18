package com.mercedesbenz.om.common.dto.bdi.createorder;

import com.mercedesbenz.om.common.dto.bdi.CustomerData;
import com.mercedesbenz.om.common.dto.bdi.OrderRequest;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderCreationRequest implements OrderRequest {

  private Afab afab;
  private OrderConfigurations orderConfigurations;
  private OrderContracts orderContracts;
  private List<CustomerPreference> customerPreference;
  private List<CustomerData> customerData;
}
