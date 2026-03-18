package com.mercedesbenz.om.common.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class TransportationCostDto {

	private Long id;
	private String range;
	private Double transportationCost;
	private String transportationCostFormatted;
	private Boolean active;
	private BrandIdDto brand;
	
	

}
