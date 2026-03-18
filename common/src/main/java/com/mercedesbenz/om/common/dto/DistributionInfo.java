package com.mercedesbenz.om.common.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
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
public class DistributionInfo {

	private String physicalLocation;
	private LocalDate baumusterFreezeDate;
	private LocalDate factoryOptionFreezeDate;
	private LocalDate targetDeliveryDateFrom;
	private LocalDate targetDeliveryDateTo;
	private LocalDate quickestDeliveryDate;
	private String holdReason;
	private LocalDate holdEndDate;
}
