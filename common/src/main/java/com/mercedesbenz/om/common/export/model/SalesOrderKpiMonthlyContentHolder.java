package com.mercedesbenz.om.common.export.model;

import com.mercedesbenz.om.common.entity.enumerated.OrganizationLevel;
import com.mercedesbenz.om.common.export.model.base.BaseContentHolder;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class SalesOrderKpiMonthlyContentHolder extends BaseContentHolder {

  private OrganizationLevel market;
  private String customer;
  private long count;

  @Override
  public Object[] getContent() {
    return new Object[]{
        market,
        customer,
        count
    };
  }
}
