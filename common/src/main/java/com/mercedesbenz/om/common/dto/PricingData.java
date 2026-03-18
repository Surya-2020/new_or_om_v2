package com.mercedesbenz.om.common.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import java.time.LocalDate;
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
public class PricingData {

	@JsonFormat(pattern = "yyyy-MM-dd")
	private LocalDate pricingDate;
	@JsonProperty(value = "ISPcondtype")
	private String ispcondtype;
	@JsonProperty(value = "ISPtitle")
	private String ispTitle;
	@JsonProperty(value = "ISPamount")
	private Double ispAmount;
	@JsonProperty(value = "listpricevehicle")
	private Double listPriceVehicle;
	private Double netPrice;
	
}
