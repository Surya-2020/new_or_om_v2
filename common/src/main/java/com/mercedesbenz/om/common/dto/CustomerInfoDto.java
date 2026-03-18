package com.mercedesbenz.om.common.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class CustomerInfoDto {

	private Long id;
	private String dealer;
	private String vehicleUsage;
	private String billingAccount;
	private String finalDestination;
	private BrandDto brand;
	private Boolean stockFlag;
	private String stockFlc;
	private String stockVehicleUsage;
}
