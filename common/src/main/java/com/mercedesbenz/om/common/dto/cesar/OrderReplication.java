package com.mercedesbenz.om.common.dto.cesar;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import com.mercedesbenz.om.common.dto.ConfigurationInfo;
import com.mercedesbenz.om.common.dto.CostsDiscounts;
import com.mercedesbenz.om.common.dto.DistributionInfo;
import com.mercedesbenz.om.common.dto.PricingData;
import com.mercedesbenz.om.common.dto.VehicleTax;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.UpperCamelCaseStrategy.class)
@JacksonXmlRootElement(namespace = "http://daimler.com/cesar/global/or")
public class OrderReplication {

  private String systemID;
  @JsonProperty(value = "countryPlant")
  private String countryPlant;
  private OrderInfo orderInfo;
  private ConfigurationInfo configurationInfo;
  private PricingData pricingData;
  private CostsDiscounts costsDiscounts;
  private VehicleTax vehicleTax;
  private DistributionInfo distributionInfo;

}
