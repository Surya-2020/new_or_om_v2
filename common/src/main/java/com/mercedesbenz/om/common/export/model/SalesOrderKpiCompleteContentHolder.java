package com.mercedesbenz.om.common.export.model;

import com.mercedesbenz.om.common.entity.enumerated.Color;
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
public class SalesOrderKpiCompleteContentHolder extends BaseContentHolder {

  private int year;
  private int month;
  private Color color;
  private String description;
  private OrganizationLevel market;
  private String customer;
  private String targetCountry;
  private long count;

  @Override
  public Object[] getContent() {
    return new Object[]{
        year,
        month,
        color,
        description,
        market,
        customer,
        targetCountry,
        count
    };
  }
}
