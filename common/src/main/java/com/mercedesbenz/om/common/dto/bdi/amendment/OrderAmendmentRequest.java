package com.mercedesbenz.om.common.dto.bdi.amendment;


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
public class OrderAmendmentRequest implements OrderRequest {

  private Afab afab;
  private OrderConfigurations orderConfigurations;
  private OrderContracts orderContracts;
  private List<CustomerPreference> customerPreference;
  private List<CustomerData> customerData;
}
