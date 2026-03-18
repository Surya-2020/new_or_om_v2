package com.mercedesbenz.om.common.order.status;

import com.mercedesbenz.om.common.entity.Order;
import com.mercedesbenz.om.common.entity.enumerated.TransferPath;
import java.util.List;

public interface TransferPathProvider {

  TransferPath getTransferPathFor(Order order);

  boolean isVanBdiTransferBrand(Order order);
  
  boolean isCesarTransferBrand(Order order);

  List<String> getRpaTransferredBrandsNames();

  boolean isCustomerNumberInRpaTransferPath(String customerNumber);

  boolean isCustomerNumberInVanBdiTransferPath(String customerNumber);

}
